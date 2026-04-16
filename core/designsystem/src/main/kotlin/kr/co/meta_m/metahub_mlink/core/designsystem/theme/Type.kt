package kr.co.meta_m.metahub_mlink.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kr.co.meta_m.metahub_mlink.core.designsystem.R

private val notoSansFontFamily =
    FontFamily(
        Font(
            R.font.notosanskr_light,
            weight = FontWeight.Light
        ),
        Font(
            R.font.notosanskr_regular,
            weight = FontWeight.Normal
        ),
        Font(
            R.font.notosanskr_medium,
            weight = FontWeight.Medium
        ),
        Font(
            R.font.notosanskr_semibold,
            weight = FontWeight.SemiBold
        ),
        Font(
            R.font.notosanskr_bold,
            weight = FontWeight.Bold
        )
    )

internal val Typography =
    MlinkTypography(
        notoSansLight12 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 12.sp
            ),
        notoSansLight13 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 13.sp
            ),
        notoSansRegular12 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp
            ),
        notoSansRegular13 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp
            ),
        notoSansRegular14 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            ),
        notoSansRegular16 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp
            ),
        notoSansRegular18 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp
            ),
        notoSansMedium12 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            ),
        notoSansMedium13 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
        notoSansMedium14 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
        notoSansMedium15 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            ),
        notoSansMedium16 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            ),
        notoSansMedium18 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp
            ),
        notoSansMedium20 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp
            ),
        notoSansSemibold14 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ),
        notoSansSemibold16 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            ),
        notoSansSemibold18 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            ),
        notoSansBold20 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
        notoSansBold24 =
            TextStyle(
                fontFamily = notoSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
        robotoLight12 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Light,
                fontSize = 12.sp
            ),
        robotoRegular13 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp
            ),
        robotoRegular14 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp
            ),
        robotoMedium13 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            ),
        robotoMedium14 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
        robotoMedium16 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            ),
        robotoMedium20 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp
            ),
        robotoBold20 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
        robotoBold24 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
        robotoBold26 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            ),
        robotoBold54 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp
            ),
        robotoBold64 =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 64.sp
            )
    )

/**
 * Mlink App 에서 사용하는 Font Type 종류
 * - 이름 규칙 : (font)(weight)(size)
 * - font : notoSans, roboto
 * - weight : light(300), regular(400), medium(500), semiBold(600), bold(700)
 */
@Immutable
data class MlinkTypography(
    // Noto Sans KR
    val notoSansLight12: TextStyle,
    val notoSansLight13: TextStyle,
    val notoSansRegular12: TextStyle,
    val notoSansRegular13: TextStyle,
    val notoSansRegular14: TextStyle,
    val notoSansRegular16: TextStyle,
    val notoSansRegular18: TextStyle,
    val notoSansMedium12: TextStyle,
    val notoSansMedium13: TextStyle,
    val notoSansMedium14: TextStyle,
    val notoSansMedium15: TextStyle,
    val notoSansMedium16: TextStyle,
    val notoSansMedium18: TextStyle,
    val notoSansMedium20: TextStyle,
    val notoSansSemibold14: TextStyle,
    val notoSansSemibold16: TextStyle,
    val notoSansSemibold18: TextStyle,
    val notoSansBold20: TextStyle,
    val notoSansBold24: TextStyle,
    // Roboto
    val robotoLight12: TextStyle,
    val robotoRegular13: TextStyle,
    val robotoRegular14: TextStyle,
    val robotoMedium13: TextStyle,
    val robotoMedium14: TextStyle,
    val robotoMedium16: TextStyle,
    val robotoMedium20: TextStyle,
    val robotoBold20: TextStyle,
    val robotoBold24: TextStyle,
    val robotoBold26: TextStyle,
    val robotoBold54: TextStyle,
    val robotoBold64: TextStyle
)

val LocalMLinkTypography =
    staticCompositionLocalOf {
        MlinkTypography(
            notoSansLight12 = TextStyle.Default,
            notoSansLight13 = TextStyle.Default,
            notoSansRegular12 = TextStyle.Default,
            notoSansRegular13 = TextStyle.Default,
            notoSansRegular14 = TextStyle.Default,
            notoSansRegular16 = TextStyle.Default,
            notoSansRegular18 = TextStyle.Default,
            notoSansMedium12 = TextStyle.Default,
            notoSansMedium13 = TextStyle.Default,
            notoSansMedium14 = TextStyle.Default,
            notoSansMedium15 = TextStyle.Default,
            notoSansMedium16 = TextStyle.Default,
            notoSansMedium18 = TextStyle.Default,
            notoSansMedium20 = TextStyle.Default,
            notoSansSemibold14 = TextStyle.Default,
            notoSansSemibold16 = TextStyle.Default,
            notoSansSemibold18 = TextStyle.Default,
            notoSansBold20 = TextStyle.Default,
            notoSansBold24 = TextStyle.Default,
            robotoLight12 = TextStyle.Default,
            robotoRegular13 = TextStyle.Default,
            robotoRegular14 = TextStyle.Default,
            robotoMedium13 = TextStyle.Default,
            robotoMedium14 = TextStyle.Default,
            robotoMedium16 = TextStyle.Default,
            robotoMedium20 = TextStyle.Default,
            robotoBold20 = TextStyle.Default,
            robotoBold24 = TextStyle.Default,
            robotoBold26 = TextStyle.Default,
            robotoBold54 = TextStyle.Default,
            robotoBold64 = TextStyle.Default
        )
    }