package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Black
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MlinkTextField(
    placeholder: String,
    modifier: Modifier = Modifier,
    value: String = "",
    keyBoardOptions: KeyboardOptions =
        KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done
        ),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onValueChange: (String) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val interactionSource = remember { MutableInteractionSource() }

    BasicTextField(
        value = value,
        onValueChange = {
            onValueChange(it)
        },
        modifier =
            modifier
                .background(
                    color = M_White,
                    shape = RoundedCornerShape(6.dp)
                ),
        keyboardOptions = keyBoardOptions,
        keyboardActions =
            KeyboardActions(
                onDone = { keyboardController?.hide() }
            ),
        textStyle = MLinkTheme.typography.notoSansMedium18,
        singleLine = true,
        visualTransformation = visualTransformation,
        decorationBox = {
            TextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = it,
                enabled = true,
                singleLine = true,
                visualTransformation = visualTransformation,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(6.dp),
                contentPadding =
                    PaddingValues(
                        start = 20.dp,
                        top = 0.dp,
                        end = 0.dp,
                        bottom = 0.dp
                    ),
                placeholder = {
                    Text(
                        text = placeholder,
                        modifier =
                            Modifier
                                .fillMaxWidth(),
                        style = MLinkTheme.typography.notoSansMedium18,
                        color = M_Line02
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = value.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.core_designsystem_ic_clear_textfield),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier =
                                Modifier
                                    .size(18.dp)
                                    .clickable {
                                        onValueChange("")
                                    }
                        )
                    }
                },
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        errorBorderColor = Color.Transparent,
                        errorContainerColor = M_White,
                        focusedContainerColor = M_White,
                        unfocusedContainerColor = M_White,
                        disabledContainerColor = M_White,
                        cursorColor = M_Black,
                        focusedTextColor = M_Black,
                        unfocusedTextColor = M_Black,
                        disabledTextColor = M_Black,
                        errorTextColor = M_Black
                    )
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MlinkOutlinedTextField(
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    onSearch: (String) -> Unit,
    onClear: () -> Unit
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(color = M_BG)
    ) {
        var textState by remember { mutableStateOf("") }
        val interactionSource = remember { MutableInteractionSource() }
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current

        val enabled = true
        val singleLine = true

        BasicTextField(
            value = textState,
            onValueChange = {
                textState = it
            },
            modifier =
                Modifier
                    .padding(horizontal = 20.dp, vertical = 13.dp)
                    .fillMaxSize(),
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = ImeAction.Search
                ),
            keyboardActions =
                KeyboardActions(
                    onSearch = { onSearch(textState) }
                ),
            textStyle = MLinkTheme.typography.notoSansMedium18,
            decorationBox = {
                OutlinedTextFieldDefaults.DecorationBox(
                    value = textState,
                    innerTextField = it,
                    enabled = enabled,
                    singleLine = singleLine,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactionSource,
                    contentPadding =
                        PaddingValues(
                            start = 20.dp,
                            top = 0.dp,
                            end = 0.dp,
                            bottom = 0.dp
                        ),
                    placeholder = {
                        Text(
                            text = placeholder,
                            style = MLinkTheme.typography.notoSansMedium18,
                            color = M_Line02
                        )
                    },
                    trailingIcon = {
                        if (textState.isNotEmpty()) {
                            Icon(
                                painter = painterResource(id = R.drawable.core_designsystem_ic_clear_textfield),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier =
                                    Modifier
                                        .size(18.dp)
                                        .clickable {
                                            textState = ""
                                            onClear()
                                            keyboardController?.hide()
                                            focusManager.clearFocus()
                                        }
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.core_designsystem_ic_search),
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .size(24.dp)
                            )
                        }
                    },
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = M_Blue02,
                            unfocusedBorderColor = M_Blue02,
                            disabledBorderColor = M_Blue02,
                            errorBorderColor = M_Blue02,
                            errorContainerColor = M_White,
                            focusedContainerColor = M_White,
                            unfocusedContainerColor = M_White,
                            disabledContainerColor = M_White,
                            cursorColor = M_Black,
                            focusedTextColor = M_Black,
                            unfocusedTextColor = M_Black,
                            disabledTextColor = M_Black,
                            errorTextColor = M_Black
                        )
                )
            }
        )
    }
}

@Preview
@Composable
private fun MlinkTextFieldPreview() {
    MetahubMlinkTheme {
        Column(
            modifier =
                Modifier
                    .background(color = M_Line02)
                    .padding(10.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {
            var textState1 by remember { mutableStateOf("") }
            MlinkTextField(
                value = textState1,
                placeholder = stringResource(R.string.core_designsystem_string_holder),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp)
            ) {
                textState1 = it
            }

            var textState2 by remember { mutableStateOf("") }
            MlinkTextField(
                value = textState2,
                placeholder = stringResource(R.string.core_designsystem_string_holder),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp)
            ) {
                textState2 = it
            }

            MlinkOutlinedTextField(
                placeholder = stringResource(R.string.core_designsystem_string_holder),
                onSearch = {}
            ) { }
        }
    }
}