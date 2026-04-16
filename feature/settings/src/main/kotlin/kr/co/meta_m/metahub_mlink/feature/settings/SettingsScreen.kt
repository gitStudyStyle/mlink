package kr.co.meta_m.metahub_mlink.feature.settings

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkButton
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkLabel
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkSwitch
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Black
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.setting.Settings
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kotlin.math.abs
import kotlin.math.roundToLong
import android.provider.Settings as AndroidSettings

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onNavigationBack: () -> Unit
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val context = LocalContext.current
    val saveSuccessMessage = stringResource(R.string.feature_settings_success_save_settings)

    viewModel.settingValues.collectAsStateWithLifecycle().value?.let {
        SingleScreenSurface(modifier = modifier) {
            SettingsScreenContents(
                settings = it,
                onSave = { updated ->
                    viewModel.saveSettings(updated)
                    Toast
                        .makeText(
                            context,
                            saveSuccessMessage,
                            Toast.LENGTH_SHORT
                        ).show()
                    onNavigationBack()
                },
                onNavigationBack = onNavigationBack
            )
        }
    }
}

@Composable
private fun SettingsScreenContents(
    settings: Settings,
    onSave: (Settings) -> Unit = {},
    onNavigationBack: () -> Unit = {}
) {
    val context = LocalContext.current
    var showOverlayDialog by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(color = M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(R.string.feature_settings_title),
            isShowNavigationIcon = true
        ) {
            onNavigationBack()
        }

        MlinkLabel(
            title = stringResource(R.string.feature_settings_title)
        )

        SettingsContent(
            settings = settings,
            modifier = Modifier.weight(1f),
            onShowPopup = {
                showOverlayDialog = true
            },
            onSave = onSave
        )
    }

    if (showOverlayDialog) {
        MlinkCommonDialog(
            title = stringResource(R.string.feature_settings_dialog_title),
            text = stringResource(R.string.feature_settings_dialog_text),
            confirmButtonText = stringResource(R.string.feature_settings_dialog_button_confirm),
            onConfirmButtonClick = {
                showOverlayDialog = false
                val intent =
                    Intent(
                        AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        "package:${context.packageName}".toUri()
                    )
                context.startActivity(intent)
            },
            dismissButtonText = stringResource(R.string.feature_settings_dialog_button_cancel),
            onDismissButtonClick = {
                showOverlayDialog = false
            }
        )
    }
}

