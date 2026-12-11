package ir.avamusic.feature.submissions.ui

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
import androidx.compose.ui.text.style.TextAlign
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
import ir.avamusic.domain.model.Category
import ir.avamusic.domain.model.LicenseStatus
import ir.avamusic.domain.model.SubmissionStatus
import ir.avamusic.domain.usecase.CreateSubmissionUseCase
import ir.avamusic.domain.usecase.GetSubmissionStatusUseCase
import ir.avamusic.domain.usecase.GetCategoriesUseCase
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import javax.inject.Inject

@AndroidEntryPoint
class SubmissionsViewModel @Inject constructor(
    private val createSubmissionUseCase: CreateSubmissionUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(SubmissionUiState())
    val uiState: androidx.lifecycle.StateFlow<SubmissionUiState> = _uiState

    data class SubmissionUiState(
        val artistName: String = "",
        val featuredArtists: String = "",
        val title: String = "",
        val genreId: Int? = null,
        val lyrics: String = "",
        val description: String = "",
        val contactName: String = "",
        val contactEmail: String = "",
        val contactPhone: String = "",
        val demoUrl: String = "",
        val rightsHolder: String = "",
        val licenseStatus: LicenseStatus = LicenseStatus.OWNED,
        val licenseReference: String = "",
        val isOriginal: Boolean = true,
        val termsAccepted: Boolean = false,
        val categories: List<Category> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val success: Boolean = false,
        val submissionToken: String = ""
    )

    init {
        loadCategories()
    }

    fun loadCategories() {
        getCategoriesUseCase(ir.avamusic.domain.model.CategoryKind.GENRE).fold(
            onSuccess = { categories ->
                _uiState.value = _uiState.value.copy(categories = categories)
            },
            onError = { /* Handle error */ },
            onLoading = {}
        )
    }

    fun updateArtistName(name: String) {
        _uiState.value = _uiState.value.copy(artistName = name)
    }

    fun updateFeaturedArtists(artists: String) {
        _uiState.value = _uiState.value.copy(featuredArtists = artists)
    }

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateGenreId(id: Int?) {
        _uiState.value = _uiState.value.copy(genreId = id)
    }

    fun updateLyrics(lyrics: String) {
        _uiState.value = _uiState.value.copy(lyrics = lyrics)
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }

    fun updateContactName(name: String) {
        _uiState.value = _uiState.value.copy(contactName = name)
    }

    fun updateContactEmail(email: String) {
        _uiState.value = _uiState.value.copy(contactEmail = email)
    }

    fun updateContactPhone(phone: String) {
        _uiState.value = _uiState.value.copy(contactPhone = phone)
    }

    fun updateDemoUrl(url: String) {
        _uiState.value = _uiState.value.copy(demoUrl = url)
    }

    fun updateRightsHolder(holder: String) {
        _uiState.value = _uiState.value.copy(rightsHolder = holder)
    }

    fun updateLicenseStatus(status: LicenseStatus) {
        _uiState.value = _uiState.value.copy(licenseStatus = status)
    }

    fun updateLicenseReference(ref: String) {
        _uiState.value = _uiState.value.copy(licenseReference = ref)
    }

    fun updateIsOriginal(isOriginal: Boolean) {
        _uiState.value = _uiState.value.copy(isOriginal = isOriginal)
    }

    fun updateTermsAccepted(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(termsAccepted = accepted)
    }

    fun submit() {
        val state = _uiState.value
        
        if (state.artistName.isBlank() || state.title.isBlank() || state.contactName.isBlank() || state.contactEmail.isBlank()) {
            _uiState.value = state.copy(error = "فیلدهای ستاره‌دار الزامی هستند")
            return
        }
        
        if (!state.termsAccepted) {
            _uiState.value = state.copy(error = "باید قوانین را بپذیرید")
            return
        }
        
        if (!state.isOriginal) {
            _uiState.value = state.copy(error = "باید اصالت اثر را تأیید کنید")
            return
        }
        
        _uiState.value = state.copy(isLoading = true, error = null)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val request = ir.avamusic.domain.repository.SubmissionRequest(
                artistName = state.artistName,
                featuredArtists = state.featuredArtists.ifBlank { null },
                title = state.title,
                genreId = state.genreId,
                coverImagePath = null, // TODO: Handle file upload
                audio320Path = null,
                audio128Path = null,
                lyrics = state.lyrics.ifBlank { null },
                description = state.description.ifBlank { null },
                contactName = state.contactName,
                contactEmail = state.contactEmail,
                contactPhone = state.contactPhone.ifBlank { null },
                demoUrl = state.demoUrl.ifBlank { null },
                rightsHolder = state.rightsHolder,
                licenseStatus = state.licenseStatus,
                licenseReference = state.licenseReference.ifBlank { null },
                permissionDocumentPath = null,
                isOriginal = state.isOriginal,
                termsAccepted = state.termsAccepted
            )
            
            val result = createSubmissionUseCase(request)
            result.fold(
                onSuccess = { response ->
                    _uiState.value = state.copy(
                        isLoading = false,
                        success = true,
                        submissionToken = response.token
                    )
                },
                onError = { error ->
                    _uiState.value = state.copy(isLoading = false, error = error.message)
                },
                onLoading = {}
            )
        }
    }
}

