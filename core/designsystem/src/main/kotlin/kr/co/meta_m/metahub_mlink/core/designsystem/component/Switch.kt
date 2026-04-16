package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_B01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChanged: (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(360.dp)
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier =
            modifier
                .minimumInteractiveComponentSize()
                .size(width = 58.dp, height = 28.dp)
                .clip(shape)
                .background(
                    color = if (checked) M_Blue02 else M_B01,
                    shape = shape
                ).padding(1.4.dp)
                .toggleable(
                    value = checked,
                    interactionSource = interaction,
                    indication = null,
                    enabled = true,
                    role = Role.Switch,
                    onValueChange = onCheckedChanged
                )
    ) {
        Box(
            modifier =
                Modifier
                    .aspectRatio(1.0f)
                    .background(
                        color = M_White,
                        shape = CircleShape
                    ).align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
        )
    }
}

@Preview
@Composable
private fun MlinkSwitchPreview() {
    MetahubMlinkTheme {
        Row(
            modifier =
                Modifier
                    .background(M_White)
                    .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            var checked1 by remember { mutableStateOf(false) }
            MlinkSwitch(
                checked = checked1,
                onCheckedChanged = {
                    checked1 = it
                }
            )

            var checked2 by remember { mutableStateOf(false) }
            MlinkSwitch(
                checked = checked2,
                onCheckedChanged = {
                    checked2 = it
                }
            )
        }
    }
}