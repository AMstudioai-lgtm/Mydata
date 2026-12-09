package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ModeTheme(val clePreference: String) {
    CLAIR("clair"),
    NOIR("noir");

    companion object {
        fun depuisCle(cle: String?): ModeTheme =
            entries.firstOrNull { it.clePreference == cle } ?: CLAIR
    }
}

@Immutable
data class PaletteCouleurs(
    val estThemeSombre: Boolean,
    val estModeVerrePoli: Boolean,

    // Canevas principal & ambiance de fond
    val FondPage: Color,
    val FondPageHalo: Color,
    val FondPageBas: Color,
    val SurfaceClairSecondaire: Color,
    val BordureSurClair: Color,
    val BordureSubtileSurClair: Color,

    // Textes sur fond principal
    val TextePrincipalSurClair: Color,
    val TexteSecondaireSurClair: Color,
    val TexteDiscretSurClair: Color,

    // Cartes, lignes de tableau & dialogues
    val SurfaceCarteNoire: Color,
    val SurfaceLigneAlterneeNoire: Color,
    val SurfaceChampSurNoir: Color,
    val BordureSurNoir: Color,

    // Effet verre poli (reflet et arête lumineuse)
    val RefletVerreHaut: Color,
    val BordureVerreHaut: Color,
    val BordureVerreBas: Color,

    // Textes sur cartes et lignes
    val TextePrincipalSurNoir: Color,
    val TexteSecondaireSurNoir: Color,
    val TexteDiscretSurNoir: Color,

    // Menu burger détaché
    val FondTiroir: Color,
    val SelecteurTiroir: Color,
    val LigneListeJournaux: Color,
    val VoileTiroir: Color,

    // Icônes uniformisées en gris
    val IconeGriseSection: Color,
    val IconeGriseSurClair: Color,

    // Boutons & accents monochromes
    val Accent: Color,
    val OnAccent: Color,
    val BoutonSurCarteNoire: Color,
    val TexteBoutonSurCarteNoire: Color,
    val FondPiluleGoogle: Color,
    val TextePiluleGoogle: Color,
    val BordurePiluleGoogle: Color,

    // États sémantiques (erreurs, succès, avertissements)
    val ErrorRed: Color,
    val ErrorRedSurClair: Color,
    val SuccessGreen: Color,
    val SuccessGreenSurClair: Color,
    val WarningAmber: Color,
    val TexteSurAlerte: Color
)

/**
 * Thème Clair : fond blanc perlé, cartes/tableau/menu burger gris foncé en verre poli,
 * textes gris pâle ou nuancés, et alertes sémantiques.
 */
val PaletteClair = PaletteCouleurs(
    estThemeSombre = false,
    estModeVerrePoli = true,
    FondPage = Color(0xFFFAFAFC),
    FondPageHalo = Color(0xFFFFFFFF),
    FondPageBas = Color(0xFFEDEEF2),
    SurfaceClairSecondaire = Color(0xFFF4F4F5),
    BordureSurClair = Color(0xFF3F3F46),
    BordureSubtileSurClair = Color(0xFFD4D4D8),
    TextePrincipalSurClair = Color(0xFF18181B),
    TexteSecondaireSurClair = Color(0xFF52525B),
    TexteDiscretSurClair = Color(0xFF71717A),
    SurfaceCarteNoire = Color(0xDF27272A),
    SurfaceLigneAlterneeNoire = Color(0xCC34343B),
    SurfaceChampSurNoir = Color(0xD41F1F23),
    BordureSurNoir = Color(0xFF3F3F46),
    RefletVerreHaut = Color(0x1CFFFFFF),
    BordureVerreHaut = Color(0x45FFFFFF),
    BordureVerreBas = Color(0x1EFFFFFF),
    TextePrincipalSurNoir = Color(0xFFF4F4F5),
    TexteSecondaireSurNoir = Color(0xFFB4B4BC),
    TexteDiscretSurNoir = Color(0xFF82828B),
    FondTiroir = Color(0xE627272A),
    SelecteurTiroir = Color(0xCC3F3F46),
    LigneListeJournaux = Color(0xFF52525B),
    VoileTiroir = Color(0x5218181B),
    IconeGriseSection = Color(0xFFA1A1AA),
    IconeGriseSurClair = Color(0xFF52525B),
    Accent = Color(0xFF27272A),
    OnAccent = Color(0xFFF4F4F5),
    BoutonSurCarteNoire = Color(0xFFF4F4F5),
    TexteBoutonSurCarteNoire = Color(0xFF18181B),
    FondPiluleGoogle = Color(0xFFFFFFFF),
    TextePiluleGoogle = Color(0xFF18181B),
    BordurePiluleGoogle = Color(0xFFD4D4D8),
    ErrorRed = Color(0xFFEF4444),
    ErrorRedSurClair = Color(0xFFDC2626),
    SuccessGreen = Color(0xFF22C55E),
    SuccessGreenSurClair = Color(0xFF16A34A),
    WarningAmber = Color(0xFFF59E0B),
    TexteSurAlerte = Color(0xFFFFFFFF)
)

/**
 * Thème Noir : style gris ardoise bleuté avec léger effet de verre poli
 * (surfaces semi-translucides sur fond dégradé ardoise et fin contour lumineux).
 */
