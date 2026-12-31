package io.github.naidrahiqa.ketap

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.time.ZoneId
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import uniffi.ketap.*

enum class Page {
    Home,
    Info,
    Permission,
    Reading,
    Review,
    Story,
    Select,
    Preview,
    Duel,
    Error,
    Inspector,
}

data class State(
    val page: Page = Page.Home,
    val demo: Boolean = false,
    val data: Snapshot? = null,
    val options: List<Recap> = emptyList(),
    val period: Int = 0,
    val selected: Set<String> = emptySet(),
    val export: Set<String> = emptySet(),
    val spicy: Boolean = false,
    val recap: Recap? = null,
    val scene: Int = 0,
    val bitmap: Bitmap? = null,
    val poster: Poster? = null,
    val card: DuelCard? = null,
    val friendInput: String = "",
    val duelFriend: DuelCard? = null,
    val duel: Versus? = null,
    val duelError: Int? = null,
    val busy: Boolean = false,
    val message: Int? = null,
) {
    val scenes
        get() =
            when (recap?.ordered?.size) {
                1 -> listOf(R.string.period, R.string.top, R.string.closing)
                2 -> listOf(R.string.period, R.string.top, R.string.duel, R.string.closing)
                else ->
                    listOf(
                        R.string.period,
                        R.string.top,
                        R.string.rank,
                        R.string.duel,
                        R.string.closing,
                    )
            }
}

class RecapModel(private val app: Application) : AndroidViewModel(app) {
    private val current = MutableStateFlow(State())
    val state = current.asStateFlow()
    private val s
        get() = current.value

    private var revision = 0L
    private var job: Job? = null
    var awaiting = false

    init {
        viewModelScope.launch(Dispatchers.IO) { cleanExports(app) }
    }

    fun update(next: State) {
        revision++
        job?.cancel()
        current.value = next.copy(busy = false)
    }

    fun home() {
        awaiting = false
        update(State())
    }

    fun check(): Boolean {
        if (s.demo) return true
        when (app.access()) {
            Access.Granted -> {
                if (s.data == null || s.data?.zone == ZoneId.systemDefault()) return true
                update(State(Page.Error, message = R.string.zone))
            }
            Access.Locked -> update(State(Page.Error, message = R.string.locked))
            Access.Failed -> update(State(Page.Error, message = R.string.failure))
            Access.Denied ->
                update(
                    State(Page.Permission, message = if (s.data != null) R.string.revoked else null)
                )
        }
        return false
    }

    fun resume() {
        if (awaiting || s.page == Page.Permission) {
            awaiting = false
            if (check()) read(false)
        } else if (s.data != null || s.page == Page.Reading) check()
    }

    private fun runTask(block: suspend () -> State) {
        update(s.copy(message = null))
        current.value = s.copy(busy = true)
        val token = revision
        job =
            viewModelScope.launch {
                try {
                    val result = block()
                    if (token == revision && check()) current.value = result.copy(busy = false)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: LinkageError) {
                    if (token == revision) fail(R.string.native_error)
                } catch (_: Exception) {
                    if (token == revision && check()) {
                        if (s.page in listOf(Page.Select, Page.Preview))
                            current.value = s.copy(busy = false, message = R.string.export_error)
                        else fail(R.string.failure)
                    }
                }
            }
    }

    private fun fail(reason: Int) = update(State(Page.Error, s.demo, message = reason))

    fun read(demo: Boolean) {
        home()
        if (!demo && !check()) return
        update(State(Page.Reading, demo))
        runTask {
            val data =
                withContext(Dispatchers.IO) {
                    if (demo) DemoSource.read(app) else AndroidUsageSource(app).read()
                }
            val options = withContext(Dispatchers.Default) { windows(data.rows) }
            if (options.isEmpty()) State(Page.Error, demo, message = R.string.empty)
            else review(State(Page.Review, demo, data, options), 0)
        }
    }

    private fun review(base: State, index: Int): State {
        val ids =
            base.options[index].ordered.map { it.id }.filter { base.data!!.apps.getValue(it).known }
        return base.copy(
            page = Page.Review,
            period = index,
            selected = ids.toSet(),
            export = emptySet(),
            bitmap = null,
            poster = null,
            card = null,
            friendInput = "",
            duelFriend = null,
            duel = null,
            duelError = null,
            scene = 0,
            recap = null,
            message = null,
        )
    }

    fun period(i: Int) = update(review(s, i))