@Composable
fun SubmissionsScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: SubmissionsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    if (uiState.success) {
        SubmissionSuccessScreen(
            token = uiState.submissionToken,
            onNavigateToStatus = { /* Navigate to status */ }
        )
        return
    }
    
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AvaSpacing.MD)
                .verticalScroll(androidx.compose.foundation.gestures.rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ارسال اثر موسیقی",
                    style = AvaTypography.HeadlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
                Text(
                    text = "اثر خود را برای انتشار در آوا موزیک ارسال کنید",
                    style = AvaTypography.BodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            
            // Error
            uiState.error?.let { err ->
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
            
            // Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = ir.avamusic.core.designsystem.AvaShapes.Large
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG),
                    verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
                ) {
                    // Artist info
                    Text(
                        text = "اطلاعات هنرمند",
                        style = AvaTypography.TitleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.artistName,
                        onValueChange = { viewModel.updateArtistName(it) },
                        label = "نام هنرمند اصلی *",
                        placeholder = "نام هنرمند"
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.featuredArtists,
                        onValueChange = { viewModel.updateFeaturedArtists(it) },
                        label = "هنرمندان همراه",
                        placeholder = "نام هنرمندان همراه (اختیاری)"
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.title,
                        onValueChange = { viewModel.updateTitle(it) },
                        label = "عنوان اثر *",
                        placeholder = "عنوان آهنگ/آلبوم"
                    )
                    
                    // Genre dropdown
                    GenreDropdown(
                        categories = uiState.categories,
                        selectedId = uiState.genreId,
                        onSelect = { viewModel.updateGenreId(it) }
                    )
                    
                    // Lyrics
                    Text(
                        text = "متن ترانه (اختیاری)",
                        style = AvaTypography.TitleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.lyrics,
                        onValueChange = { viewModel.updateLyrics(it) },
                        label = "متن ترانه",
                        placeholder = "متن کامل ترانه را اینجا بنویسید...",
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                    
                    // Description
                    AvaInputs.OutlinedTextField(
                        value = uiState.description,
                        onValueChange = { viewModel.updateDescription(it) },
                        label = "توضیحات (اختیاری)",
                        placeholder = "توضیحات درباره اثر، سبک، الهام‌بخشی و...",
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                    
                    // Contact info
                    Text(
                        text = "اطلاعات تماس",
                        style = AvaTypography.TitleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.contactName,
                        onValueChange = { viewModel.updateContactName(it) },
                        label = "نام تماس *",
                        placeholder = "نام کامل"
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.contactEmail,
                        onValueChange = { viewModel.updateContactEmail(it) },
                        label = "ایمیل تماس *",
                        placeholder = "example@domain.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.contactPhone,
                        onValueChange = { viewModel.updateContactPhone(it) },
                        label = "تلفن تماس (اختیاری)",
                        placeholder = "شماره تماس",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.demoUrl,
                        onValueChange = { viewModel.updateDemoUrl(it) },
                        label = "لینک دمو/فایل (اختیاری)",
                        placeholder = "https://...",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Url)
                    )
                    
                    // Rights
                    Text(
                        text = "حقوق و مجوز",
                        style = AvaTypography.TitleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.rightsHolder,
                        onValueChange = { viewModel.updateRightsHolder(it) },
                        label = "صاحب حقوق *",
                        placeholder = "نام شخص یا شرکت صاحب حقوق"
                    )
                    
                    LicenseStatusDropdown(
                        selectedStatus = uiState.licenseStatus,
                        onSelect = { viewModel.updateLicenseStatus(it) }
                    )
                    
                    AvaInputs.OutlinedTextField(
                        value = uiState.licenseReference,
                        onValueChange = { viewModel.updateLicenseReference(it) },
                        label = "شماره/مرجع مجوز (اختیاری)",
                        placeholder = "شماره مجوز یا مرجع"
                    )
                    
                    // Confirmations
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.isOriginal,
                            onCheckedChange = { viewModel.updateIsOriginal(it) },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تأیید می‌کنم این اثر اصیل و متعلق به من است",
                            style = AvaTypography.BodySmall
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.termsAccepted,
                            onCheckedChange = { viewModel.updateTermsAccepted(it) },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "قوانین و شرایط انتشار را می‌پذیرم",
                            style = AvaTypography.BodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    // Submit button
                    AvaButtons.PrimaryButton(
                        text = "ارسال اثر",
                        onClick = { viewModel.submit() },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        .padding(AvaSpacing.MD)
        .padding(bottom = 100.dp)
    }
}

@Composable
fun SubmissionSuccessScreen(
    token: String,
    onNavigateToStatus: () -> Unit
) {
    EmptyState(
        icon = androidx.compose.material.icons.Icons.Filled.CheckCircle,
        title = "اثر با موفقیت ارسال شد",
        message = "اثر شما دریافت شد و پس از بررسی منتشر خواهد شد. می‌توانید با کد پیگیری زیر وضعیت ارسال خود را رصد کنید.",
        actionText = "مشاهده وضعیت",
        onActionClick = onNavigateToStatus
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = AvaSpacing.LG),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "کد پیگیری",
                    style = AvaTypography.LabelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = toPersianDigits(token),
                    style = AvaTypography.HeadlineMedium.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "این کد را برای پیگیری نگه دارید",
                    style = AvaTypography.BodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun GenreDropdown(
    categories: List<Category>,
    selectedId: Int?,
    onSelect: (Int?) -> Unit
) {
    // Simplified dropdown - would use proper DropdownMenu in real implementation
    AvaInputs.OutlinedTextField(
        value = categories.find { it.id == selectedId }?.name ?: "",
        onValueChange = { /* Handle selection */ },
        label = "سبک/ژانر *",
        placeholder = "سبک موسیقی را انتخاب کنید",
        trailingIcon = {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ExpandMore,
                contentDescription = ""
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun LicenseStatusDropdown(
    selectedStatus: LicenseStatus,
    onSelect: (LicenseStatus) -> Unit
) {
    // Simplified dropdown
    AvaInputs.OutlinedTextField(
        value = selectedStatus.label,
        onValueChange = { /* Handle selection */ },
        label = "وضعیت مجوز *",
        placeholder = "وضعیت مجوز را انتخاب کنید",
        trailingIcon = {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ExpandMore,
                contentDescription = ""
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun SubmissionStatusScreen(
    token: String,
    onNavigateToLogin: () -> Unit,
    viewModel: SubmissionStatusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    if (uiState.isLoading) {
        AvaLoading.FullScreen("بارگذاری وضعیت...")
        return
    }
    
    uiState.submission?.let { submission ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(AvaSpacing.MD),
                verticalArrangement = Arrangement.spacedBy(AvaSpacing.LG)
            ) {
                // Status card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ir.avamusic.core.designsystem.AvaShapes.Large
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Status icon
                        Icon(
                            imageVector = when (submission.status) {
                                SubmissionStatus.PENDING, SubmissionStatus.REVIEWING -> androidx.compose.material.icons.Icons.Filled.HourglassTop
                                SubmissionStatus.APPROVED -> androidx.compose.material.icons.Icons.Filled.CheckCircle
                                SubmissionStatus.REJECTED -> androidx.compose.material.icons.Icons.Filled.Cancel
                                SubmissionStatus.PUBLISHED -> androidx.compose.material.icons.Icons.Filled.Publish
                                else -> androidx.compose.material.icons.Icons.Filled.Help
                            },
                            contentDescription = "",
                            modifier = Modifier.size(64.dp),
                            tint = when (submission.status) {
                                SubmissionStatus.PENDING, SubmissionStatus.REVIEWING -> MaterialTheme.colorScheme.primary
                                SubmissionStatus.APPROVED, SubmissionStatus.PUBLISHED -> MaterialTheme.colorScheme.tertiary
                                SubmissionStatus.REJECTED -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.MD))
                        
                        Text(
                            text = toPersianDigits(submission.status.label),
                            style = AvaTypography.HeadlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(AvaSpacing.SM))
                        
                        Text(
                            text = toPersianDigits("کد پیگیری: ${submission.token}"),
                            style = AvaTypography.BodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Details
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ir.avamusic.core.designsystem.AvaShapes.Medium
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AvaSpacing.LG),
                        verticalArrangement = Arrangement.spacedBy(AvaSpacing.MD)
                    ) {
                        Text(
                            text = "جزئیات اثر",
                            style = AvaTypography.TitleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        DetailRow(label = "عنوان", value = submission.title)
                        DetailRow(label = "هنرمند", value = submission.artistName)
                        submission.featuredArtists?.let { DetailRow(label = "هنرمندان همراه", value = it) }
                        submission.genre?.let { DetailRow(label = "سبک", value = it.name) }
                        DetailRow(label = "تاریخ ارسال", value = submission.createdAt.substringBefore("T"))
                        DetailRow(label = "وضعیت مجوز", value = submission.licenseStatus.label)
                        
                        submission.reviewNotes?.let { notes ->
                            androidx.compose.foundation.layout.Divider()
                            Text(
                                text = "یادداشت بررسی:",
                                style = AvaTypography.LabelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = toPersianDigits(notes),
                                style = AvaTypography.BodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        submission.createdSong?.let { song ->
                            androidx.compose.foundation.layout.Divider()
                            AvaButtons.PrimaryButton(
                                text = "مشاهده آهنگ منتشر شده",
                                onClick = { /* Navigate to song */ },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            .padding(AvaSpacing.MD)
        }
    } ?: androidx.compose.runtime.Composable { 
        EmptyState(
            icon = androidx.compose.material.icons.Icons.Filled.ErrorOutline,
            title = "درخواست یافت نشد",
            message = "کد پیگیری وارد شده معتبر نیست"
        )
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = toPersianDigits(label),
            style = AvaTypography.BodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = toPersianDigits(value),
            style = AvaTypography.BodyMedium,
            maxLines = 1,
            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
        )
    }
}

@AndroidEntryPoint
class SubmissionStatusViewModel @Inject constructor(
    private val getSubmissionStatusUseCase: GetSubmissionStatusUseCase
) : androidx.lifecycle.ViewModel() {

    private val _uiState = androidx.lifecycle.MutableStateFlow(StatusUiState())
    val uiState: androidx.lifecycle.StateFlow<StatusUiState> = _uiState

    data class StatusUiState(
        val submission: ir.avamusic.domain.model.MusicSubmission? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    fun loadStatus(token: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        
        androidx.lifecycle.viewmodel.coroutineScope.launch {
            val result = getSubmissionStatusUseCase(token)
            result.fold(
                onSuccess = { submission ->
                    _uiState.value = _uiState.value.copy(submission = submission, isLoading = false)
                },
                onError = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = error.message)
                },
                onLoading = {}
            )
        }
    }
}