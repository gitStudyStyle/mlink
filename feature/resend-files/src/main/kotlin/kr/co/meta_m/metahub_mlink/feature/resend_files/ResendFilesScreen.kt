package kr.co.meta_m.metahub_mlink.feature.resend_files

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkButton
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkLabel
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.FileListItem
import kr.co.meta_m.metahub_mlink.core.ui.FileListItemChecker
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView

@Composable
fun ResendFilesScreen(
    modifier: Modifier = Modifier,
    onNavigationBack: () -> Unit
) {
    val viewModel: ResendFilesViewModel = hiltViewModel()
    val fileList = viewModel.fileNames.collectAsStateWithLifecycle().value
    SingleScreenSurface(
        modifier = modifier
    ) {
        ResendFilesScreenContents(
            fileList = fileList,
            onSendFiles = viewModel::resendSelected,
            onNavigationBack = onNavigationBack
        )
    }
}

@Composable
private fun ResendFilesScreenContents(
    fileList: List<String> = emptyList(),
    onSendFiles: (List<String>) -> Unit = {},
    onNavigationBack: () -> Unit = {}
) {
    val selectedFiles = remember { mutableStateListOf<String>() }
    LaunchedEffect(fileList) {
        selectedFiles.retainAll(fileList)
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(R.string.feature_resend_files_title),
            isShowNavigationIcon = true
        ) {
            onNavigationBack()
        }

        MlinkLabel(title = stringResource(R.string.feature_resend_files_file_name))

        FileList(
            fileList = fileList,
            selectedFileList = selectedFiles,
            onSelectedFile = { fileName, isSelected ->
                if (isSelected) {
                    selectedFiles.add(fileName)
                } else {
                    selectedFiles.remove(fileName)
                }
            },
            modifier = Modifier.weight(1f)
        )

        MlinkButton(
            onClick = {
                val toSend = selectedFiles.toList()
                onSendFiles(toSend)
                selectedFiles.clear()
            },
            enabled = selectedFiles.isNotEmpty(),
            modifier =
                Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 14.dp)
                    .fillMaxWidth()
                    .height(52.dp)
        ) {
            Text(
                text = stringResource(R.string.feature_resend_files_resend),
                style = MLinkTheme.typography.notoSansSemibold16,
                color = M_White
            )
        }
    }
}

@Composable
private fun FileList(
    fileList: List<String>,
    selectedFileList: List<String>,
    onSelectedFile: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
    ) {
        if (fileList.isEmpty()) {
            MlinkEmptyView()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(fileList.size) { index ->
                    val fileName = fileList[index]
                    val isSelected = selectedFileList.contains(fileName)

                    FileListItem(
                        fileName = fileName,
                        checker = FileListItemChecker.CheckBox,
                        isChecked = isSelected,
                        onClick = {
                            onSelectedFile(fileName, !isSelected)
                        }
                    )
                    if (index < fileList.size - 1) {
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

@DevicePreviews
@Composable
private fun ResendFilesScreenPreview() {
    MetahubMlinkTheme {
        ResendFilesScreenContents()
    }
}