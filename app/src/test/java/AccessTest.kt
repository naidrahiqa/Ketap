package io.github.naidrahiqa.ketap

import org.junit.Assert.assertEquals
import org.junit.Test

class AccessTest {
    @Test
    fun accessTransitions() {
        assertEquals(Access.Locked, accessState(false, true))
        assertEquals(Access.Denied, accessState(true, false))
        assertEquals(Access.Granted, accessState(true, true))
    }
}
