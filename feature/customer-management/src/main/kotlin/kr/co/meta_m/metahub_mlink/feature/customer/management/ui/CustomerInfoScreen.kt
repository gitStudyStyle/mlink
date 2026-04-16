package kr.co.meta_m.metahub_mlink.feature.customer.management.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Gray
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.core.ui.shadowWithClipIntersect
import kr.co.meta_m.metahub_mlink.feature.customer.management.R

@Composable
internal fun CustomerInfoScreen(
    modifier: Modifier = Modifier,
    customerInfo: CustomerInfo,
    onNavigateMainTo: (String) -> Unit = {}
) {
    val context = LocalContext.current

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(color = M_White)
    ) {
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize(),
            contentPadding =
                PaddingValues(
                    horizontal = 20.dp,
                    vertical = 10.dp
                )
        ) {
            item {
                CustomerInfoText(
                    label = stringResource(R.string.feature_customer_management_customer_name),
                    text = customerInfo.customerName
                )
                HorizontalDivider(
                    modifier =
                        Modifier
                            .fillMaxWidth(),
                    thickness = 0.5.dp,
                    color = M_Line02
                )
            }

            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(57.dp)
                ) {
                    CustomerInfoText(
                        label = stringResource(R.string.feature_customer_management_customer_representation_number),
                        text = customerInfo.phoneNumber,
                        modifier = Modifier.weight(1f)
                    )
                    CustomerInfoText(
                        label = stringResource(R.string.feature_customer_management_customer_other_number),
                        text = customerInfo.etcPhoneNumber,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(
                    modifier =
                        Modifier
                            .fillMaxWidth(),
                    thickness = 0.5.dp,
                    color = M_Line02
                )
            }

            item {
                Column(
                    modifier =
                        modifier
                            .padding(horizontal = 6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.feature_customer_management_customer_memo),
                        style = MLinkTheme.typography.notoSansRegular13,
                        color = M_Gray
                    )
                    Text(
                        text = customerInfo.customerMemo,
                        modifier = Modifier.padding(top = 4.dp),
                        style = MLinkTheme.typography.notoSansMedium16,
                        color = M_Text01
                    )
                }
                HorizontalDivider(
                    modifier =
                        Modifier
                            .fillMaxWidth(),
                    thickness = 0.5.dp,
                    color = M_Line02
                )
            }
        }

        FABColumn(
            onClickRecord = {
                onNavigateMainTo(NavigationRoutes.RECORDER.route)
            },
            onClickCall = {
                val tempNum = "010-1234-5678"
                val formattedNumber = tempNum.replace("-", "")
                val intent =
                    Intent(Intent.ACTION_DIAL).apply {
                        data = "tel:$formattedNumber".toUri()
                    }
                context.startActivity(intent)
            },
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 12.dp, end = 9.dp)
        )
    }
}

@Composable
private fun CustomerInfoText(
    label: String,
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier =
            modifier
                .height(57.dp)
                .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MLinkTheme.typography.notoSansRegular13,
            color = M_Gray
        )
        Text(
            text = text,
            modifier = Modifier.padding(top = 4.dp),
            style = MLinkTheme.typography.notoSansMedium16,
            color = M_Text01,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FABColumn(
    onClickRecord: () -> Unit,
    onClickCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier =
                Modifier
                    .size(41.dp)
                    .shadowWithClipIntersect(
                        elevation = 3.dp,
                        shape = CircleShape
                    )
                    .background(
                        color = M_Blue01,
                        shape = CircleShape
                    )
                    .clickable { onClickRecord() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.feature_customer_management_ic_fab_recorder),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(18.dp),
                colorFilter = ColorFilter.tint(M_White)
            )
        }

        Box(
            modifier =
                Modifier
                    .size(41.dp)
                    .shadowWithClipIntersect(
                        elevation = 3.dp,
                        shape = CircleShape
                    )
                    .background(
                        color = M_Blue01,
                        shape = CircleShape
                    )
                    .clickable { onClickCall() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.feature_customer_management_ic_fab_call),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(18.dp),
                colorFilter = ColorFilter.tint(M_White)
            )
        }
    }
}

@Preview
@Composable
private fun CustomerInfoScreenPreview() {
    MetahubMlinkTheme {
        CustomerInfoScreen(
            customerInfo =
                CustomerInfo(
                    customerId = "1",
                    customerName = "메타엠",
                    phoneNumber = "010-1234-5678",
                    etcPhoneNumber = "010-1234-5678",
                    lastCallResourceName = "010-1234-5678",
                    lastCallDate = "2023-09-01",
                    customerMemo = "내용"
                )
        )
    }
}