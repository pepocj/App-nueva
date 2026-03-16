package com.vozacontactos

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.vozacontactos.presentation.screen.home.HomeScreen
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun muestra_boton_principal() {
        composeRule.setContent {
            HomeScreen(onStartVoice = {}, onHistory = {}, onSettings = {}, onHelp = {})
        }
        composeRule.onNodeWithText("Hablar ahora").assertIsDisplayed()
    }
}
