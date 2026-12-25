package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BidEntity
import com.example.data.model.LessonRequestEntity
import com.example.data.model.TutorConstants
import com.example.data.model.TutorEntity
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TagPill
import com.example.ui.components.TutorAvatar
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber800
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo800
import com.example.ui.theme.Indigo950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose700
import com.example.ui.theme.Rose800
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

@Composable
fun TutorScreen(
    tutors: List<TutorEntity>,
    activeTutorId: String,
    requests: List<LessonRequestEntity>,
    bids: List<BidEntity>,
    onSelectTutor: (String) -> Unit,
    onSubmitApplication: (
        isNew: Boolean,
        name: String,
        subjects: List<String>,
        university: String,
        department: String,
        graduationYear: String,
        diplomaFileName: String,
        bio: String,
        phone: String,
        email: String
    ) -> Unit,
    onOpenBidModal: (LessonRequestEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTutor = tutors.find { it.id == activeTutorId }
    val isNewMode = activeTutorId == TutorConstants.NEW_TUTOR_ID || activeTutor == null

    var editingRejected by remember { mutableStateOf(false) }
    var tutorSubTab by remember { mutableStateOf("opportunities") } // "opportunities" | "myBids"
    var subjectFilter by remember { mutableStateOf("Branşlarım") }
    var formatFilter by remember { mutableStateOf("Tümü") }

    LaunchedEffect(activeTutorId) {
        editingRejected = false
    }

    val isVerified = activeTutor?.status == TutorConstants.STATUS_APPROVED
    val myBids = if (activeTutor != null) bids.filter { it.tutorId == activeTutor.id } else emptyList()

    val openRequests = requests.filter { it.status == TutorConstants.REQUEST_OPEN }
    val filteredOpportunities = openRequests.filter { req ->
        val matchFormat = formatFilter == "Tümü" || req.format == formatFilter
        if (!matchFormat) return@filter false
        when (subjectFilter) {
            "Tümü" -> true
            "Branşlarım" -> activeTutor == null || activeTutor.subjects.contains(req.subject)
            else -> req.subject == subjectFilter
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Demo Tutor Account Switcher Banner
        item {
            TutorDemoSwitcherBanner(
                tutors = tutors,
                activeTutorId = activeTutorId,
                onSelectTutor = onSelectTutor,
                onStartNewApplication = {
                    editingRejected = false
                    onSelectTutor(TutorConstants.NEW_TUTOR_ID)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            )
        }

        if (isNewMode || editingRejected) {
            item {
                TutorApplicationFormCard(
                    initialTutor = if (editingRejected) activeTutor else null,
                    showCancel = editingRejected,
                    onCancel = { editingRejected = false },
                    onSubmit = { name, subjects, university, dept, year, fileName, bio, phone, email ->
                        val isNew = !editingRejected
                        editingRejected = false
                        onSubmitApplication(
                            isNew,
                            name,
                            subjects,
                            university,
                            dept,
                            year,
                            fileName,
                            bio,
                            phone,
                            email
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
            }
        } else {
            // Existing Tutor Status Banner
            item {
                TutorStatusBanner(
                    tutor = activeTutor,
                    totalBids = myBids.size,
                    acceptedBids = myBids.count { it.status == TutorConstants.BID_ACCEPTED },
                    onEditRejected = { editingRejected = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
            }

            // Sub-tabs Switcher
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubTabButton(
                            label = "Açık Talepler",
                            selected = tutorSubTab == "opportunities",
                            onClick = { tutorSubTab = "opportunities" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tutor_subtab_opportunities")
                        )
                        SubTabButton(
                            label = "Tekliflerim (${myBids.size})",
                            selected = tutorSubTab == "myBids",
                            onClick = { tutorSubTab = "myBids" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tutor_subtab_my_bids")
                        )
                    }

                    if (tutorSubTab == "opportunities") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = null,
                                tint = Slate500,
                                modifier = Modifier.size(18.dp)
                            )
                            DropdownSelectorField(
                                label = "Branş",
                                selectedValue = subjectFilter,
                                options = listOf("Branşlarım", "Tümü") + TutorConstants.SUBJECTS,
                                onOptionSelected = { subjectFilter = it },
                                modifier = Modifier.weight(1f),
                                testTag = "tutor_subject_filter"
                            )
                            DropdownSelectorField(
                                label = "Format",
                                selectedValue = formatFilter,
                                options = listOf("Tümü", "Online", "Yüz Yüze"),
                                onOptionSelected = { formatFilter = it },
                                modifier = Modifier.weight(0.85f),
                                testTag = "tutor_format_filter"
                            )
                        }
                    }
                }
            }

            // Tab Content
            if (tutorSubTab == "opportunities") {
                if (filteredOpportunities.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Search,
                            title = "Uygun açık ders talebi bulunamadı",
                            subtitle = "“Tümü” seçeneğini işaretleyerek diğer branşlardaki ders taleplerini görüntüleyebilirsiniz.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                        )
                    }
                } else {
                    items(items = filteredOpportunities, key = { it.id }) { req ->
                        val existingBid = myBids.find { it.requestId == req.id }
                        OpportunityRequestCard(
                            request = req,
                            isVerifiedTutor = isVerified,
                            existingBid = existingBid,
                            onBidClick = { onOpenBidModal(req) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                        )
                    }
                }
            } else {
                if (myBids.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Forum,
                            title = "Henüz teklif göndermediniz",
                            subtitle = "Açık Talepler sekmesinden uygun öğrencilere teklif verebilirsiniz.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                        )
                    }
                } else {
                    items(items = myBids, key = { it.id }) { bid ->
                        val req = requests.find { it.id == bid.requestId }
                        if (req != null) {
                            MyBidItemCard(
                                bid = bid,
                                request = req,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TutorDemoSwitcherBanner(
    tutors: List<TutorEntity>,
    activeTutorId: String,
    onSelectTutor: (String) -> Unit,
    onStartNewApplication: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = if (activeTutorId == TutorConstants.NEW_TUTOR_ID) {
        "+ Yeni Öğretmen Başvurusu Yap"
    } else {
        tutors.find { it.id == activeTutorId }?.let { "${it.name} (${it.status})" }
            ?: "Öğretmen Seçin"
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Indigo950
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "DEMO HESAP DEĞİŞTİRİCİ",
                    style = MaterialTheme.typography.labelSmall,
                    color = Emerald400
                )
                Text(
                    text = "Onaylı, onay bekleyen veya yeni başvuran bir öğretmen profilini test edin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.8f)
                )
            }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedLabel,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = Emerald400,
                        unfocusedBorderColor = PureWhite.copy(alpha = 0.35f),
                        focusedContainerColor = PureWhite.copy(alpha = 0.1f),
                        unfocusedContainerColor = PureWhite.copy(alpha = 0.1f),
                        focusedTrailingIconColor = PureWhite,
                        unfocusedTrailingIconColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("tutor_demo_switcher_dropdown")
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    tutors.forEach { tutor ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${tutor.name} (${tutor.status})",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            onClick = {
                                onSelectTutor(tutor.id)
                                expanded = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "+ Yeni Öğretmen Başvurusu Yap",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Emerald700
                            )
                        },
                        onClick = {
                            onStartNewApplication()
                            expanded = false
                        }
                    )
                }
            }

            Button(
                onClick = onStartNewApplication,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald500,
                    contentColor = Slate950
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tutor_new_application_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Yeni Başvuru Formu Aç",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TutorApplicationFormCard(
    initialTutor: TutorEntity?,
    showCancel: Boolean,
    onCancel: () -> Unit,
    onSubmit: (
        name: String,
        subjects: List<String>,
        university: String,
        department: String,
        graduationYear: String,
        diplomaFileName: String,
        bio: String,
        phone: String,
        email: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember(initialTutor) { mutableStateOf(initialTutor?.name.orEmpty()) }
    var selectedSubjects by remember(initialTutor) {
        mutableStateOf(initialTutor?.subjects ?: listOf("Matematik"))
    }
    var university by remember(initialTutor) { mutableStateOf(initialTutor?.university.orEmpty()) }
    var department by remember(initialTutor) { mutableStateOf(initialTutor?.department.orEmpty()) }
    var gradYear by remember(initialTutor) { mutableStateOf(initialTutor?.graduationYear ?: "2021") }
    var diplomaFile by remember(initialTutor) { mutableStateOf(initialTutor?.diplomaFileName.orEmpty()) }
    var bio by remember(initialTutor) { mutableStateOf(initialTutor?.bio.orEmpty()) }
    val phone = initialTutor?.phone ?: "0536 440 21 90"
    val email = initialTutor?.email ?: "ogretmen@dersonay.example.com"
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Zero-permission system document picker for diploma PDF / image
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            diplomaFile = resolveDisplayName(context, uri)
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Indigo50),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = Indigo700,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Öğretmen Başvuru ve Belge Yükleme Formu",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900
                        )
                        Text(
                            text = "Diplomanız onaylandıktan sonra teklif gönderebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }
                }
                if (showCancel) {
                    TextButton(onClick = onCancel) {
                        Text("İptal", color = Slate600)
                    }
                }
            }

            HorizontalDivider(color = Slate100)

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Rose50,
                    border = BorderStroke(1.dp, Rose200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = Rose600,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose700
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Ad Soyad *") },
                placeholder = { Text("Örn: Deniz Yılmaz") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tutor_name_input")
            )

            OutlinedTextField(
                value = university,
                onValueChange = { university = it },
                label = { Text("Üniversite *") },
                placeholder = { Text("Örn: Yıldız Teknik Üniversitesi") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tutor_university_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Bölüm *") },
                    placeholder = { Text("Matematik Öğretmenliği") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("tutor_department_input")
                )
                OutlinedTextField(
                    value = gradYear,
                    onValueChange = { gradYear = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Mezuniyet *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("tutor_grad_year_input")
                )
            }

            // Subjects Multi-select Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DERS VERDİĞİNİZ BRANŞLAR *",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate600
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TutorConstants.SUBJECTS.forEach { subj ->
                        val selected = selectedSubjects.contains(subj)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedSubjects = if (selected) {
                                    selectedSubjects - subj
                                } else {
                                    selectedSubjects + subj
                                }
                            },
                            label = {
                                Text(
                                    text = subj,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Indigo950,
                                selectedLabelColor = PureWhite,
                                selectedLeadingIconColor = PureWhite
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // Diploma Upload Area
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MEZUNİYET BELGESİ / DİPLOMA (PDF / JPG) *",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate600
                )
                Surface(
                    onClick = {
                        documentPickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = Indigo50.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, Indigo100),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_diploma_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                tint = Indigo700,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = diplomaFile.ifEmpty { "Belge seçmek için dokunun..." },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (diplomaFile.isNotEmpty()) Indigo950 else Slate600,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, Indigo100)
                        ) {
                            Text(
                                text = "Gözat",
                                style = MaterialTheme.typography.labelMedium,
                                color = Indigo700,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = { diplomaFile = "EDevlet_Barkodlu_Mezun_Belgesi.pdf" },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate300),
                    modifier = Modifier.testTag("sample_diploma_button")
                ) {
                    Text(
                        text = "Örnek e-Devlet Belgesi Ekle",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate700
                    )
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Kısa Biyografi ve Metodolojiniz *") },
                placeholder = { Text("Öğrencilere deneyiminizden kısaca bahsedin...") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tutor_bio_input")
            )

            Button(
                onClick = {
                    if (
                        name.isBlank() ||
                        selectedSubjects.isEmpty() ||
                        university.isBlank() ||
                        department.isBlank() ||
                        gradYear.length != 4 ||
                        diplomaFile.isBlank() ||
                        bio.isBlank()
                    ) {
                        errorMessage = "Lütfen tüm zorunlu alanları doldurun, en az 1 branş seçin ve mezuniyet belgenizi yükleyin."
                    } else {
                        errorMessage = null
                        onSubmit(
                            name,
                            selectedSubjects,
                            university,
                            department,
                            gradYear,
                            diplomaFile,
                            bio,
                            phone,
                            email
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_tutor_application_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Başvuruyu ve Belgeyi Onaya Gönder",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TutorStatusBanner(
    tutor: TutorEntity,
    totalBids: Int,
    acceptedBids: Int,
    onEditRejected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg, border) = when (tutor.status) {
        TutorConstants.STATUS_APPROVED -> Emerald50 to Emerald200
        TutorConstants.STATUS_PENDING -> Amber50 to Amber200
        else -> Rose50 to Rose200
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                TutorAvatar(
                    initials = tutor.avatarInitials,
                    colorKey = tutor.avatarColorKey,
                    size = 52.dp,
                    shape = RoundedCornerShape(14.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tutor.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900
                        )
                        StatusBadge(status = tutor.status)
                    }
                    if (tutor.status == TutorConstants.STATUS_APPROVED) {
                        Text(
                            text = "Aktif • Taleplere Teklif Verebilir",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald700
                        )
                    }
                    Text(
                        text = "${tutor.university} — ${tutor.department} (${tutor.graduationYear})",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate700
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tutor.subjects.forEach { subj ->
                    TagPill(
                        text = subj,
                        containerColor = PureWhite,
                        contentColor = Slate700,
                        borderColor = Slate200
                    )
                }
            }

            if (tutor.status == TutorConstants.STATUS_PENDING) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Amber100,
                    border = BorderStroke(1.dp, Amber200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Amber800,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Diplomanız (${tutor.diplomaFileName}) Admin incelemesindedir. Onaylanana kadar teklif gönderemezsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Amber800
                        )
                    }
                }
            }

            if (tutor.status == TutorConstants.STATUS_REJECTED) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Rose100,
                    border = BorderStroke(1.dp, Rose200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Red Nedeni: ${tutor.rejectionReason.ifEmpty { "Belge doğrulanamadı." }}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Rose800
                        )
                        TextButton(
                            onClick = onEditRejected,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Başvuruyu ve Belgeyi Güncelle →",
                                style = MaterialTheme.typography.labelMedium,
                                color = Rose800,
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }
            }

            // Stats Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = totalBids.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = Indigo950
                        )
                        Text(
                            text = "Verilen Teklif",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }
                    VerticalDivider(
                        modifier = Modifier.height(28.dp),
                        color = Slate200
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = acceptedBids.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = Emerald600
                        )
                        Text(
                            text = "Eşleşme",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Indigo950 else Slate100,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else Slate600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpportunityRequestCard(
    request: LessonRequestEntity,
    isVerifiedTutor: Boolean,
    existingBid: BidEntity?,
    onBidClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TagPill(
                        text = request.subject,
                        containerColor = Indigo50,
                        contentColor = Indigo800,
                        borderColor = Indigo100
                    )
                    TagPill(text = request.level)
                    TagPill(
                        text = if (request.format == "Online") "Online" else "${request.city} / ${request.district}",
                        leadingIcon = if (request.format == "Online") Icons.Rounded.Monitor else Icons.Rounded.LocationOn,
                        leadingIconTint = if (request.format == "Online") Indigo700 else Rose600
                    )
                }
                Text(
                    text = request.createdAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Text(
                text = request.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate700
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Slate50,
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Öğrenci: ${request.studentName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate700
                    )
                    Text(
                        text = "• ${request.frequency}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    Text(
                        text = "• Bütçe: ${request.budgetMin}–${request.budgetMax} TL/saat",
                        style = MaterialTheme.typography.labelMedium,
                        color = Indigo950
                    )
                }
            }

            HorizontalDivider(color = Slate100)

            if (existingBid != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Teklifiniz: ${existingBid.price} TL/saat",
                        style = MaterialTheme.typography.labelLarge,
                        color = Indigo700
                    )
                    StatusBadge(status = existingBid.status)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isVerifiedTutor) {
                            "Saatlik ücretinizi iletin"
                        } else {
                            "Diploma onayı gerekir"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onBidClick,
                        enabled = isVerifiedTutor,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald600,
                            disabledContainerColor = Slate200,
                            disabledContentColor = Slate500
                        ),
                        modifier = Modifier.testTag("bid_button_${request.id}")
                    ) {
                        Icon(
                            imageVector = if (isVerifiedTutor) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Teklif Ver",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyBidItemCard(
    bid: BidEntity,
    request: LessonRequestEntity,
    modifier: Modifier = Modifier
) {
    val isMatched = bid.status == TutorConstants.BID_ACCEPTED

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isMatched) Emerald50.copy(alpha = 0.5f) else PureWhite,
        border = BorderStroke(1.dp, if (isMatched) Emerald200 else Slate200)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${request.subject} (${request.level})",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900
                        )
                        StatusBadge(status = bid.status)
                    }
                    Text(
                        text = request.studentName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = "${bid.price} TL",
                        style = MaterialTheme.typography.titleMedium,
                        color = Indigo950
                    )
                    Text(
                        text = bid.createdAt,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
            }

            Text(
                text = "“${bid.message}”",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate600
            )

            if (isMatched) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Emerald100.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = Emerald700,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = request.studentPhone,
                                style = MaterialTheme.typography.labelMedium,
                                color = Emerald700
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = Emerald700,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = request.studentEmail,
                                style = MaterialTheme.typography.labelMedium,
                                color = Emerald700
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (it.moveToFirst() && index >= 0) {
            return it.getString(index) ?: "Mezuniyet_Belgesi.pdf"
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "Mezuniyet_Belgesi.pdf"
}
