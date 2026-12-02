package io.appfactory.reefgauge.ui.screens

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    var isCreateAccount by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("auth_screen"),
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
                onGoogleSignIn(context)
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
    val validation = validateAuthInputs(cleanEmail, password, isCreateAccount)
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
            Text("Not Now — Continue Offline", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Text("Connecting…", maxLines = 1)
        } else {
            Icon(Icons.Filled.AccountCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Continue with Google", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        IconButton(onClick = onContinueOffline) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Settings")
        }
        TextButton(
            onClick = onContinueOffline,
            modifier = Modifier.testTag("auth_continue_offline"),
        ) {
            Text("Continue Offline", maxLines = 1)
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
                text = "Back up your tanks & water logs",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text =
                "Signing in is completely optional. Keep your aquarium history synced across devices " +
                    "or continue offline anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AbyssalHeroEmblemBanner() {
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
            val center = Offset(size.width * 0.22f, size.height * 0.52f)
            drawCircle(color = ReefCyanBright.copy(alpha = 0.22f), radius = 34.dp.toPx(), center = center)
            drawCircle(color = ReefCyanBright, radius = 22.dp.toPx(), center = center, style = Stroke(3.dp.toPx()))
            drawCircle(color = KelpEmerald, radius = 9.dp.toPx(), center = center)
            val wave = Path().apply {
                moveTo(0f, size.height * 0.78f)
                cubicTo(
                    size.width * 0.30f,
                    size.height * 0.56f,
                    size.width * 0.65f,
                    size.height * 0.94f,
                    size.width,
                    size.height * 0.64f,
                )
            }
            drawPath(wave, ReefCyanBright.copy(alpha = 0.72f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
            listOf(
                Offset(size.width * 0.68f, size.height * 0.28f) to 5.dp.toPx(),
                Offset(size.width * 0.78f, size.height * 0.45f) to 3.5.dp.toPx(),
                Offset(size.width * 0.85f, size.height * 0.24f) to 4.dp.toPx(),
            ).forEach { (pos, radius) ->
                drawCircle(color = Color.White.copy(alpha = 0.45f), radius = radius, center = pos)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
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
                    text = "ReefGauge Cloud",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Optional Tank Sync",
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
            text = "or use email",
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
                    label = { Text("Display Name (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth().testTag("auth_name_input"),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email Address") },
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
                        Text("Forgot Password?", maxLines = 1)
                    }
                }
            }
            Button(
                onClick = onSubmit,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("auth_submit_button"),
            ) {
                Text(
                    text = if (isCreateAccount) "Create Cloud Account" else "Sign In with Email",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AuthModeSegmentedRow(isCreateAccount: Boolean, onModeChange: (Boolean) -> Unit) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
            selected = !isCreateAccount,
            onClick = { onModeChange(false) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.testTag("auth_mode_signin"),
        ) {
            Text("Sign In", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        SegmentedButton(
            selected = isCreateAccount,
            onClick = { onModeChange(true) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.testTag("auth_mode_signup"),
        ) {
            Text("Create Account", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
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
        label = { Text("Password") },
        singleLine = true,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onTogglePasswordVisible, modifier = Modifier.testTag("auth_toggle_password")) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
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

@Composable
private fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSendReset: (String) -> Unit,
) {
    var resetEmail by rememberSaveable { mutableStateOf(initialEmail) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter your account email and we will send a password reset link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = {
                        resetEmail = it
                        localError = null
                    },
                    label = { Text("Email Address") },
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
                        localError = "Please enter a valid email address."
                    } else {
                        onSendReset(clean)
                    }
                },
                modifier = Modifier.testTag("forgot_password_send_button"),
            ) {
                Text("Send Reset Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun validateAuthInputs(email: String, password: String, isCreateAccount: Boolean): String? = when {
    !AUTH_EMAIL_REGEX.matches(email) -> "Please enter a valid email address."
    password.isBlank() -> "Please enter your password."
    isCreateAccount && password.length < 6 -> "Password must be at least 6 characters."
    else -> null
}

private val AUTH_EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
