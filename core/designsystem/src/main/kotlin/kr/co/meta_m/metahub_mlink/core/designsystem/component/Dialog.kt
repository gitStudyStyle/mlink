package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkCommonDialog(
    title: String? = null,
    text: String,
    confirmButtonText: String,
    onConfirmButtonClick: () -> Unit,
    dismissButtonText: String? = null,
    onDismissButtonClick: (() -> Unit)? = null,
    onDismissRequest: () -> Unit = {},
    properties: DialogProperties = DialogProperties()
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor = M_White
                ),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 19.dp, bottom = 32.dp)
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MLinkTheme.typography.notoSansMedium16,
                        color = M_Text01,
                        textAlign = TextAlign.Center
                    )
                }

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 38.dp, bottom = 41.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = text,
                        style = MLinkTheme.typography.notoSansMedium14,
                        color = M_Text01,
                        textAlign = TextAlign.Center,
                        maxLines = 20
                    )
                }

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    horizontalArrangement =
                        if (dismissButtonText != null) {
                            Arrangement.spacedBy(11.dp)
                        } else {
                            Arrangement.Center
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButtonText != null) {
                        MlinkButton(
                            onClick = { onDismissButtonClick?.invoke() },
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(52.dp)
                        ) {
                            Text(
                                text = dismissButtonText,
                                style = MLinkTheme.typography.notoSansSemibold16
                            )
                        }
                    }
                    MlinkButton(
                        onClick = { onConfirmButtonClick() },
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(52.dp)
                    ) {
                        Text(
                            text = confirmButtonText,
                            style = MLinkTheme.typography.notoSansSemibold16
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MlinkCircularLoadingDialog(modifier: Modifier = Modifier) {
    Dialog(
        onDismissRequest = {},
        properties =
            DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
    ) {
        CircularProgressIndicator(
            modifier = modifier.size(80.dp),
            color = M_Blue02,
            strokeWidth = 14.dp,
            trackColor = M_White
        )
    }
}

@Composable
fun MlinkInputDialog(
    title: String? = null,
    text: String? = null,
    initialValue: String = "",
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    confirmButtonText: String,
    onConfirmButtonClick: (String) -> Unit,
    dismissButtonText: String,
    onDismissButtonClick: () -> Unit,
    onDismissRequest: () -> Unit = {},
    properties: DialogProperties = DialogProperties()
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor = M_White
                ),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 19.dp, bottom = 32.dp)
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MLinkTheme.typography.notoSansMedium16,
                        color = M_Text01,
                        textAlign = TextAlign.Center
                    )
                }

                if (text != null) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp, bottom = 18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = text,
                            style = MLinkTheme.typography.notoSansMedium14,
                            color = M_Text01,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                var textState by rememberSaveable { mutableStateOf(initialValue) }

                MlinkTextField(
                    value = textState,
                    placeholder = placeholder,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                ) {
                    textState = it
                    onValueChange(it)
                }

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MlinkButton(
                        onClick = { onDismissButtonClick() },
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(52.dp)
                    ) {
                        Text(
                            text = dismissButtonText,
                            style = MLinkTheme.typography.notoSansSemibold16
                        )
                    }
                    MlinkButton(
                        onClick = { onConfirmButtonClick(textState) },
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(52.dp)
                    ) {
                        Text(
                            text = confirmButtonText,
                            style = MLinkTheme.typography.notoSansSemibold16
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun MlinkDialogPreview() {
    MetahubMlinkTheme {
        Box(
            modifier =
                Modifier
                    .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            MlinkCommonDialog(
                title = "제목",
                text = "내용",
                confirmButtonText = "확인",
                onConfirmButtonClick = {},
                dismissButtonText = "취소",
                onDismissButtonClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun MlinkInputDialogPreview() {
    MetahubMlinkTheme {
        Box(
            modifier =
                Modifier
                    .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            MlinkInputDialog(
                title = "제목",
                text = "안내문",
                initialValue = "",
                onValueChange = {},
                placeholder = "입력하세요",
                confirmButtonText = "확인",
                onConfirmButtonClick = {},
                dismissButtonText = "취소",
                onDismissButtonClick = {},
                onDismissRequest = {}
            )
        }
    }
}