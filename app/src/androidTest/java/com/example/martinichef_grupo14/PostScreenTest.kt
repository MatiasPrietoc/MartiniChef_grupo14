package com.example.martinichef_grupo14

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.martinichef_grupo14.data.model.Post
import com.example.martinichef_grupo14.ui.screens.PostScreen
import com.example.martinichef_grupo14.viewmodel.PostUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PostScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun muestraLaPublicacionEnPantalla() {
        val publicaciones = listOf(
            Post(
                userId = 1,
                id = 1,
                title = "Organiza tu cocina",
                body = "Prepara los ingredientes antes de comenzar."
            )
        )

        composeTestRule.setContent {
            MaterialTheme {
                PostScreen(
                    estado = PostUiState.Exito(publicaciones),
                    onReintentar = {},
                    onVolver = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Organiza tu cocina")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText(
                "Prepara los ingredientes antes de comenzar."
            )
            .assertIsDisplayed()
    }

    @Test
    fun muestraElErrorYPermiteReintentar() {
        var cantidadDeReintentos = 0

        composeTestRule.setContent {
            MaterialTheme {
                PostScreen(
                    estado = PostUiState.Error("Sin conexión"),
                    onReintentar = {
                        cantidadDeReintentos++
                    },
                    onVolver = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Sin conexión")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Reintentar")
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals(1, cantidadDeReintentos)
        }
    }
}

//correr con el emulador encendido y visible