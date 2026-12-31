package io.github.naidrahiqa.ketap

import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import uniffi.ketap.VersusLeader

class SessionTest {
    @Test
    fun demoRecreationAndEdit() {
        ActivityScenario.launch(MainActivity::class.java).use { activity ->
            lateinit var model: RecapModel
            fun step(action: RecapModel.() -> Unit) {
                activity.onActivity { model.action() }
                runBlocking { withTimeout(15000) { model.state.first { !it.busy } } }
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            }
            activity.onActivity { model = ViewModelProvider(it)[RecapModel::class.java] }
            step { read(true) }
            assertEquals(Page.Review, model.state.value.page)
            step { generate(false) }
            step { update(state.value.copy(scene = 1)) }
            activity.recreate()
            activity.onActivity {
                assertEquals(1, ViewModelProvider(it)[RecapModel::class.java].state.value.scene)
            }
            step { update(state.value.copy(page = Page.Select, export = setOf("0", "1"))) }
            step { generate(true) }
            assertNotNull(model.state.value.bitmap)
            val own = model.state.value.card!!
            assertNotNull(model.state.value.poster)
            step { openDuel() }
            assertEquals(Page.Duel, model.state.value.page)
            val friend =
                DuelCard(
                    true,
                    own.start,
                    own.end,
                    5000000,
                    listOf(DuelEntry("Teman", 5000000)),
                )
            step { friend(DuelCode.encode(friend)) }
            step { compareFriend() }
            assertEquals(VersusLeader.MINE, model.state.value.duel!!.leader)
            assertEquals(own.total - 5000000, model.state.value.duel!!.deltaMs)
            step { friend("KETAP-DUEL-1:rusak.00000000") }
            step { compareFriend() }
            assertNotNull(model.state.value.duelError)
            step { back() }
            assertEquals(Page.Preview, model.state.value.page)
            assertNotNull(model.state.value.poster)
            step { back() }
            assertNull(model.state.value.bitmap)
            assertNull(model.state.value.poster)
            step { update(state.value.copy(page = Page.Select, export = setOf("0", "1"))) }
            step { generate(true) }
            step { edit() }
            assertTrue(model.state.value.export.isEmpty())
            step { update(state.value.copy(selected = setOf("1"))) }
            step { generate(false) }
            assertEquals("1", model.state.value.recap!!.ordered.single().id)
            step { home() }
            assertNull(model.state.value.data)
        }
    }
}