@Composable
private fun SettingsContent(
    settings: Settings,
    modifier: Modifier = Modifier,
    onShowPopup: () -> Unit = {},
    onSave: (settings: Settings) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var fileLocationState by remember { mutableStateOf(settings.recordFilePath) }
    var autoFileSendEnabled by remember { mutableStateOf(settings.autoFileSendEnabled) }
    var popUpEnabled by remember { mutableStateOf(settings.popUpEnabled) }
    var textState by remember { mutableStateOf(settings.companyName) }

    fun labelToDelayMs(label: String): Long {
        val number =
            Regex("""([0-9]+(?:[.,][0-9]+)?)""")
                .find(label)
                ?.groupValues
                ?.getOrNull(1)
                ?.replace(',', '.')
                ?.toDoubleOrNull()

        val sec = number ?: 1.0
        return (sec * 1000.0).roundToLong()
    }

    fun delayToLabel(
        ms: Long,
        labels: Array<String>
    ): String {
        val sec = ms / 1000.0
        val parsed =
            labels.map { label ->
                val n =
                    Regex("""([0-9]+(?:[.,][0-9]+)?)""")
                        .find(label)
                        ?.groupValues
                        ?.getOrNull(1)
                        ?.replace(',', '.')
                        ?.toDoubleOrNull()
                        ?: Double.NaN

                label to n
            }
        val best =
            parsed
                .filter { !it.second.isNaN() }
                .minByOrNull { abs(it.second - sec) }
                ?.first

        return best ?: labels.first()
    }

    var isDropDownMenuExpanded by remember { mutableStateOf(false) }
    val delayList = stringArrayResource(R.array.feature_settings_auto_sending_delay)
    var selectedDelay by remember { mutableStateOf(delayToLabel(settings.autoFileSendDelay, delayList)) }
    val currentDelayMs = labelToDelayMs(selectedDelay)
    val isChanged =
        fileLocationState != settings.recordFilePath ||
                autoFileSendEnabled != settings.autoFileSendEnabled ||
                popUpEnabled != settings.popUpEnabled ||
                textState.trim() != settings.companyName ||
                currentDelayMs != settings.autoFileSendDelay

    Column(
        modifier =
            modifier
                .fillMaxSize()
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .verticalScroll(scrollState)
        ) {
            ServerAddressField()

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )

            ServerPortField()

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )

            RecordingFileLocationField(
                fileLocationState,
                onValueChange = { fileLocationState = it },
                hideKeyboard = { keyboardController?.hide() }
            )

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )

            AutoSendDelayField(
                delayList = delayList,
                selectedDelay = selectedDelay,
                isDropDownMenuExpanded = isDropDownMenuExpanded,
                onClickDropDown = { isDropDownMenuExpanded = !isDropDownMenuExpanded },
                onSelectedDelayChange = {
                    selectedDelay = it
                    isDropDownMenuExpanded = false
                }
            )

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )

            AutoFileSendSwitchField(
                autoFileSendEnabled = autoFileSendEnabled
            ) {
                autoFileSendEnabled = it
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )

            PopUpSwitchField(
                popUpEnabled = popUpEnabled,
                onShowPopup = onShowPopup,
                onCheckedChange = { popUpEnabled = it }
            )

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )

            CompanyNameField(
                textState = textState,
                onKeyboardHide = { keyboardController?.hide() },
                onTextChange = { textState = it }
            )

            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )
        }

        MlinkButton(
            onClick = {
                onSave(
                    settings.copy(
                        recordFilePath = fileLocationState,
                        autoFileSendDelay = currentDelayMs,
                        autoFileSendEnabled = autoFileSendEnabled,
                        popUpEnabled = popUpEnabled,
                        companyName = textState.trim()
                    )
                )
            },
            modifier =
                Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 14.dp)
                    .fillMaxWidth()
                    .height(52.dp),
            enabled = isChanged
        ) {
            Text(
                text = stringResource(R.string.feature_settings_save),
                style = MLinkTheme.typography.notoSansSemibold16
            )
        }
    }
}

@Composable
private fun ServerAddressField() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.feature_settings_server_address_title),
            style = MLinkTheme.typography.notoSansRegular12,
            color = M_Text02
        )
        Text(
            text = stringResource(R.string.feature_settings_server_address),
            modifier =
                Modifier
                    .padding(top = 4.dp),
            style = MLinkTheme.typography.robotoMedium16,
            color = M_Text01
        )
    }
}

@Composable
private fun ServerPortField() {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.feature_settings_server_port_title),
            style = MLinkTheme.typography.notoSansRegular12,
            color = M_Text02
        )
        Text(
            text = stringResource(R.string.feature_settings_server_port),
            modifier =
                Modifier
                    .padding(top = 4.dp),
            style = MLinkTheme.typography.robotoMedium16,
            color = M_Text01
        )
    }
}

@Composable
private fun RecordingFileLocationField(
    fileLocationState: String,
    onValueChange: (String) -> Unit = {},
    hideKeyboard: () -> Unit = {}
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.feature_settings_recording_file_location),
            style = MLinkTheme.typography.notoSansRegular12,
            color = M_Text02
        )
        BasicTextField(
            value = fileLocationState,
            onValueChange = {
                onValueChange(it)
            },
            modifier =
                Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth(),
            textStyle = MLinkTheme.typography.robotoMedium16.copy(color = M_Text01),
            maxLines = 1,
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
            keyboardActions =
                KeyboardActions(
                    onDone = { hideKeyboard() }
                )
        )
    }
}

