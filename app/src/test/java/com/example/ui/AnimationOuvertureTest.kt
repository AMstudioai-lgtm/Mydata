package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.auth.AuthState
import com.example.ui.auth.AuthScreen
import com.example.ui.shell.VoileOuvertureIntro
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ModeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AnimationOuvertureTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `voileOuvertureIntro declenche la revelation puis se termine`() {
        var revelationDeclenchee by mutableStateOf(false)
        var introTerminee by mutableStateOf(false)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppTheme(modeTheme = ModeTheme.CLAIR) {
                if (!introTerminee) {
                    VoileOuvertureIntro(
                        pretPourRevelation = true,
                        onDeclencherRevelation = { revelationDeclenchee = true },
                        onIntroTerminee = { introTerminee = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("voile_ouverture_intro").assertIsDisplayed()
        assertFalse(revelationDeclenchee)
        assertFalse(introTerminee)

        composeRule.mainClock.advanceTimeBy(1_500L)
        composeRule.waitForIdle()

        assertTrue(revelationDeclenchee)
        assertTrue(introTerminee)
        composeRule.onNodeWithTag("voile_ouverture_intro").assertDoesNotExist()
    }

    @Test
    fun `authScreen revele les boutons en cascade et reste cliquable`() {
        var revelerContenu by mutableStateOf(false)
        var clicsHorsLigne = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AppTheme(modeTheme = ModeTheme.NOIR) {
                AuthScreen(
                    authState = AuthState.LoggedOut,
                    isSubmitting = false,
                    errorMessage = null,
                    onGoogleSignIn = {},
                    isAuthConfigured = true,
                    onContinueOffline = { clicsHorsLigne++ },
                    animerEntree = true,
                    revelerContenu = revelerContenu
                )
            }
        }

        revelerContenu = true
        composeRule.mainClock.advanceTimeBy(900L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("auth_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithTag("continue_offline_button")
            .assertIsDisplayed()
            .performClick()

        assertEquals(1, clicsHorsLigne)
    }
}
