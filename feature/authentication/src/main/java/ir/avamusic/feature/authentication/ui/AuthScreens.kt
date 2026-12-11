package ir.avamusic.feature.authentication.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import dagger.hilt.android.AndroidEntryPoint
import ir.avamusic.core.common.Constants
import ir.avamusic.core.common.toPersianDigits
import ir.avamusic.core.designsystem.AvaButtons
import ir.avamusic.core.designsystem.AvaColors
import ir.avamusic.core.designsystem.AvaInputs
import ir.avamusic.core.designsystem.AvaLoading
import ir.avamusic.core.designsystem.AvaSpacing
import ir.avamusic.core.designsystem.AvaTypography
import ir.avamusic.core.designsystem.EmptyState
import ir.avamusic.core.navigation.Destination
import ir.avamusic.domain.usecase.LoginUseCase
import ir.avamusic.domain.usecase.RegisterUseCase
import ir.avamusic.domain.usecase.PasswordResetUseCase
import ir.avamusic.domain.usecase.PasswordResetConfirmUseCase
import ir.avamusic.domain.usecase.PasswordChangeUseCase
import ir.avamusic.domain.usecase.IsLoggedInUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val passwordResetUseCase: PasswordResetUseCase,
    private val passwordResetConfirmUseCase: PasswordResetConfirmUseCase,
    private val passwordChangeUseCase: PasswordChangeUseCase,
    private val isLoggedInUseCase: IsLoggedInUseCase
) : androidx.lifecycle.ViewModel() {

    private val _loginState = androidx.lifecycle.MutableStateFlow(LoginState())
    val loginState: androidx.lifecycle.StateFlow<LoginState> = _loginState

    private val _registerState = androidx.lifecycle.MutableStateFlow(RegisterState())
    val registerState: androidx.lifecycle.StateFlow<RegisterState> = _registerState

    private val _passwordResetState = androidx.lifecycle.MutableStateFlow(PasswordResetState())
    val passwordResetState: androidx.lifecycle.StateFlow<PasswordResetState> = _passwordResetState

    data class LoginState(
        val username: String = "",
        val password: String = "",
        val remember: Boolean = false,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    data class RegisterState(
        val username: String = "",
        val email: String = "",
        val password1: String = "",
        val password2: String = "",
        val firstName: String = "",
        val lastName: String = "",
        val isLoading: Boolean = false,
        val error: String? = null
    )

    data class PasswordResetState(
        val email: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val success: Boolean = false
    )

    fun updateLoginUsername(username: String) {
        _loginState.value = _loginState.value.copy(username = username)
    }

    fun updateLoginPassword(password: String) {
        _loginState.value = _loginState.value.copy(password = password)
    }

    fun updateLoginRemember(remember: Boolean) {
        _loginState.value = _loginState.value.copy(remember = remember)
    }

    fun updateRegisterUsername(username: String) {
        _registerState.value = _registerState.value.copy(username = username)
    }

    fun updateRegisterEmail(email: String) {
        _registerState.value = _registerState.value.copy(email = email)
    }

    fun updateRegisterPassword1(password: String) {
        _registerState.value = _registerState.value.copy(password1 = password)
    }

    fun updateRegisterPassword2(password: String) {
        _registerState.value = _registerState.value.copy(password2 = password)
    }

    fun updateRegisterFirstName(name: String) {
        _registerState.value = _registerState.value.copy(firstName = name)
    }

    fun updateRegisterLastName(name: String) {
        _registerState.value = _registerState.value.copy(lastName = name)
    }

    fun updateResetEmail(email: String) {
        _passwordResetState.value = _passwordResetState.value.copy(email = email)
    }

    fun login() {
        val state = _loginState.value
        if (state.username.isBlank() || state.password.isBlank()) {
            _loginState.value = state.copy(error = "نام کاربری و رمز عبور را وارد کنید")
            return
        }
        
        _loginState.value = state.copy(isLoading = true, error = null)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = loginUseCase(state.username, state.password, state.remember)
            result.fold(
                onSuccess = { _loginState.value = state.copy(isLoading = false) },
                onError = { error -> _loginState.value = state.copy(isLoading = false, error = error.message) },
                onLoading = {}
            )
        }
    }

    fun register() {
        val state = _registerState.value
        if (state.username.isBlank() || state.email.isBlank() || state.password1.isBlank() || state.password2.isBlank()) {
            _registerState.value = state.copy(error = "تمام فیلدها را پر کنید")
            return
        }
        
        if (state.password1 != state.password2) {
            _registerState.value = state.copy(error = "رمزهای عبور مطابقت ندارند")
            return
        }
        
        if (state.password1.length < 8) {
            _registerState.value = state.copy(error = "رمز عبور باید حداقل ۸ کاراکتر باشد")
            return
        }
        
        _registerState.value = state.copy(isLoading = true, error = null)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val request = ir.avamusic.domain.repository.RegisterRequest(
                username = state.username,
                email = state.email,
                password1 = state.password1,
                password2 = state.password2,
                firstName = state.firstName,
                lastName = state.lastName
            )
            val result = registerUseCase(request)
            result.fold(
                onSuccess = { _registerState.value = state.copy(isLoading = false) },
                onError = { error -> _registerState.value = state.copy(isLoading = false, error = error.message) },
                onLoading = {}
            )
        }
    }

    fun requestPasswordReset() {
        val state = _passwordResetState.value
        if (state.email.isBlank()) {
            _passwordResetState.value = state.copy(error = "ایمیل را وارد کنید")
            return
        }
        
        _passwordResetState.value = state.copy(isLoading = true, error = null)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = passwordResetUseCase(state.email)
            result.fold(
                onSuccess = { _passwordResetState.value = state.copy(isLoading = false, success = true) },
                onError = { error -> _passwordResetState.value = state.copy(isLoading = false, error = error.message) },
                onLoading = {}
            )
        }
    }
}

