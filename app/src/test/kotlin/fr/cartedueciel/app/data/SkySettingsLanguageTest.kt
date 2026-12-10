package fr.cartedueciel.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Règle de langue unique (revue F2.2 / F8.1) : les ressources par défaut sont françaises, il
 * n'existe que `values-en` ; l'interface et les noms du ciel doivent donc suivre exactement la
 * même règle, et une langue système non prise en charge retombe sur le français.
 */
class SkySettingsLanguageTest {

    @Test
    fun `langue forcee`() {
        assertEquals("fr", SkySettings(language = LanguageChoice.FR).resolvedLanguageTag("de"))
        assertEquals("en", SkySettings(language = LanguageChoice.EN).resolvedLanguageTag("fr"))
    }

    @Test
    fun `langue systeme couverte`() {
        assertEquals("fr", SkySettings(language = LanguageChoice.SYSTEM).resolvedLanguageTag("fr"))
        assertEquals("en", SkySettings(language = LanguageChoice.SYSTEM).resolvedLanguageTag("en"))
    }

    @Test
    fun `langue systeme non couverte retombe sur le francais`() {
        // Les ressources par défaut (values/) sont françaises : afficher l'anglais pour les noms
        // d'objets alors que l'interface est française était le défaut constaté.
        assertEquals("fr", SkySettings(language = LanguageChoice.SYSTEM).resolvedLanguageTag("de"))
        assertEquals("fr", SkySettings(language = LanguageChoice.SYSTEM).resolvedLanguageTag("it"))
        assertEquals("fr", SkySettings(language = LanguageChoice.SYSTEM).resolvedLanguageTag("es"))
    }

    @Test
    fun `camera visible sauf en mode nuit`() {
        assertTrue(SkySettings(cameraBackground = true, nightMode = false).cameraVisible)
        assertFalse(SkySettings(cameraBackground = true, nightMode = true).cameraVisible)
        assertFalse(SkySettings(cameraBackground = false, nightMode = false).cameraVisible)
    }

    @Test
    fun `scene ignore les reglages sans effet sur le rendu`() {
        val base = SkySettings()
        assertEquals(base.sceneSettings(), base.copy(smoothing = 1f, compassOffsetDeg = 5f, distanceUnit = DistanceUnit.PARSECS).sceneSettings())
        assertEquals(base.sceneSettings(), base.copy(language = LanguageChoice.EN, cameraFovScale = 1.2f).sceneSettings())
        assertTrue(base.sceneSettings() != base.copy(magnitudeLimit = 3.5f).sceneSettings())
    }
}
