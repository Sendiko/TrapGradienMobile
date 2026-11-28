package id.my.gradien.cloud.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import trapgradienmobile.composeapp.generated.resources.Res
import trapgradienmobile.composeapp.generated.resources.*

val InterFontFamily @Composable get() = FontFamily(
    Font(Res.font.interthin, FontWeight.Thin),
    Font(Res.font.interthinitalic, FontWeight.Thin, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.interextralight, FontWeight.ExtraLight),
    Font(Res.font.interextralightitalic, FontWeight.ExtraLight, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.interlight, FontWeight.Light),
    Font(Res.font.interlightitalic, FontWeight.Light, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.interregular, FontWeight.Normal),
    Font(Res.font.interitalic, FontWeight.Normal, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.intermedium, FontWeight.Medium),
    Font(Res.font.intermediumitalic, FontWeight.Medium, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.intersemibold, FontWeight.SemiBold),
    Font(Res.font.intersemibolditalic, FontWeight.SemiBold, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.interbold, FontWeight.Bold),
    Font(Res.font.interbolditalic, FontWeight.Bold, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.interextrabold, FontWeight.ExtraBold),
    Font(Res.font.interextrabolditalic, FontWeight.ExtraBold, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.interblack, FontWeight.Black),
    Font(Res.font.interblackitalic, FontWeight.Black, androidx.compose.ui.text.font.FontStyle.Italic)
)

val MontserratFontFamily @Composable get() = FontFamily(
    Font(Res.font.montserrat_thin, FontWeight.Thin),
    Font(Res.font.montserrat_thinitalic, FontWeight.Thin, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_extralight, FontWeight.ExtraLight),
    Font(Res.font.montserrat_extralightitalic, FontWeight.ExtraLight, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_light, FontWeight.Light),
    Font(Res.font.montserrat_lightitalic, FontWeight.Light, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_regular, FontWeight.Normal),
    Font(Res.font.montserrat_italic, FontWeight.Normal, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_medium, FontWeight.Medium),
    Font(Res.font.montserrat_mediumitalic, FontWeight.Medium, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
    Font(Res.font.montserrat_semibolditalic, FontWeight.SemiBold, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_bold, FontWeight.Bold),
    Font(Res.font.montserrat_bolditalic, FontWeight.Bold, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_extrabold, FontWeight.ExtraBold),
    Font(Res.font.montserrat_extrabolditalic, FontWeight.ExtraBold, androidx.compose.ui.text.font.FontStyle.Italic),
    Font(Res.font.montserrat_black, FontWeight.Black),
    Font(Res.font.montserrat_blackitalic, FontWeight.Black, androidx.compose.ui.text.font.FontStyle.Italic)
)

@Composable
fun Typography(): Typography {
    val inter = InterFontFamily
    val montserrat = MontserratFontFamily // Using Montserrat as a fallback for Poppins from design.md

    return Typography(
        displayLarge = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            lineHeight = 48.sp,
            letterSpacing = (-0.5).sp
        ),
        displayMedium = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.25).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.2).sp
        ),
        titleLarge = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.sp
        ),
        bodySmall = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp
        ),
        labelLarge = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.2.sp
        ),
        labelSmall = TextStyle(
            fontFamily = inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.3.sp
        )
    )
}