@Composable
private fun AutoSendDelayField(
    delayList: Array<String> = emptyArray(),
    selectedDelay: String = "",
    isDropDownMenuExpanded: Boolean = false,
    onClickDropDown: () -> Unit = {},
    onSelectedDelayChange: (String) -> Unit = {}
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.feature_settings_auto_sending_delay),
            style = MLinkTheme.typography.notoSansRegular12,
            color = M_Text02
        )

        Text(
            text = selectedDelay,
            modifier =
                Modifier
                    .padding(top = 4.dp)
                    .clickable { onClickDropDown() },
            style = MLinkTheme.typography.robotoMedium16,
            color = M_Text01
        )

        DropdownMenu(
            modifier =
                Modifier
                    .background(color = M_White)
                    .wrapContentSize(),
            expanded = isDropDownMenuExpanded,
            onDismissRequest = { onClickDropDown() }
        ) {
            delayList.forEach { delay ->
                DropdownMenuItem(
                    text = { Text(delay) },
                    onClick = {
                        onSelectedDelayChange(delay)
                    }
                )
            }
        }
    }
}

@Composable
private fun AutoFileSendSwitchField(
    autoFileSendEnabled: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {}
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clickable {
                    onCheckedChange(!autoFileSendEnabled)
                },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.feature_settings_auto_sending),
            style = MLinkTheme.typography.notoSansMedium15,
            color = M_Text01
        )

        MlinkSwitch(
            checked = autoFileSendEnabled
        ) { checked ->
            onCheckedChange(checked)
        }
    }
}

@Composable
private fun PopUpSwitchField(
    popUpEnabled: Boolean = false,
    onShowPopup: () -> Unit = {},
    onCheckedChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clickable {
                    val target = !popUpEnabled
                    if (target) {
                        val granted = AndroidSettings.canDrawOverlays(context)
                        if (granted) {
                            onCheckedChange(true)
                        } else {
                            onShowPopup()
                        }
                    } else {
                        onCheckedChange(false)
                    }
                },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.feature_settings_popup),
            style = MLinkTheme.typography.notoSansMedium15,
            color = M_Text01
        )

        MlinkSwitch(
            checked = popUpEnabled
        ) { checked ->
            if (checked) {
                val granted = AndroidSettings.canDrawOverlays(context)
                if (granted) {
                    onCheckedChange(true)
                } else {
                    onShowPopup()
                }
            } else {
                onCheckedChange(false)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompanyNameField(
    textState: String = "",
    onKeyboardHide: () -> Unit = {},
    onTextChange: (String) -> Unit = {}
) {
    BasicTextField(
        value = textState,
        onValueChange = { onTextChange(it) },
        modifier =
            Modifier
                .fillMaxWidth()
                .height(74.dp),
        textStyle = MLinkTheme.typography.notoSansMedium15,
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
        keyboardActions =
            KeyboardActions(
                onDone = { onKeyboardHide() }
            ),
        decorationBox = { innerTextField ->
            TextFieldDefaults.DecorationBox(
                value = textState,
                placeholder = {
                    Text(
                        text = stringResource(R.string.feature_settings_company_name_stringholder),
                        style = MLinkTheme.typography.notoSansMedium15,
                        color = M_Line02
                    )
                },
                innerTextField = innerTextField,
                enabled = true,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                interactionSource = MutableInteractionSource(),
                contentPadding =
                    PaddingValues(
                        start = 0.dp,
                        top = 0.dp,
                        end = 0.dp,
                        bottom = 0.dp
                    ),
                colors =
                    TextFieldDefaults.colors(
                        errorIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorContainerColor = M_White,
                        focusedContainerColor = M_White,
                        unfocusedContainerColor = M_White,
                        disabledContainerColor = M_White,
                        cursorColor = M_Black,
                        focusedTextColor = M_Text01,
                        unfocusedTextColor = M_Text01,
                        disabledTextColor = M_Text01,
                        errorTextColor = M_Text01
                    )
            )
        }
    )
}

@DevicePreviews
@Composable
private fun SettingsScreenPreview() {
    MetahubMlinkTheme {
        SettingsScreenContents(
            settings =
                Settings(
                    recordFilePath = "/Recordings/Call",
                    autoFileSendDelay = 1000,
                    autoFileSendEnabled = true,
                    popUpEnabled = true,
                    companyName = "Metahub"
                )
        )
    }
}