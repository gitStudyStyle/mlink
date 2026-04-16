package kr.co.meta_m.metahub_mlink.feature.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkButton
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCheckBox
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCircularLoadingDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTextField
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.getMlinkLogoSpannableString
import kr.co.meta_m.metahub_mlink.core.ui.noRippleClickable
import timber.log.Timber

@Composable
fun LoginScreen(
    finishActivity: () -> Unit,
    onNavigationToMain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: LoginViewModel = hiltViewModel()
    val companyName by viewModel.companyName.collectAsStateWithLifecycle()
    val isSaveIdEnabled by viewModel.isSaveIdEnabled.collectAsStateWithLifecycle()
    val savedLoginId by viewModel.savedLoginId.collectAsStateWithLifecycle()

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loginSuccess.collect {
            onNavigationToMain()
        }
    }

    SingleScreenSurface(
        modifier = modifier,
        color = M_Blue01
    ) {
        LoginScreenContents(
            companyName = companyName,
            initialId = savedLoginId,
            idSaveEnabled = isSaveIdEnabled,
            finishActivity = finishActivity
        ) { id, password, isSaveId ->
            viewModel.login(id, password, isSaveId)
        }

        if (isLoading) {
            MlinkCircularLoadingDialog()
        }

        if (errorMessage.isNotEmpty()) {
            MlinkCommonDialog(
                text = errorMessage,
                confirmButtonText = stringResource(R.string.feature_login_dialog_confirm_button),
                onConfirmButtonClick = { viewModel.clearError() }
            )
        }
    }
}

@Composable
private fun LoginScreenContents(
    companyName: String = "",
    initialId: String = "",
    idSaveEnabled: Boolean = false,
    finishActivity: () -> Unit = {},
    fetchLogin: (String, String, Boolean) -> Unit = { _, _, _ -> }
) {
    BackHandler {
        finishActivity()
    }

    var idSaveCheckState by remember(idSaveEnabled) { mutableStateOf(idSaveEnabled) }
    var idTextState by remember(idSaveEnabled, initialId) {
        mutableStateOf(if (idSaveCheckState) initialId else "")
    }
    var passwordTextState by remember { mutableStateOf("") }

    Timber.d("idSaveCheckState: $idSaveCheckState")
    Timber.d("idTextState: $idTextState")

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .paint(
                    painter = painterResource(id = R.drawable.feature_login_background),
                    contentScale = ContentScale.FillBounds
                )
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = companyName.ifEmpty { stringResource(R.string.feature_login_default_company_name) },
                style = MLinkTheme.typography.robotoBold20,
                color = M_White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = getMlinkLogoSpannableString(isWhiteLogo = true),
                modifier =
                    Modifier.padding(top = 10.dp),
                style = MLinkTheme.typography.robotoBold54
            )

            MlinkTextField(
                value = idTextState,
                placeholder = stringResource(R.string.feature_login_id_string_holder),
                modifier =
                    Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .height(50.dp),
                keyBoardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                visualTransformation = VisualTransformation.None
            ) {
                idTextState = it
            }

            MlinkTextField(
                value = passwordTextState,
                placeholder = stringResource(R.string.feature_login_password_string_holder),
                modifier =
                    Modifier
                        .padding(top = 18.dp)
                        .fillMaxWidth()
                        .height(50.dp),
                keyBoardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                visualTransformation = PasswordVisualTransformation()
            ) {
                passwordTextState = it
            }

            MlinkButton(
                onClick = {
                    fetchLogin(
                        idTextState,
                        passwordTextState,
                        idSaveCheckState
                    )
                },
                modifier =
                    Modifier
                        .padding(top = 18.dp)
                        .fillMaxWidth()
                        .height(52.dp),
                containerColor = M_Blue02,
                enabled = idTextState.isNotEmpty() && passwordTextState.isNotEmpty()
            ) {
                Text(
                    text = stringResource(R.string.feature_login_login_button),
                    style = MLinkTheme.typography.notoSansMedium20
                )
            }

            Row(
                modifier =
                    Modifier
                        .align(Alignment.Start)
                        .padding(top = 18.dp, start = 5.dp)
                        .noRippleClickable {
                            idSaveCheckState = !idSaveCheckState
                        },
                horizontalArrangement = Arrangement.Start
            ) {
                MlinkCheckBox(
                    modifier =
                        Modifier
                            .size(24.dp),
                    checked = idSaveCheckState
                )

                Text(
                    text = stringResource(R.string.feature_login_save_id),
                    modifier = Modifier.padding(start = 12.dp),
                    style = MLinkTheme.typography.notoSansMedium16,
                    color = M_White
                )
            }
        }

        Image(
            painter = painterResource(id = R.drawable.feature_login_metam_logo),
            modifier =
                Modifier
                    .padding(bottom = 40.dp)
                    .size(width = 128.dp, height = 68.dp)
                    .align(Alignment.BottomCenter),
            contentDescription = null
        )
    }
}

@DevicePreviews
@Composable
private fun LoginScreenPreview() {
    MetahubMlinkTheme {
        LoginScreenContents()
    }
}