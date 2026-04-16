package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkRadioButton(
    modifier: Modifier = Modifier,
    checked: Boolean = false
) {
    Crossfade(
        targetState = checked,
        animationSpec = tween(durationMillis = integerResource(R.integer.tween_animation_duration_millis))
    ) { isChecked ->
        Image(
            painter =
                painterResource(
                    id =
                        if (isChecked) {
                            R.drawable.core_designsystem_ic_radiobutton_on
                        } else {
                            R.drawable.core_designsystem_ic_radiobutton_off
                        }
                ),
            contentDescription = null,
            modifier = modifier
        )
    }
}

@Preview
@Composable
private fun MlinkRadioButtonPreview() {
    MetahubMlinkTheme {
        var checked by remember { mutableStateOf(false) }
        Row(
            modifier =
                Modifier
                    .background(M_White)
                    .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MlinkRadioButton(
                checked = checked,
                modifier =
                    Modifier
                        .size(24.dp)
                        .clickable { checked = !checked }
            )
        }
    }
}