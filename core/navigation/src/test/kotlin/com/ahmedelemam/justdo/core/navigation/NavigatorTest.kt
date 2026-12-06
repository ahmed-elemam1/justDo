package com.ahmedelemam.justdo.core.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private object Home : NavKey
private object Tasks : NavKey
private object Projects : NavKey
private object Onboarding : NavKey
private data class Detail(val id: Int) : NavKey
private object Sheet : NavKey

class NavigatorTest {

    private lateinit var state: NavigationState
    private lateinit var navigator: Navigator

    private fun setUp(startRoot: NavKey = Home) {
        state = NavigationState(
            startKey = Home,
            topLevelStack = mutableStateListOf(Home),
            subStacks = mapOf(Home to mutableStateListOf(startRoot), Tasks to mutableStateListOf(Tasks), Projects to mutableStateListOf(Projects)),
        )
        navigator = Navigator(state)
    }

    @Before fun before() = setUp()

    @Test
    fun `starts on the start tab`() {
        assertEquals(Home, state.currentTopLevelKey)
        assertEquals(Home, state.currentKey)
        assertTrue(state.isAtTopLevel)
    }

    @Test
    fun `screens open on top of the current tab`() {
        navigator.navigate(Detail(1))
        assertEquals(listOf(Home, Detail(1)), state.currentSubStack)
        assertEquals(NavMove.Forward, navigator.lastMove)
    }

    @Test
    fun `switching tabs keeps each tab's own stack`() {
        navigator.navigate(Projects)
        navigator.navigate(Detail(7))
        navigator.navigate(Tasks)
        assertEquals(listOf(Home, Tasks), state.topLevelStack)

        navigator.navigate(Projects)
        assertEquals(Detail(7), state.currentKey) // the project you had open is still open
        assertEquals(NavMove.Tab, navigator.lastMove)
    }

    @Test
    fun `the tab stack is always start or start plus one tab`() {
        navigator.navigate(Tasks)
        navigator.navigate(Projects)
        navigator.navigate(Tasks)
        assertEquals(listOf(Home, Tasks), state.topLevelStack)

        navigator.navigate(Home)
        assertEquals(listOf(Home), state.topLevelStack)
    }

    @Test
    fun `tapping the current tab returns it to its first screen`() {
        navigator.navigate(Projects)
        navigator.navigate(Detail(1))
        navigator.navigate(Detail(2))

        navigator.navigate(Projects)
        assertEquals(listOf(Projects), state.currentSubStack)
    }

    @Test
    fun `opening a screen that is already open brings it to the top`() {
        navigator.navigate(Detail(1))
        navigator.navigate(Detail(2))
        navigator.navigate(Detail(1))
        assertEquals(listOf(Home, Detail(2), Detail(1)), state.currentSubStack)
    }

    @Test
    fun `back pops inside the tab, then goes to Home, then lets the app close`() {
        navigator.navigate(Projects)
        navigator.navigate(Detail(1))

        assertTrue(navigator.goBack())
        assertEquals(Projects, state.currentKey)
        assertEquals(NavMove.Back, navigator.lastMove)

        assertTrue(navigator.goBack())
        assertEquals(Home, state.currentTopLevelKey)
        assertEquals(NavMove.Tab, navigator.lastMove)

        assertFalse(navigator.goBack())
    }

    @Test
    fun `back from a tab never walks through other tabs`() {
        navigator.navigate(Tasks)
        navigator.navigate(Projects)
        navigator.goBack()
        assertEquals(Home, state.currentTopLevelKey)
    }

    @Test
    fun `leaving a tab with Back keeps its stack for next time`() {
        navigator.navigate(Projects)
        navigator.navigate(Detail(3))
        navigator.navigate(Home)

        navigator.navigate(Projects)
        assertEquals(Detail(3), state.currentKey)
    }

    @Test
    fun `replace swaps the top screen so Back skips it`() {
        navigator.navigate(Sheet)
        navigator.replace(Detail(9))
        assertEquals(listOf(Home, Detail(9)), state.currentSubStack)
    }

    @Test
    fun `onboarding is replaced by Home and Back then exits`() {
        setUp(startRoot = Onboarding)
        assertEquals(Onboarding, state.currentKey)

        navigator.resetTo(Home)
        assertEquals(listOf(Home), state.currentSubStack)
        assertFalse(navigator.goBack())
    }
}