val PaletteNoir = PaletteCouleurs(
    estThemeSombre = true,
    estModeVerrePoli = true,
    FondPage = Color(0xFF22282B),
    FondPageHalo = Color(0xFF303A40),
    FondPageBas = Color(0xFF1A1F22),
    SurfaceClairSecondaire = Color(0xFF2C3438),
    BordureSurClair = Color(0xFF4C585E),
    BordureSubtileSurClair = Color(0xFF353E43),
    TextePrincipalSurClair = Color(0xFFEAEFF1),
    TexteSecondaireSurClair = Color(0xFF96A2A8),
    TexteDiscretSurClair = Color(0xFF6F7B81),
    SurfaceCarteNoire = Color(0xC92C3439),
    SurfaceLigneAlterneeNoire = Color(0xAD364046),
    SurfaceChampSurNoir = Color(0xCC23292D),
    BordureSurNoir = Color(0xFF3B454A),
    RefletVerreHaut = Color(0x14FFFFFF),
    BordureVerreHaut = Color(0x33FFFFFF),
    BordureVerreBas = Color(0x12FFFFFF),
    TextePrincipalSurNoir = Color(0xFFEAEFF1),
    TexteSecondaireSurNoir = Color(0xFF96A2A8),
    TexteDiscretSurNoir = Color(0xFF6F7B81),
    FondTiroir = Color(0xDB283034),
    SelecteurTiroir = Color(0xCC3C464C),
    LigneListeJournaux = Color(0xFF4B565C),
    VoileTiroir = Color(0x750F1416),
    IconeGriseSection = Color(0xFFA0ABB1),
    IconeGriseSurClair = Color(0xFFA0ABB1),
    Accent = Color(0xFFE8EEF0),
    OnAccent = Color(0xFF22282B),
    BoutonSurCarteNoire = Color(0xFFE8EEF0),
    TexteBoutonSurCarteNoire = Color(0xFF22282B),
    FondPiluleGoogle = Color(0xFFF4F7F8),
    TextePiluleGoogle = Color(0xFF1A2023),
    BordurePiluleGoogle = Color(0xFFFFFFFF),
    ErrorRed = Color(0xFFEF4444),
    ErrorRedSurClair = Color(0xFFEF4444),
    SuccessGreen = Color(0xFF22C55E),
    SuccessGreenSurClair = Color(0xFF22C55E),
    WarningAmber = Color(0xFFF59E0B),
    TexteSurAlerte = Color(0xFFFFFFFF)
)

val LocalPaletteCouleurs = staticCompositionLocalOf { PaletteClair }

/**
 * Accesseur dynamique vers la palette active (Clair ou Noir).
 */
object AppColors {
    val EstThemeSombre: Boolean
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.estThemeSombre
    val EstModeVerrePoli: Boolean
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.estModeVerrePoli
    val FondPage: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.FondPage
    val FondPageHalo: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.FondPageHalo
    val FondPageBas: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.FondPageBas
    val SurfaceClairSecondaire: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SurfaceClairSecondaire
    val BordureSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BordureSurClair
    val BordureSubtileSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BordureSubtileSurClair
    val TextePrincipalSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TextePrincipalSurClair
    val TexteSecondaireSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TexteSecondaireSurClair
    val TexteDiscretSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TexteDiscretSurClair
    val SurfaceCarteNoire: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SurfaceCarteNoire
    val SurfaceLigneAlterneeNoire: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SurfaceLigneAlterneeNoire
    val SurfaceChampSurNoir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SurfaceChampSurNoir
    val BordureSurNoir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BordureSurNoir
    val RefletVerreHaut: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.RefletVerreHaut
    val BordureVerreHaut: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BordureVerreHaut
    val BordureVerreBas: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BordureVerreBas
    val TextePrincipalSurNoir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TextePrincipalSurNoir
    val TexteSecondaireSurNoir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TexteSecondaireSurNoir
    val TexteDiscretSurNoir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TexteDiscretSurNoir
    val FondTiroir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.FondTiroir
    val SelecteurTiroir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SelecteurTiroir
    val LigneListeJournaux: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.LigneListeJournaux
    val VoileTiroir: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.VoileTiroir
    val IconeGriseSection: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.IconeGriseSection
    val IconeGriseSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.IconeGriseSurClair
    val Accent: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.Accent
    val OnAccent: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.OnAccent
    val BoutonSurCarteNoire: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BoutonSurCarteNoire
    val TexteBoutonSurCarteNoire: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TexteBoutonSurCarteNoire
    val FondPiluleGoogle: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.FondPiluleGoogle
    val TextePiluleGoogle: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TextePiluleGoogle
    val BordurePiluleGoogle: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.BordurePiluleGoogle
    val ErrorRed: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.ErrorRed
    val ErrorRedSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.ErrorRedSurClair
    val SuccessGreen: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SuccessGreen
    val SuccessGreenSurClair: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.SuccessGreenSurClair
    val WarningAmber: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.WarningAmber
    val TexteSurAlerte: Color
        @Composable @ReadOnlyComposable get() = LocalPaletteCouleurs.current.TexteSurAlerte
}
