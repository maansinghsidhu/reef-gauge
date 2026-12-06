package io.appfactory.reefgauge.ui.screens

import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.ui.theme.KelpEmerald
import io.appfactory.reefgauge.ui.theme.ReefCyanBright

@Composable
fun AuthScreen(
    isBusy: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onGoogleSignIn: (Context) -> Unit,
    onEmailSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onSendPasswordReset: (String) -> Unit,
    onClearMessages: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var isCreateAccount by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("auth_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        AuthScreenBody(
            isBusy = isBusy,
            displayedError = localValidationError ?: errorMessage,
            infoMessage = infoMessage,
            isCreateAccount = isCreateAccount,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            onGoogleClick = {
                localValidationError = null
                onClearMessages()
                onGoogleSignIn(activity ?: context)
            },
            onModeChange = { create ->
                isCreateAccount = create
                localValidationError = null
                onClearMessages()
            },
            onDisplayNameChange = {
                displayName = it
                localValidationError = null
            },
            onEmailChange = {
                email = it
                localValidationError = null
            },
            onPasswordChange = {
                password = it
                localValidationError = null
            },
            onTogglePasswordVisible = { passwordVisible = !passwordVisible },
            onForgotPassword = {
                localValidationError = null
                showResetDialog = true
            },
            onSubmitEmail = {
                submitAuthCredentials(
                    context = context,
                    email = email,
                    password = password,
                    displayName = displayName,
                    isCreateAccount = isCreateAccount,
                    onValidationError = { localValidationError = it },
                    onClearMessages = onClearMessages,
                    onCreateAccount = onCreateAccount,
                    onEmailSignIn = onEmailSignIn,
                )
            },
            onContinueOffline = onContinueOffline,
            modifier = Modifier.padding(innerPadding),
        )
    }

    if (showResetDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onDismiss = { showResetDialog = false },
            onSendReset = { resetEmail ->
                onSendPasswordReset(resetEmail)
                showResetDialog = false
            },
        )
    }
}

@Suppress("LongParameterList")
private fun submitAuthCredentials(
    context: Context,
    email: String,
    password: String,
    displayName: String,
    isCreateAccount: Boolean,
    onValidationError: (String?) -> Unit,
    onClearMessages: () -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onEmailSignIn: (String, String) -> Unit,
) {
    val cleanEmail = email.trim()
    val validation = validateAuthInputs(context, cleanEmail, password, isCreateAccount)
    if (validation != null) {
        onValidationError(validation)
    } else {
        onValidationError(null)
        onClearMessages()
        if (isCreateAccount) {
            onCreateAccount(displayName.trim(), cleanEmail, password)
        } else {
            onEmailSignIn(cleanEmail, password)
        }
    }
}

