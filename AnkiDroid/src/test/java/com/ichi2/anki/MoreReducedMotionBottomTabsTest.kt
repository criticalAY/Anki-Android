// SPDX-License-Identifier: GPL-3.0-or-later

package com.ichi2.anki

import android.content.Intent
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.material.behavior.HideViewOnScrollBehavior
import com.ichi2.anki.common.android.Animations
import com.ichi2.anki.settings.Prefs
import com.ichi2.testutils.withPref
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h500dp")
class MoreReducedMotionBottomTabsTest : RobolectricTest() {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun `keyboard paging restores the bottom tabs immediately with Remove animations`() =
        withPref(Prefs::devBottomNavEnabled, true) {
            editPreferences { putBoolean(targetContext.getString(R.string.safe_display_key), true) }
            InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
            setIntroductionSlidesShown(true)
            val activity = startActivityNormallyOpenCollectionWithIntent(DeckPicker::class.java, Intent())
            val nav = checkNotNull(activity.binding.bottomNavigation)
            nav.selectedItemId = R.id.nav_more
            advanceRobolectricLooper()
            assertTrue(Animations.areSystemAnimationsEnabled(activity))
            assertTrue(!Animations.areAnimationsEnabled(activity))
            val settings = composeRule.onNodeWithText(activity.getString(CommonString.settings))
            settings.performSemanticsAction(SemanticsActions.RequestFocus) { it() }
            settings.assertIsFocused()
            val behavior = HideViewOnScrollBehavior.from(nav)
            behavior.slideOut(nav, false)
            composeRule.waitForIdle()
            advanceRobolectricLooper()
            assertTrue(behavior.isScrolledOut)
            assertTrue(nav.translationY > 0f, "The bottom tabs start below the viewport")

            activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MOVE_END))
            activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MOVE_END))
            assertTrue(behavior.isScrolledIn)
            assertEquals(0f, nav.translationY, "The keyboard reveal must respect Remove animations")
        }
}