    fun generate(poster: Boolean) {
        if (!check()) return
        val base = s.copy(message = null)
        val data = base.data!!
        val range = base.options[base.period]
        val ids = if (poster) base.export.intersect(base.selected) else base.selected
        runTask {
            withContext(Dispatchers.Default) {
                val recap = analyze(data.rows, ids.toList(), range.grain, range.start, range.end)
                if (poster) {
                    val model = posterData(app, recap, data, base.demo, base.spicy)
                    val image = render(app, model)
                    base.copy(
                        page = Page.Preview,
                        bitmap = image,
                        poster = model,
                        card = duelCard(model, recap.start, recap.end),
                    )
                } else base.copy(page = Page.Story, recap = recap, scene = 0)
            }
        }
    }

    fun share(send: (android.net.Uri) -> Unit) {
        if (!check() || s.busy) return
        val image = s.bitmap ?: return
        runTask {
            val file = newExport(app)
            var opened = false
            try {
                val uri = withContext(Dispatchers.IO) { save(app, image, file) }
                ensureActiveContext()
                if (check()) {
                    send(uri)
                    opened = true
                }
                s
            } finally {
                if (!opened) withContext(NonCancellable + Dispatchers.IO) { file.delete() }
            }
        }
    }

    fun shareText(send: (String) -> Unit) {
        if (!check()) return
        val p = s.poster ?: return
        send(app.posterText(p))
    }

    fun shareGif(send: (android.net.Uri) -> Unit) {
        if (!check() || s.busy) return
        val p = s.poster ?: return
        runTask {
            val file = newExport(app, "gif")
            var opened = false
            try {
                val uri =
                    withContext(Dispatchers.Default) {
                        ensureActiveContext()
                        saveGifFile(app, p, file)
                    }
                ensureActiveContext()
                if (check()) {
                    send(uri)
                    opened = true
                }
                s
            } finally {
                if (!opened) withContext(NonCancellable + Dispatchers.IO) { file.delete() }
            }
        }
    }

    fun openDuel() {
        if (!check() || s.poster == null || s.card == null) return
        update(
            s.copy(
                page = Page.Duel,
                friendInput = "",
                duelFriend = null,
                duel = null,
                duelError = null,
                message = null,
            )
        )
    }

    fun friend(value: String) {
        current.value =
            s.copy(
                friendInput = value.take(2048),
                duelFriend = null,
                duel = null,
                duelError = null,
            )
    }

    fun shareCode(send: (String) -> Unit) {
        if (!check()) return
        val card = s.card ?: return
        send(DuelCode.encode(card))
    }

    fun compareFriend() {
        if (!check()) return
        val own = s.card ?: return
        val theirs = DuelCode.decode(s.friendInput)
        if (theirs == null) {
            current.value =
                s.copy(duel = null, duelFriend = null, duelError = R.string.duel_invalid)
            return
        }
        if (own.demo != theirs.demo) {
            current.value = s.copy(duel = null, duelFriend = null, duelError = R.string.duel_mixed)
            return
        }
        if (own.start != theirs.start || own.end != theirs.end) {
            current.value = s.copy(duel = null, duelFriend = null, duelError = R.string.duel_period)
            return
        }
        try {
            val outcome = versus(own.total, theirs.total)
            current.value = s.copy(duel = outcome, duelFriend = theirs, duelError = null)
        } catch (_: LinkageError) {
            fail(R.string.native_error)
        } catch (_: Exception) {
            current.value = s.copy(duel = null, duelFriend = null, duelError = R.string.failure)
        }
    }

    private suspend fun ensureActiveContext() = currentCoroutineContext().ensureActive()

    fun back() {
        when (s.page) {
            Page.Duel ->
                update(
                    s.copy(
                        page = Page.Preview,
                        friendInput = "",
                        duelFriend = null,
                        duel = null,
                        duelError = null,
                    )
                )
            Page.Preview ->
                update(
                    s.copy(
                        page = Page.Select,
                        bitmap = null,
                        poster = null,
                        card = null,
                        friendInput = "",
                        duelFriend = null,
                        duel = null,
                        duelError = null,
                        message = null,
                    )
                )
            Page.Select -> update(s.copy(page = Page.Story, export = emptySet(), message = null))
            Page.Inspector -> update(s.copy(page = Page.Review))
            Page.Story -> if (s.scene > 0) update(s.copy(scene = s.scene - 1)) else edit()
            else -> home()
        }
    }

    fun edit() =
        update(
            s.copy(
                page = Page.Review,
                scene = 0,
                recap = null,
                export = emptySet(),
                bitmap = null,
                poster = null,
                card = null,
                friendInput = "",
                duelFriend = null,
                duel = null,
                duelError = null,
            )
        )
}
