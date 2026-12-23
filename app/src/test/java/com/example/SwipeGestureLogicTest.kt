package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import com.example.ui.screens.horizontalSwipeToSkip
import com.example.ui.screens.rememberHorizontalSwipeSkipState
import com.example.ui.screens.resolveHorizontalSwipeSkipDecision
import com.example.ui.screens.shouldTriggerVerticalDismiss
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SwipeGestureLogicTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun resolveHorizontalSwipe_handlesDragFlickAndAccidentalBrush() {
        // Deliberate left drag past threshold skips next.
        assertEquals(
            1,
            resolveHorizontalSwipeSkipDecision(
                offsetPx = -120f,
                velocityPxPerSec = -80f,
                thresholdPx = 100f,
                minFlickDistancePx = 28f
            )
        )
        // Deliberate right drag past threshold skips previous.
        assertEquals(
            -1,
            resolveHorizontalSwipeSkipDecision(
                offsetPx = 120f,
                velocityPxPerSec = 80f,
                thresholdPx = 100f,
                minFlickDistancePx = 28f
            )
        )
        // Fast left flick with deliberate displacement skips next.
        assertEquals(
            1,
            resolveHorizontalSwipeSkipDecision(
                offsetPx = -40f,
                velocityPxPerSec = -900f,
                thresholdPx = 100f,
                minFlickDistancePx = 28f
            )
        )
        // Tiny accidental brush with high velocity does not skip.
        assertEquals(
            0,
            resolveHorizontalSwipeSkipDecision(
                offsetPx = -8f,
                velocityPxPerSec = -1100f,
                thresholdPx = 100f,
                minFlickDistancePx = 28f
            )
        )
        // Reversing right quickly cancels a left drag past threshold.
        assertEquals(
            0,
            resolveHorizontalSwipeSkipDecision(
                offsetPx = -110f,
                velocityPxPerSec = 350f,
                thresholdPx = 100f,
                minFlickDistancePx = 28f
            )
        )
    }

    @Test
    fun resolveHorizontalSwipe_guardsZeroThreshold() {
        assertEquals(
            0,
            resolveHorizontalSwipeSkipDecision(
                offsetPx = 0f,
                velocityPxPerSec = 0f,
                thresholdPx = 0f,
                minFlickDistancePx = 0f
            )
        )
    }

    @Test
    fun shouldTriggerVerticalDismiss_requiresDisplacementForFlick() {
        assertTrue(
            shouldTriggerVerticalDismiss(
                offsetYPx = 220f,
                velocityYPxPerSec = 0f,
                thresholdPx = 200f,
                minFlickDistancePx = 48f
            )
        )
        assertTrue(
            shouldTriggerVerticalDismiss(
                offsetYPx = 64f,
                velocityYPxPerSec = 1250f,
                thresholdPx = 200f,
                minFlickDistancePx = 48f,
                velocityThresholdPxPerSec = 900f
            )
        )
        assertFalse(
            shouldTriggerVerticalDismiss(
                offsetYPx = 12f,
                velocityYPxPerSec = 1500f,
                thresholdPx = 200f,
                minFlickDistancePx = 48f,
                velocityThresholdPxPerSec = 900f
            )
        )
        assertFalse(
            shouldTriggerVerticalDismiss(
                offsetYPx = 90f,
                velocityYPxPerSec = -300f,
                thresholdPx = 200f,
                minFlickDistancePx = 48f,
                velocityThresholdPxPerSec = 900f
            )
        )
    }

    @Test
    fun horizontalSwipeToSkip_skipsReliablyOnSharedStateTargets() {
        var nextCount = 0
        var prevCount = 0

        composeTestRule.setContent {
            val sharedState = rememberHorizontalSwipeSkipState(thresholdDp = 56.dp, maxDragDp = 112.dp)
            Column(modifier = Modifier.size(320.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .horizontalSwipeToSkip(
                            state = sharedState,
                            reducedMotion = true,
                            onSkipNext = { nextCount++ },
                            onSkipPrevious = { prevCount++ }
                        )
                        .testTag("swipe_art")
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .horizontalSwipeToSkip(
                            state = sharedState,
                            reducedMotion = true,
                            onSkipNext = { nextCount++ },
                            onSkipPrevious = { prevCount++ }
                        )
                        .testTag("swipe_headline")
                )
            }
        }

        composeTestRule.onNodeWithTag("swipe_art").performTouchInput {
            swipeLeft(startX = width * 0.8f, endX = width * 0.15f, durationMillis = 120)
        }
        composeTestRule.waitForIdle()
        assertEquals(1, nextCount)
        assertEquals(0, prevCount)

        composeTestRule.onNodeWithTag("swipe_headline").performTouchInput {
            swipeRight(startX = width * 0.15f, endX = width * 0.8f, durationMillis = 120)
        }
        composeTestRule.waitForIdle()
        assertEquals(1, nextCount)
        assertEquals(1, prevCount)
    }

    @Test
    fun horizontalSwipeToSkip_ignoresSmallWobbleAndDisabledState() {
        var nextCount = 0
        var prevCount = 0

        composeTestRule.setContent {
            val state = rememberHorizontalSwipeSkipState(thresholdDp = 64.dp, maxDragDp = 116.dp)
            Column(modifier = Modifier.size(320.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .horizontalSwipeToSkip(
                            state = state,
                            reducedMotion = true,
                            onSkipNext = { nextCount++ },
                            onSkipPrevious = { prevCount++ }
                        )
                        .testTag("swipe_enabled")
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .horizontalSwipeToSkip(
                            state = state,
                            reducedMotion = true,
                            enabled = false,
                            onSkipNext = { nextCount++ },
                            onSkipPrevious = { prevCount++ }
                        )
                        .testTag("swipe_disabled")
                )
            }
        }

        composeTestRule.onNodeWithTag("swipe_enabled").performTouchInput {
            swipeLeft(startX = centerX, endX = centerX - 10f, durationMillis = 100)
        }
        composeTestRule.onNodeWithTag("swipe_disabled").performTouchInput {
            swipeLeft(startX = width * 0.85f, endX = width * 0.15f, durationMillis = 100)
        }
        composeTestRule.waitForIdle()
        assertEquals(0, nextCount)
        assertEquals(0, prevCount)
    }
}