@Composable
private fun AuthScreenBody(
    isBusy: Boolean,
    displayedError: String?,
    infoMessage: String?,
    isCreateAccount: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    onGoogleClick: () -> Unit,
    onModeChange: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmitEmail: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
        modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AuthTopActionRow(onContinueOffline = onContinueOffline)
        ReefGaugeAuthHero()
        displayedError?.let { AuthFeedbackBanner(message = it, isError = true, tag = "auth_error_banner") }
        infoMessage?.let { AuthFeedbackBanner(message = it, isError = false, tag = "auth_info_banner") }
        GoogleSignInButton(isBusy = isBusy, onClick = onGoogleClick)
        AuthDividerRow()
        EmailAuthCard(
            isCreateAccount = isCreateAccount,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            isBusy = isBusy,
            onModeChange = onModeChange,
            onDisplayNameChange = onDisplayNameChange,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onTogglePasswordVisible = onTogglePasswordVisible,
            onForgotPassword = onForgotPassword,
            onSubmit = onSubmitEmail,
        )
        OutlinedButton(
            onClick = onContinueOffline,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().testTag("auth_not_now_button"),
        ) {
            Text(stringResource(R.string.auth_not_now), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun GoogleSignInButton(isBusy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp).testTag("auth_google_button"),
    ) {
        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(stringResource(R.string.auth_connecting), maxLines = 1)
        } else {
            Icon(Icons.Filled.AccountCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text(stringResource(R.string.auth_continue_google), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AuthTopActionRow(onContinueOffline: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onContinueOffline, modifier = Modifier.testTag("auth_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back_to_settings))
        }
        TextButton(
            onClick = onContinueOffline,
            modifier = Modifier.testTag("auth_continue_offline"),
        ) {
            Text(stringResource(R.string.auth_continue_offline), maxLines = 1)
        }
    }
}

@Composable
private fun ReefGaugeAuthHero() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AbyssalHeroEmblemBanner()
            Text(
                text = stringResource(R.string.auth_hero_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.auth_hero_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AbyssalHeroEmblemBanner() {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 104.dp)
            .background(
                brush =
                Brush.linearGradient(
                    colors = listOf(Color(0xFF091722), Color(0xFF0E4A5E), Color(0xFF065F46)),
                ),
                shape = MaterialTheme.shapes.large,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            fun xPos(fraction: Float): Float = if (isRtl) size.width * (1f - fraction) else size.width * fraction
            val center = Offset(xPos(0.22f), size.height * 0.52f)
            drawCircle(color = ReefCyanBright.copy(alpha = 0.22f), radius = 34.dp.toPx(), center = center)
            drawCircle(color = ReefCyanBright, radius = 22.dp.toPx(), center = center, style = Stroke(3.dp.toPx()))
            drawCircle(color = KelpEmerald, radius = 9.dp.toPx(), center = center)
            val wave = Path().apply {
                moveTo(xPos(0f), size.height * 0.78f)
                cubicTo(
                    xPos(0.30f),
                    size.height * 0.56f,
                    xPos(0.65f),
                    size.height * 0.94f,
                    xPos(1f),
                    size.height * 0.64f,
                )
            }
            drawPath(wave, ReefCyanBright.copy(alpha = 0.72f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            listOf(
                Offset(xPos(0.68f), size.height * 0.28f) to 5.dp.toPx(),
                Offset(xPos(0.78f), size.height * 0.45f) to 3.5.dp.toPx(),
                Offset(xPos(0.85f), size.height * 0.24f) to 4.dp.toPx(),
            ).forEach { (pos, radius) ->
                drawCircle(color = Color.White.copy(alpha = 0.45f), radius = radius, center = pos)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 88.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            Icon(
                imageVector = Icons.Filled.CloudDone,
                contentDescription = null,
                tint = ReefCyanBright,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.auth_banner_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.auth_banner_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFCFFAFE),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AuthDividerRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.auth_or_email),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun EmailAuthCard(
    isCreateAccount: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isBusy: Boolean,
    onModeChange: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("auth_email_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AuthModeSegmentedRow(isCreateAccount = isCreateAccount, onModeChange = onModeChange)
            if (isCreateAccount) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = onDisplayNameChange,
                    label = { Text(stringResource(R.string.auth_display_name_optional)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.auth_email_address)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
            )
            PasswordInputField(
                password = password,
                passwordVisible = passwordVisible,
                onPasswordChange = onPasswordChange,
                onTogglePasswordVisible = onTogglePasswordVisible,
                onSubmit = onSubmit,
            )
            if (!isCreateAccount) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onForgotPassword, modifier = Modifier.testTag("auth_forgot_password")) {
                        Text(stringResource(R.string.auth_forgot_password), maxLines = 1)
                    }
                }
            }
            Button(
                onClick = onSubmit,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("auth_submit_button"),
            ) {
                Text(
                    text =
                    stringResource(
                        if (isCreateAccount) R.string.auth_create_cloud_account else R.string.auth_sign_in_email,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AuthModeSegmentedRow(isCreateAccount: Boolean, onModeChange: (Boolean) -> Unit) {
    TabRow(
        selectedTabIndex = if (isCreateAccount) 1 else 0,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Tab(
            selected = !isCreateAccount,
            onClick = { onModeChange(false) },
            modifier = Modifier.testTag("auth_mode_signin"),
            text = { Text(stringResource(R.string.auth_tab_sign_in), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        )
        Tab(
            selected = isCreateAccount,
            onClick = { onModeChange(true) },
            modifier = Modifier.testTag("auth_mode_signup"),
            text = {
                Text(stringResource(R.string.auth_tab_create_account), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
        )
    }
}

@Composable
private fun PasswordInputField(
    password: String,
    passwordVisible: Boolean,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onSubmit: () -> Unit,
) {
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(R.string.auth_password)) },
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onTogglePasswordVisible, modifier = Modifier.testTag("auth_toggle_password")) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription =
                    stringResource(if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password),
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
    )
}

@Composable
private fun AuthFeedbackBanner(message: String, isError: Boolean, tag: String) {
    val container =
        if (isError) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val content =
        if (isError) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        modifier = Modifier.fillMaxWidth().testTag(tag),
        color = container,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = content,
            )
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = content)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ForgotPasswordDialog(initialEmail: String, onDismiss: () -> Unit, onSendReset: (String) -> Unit) {
    val context = LocalContext.current
    var resetEmail by rememberSaveable { mutableStateOf(initialEmail) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.auth_reset_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.auth_reset_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = {
                        resetEmail = it
                        localError = null
                    },
                    label = { Text(stringResource(R.string.auth_email_address)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("forgot_password_email_input"),
                )
                localError?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = resetEmail.trim()
                    if (!AUTH_EMAIL_REGEX.matches(clean)) {
                        localError = context.getString(R.string.auth_error_invalid_email)
                    } else {
                        onSendReset(clean)
                    }
                },
                modifier = Modifier.testTag("forgot_password_send_button"),
            ) {
                Text(stringResource(R.string.auth_send_reset_link))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

private fun validateAuthInputs(context: Context, email: String, password: String, isCreateAccount: Boolean): String? =
    when {
        !AUTH_EMAIL_REGEX.matches(email) -> context.getString(R.string.auth_error_invalid_email)
        password.isBlank() -> context.getString(R.string.auth_error_empty_password)
        isCreateAccount && password.length < 6 -> context.getString(R.string.auth_error_short_password)
        else -> null
    }

private val AUTH_EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
