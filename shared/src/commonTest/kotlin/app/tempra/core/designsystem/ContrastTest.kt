package app.tempra.core.designsystem

import kotlin.test.Test
import kotlin.test.assertTrue

/** DESIGN.md rule: normal text >= 4.5:1, components and large text >= 3:1. */
class ContrastTest {
    private fun check(name: String, ratio: Double, min: Double) =
        assertTrue(ratio >= min, "$name contrast ${"%.2f".format(ratio)} < $min")

    private fun verify(c: TempraColors) {
        check("ink on paper", contrastRatio(c.ink, c.paper), 4.5)
        check("ink on card", contrastRatio(c.ink, c.paperCard), 4.5)
        check("inkMuted on paper", contrastRatio(c.inkMuted, c.paper), 4.5)
        check("inkMuted on card", contrastRatio(c.inkMuted, c.paperCard), 4.5)
        check("onAccent on accentStrong", contrastRatio(c.onAccent, c.accentStrong), 4.5)
        check("accentStrong on paper", contrastRatio(c.accentStrong, c.paper), 3.0)
        check("error on paper", contrastRatio(c.error, c.paper), 4.5)
        check("statusFull on paper", contrastRatio(c.statusFull, c.paper), 3.0)
        check("statusGood on paper", contrastRatio(c.statusGood, c.paper), 3.0)
        check("statusFull vs statusGood", contrastRatio(c.statusFull, c.statusGood), 1.4)
    }

    @Test
    fun lightPaletteMeetsAa() = verify(TempraColors.Light)

    @Test
    fun darkPaletteMeetsAa() = verify(TempraColors.Dark)

    @Test
    fun lineIsVisibleAgainstPaper() {
        check("line on paper (light)", contrastRatio(TempraColors.Light.line, TempraColors.Light.paper), 1.2)
    }
}
