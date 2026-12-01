package com.roshansahu.kosha.core.ui.screenshots

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziRule
import com.github.takahirom.roborazzi.captureRoboImage
import com.roshansahu.kosha.core.ui.components.AppBarState
import com.roshansahu.kosha.core.ui.components.FieldState
import com.roshansahu.kosha.core.ui.components.FilterChipState
import com.roshansahu.kosha.core.ui.components.KoshaFilterChip
import com.roshansahu.kosha.core.ui.components.KoshaListRow
import com.roshansahu.kosha.core.ui.components.KoshaSegmentedControl
import com.roshansahu.kosha.core.ui.components.KoshaSwipeBackground
import com.roshansahu.kosha.core.ui.components.KoshaTextField
import com.roshansahu.kosha.core.ui.components.KoshaTopAppBar
import com.roshansahu.kosha.core.ui.components.ListRowState
import com.roshansahu.kosha.core.ui.components.SegmentedControlState
import com.roshansahu.kosha.core.ui.components.SwipeBackgroundState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * PH-01-03 screenshot tests for C-01..C-16 (session-5 directive item 5).
 * Roborazzi 1.80.0 (Apache-2.0; LIB-32) renders the component tree on
 * the JVM via Robolectric; RoborazziRule captures the Compose root
 * automatically when each test finishes (plugin-free path; images land
 * in core-ui/build/outputs/roborazzi/).
 *
 * Variant axes match the preview sets: light, dark, tonal (via the
 * glass SCROLLED app bar in the body), 200% font scale, RTL.
 *
 * Where the ACCESSIBILITY SEMANTICS tests run: the semantics contracts
 * (contentDescription = locked/selected/armed/...) are pinned by the
 * onNodeWithContentDescription assertions in THIS class - the same rule
 * that records the image also asserts the semantics node tree, so a
 * screenshot test fails if an a11y description regresses. The state
 * models behind those descriptions are unit-tested in
 * components/ComponentStatesTest.kt and InputComponentsStatesTest.kt.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ComponentScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val roborazziRule =
        RoborazziRule(
            composeRule,
            composeRule.onRoot(),
        )

    @Test
    fun slice1_light() {
        composeRule.setContent { ScreenshotBody(isDark = false) }
        composeRule.onNodeWithText("Note title").assertExists()
        composeRule.onNodeWithContentDescription("Locked note, Credential-locked item, locked").assertExists()
        composeRule.onNodeWithContentDescription("Delete, armed").assertExists()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun slice1_dark() {
        composeRule.setContent { ScreenshotBody(isDark = true) }
        composeRule.onNodeWithContentDescription("Locked note, Credential-locked item, locked").assertExists()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun slice1_fontScale200() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f, fontScale = 2f),
            ) {
                ScreenshotBody(isDark = false)
            }
        }
        composeRule.onNodeWithText("Note title").assertExists()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun slice1_rtl() {
        composeRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                ScreenshotBody(isDark = false)
            }
        }
        composeRule.onNodeWithText("Note title").assertExists()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun slice2_semantics() {
        composeRule.setContent {
            Column(Modifier.padding(8.dp)) {
                KoshaFilterChip(label = "Tag", state = FilterChipState.SELECTED, isDark = false)
                KoshaSegmentedControl(
                    control = SegmentedControlState(listOf("Editor", "Preview")).apply { select(1) },
                    isDark = false,
                )
                KoshaTextField(label = "Title", value = "Note title", state = FieldState.DEFAULT, isDark = false)
            }
        }
        composeRule.onNodeWithContentDescription("Tag, selected").assertExists()
        composeRule.onNodeWithContentDescription("Preview, selected").assertExists()
        composeRule.onNodeWithContentDescription("Title, Note title").assertExists()
        composeRule.onRoot().captureRoboImage()
    }
}

@Composable
private fun ScreenshotBody(isDark: Boolean) {
    Column(Modifier.padding(8.dp)) {
        KoshaTopAppBar(title = "Kosha library", state = AppBarState.SCROLLED, isDark = isDark)
        KoshaListRow(
            title = "Note title",
            subtitle = "Body preview line",
            state = ListRowState.DEFAULT,
            isDark = isDark,
        )
        KoshaListRow(
            title = "Locked note",
            subtitle = "Credential-locked item",
            state = ListRowState.LOCKED,
            isDark = isDark,
        )
        KoshaSwipeBackground(
            actionLabel = "Delete",
            state = SwipeBackgroundState.AT_THRESHOLD,
            isDark = isDark,
        )
    }
}
