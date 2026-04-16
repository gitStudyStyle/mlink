package kr.co.meta_m.metahub_mlink.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun getMlinkLogoSpannableString(isWhiteLogo: Boolean = false) =
    buildAnnotatedString {
        withStyle(style = SpanStyle(color = M_Blue02)) {
            append(stringResource(R.string.core_ui_mlink_m))
        }
        withStyle(style = SpanStyle(color = if (isWhiteLogo) M_White else M_Blue01)) {
            append(stringResource(R.string.core_ui_mlink_link))
        }
    }

fun String.toPhoneNumberFormat(): String {
    if (!this.all { it.isDigit() }) return this

    return when (this.length) {
        11 -> {
            "${this.substring(0, 3)}-${this.substring(3, 7)}-${this.substring(7)}"
        }

        10 -> {
            "${this.substring(0, 3)}-${this.substring(3, 6)}-${this.substring(6)}"
        }

        else -> this
    }
}

fun String.urlEncode(): String = URLEncoder.encode(this, StandardCharsets.UTF_8.name())

fun String.urlDecode(): String = URLDecoder.decode(this, StandardCharsets.UTF_8.name())

fun Modifier.shadowWithClipIntersect(
    elevation: Dp,
    shape: Shape = RectangleShape,
    clip: Boolean = elevation > 0.dp,
    ambientColor: Color = DefaultShadowColor,
    spotColor: Color = DefaultShadowColor
): Modifier =
    this
        .drawWithCache {
            val bottomOffsetPx = elevation.toPx() * 2.2f
            val adjustedSize = Size(size.width, size.height + bottomOffsetPx)
            val outline = shape.createOutline(adjustedSize, layoutDirection, this)
            val path = Path().apply { addOutline(outline) }

            onDrawWithContent {
                clipPath(path, ClipOp.Intersect) {
                    this@onDrawWithContent.drawContent()
                }
            }
        }.shadow(elevation, shape, clip, ambientColor, spotColor)

inline fun Modifier.noRippleClickable(crossinline onClick: () -> Unit): Modifier =
    composed {
        clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() }
        ) {
            onClick()
        }
    }