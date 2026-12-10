package fr.cartedueciel.app.engine

import fr.cartedueciel.app.data.SkySettings
import fr.cartedueciel.catalog.SkyCatalog
import fr.cartedueciel.catalog.StarTable
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * Panoramique manuel (revue F2.3) : la sensibilité horizontale doit être divisée par cos(hauteur),
 * sinon le glissement devient inutilisable près du zénith. Le test compare le déplacement d'azimut
 * obtenu pour un même geste à 30° puis à 80° de hauteur : il doit augmenter fortement, alors que
 * l'ancien code le faisait diminuer.
 */
class SkyEnginePanTest {

    private fun engine(): SkyEngine {
        val catalog = SkyCatalog(
            buildMagnitudeLimit = 6.5f,
            strings = listOf(""),
            stars = StarTable(
                raRad = FloatArray(0), decRad = FloatArray(0),
                magMilli = ShortArray(0), colorMilli = ShortArray(0),
                hip = IntArray(0), hd = IntArray(0),
                constellation = ByteArray(0), bayer = ByteArray(0), bayerSuperscript = ByteArray(0),
                flamsteed = ShortArray(0), properNameId = ShortArray(0), distancePc = FloatArray(0),
            ),
            constellations = emptyList(),
            polylines = emptyList(),
        )
        return SkyEngine(catalog, onScene = {}, onView = {})
    }

    private fun azimuthDelta(altDeg: Double): Double {
        val e = engine()
        e.setSettings(SkySettings(manualMode = true))
        e.lookAtManual(180.0, altDeg)
        val before = e.currentLookAzimuthDeg()
        e.onManualGesture(panXPx = 100f, panYPx = 0f, zoom = 1f, viewportWidthPx = 1000, viewportHeightPx = 1000)
        val after = e.currentLookAzimuthDeg()
        var d = after - before
        if (d > 180.0) d -= 360.0
        if (d < -180.0) d += 360.0
        return abs(d)
    }

    @Test
    fun `le panoramique horizontal accelere pres du zenith`() {
        val nearHorizon = azimuthDelta(30.0)
        val nearZenith = azimuthDelta(80.0)
        assertTrue("déplacement à 80° ($nearZenith°) devrait dépasser celui à 30° ($nearHorizon°)", nearZenith > nearHorizon * 3)
    }
}