@Composable
fun LoginScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.loginState.collectAsStateWithLifecycle()
    
    AuthScreen(
        title = "ورود به آوا موزیک",
        subtitle = "برای دسترسی به تمام امکانات وارد شوید",
        onActionClick = { viewModel.login() },
        isLoading = state.isLoading,
        error = state.error,
        actionLabel = "ورود",
        onNavigateToRegister = { /* Navigate to register */ },
        registerLabel = "حساب کاربری ندارید؟ ثبت‌نام",
        content = {
            Column(
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                AvaInputs.OutlinedTextField(
                    value = state.username,
                    onValueChange = { viewModel.updateLoginUsername(it) },
                    label = "نام کاربری یا ایمیل",
                    placeholder = "نام کاربری",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
                
                AvaInputs.OutlinedTextField(
                    value = state.password,
                    onValueChange = { viewModel.updateLoginPassword(it) },
                    label = "رمز عبور",
                    placeholder = "رمز عبور",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = state.remember,
                            onCheckedChange = { viewModel.updateLoginRemember(it) },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مرا به یاد بسپار",
                            style = AvaTypography.BodySmall
                        )
                    }
                    
                    TextButton(onClick = { /* Navigate to password reset */ }) {
                        Text(
                            text = "فراموشی رمز عبور؟",
                            style = AvaTypography.LabelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.registerState.collectAsStateWithLifecycle()
    
    AuthScreen(
        title = "ثبت‌نام در آوا موزیک",
        subtitle = "حساب کاربری خود را بسازید و از تمام امکانات لذت ببرید",
        onActionClick = { viewModel.register() },
        isLoading = state.isLoading,
        error = state.error,
        actionLabel = "ثبت‌نام",
        onNavigateToRegister = { /* Navigate to login */ },
        registerLabel = "قبلاً ثبت‌نام کرده‌اید؟ ورود",
        content = {
            Column(
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                AvaInputs.OutlinedTextField(
                    value = state.username,
                    onValueChange = { viewModel.updateRegisterUsername(it) },
                    label = "نام کاربری",
                    placeholder = "نام کاربری",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
                
                AvaInputs.OutlinedTextField(
                    value = state.email,
                    onValueChange = { viewModel.updateRegisterEmail(it) },
                    label = "ایمیل",
                    placeholder = "ایمیل",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
                
                AvaInputs.OutlinedTextField(
                    value = state.firstName,
                    onValueChange = { viewModel.updateRegisterFirstName(it) },
                    label = "نام",
                    placeholder = "نام",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
                
                AvaInputs.OutlinedTextField(
                    value = state.lastName,
                    onValueChange = { viewModel.updateRegisterLastName(it) },
                    label = "نام خانوادگی",
                    placeholder = "نام خانوادگی",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
                
                AvaInputs.OutlinedTextField(
                    value = state.password1,
                    onValueChange = { viewModel.updateRegisterPassword1(it) },
                    label = "رمز عبور",
                    placeholder = "رمز عبور",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                
                AvaInputs.OutlinedTextField(
                    value = state.password2,
                    onValueChange = { viewModel.updateRegisterPassword2(it) },
                    label = "تکرار رمز عبور",
                    placeholder = "تکرار رمز عبور",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
        }
    )
}

@Composable
fun PasswordResetScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.passwordResetState.collectAsStateWithLifecycle()
    
    if (state.success) {
        PasswordResetSuccessScreen()
        return
    }
    
    AuthScreen(
        title = "بازیابی رمز عبور",
        subtitle = "ایمیل خود را وارد کنید تا لینک بازیابی برای شما ارسال شود",
        onActionClick = { viewModel.requestPasswordReset() },
        isLoading = state.isLoading,
        error = state.error,
        actionLabel = "ارسال لینک",
        onNavigateToRegister = { /* Navigate to login */ },
        registerLabel = "به ورود برگردید",
        content = {
            Column(
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
            ) {
                AvaInputs.OutlinedTextField(
                    value = state.email,
                    onValueChange = { viewModel.updateResetEmail(it) },
                    label = "ایمیل",
                    placeholder = "ایمیل خود را وارد کنید",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
            }
        }
    )
}

@Composable
fun PasswordResetSuccessScreen() {
    EmptyState(
        icon = androidx.compose.material.icons.Icons.Filled.CheckCircle,
        title = "لینک ارسال شد",
        message = "لینک بازیابی رمز عبور به ایمیل شما ارسال شد. لطفاً ایمیل خود را چک کنید.",
        actionText = "بازگشت به ورود",
        onActionClick = { /* Navigate to login */ }
    )
}

@Composable
fun AuthScreen(
    title: String,
    subtitle: String,
    onActionClick: () -> Unit,
    isLoading: Boolean,
    error: String?,
    actionLabel: String,
    onNavigateToRegister: () -> Unit,
    registerLabel: String,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AvaSpacing.LG)
                .padding(top = 80.dp),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Card(
                modifier = Modifier.size(80.dp),
                shape = ir.avamusic.core.designsystem.AvaShapes.Circular,
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.MusicNote,
                    contentDescription = "آوا موزیک",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = toPersianDigits(title),
                    style = AvaTypography.HeadlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = toPersianDigits(subtitle),
                    style = AvaTypography.BodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            
            // Error message
            error?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = toPersianDigits(err),
                        style = AvaTypography.BodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(AvaSpacing.MD)
                    )
                }
            }
            
            // Form content
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ir.avamusic.core.designsystem.AvaShapes.Large
            ) {
                content()
            }
            .padding(AvaSpacing.MD)
            
            // Action button
            AvaButtons.PrimaryButton(
                text = actionLabel,
                onClick = onActionClick,
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Navigate link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = registerLabel.substringBefore("؟"),
                    style = AvaTypography.BodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onNavigateToRegister) {
                    Text(
                        text = registerLabel.substringAfter("؟"),
                        style = AvaTypography.LabelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}