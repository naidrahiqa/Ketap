package io.github.naidrahiqa.ketap

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.stringResource as str
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uniffi.ketap.*

val Ink = Color(0xff141318)
val Paper = Color(0xfffff8e9)
val Lime = Color(0xffc3fc52)
val Lavender = Color(0xffbba1ff)
private val gutter = 20.dp
private val cut = RoundedCornerShape(4.dp)
private val mono = FontFamily.Monospace

class MainActivity : ComponentActivity() {
    private val model by viewModels<RecapModel>()

    override fun onResume() {
        super.onResume()
        model.resume()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            SystemBarStyle.dark(android.graphics.Color.BLACK),
        )
        if (android.os.Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(false)
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            MaterialTheme(
                colorScheme =
                    darkColorScheme(
                        primary = Lime,
                        onPrimary = Ink,
                        background = Ink,
                        onBackground = Paper,
                    )
            ) {
                CompositionLocalProvider(LocalContentColor provides Paper) { Screen(state, model) }
            }
        }
    }
}

@Composable
fun Action(label: Int, primary: Boolean = true, enabled: Boolean = true, click: () -> Unit) {
    val feedback = LocalHapticFeedback.current
    Button(
        {
            feedback.performHapticFeedback(HapticFeedbackType.LongPress)
            click()
        },
        Modifier.fillMaxWidth().heightIn(min = if (primary) 56.dp else 48.dp),
        enabled = enabled,
        shape = cut,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (primary) Lime else Ink,
                contentColor = if (primary) Ink else Paper,
            ),
    ) {
        Text(str(label), fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Title(text: String, size: Int = 32, live: Boolean = false) {
    Text(
        text,
        Modifier.semantics {
            heading()
            if (live) liveRegion = LiveRegionMode.Polite
        },
        fontSize = size.sp,
        lineHeight = (size + 3).sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-1).sp,
    )
}

fun shareText(c: android.content.Context, title: Int, text: String) {
    val send =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    c.startActivity(Intent.createChooser(send, c.getString(title)))
}

@Composable
fun Receipt(content: @Composable ColumnScope.() -> Unit) {
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    Column(Modifier.fillMaxWidth().background(Ink)) {
        AnimatedVisibility(
            shown,
            enter = expandVertically(expandFrom = Alignment.Top, animationSpec = tween(320)),
        ) {
            Column {
                CompositionLocalProvider(LocalContentColor provides Ink) {
                    Column(
                        Modifier.fillMaxWidth().background(Paper).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        content = content,
                    )
                }
                Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                    val step = size.width / 20
                    repeat(20) {
                        drawPath(
                            Path().apply {
                                moveTo(it * step, 0f)
                                lineTo((it + .5f) * step, size.height)
                                lineTo((it + 1) * step, 0f)
                                close()
                            },
                            Paper,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Screen(s: State, m: RecapModel) {
    val c = LocalContext.current
    val reading = str(R.string.reading)
    BackHandler(s.page != Page.Home) { m.back() }
    Column(
        Modifier.fillMaxSize().background(Ink).safeDrawingPadding().padding(horizontal = gutter)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                str(R.string.app_name),
                Modifier.weight(1f),
                color = Lime,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 32.sp,
                letterSpacing = (-2).sp,
            )
            if (s.demo)
                Text(
                    str(R.string.stamp),
                    Modifier.background(Lavender).padding(6.dp),
                    Ink,
                    fontFamily = mono,
                )
        }
        if (s.busy)
            LinearProgressIndicator(
                Modifier.fillMaxWidth().semantics { contentDescription = reading }
            )
        key(s.page, s.scene, s.period) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (s.page != Page.Error)
                    s.message?.let {
                        Text(
                            str(it),
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            color = Lavender,
                        )
                    }
                when (s.page) {
                    Page.Home -> {
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val compact = maxWidth < 360.dp || LocalDensity.current.fontScale > 1.3f
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Box(Modifier.fillMaxWidth()) {
                                    Column {
                                        Title(str(R.string.welcome), 48)
                                        Canvas(Modifier.width(204.dp).height(12.dp)) {
                                            drawPath(
                                                Path().apply {
                                                    moveTo(0f, size.height * .7f)
                                                    quadraticTo(
                                                        size.width * .45f,
                                                        -size.height * .4f,
                                                        size.width,
                                                        size.height * .35f,
                                                    )
                                                    quadraticTo(
                                                        size.width * .55f,
                                                        size.height * .35f,
                                                        0f,
                                                        size.height,
                                                    )
                                                },
                                                Lime,
                                            )
                                        }
                                    }
                                    if (!compact)
                                        Box(Modifier.align(Alignment.TopEnd)) { Mascot(88) }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(str(R.string.intro), Modifier.weight(1f), fontSize = 18.sp)
                                    if (compact) Mascot(74)
                                }
                            }
                        }
                        Box(Modifier.padding(vertical = 6.dp).rotate(-1.5f)) {
                            Receipt {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        str(R.string.receipt),
                                        Modifier.weight(1f),
                                        fontFamily = mono,
                                    )
                                    Text(
                                        str(R.string.stamp),
                                        Modifier.rotate(6f)
                                            .border(2.dp, Ink)
                                            .background(Lavender)
                                            .padding(5.dp),
                                        fontFamily = mono,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                HorizontalDivider(color = Ink)
                                val demo = remember { DemoSource.read(c) }
                                val row = demo.rows.first()
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Badge(demo.apps.getValue(row.id), 54)
                                    Column {
                                        Title(demo.apps.getValue(row.id).label, 21)
                                        Duration(row.ms, 21)
                                    }
                                }
                                Text(
                                    str(R.string.punch),
                                    Modifier.rotate(-2f).background(Lime).padding(5.dp),
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Action(R.string.start) { m.read(false) }
                        Action(R.string.demo, false) { m.read(true) }
                        Action(R.string.info, false) { m.update(State(Page.Info)) }
                    }
                    Page.Info -> {
                        Title(str(R.string.info))
                        Text(str(R.string.privacy))
                        Text(
                            str(R.string.version, BuildConfig.VERSION_NAME),
                            fontFamily = mono,
                            fontSize = 14.sp,
                        )
                    }
                    Page.Permission -> {
                        Title(str(R.string.permission))
                        Text(str(R.string.explain))
                        Action(R.string.settings) {
                            m.awaiting = true
                            runCatching {
                                    c.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                }
                                .onFailure {
                                    m.awaiting = false
                                    m.update(s.copy(message = R.string.failure))
                                }
                        }
                        Action(R.string.demo, false) { m.read(true) }
                    }
                    Page.Error -> {
                        Title(s.message?.let { str(it) } ?: str(R.string.error_title), live = true)
                        Action(R.string.retry) { m.read(s.demo) }
                        Action(R.string.demo, false) { m.read(true) }
                    }
                    Page.Reading -> Title(str(R.string.reading), live = true)
                    Page.Review,
                    Page.Select -> Selection(s, m)
                    Page.Story -> Story(s, m)
                    Page.Duel -> Duel(s, m)
                    Page.Preview -> {
                        val image = s.bitmap!!
                        val range = s.options[s.period]
                        val desc =
                            dates(range.start, range.end, s.data!!.zone) +
                                " • " +
                                range.ordered
                                    .filter { it.id in s.export }
                                    .joinToString {
                                        s.data.apps.getValue(it.id).label +
                                            " " +
                                            c.duration(it.ms, true)
                                    }
                        Image(
                            image.asImageBitmap(),
                            desc,
                            Modifier.fillMaxWidth().aspectRatio(9f / 16),
                        )
                        Action(R.string.share, enabled = !s.busy) {
                            m.share { uri ->
                                val send =
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "image/png"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                c.startActivity(
                                    Intent.createChooser(send, c.getString(R.string.share_title))
                                )
                            }
                        }
                        Action(
                            R.string.share_gif,
                            false,
                            enabled = !s.busy && s.poster != null,
                        ) {
                            m.shareGif { uri ->
                                val send =
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "image/gif"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                c.startActivity(
                                    Intent.createChooser(send, c.getString(R.string.share_title))
                                )
                            }
                        }
                        Action(R.string.share_text, false) {
                            m.shareText { text ->
                                shareText(c, R.string.share_text_title, text)
                            }
                        }
                        Action(R.string.duel_friend, false) { m.openDuel() }
                    }
                    Page.Inspector -> if (BuildConfig.DEBUG) Inspector(s)
                }
                if (s.page != Page.Home) {
                    Action(R.string.back, false) { m.back() }
                    if (s.data != null) Action(R.string.home, false) { m.home() }
                }
            }
        }
    }
}

@Composable
fun Duration(ms: Long, size: Int = 16) {
    val c = LocalContext.current
    val spoken = c.duration(ms, true)
    Text(
        c.duration(ms),
        Modifier.clearAndSetSemantics { contentDescription = spoken },
        fontFamily = mono,
        fontSize = size.sp,
        lineHeight = (size + 4).sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
fun Selection(s: State, m: RecapModel) {
    val poster = s.page == Page.Select
    val data = s.data!!
    val range = s.options[s.period]
    val ids = if (poster) s.export else s.selected
    Title(str(if (poster) R.string.select else R.string.review))
    Text(str(if (poster) R.string.consent else R.string.coverage))
    if (!poster && s.options.size > 1) {
        s.options.forEachIndexed { i, r ->
            FilterChip(
                i == s.period,
                { m.period(i) },
                { Text(dates(r.start, r.end, data.zone), fontFamily = mono) },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = cut,
                colors =
                    FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Lime,
                        selectedLabelColor = Ink,
                        containerColor = Ink,
                        labelColor = Paper,
                    ),
            )
        }
    } else Text(dates(range.start, range.end, data.zone), fontFamily = mono)
    if (!poster) {
        Text(str(R.string.tone_label))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(false, true).forEach { hot ->
                FilterChip(
                    s.spicy == hot,
                    { m.update(s.copy(spicy = hot)) },
                    {
                        Text(
                            str(if (hot) R.string.tone else R.string.soft),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    shape = cut,
                    colors =
                        FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (hot) Lavender else Lime,
                            selectedLabelColor = Ink,
                        ),
                )
            }
        }
        Title(str(R.string.choose), 22)
    }
    val rows = range.ordered.filter { !poster || it.id in s.selected }
    val toggle: (String) -> Unit = { id ->
        val next = if (id in ids) ids - id else ids + id
        m.update(
            if (poster)
                s.copy(
                    export = next,
                    bitmap = null,
                    poster = null,
                    card = null,
                    friendInput = "",
                    duelFriend = null,
                    duel = null,
                    duelError = null,
                    message = null,
                )
            else
                s.copy(
                    selected = next,
                    export = emptySet(),
                    poster = null,
                    card = null,
                    duel = null,
                    duelError = null,
                )
        )
    }
    @Composable
    fun submit() {
        if (ids.isEmpty()) Text(str(R.string.hidden))
        Action(
            if (poster) R.string.preview else R.string.story,
            enabled = ids.isNotEmpty() && !s.busy,
        ) {
            m.generate(poster)
        }
    }
    if (rows.size > 6) submit()
    rows.chunked(12).forEach { group ->
        Receipt {
            group.forEach { e ->
                val app = data.apps.getValue(e.id)
                val enabled = !poster || ids.size < 5 || e.id in ids
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 60.dp).toggleable(
                        e.id in ids,
                        enabled = enabled,
                        role = Role.Switch,
                    ) {
                        toggle(e.id)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Badge(app, 40)
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text(
                            app.label,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold,
                        )
                        Duration(e.ms, 14)
                    }
                    Switch(
                        e.id in ids,
                        null,
                        enabled = enabled,
                        colors =
                            SwitchDefaults.colors(
                                uncheckedTrackColor = Paper,
                                uncheckedThumbColor = Ink,
                                checkedBorderColor = Ink,
                                checkedThumbColor = Ink,
                            ),
                    )
                }
            }
        }
    }
    submit()
    if (BuildConfig.DEBUG && !poster)
        Action(R.string.debug, false) { m.update(s.copy(page = Page.Inspector)) }
}

@Composable
fun Story(s: State, m: RecapModel) {
    val r = s.recap!!
    val data = s.data!!
    val top = r.ordered.first()
    val scene = s.scenes[s.scene]
    val amount = if (scene == R.string.period) r.sum else top.ms
    val c = LocalContext.current
    val counter = remember { Animatable(0f) }
    LaunchedEffect(amount) { counter.animateTo(1f, tween(520)) }
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        s.scenes.indices.forEach { i ->
            Spacer(Modifier.weight(1f).height(5.dp).background(if (i <= s.scene) Lime else Paper))
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            str(R.string.tag, s.scene + 1),
            Modifier.rotate(-3f)
                .background(if (scene == R.string.duel) Lavender else Lime)
                .padding(6.dp),
            Ink,
            fontFamily = mono,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        Text(str(R.string.position, s.scene + 1, s.scenes.size), fontFamily = mono)
    }
    Title(str(if (scene == R.string.top && r.tied) R.string.tie else scene), 38, live = true)
    Receipt {
        Text(dates(r.start, r.end, data.zone), fontFamily = mono)
        Text(str(R.string.partial), Modifier.background(Lime).padding(4.dp), fontFamily = mono)
        HorizontalDivider(color = Ink)
        when (scene) {
            R.string.period,
            R.string.top -> {
                if (scene == R.string.top) {
                    val leaders = r.ordered.takeWhile { it.ms == top.ms }
                    leaders.forEach { Headliner(data.apps.getValue(it.id), 62) }
                    if (!r.tied) Text(str(R.string.percent, top.percent))
                } else {
                    Text(
                        str(if (s.spicy) R.string.count_hot else R.string.count, r.ordered.size),
                        fontWeight = FontWeight.Bold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
                        r.ordered.take(5).forEach { Badge(data.apps.getValue(it.id), 42) }
                    }
                    Text(str(R.string.sum))
                }
                val spoken = c.duration(amount, true)
                Text(
                    c.duration((amount.toDouble() * counter.value).toLong()),
                    Modifier.clearAndSetSemantics { contentDescription = spoken },
                    fontFamily = mono,
                    fontSize = 42.sp,
                    lineHeight = 46.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            R.string.rank -> {
                Text(
                    str(if (s.spicy) R.string.rank_hot else R.string.rank_soft),
                    fontStyle = FontStyle.Italic,
                )
                r.ordered.take(5).forEachIndexed { i, e ->
                    val alpha = remember { Animatable(0f) }
                    LaunchedEffect(i) { alpha.animateTo(1f, tween(220, i * 65)) }
                    Row(
                        Modifier.fillMaxWidth().graphicsLayer { this.alpha = alpha.value },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Badge(data.apps.getValue(e.id), 42)
                        Column(Modifier.weight(1f)) {
                            Title(data.apps.getValue(e.id).label, 21)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Duration(e.ms)
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    Modifier.weight(1f).height(8.dp)
                                        .clearAndSetSemantics {}
                                        .background(Paper.copy(alpha = .18f))
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth(
                                                (e.ms.toFloat() / top.ms.coerceAtLeast(1))
                                                    .coerceIn(.02f, 1f)
                                            )
                                            .fillMaxHeight()
                                            .background(if (s.spicy) Lavender else Lime)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            R.string.duel -> {
                Row(Modifier.fillMaxWidth().height(24.dp)) {
                    Spacer(
                        Modifier.weight(r.duel.coerceAtLeast(.001f))
                            .fillMaxHeight()
                            .background(Lime)
                    )
                    Spacer(
                        Modifier.weight((1 - r.duel).coerceAtLeast(.001f))
                            .fillMaxHeight()
                            .background(Lavender)
                    )
                }
                r.ordered.take(2).forEachIndexed { i, e ->
                    Column(
                        Modifier.fillMaxWidth()
                            .background(if (i == 0) Lime else Lavender)
                            .padding(12.dp)
                    ) {
                        Headliner(data.apps.getValue(e.id), 44)
                        Duration(e.ms)
                    }
                }
                Text(
                    if (r.tied) str(line("tie", s.spicy, narrativeAlt(r)))
                    else str(if (s.spicy) R.string.gap_hot else R.string.gap, c.duration(r.gapMs)),
                    fontWeight = FontWeight.Bold,
                )
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mascot(86)
                    Text(
                        str(line(r.narrative, s.spicy, narrativeAlt(r))),
                        Modifier.weight(1f),
                        fontSize = 23.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                if (!r.tied) {
                    val app = data.apps.getValue(top.id)
                    Badge(app, 50)
                    Text(
                        str(
                            if (s.spicy) R.string.recap_hot else R.string.recap_soft,
                            app.label,
                            c.duration(top.ms),
                        ),
                        fontSize = 19.sp,
                    )
                } else
                    r.ordered
                        .takeWhile { it.ms == top.ms }
                        .forEach { Headliner(data.apps.getValue(it.id), 38) }
            }
        }
    }
    val last = s.scene == s.scenes.lastIndex
    Action(if (last) R.string.make else R.string.next) {
        m.update(
            if (last) s.copy(page = Page.Select, export = emptySet())
            else s.copy(scene = s.scene + 1)
        )
    }
    if (last) Action(R.string.again, false) { m.update(s.copy(scene = 0)) }
    Action(R.string.edit, false) { m.edit() }
}

@Composable
fun Duel(s: State, m: RecapModel) {
    val c = LocalContext.current
    val own = s.card
    val data = s.data
    Title(str(R.string.duel_title))
    if (own == null || data == null) {
        Text(str(R.string.duel_none))
        return
    }
    Text(str(R.string.duel_note))
    Receipt {
        Text(str(R.string.duel_mine), fontFamily = mono, fontWeight = FontWeight.Bold)
        Text(dates(own.start, own.end, data.zone), fontFamily = mono)
        HorizontalDivider(color = Ink)
        own.rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(row.label, Modifier.weight(1f).padding(end = 8.dp), fontWeight = FontWeight.Bold)
                Text(c.duration(row.ms), fontFamily = mono)
            }
        }
        HorizontalDivider(color = Ink)
        Row(Modifier.fillMaxWidth()) {
            Text(str(R.string.duel_total), Modifier.weight(1f), fontFamily = mono)
            Text(c.duration(own.total), fontFamily = mono, fontWeight = FontWeight.Bold)
        }
    }
    val code = remember(own) { DuelCode.encode(own) }
    Receipt {
        Text(str(R.string.duel_code_label), fontFamily = mono, fontWeight = FontWeight.Bold)
        SelectionContainer { Text(code, fontFamily = mono, fontSize = 11.sp) }
    }
    Action(R.string.duel_share_code, false) {
        m.shareCode { text -> shareText(c, R.string.duel_code_title, text) }
    }
    OutlinedTextField(
        value = s.friendInput,
        onValueChange = m::friend,
        Modifier.fillMaxWidth(),
        label = { Text(str(R.string.duel_paste)) },
        minLines = 2,
        maxLines = 5,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Lime,
                unfocusedBorderColor = Paper,
                focusedLabelColor = Lime,
                unfocusedLabelColor = Paper,
                cursorColor = Lime,
                focusedTextColor = Paper,
                unfocusedTextColor = Paper,
            ),
    )
    Action(R.string.duel_compare, enabled = s.friendInput.isNotBlank() && !s.busy) {
        m.compareFriend()
    }
    s.duelError?.let {
        Text(
            str(it),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            color = Lavender,
        )
    }
    val friend = s.duelFriend
    val result = s.duel
    if (friend != null && result != null) {
        Receipt {
            Text(str(R.string.duel_result), fontFamily = mono, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth()) {
                Text(str(R.string.duel_you), Modifier.weight(1f))
                Text(c.duration(own.total), fontFamily = mono, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth()) {
                Text(str(R.string.duel_them), Modifier.weight(1f))
                Text(c.duration(friend.total), fontFamily = mono, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = Ink)
            val gap = c.duration(kotlin.math.abs(result.deltaMs))
            val line =
                when (result.leader) {
                    VersusLeader.MINE -> str(R.string.duel_lead, gap)
                    VersusLeader.THEIRS -> str(R.string.duel_behind, gap)
                    VersusLeader.TIE -> str(R.string.duel_tie)
                }
            Text(line, fontWeight = FontWeight.Black)
            HorizontalDivider(color = Ink)
            friend.rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(row.label, Modifier.weight(1f).padding(end = 8.dp), fontWeight = FontWeight.Bold)
                    Text(c.duration(row.ms), fontFamily = mono)
                }
            }
        }
    }
}

@Composable
fun Inspector(s: State) {
    val d = s.data!!
    Text(
        str(
            R.string.details,
            LocalContext.current.access().name,
            d.events.toString(),
            dates(d.from, d.until, d.zone),
        )
    )
    Grain.values().forEach { grain ->
        val rows = d.rows.filter { it.grain == grain }
        Text(
            str(
                R.string.records,
                grain.name,
                rows.size,
                if (rows.isEmpty()) str(R.string.empty)
                else dates(rows.minOf { it.start }, rows.maxOf { it.end }, d.zone),
            )
        )
    }
    Duration(s.options[s.period].ordered.first().ms)
}
