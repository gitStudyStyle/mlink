package kr.co.meta_m.metahub_mlink.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Black
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Gray
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.consultation.Consultation

@Composable
fun ConsultationItem(
    consultation: Consultation,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier =
            modifier
                .clickable { onClick() }
                .fillMaxWidth()
                .size(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = consultation.name,
            modifier =
                Modifier
                    .padding(start = 6.dp)
                    .weight(0.25f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MLinkTheme.typography.notoSansMedium14,
            color = M_Black
        )
        Text(
            text = consultation.consultationName,
            modifier =
                Modifier
                    .weight(0.45f)
                    .padding(horizontal = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MLinkTheme.typography.notoSansRegular13,
            color = M_Gray
        )
        Text(
            text = consultation.consultationDate,
            modifier =
                Modifier
                    .weight(0.3f)
                    .padding(end = 6.dp),
            style = MLinkTheme.typography.robotoLight12,
            textAlign = TextAlign.End,
            color = M_Text02
        )
    }
}

@DevicePreviews
@Composable
private fun ConsultationItemPreview() {
    val consultations =
        (1..50)
            .map {
                Consultation(
                    name = "메타엠$it",
                    consultationName = "테스트 콜",
                    consultationDate = "2025.07.17 13:30"
                )
            }.toList()

    MetahubMlinkTheme {
        Box(
            modifier =
                Modifier
                    .background(M_White)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(consultations.size) { index ->
                    ConsultationItem(consultation = consultations[index], onClick = {})
                    if (index < consultations.size - 1) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = M_Line02
                        )
                    }
                }
            }
        }
    }
}