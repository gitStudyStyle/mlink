package kr.co.meta_m.metahub_mlink.feature.customer.management.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.consultation.Consultation
import kr.co.meta_m.metahub_mlink.core.ui.ConsultationItem
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView

@Composable
internal fun ConsultationHistoryScreen(
    modifier: Modifier = Modifier,
    consultationHistoryList: List<Consultation> = emptyList()
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        if (consultationHistoryList.isEmpty()) {
            MlinkEmptyView()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(consultationHistoryList.size) { index ->
                    ConsultationItem(consultation = consultationHistoryList[index], onClick = {})
                    if (index < consultationHistoryList.size - 1) {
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

@Preview
@Composable
private fun ConsultationHistoryScreenPreview() {
    MetahubMlinkTheme {
        val consultationHistoryList =
            (1..50)
                .map {
                    Consultation(
                        name = "메타엠$it",
                        consultationName = "테스트 콜",
                        consultationDate = "2025.07.17 13:30"
                    )
                }.toList()
        ConsultationHistoryScreen(
            consultationHistoryList = consultationHistoryList
        )
    }
}