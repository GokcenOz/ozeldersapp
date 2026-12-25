package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BidEntity
import com.example.data.model.LessonRequestEntity
import com.example.data.model.TutorConstants
import com.example.data.model.TutorEntity
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TagPill
import com.example.ui.components.TutorAvatar
import com.example.ui.components.VerifiedDiplomaBadge
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Rose700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentScreen(
    requests: List<LessonRequestEntity>,
    bids: List<BidEntity>,
    tutors: List<TutorEntity>,
    showCreateForm: Boolean,
    onToggleCreateForm: (Boolean) -> Unit,
    onCreateRequest: (
        studentName: String,
        subject: String,
        level: String,
        format: String,
        city: String,
        district: String,
        frequency: String,
        budgetMin: Int,
        budgetMax: Int,
        description: String
    ) -> Unit,
    onAcceptBid: (bidId: String, requestId: String) -> Unit,
    onRejectBid: (bidId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + CTA
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Öğrenci / Veli Paneli",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900
                )
                Text(
                    text = "Ders taleplerini yönet, onaylı öğretmenlerden gelen teklifleri karşılaştır.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
                Button(
                    onClick = { onToggleCreateForm(!showCreateForm) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showCreateForm) Slate700 else Indigo950
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("toggle_create_request_button")
                ) {
                    Icon(
                        imageVector = if (showCreateForm) Icons.Rounded.Close else Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (showCreateForm) "Formu Kapat" else "Yeni Ders Talebi Oluştur",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Animated Create Request Wizard Form
        item {
            AnimatedVisibility(
                visible = showCreateForm,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            ) {
                CreateRequestFormCard(
                    onCancel = { onToggleCreateForm(false) },
                    onSubmit = onCreateRequest
                )
            }
        }

        // Section Header
        item {
            Text(
                text = "Taleplerim & Gelen Teklifler (${requests.size})",
                style = MaterialTheme.typography.titleLarge,
                color = Slate900,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(top = 4.dp)
            )
        }

        // Requests List
        items(items = requests, key = { it.id }) { req ->
            val reqBids = bids.filter { it.requestId == req.id }
            StudentRequestCard(
                request = req,
                requestBids = reqBids,
                tutors = tutors,
                onAcceptBid = { bidId -> onAcceptBid(bidId, req.id) },
                onRejectBid = onRejectBid,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            )
        }
    }
}

@Composable
private fun CreateRequestFormCard(
    onCancel: () -> Unit,
    onSubmit: (
        studentName: String,
        subject: String,
        level: String,
        format: String,
        city: String,
        district: String,
        frequency: String,
        budgetMin: Int,
        budgetMax: Int,
        description: String
    ) -> Unit
) {
    var studentName by remember { mutableStateOf("Mehmet Akın (Veli)") }
    var subject by remember { mutableStateOf(TutorConstants.SUBJECTS.first()) }
    var level by remember { mutableStateOf("Lise") }
    var format by remember { mutableStateOf("Online") }
    var city by remember { mutableStateOf("İstanbul") }
    var district by remember { mutableStateOf("Kadıköy") }
    var frequency by remember { mutableStateOf("Haftada 2 Saat") }
    var budgetMin by remember { mutableStateOf("600") }
    var budgetMax by remember { mutableStateOf("900") }
    var description by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val districtsForCity = TutorConstants.CITIES[city].orEmpty()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Indigo100),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Indigo100.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Indigo700,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Yeni Özel Ders Talebi Oluştur",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900
                    )
                    Text(
                        text = "Branşınızdaki onaylı öğretmenler teklif gönderebilecektir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                value = studentName,
                onValueChange = { studentName = it },
                label = { Text("Öğrenci / Veli Adı") },
                placeholder = { Text("Örn: Elif Kaya (Veli)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Indigo700,
                    unfocusedBorderColor = Slate300
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("student_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DropdownSelectorField(
                    label = "Ders / Branş",
                    selectedValue = subject,
                    options = TutorConstants.SUBJECTS,
                    onOptionSelected = { subject = it },
                    modifier = Modifier.weight(1f),
                    testTag = "request_subject_dropdown"
                )
                DropdownSelectorField(
                    label = "Eğitim Seviyesi",
                    selectedValue = level,
                    options = TutorConstants.EDUCATION_LEVELS,
                    onOptionSelected = { level = it },
                    modifier = Modifier.weight(1f),
                    testTag = "request_level_dropdown"
                )
            }

            // Format Toggle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DERS FORMATI",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate600
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TutorConstants.LESSON_FORMATS.forEach { fmt ->
                        val selected = format == fmt
                        Surface(
                            onClick = { format = fmt },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Indigo950 else PureWhite,
                            border = BorderStroke(1.dp, if (selected) Indigo950 else Slate300),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("format_${fmt.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 13.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (fmt == "Online") Icons.Rounded.Monitor else Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = if (selected) PureWhite else Slate600,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = fmt,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) PureWhite else Slate700
                                )
                            }
                        }
                    }
                }
            }

            // City / District when Yüz Yüze
            AnimatedVisibility(visible = format == "Yüz Yüze") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DropdownSelectorField(
                        label = "İl",
                        selectedValue = city,
                        options = TutorConstants.CITIES.keys.toList(),
                        onOptionSelected = { newCity ->
                            city = newCity
                            district = TutorConstants.CITIES[newCity]?.firstOrNull().orEmpty()
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "request_city_dropdown"
                    )
                    DropdownSelectorField(
                        label = "İlçe",
                        selectedValue = district,
                        options = districtsForCity,
                        onOptionSelected = { district = it },
                        modifier = Modifier.weight(1f),
                        testTag = "request_district_dropdown"
                    )
                }
            }

            DropdownSelectorField(
                label = "Haftalık Sıklık",
                selectedValue = frequency,
                options = TutorConstants.FREQUENCIES,
                onOptionSelected = { frequency = it },
                testTag = "request_frequency_dropdown"
            )

            // Budget Min / Max
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = budgetMin,
                    onValueChange = { budgetMin = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Min Bütçe (TL/Saat)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("budget_min_input")
                )
                OutlinedTextField(
                    value = budgetMax,
                    onValueChange = { budgetMax = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Max Bütçe (TL/Saat)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("budget_max_input")
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Ek Açıklama & Hedef") },
                placeholder = { Text("Örn: Sınav kaygısı var, temelden başlamak istiyoruz.") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("request_description_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate300),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cancel_request_button")
                ) {
                    Text("Vazgeç", color = Slate700)
                }
                Button(
                    onClick = {
                        val minVal = budgetMin.toIntOrNull() ?: 0
                        val maxVal = budgetMax.toIntOrNull() ?: 0
                        when {
                            studentName.isBlank() || description.isBlank() -> {
                                errorMessage = "Lütfen adınızı ve ders hedefi/açıklamasını doldurun."
                            }
                            minVal <= 0 || maxVal <= 0 -> {
                                errorMessage = "Lütfen geçerli bir bütçe aralığı girin."
                            }
                            minVal > maxVal -> {
                                errorMessage = "Minimum bütçe maksimum bütçeden büyük olamaz."
                            }
                            else -> {
                                errorMessage = null
                                onSubmit(
                                    studentName.trim(),
                                    subject,
                                    level,
                                    format,
                                    city,
                                    district,
                                    frequency,
                                    minVal,
                                    maxVal,
                                    description.trim()
                                )
                                description = ""
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("submit_request_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Talebi Yayınla", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentRequestCard(
    request: LessonRequestEntity,
    requestBids: List<BidEntity>,
    tutors: List<TutorEntity>,
    onAcceptBid: (String) -> Unit,
    onRejectBid: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column {
            // Request Summary Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate50)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            containerColor = Indigo950,
                            contentColor = PureWhite
                        )
                        TagPill(
                            text = request.level,
                            containerColor = PureWhite,
                            contentColor = Slate700,
                            borderColor = Slate200
                        )
                        TagPill(
                            text = if (request.format == "Online") "Online" else "${request.city} / ${request.district}",
                            containerColor = PureWhite,
                            contentColor = Slate700,
                            borderColor = Slate200,
                            leadingIcon = if (request.format == "Online") Icons.Rounded.Monitor else Icons.Rounded.LocationOn,
                            leadingIconTint = if (request.format == "Online") Indigo700 else Rose600
                        )
                        StatusBadge(status = request.status)
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "Teklif",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        Text(
                            text = requestBids.size.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Indigo950
                        )
                    }
                }

                Text(
                    text = request.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate700
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = request.studentName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate700
                    )
                    Text(
                        text = "• ${request.frequency}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                    Text(
                        text = "• ${request.budgetMin}–${request.budgetMax} TL/saat",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                    Text(
                        text = "• ${request.createdAt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
            }

            HorizontalDivider(color = Slate200)

            // Incoming Bids Section
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (requestBids.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Schedule,
                        title = "Henüz teklif gelmedi",
                        subtitle = "Öğretmen sekmesinden onaylı bir öğretmenle bu talebe hemen teklif gönderebilirsiniz."
                    )
                } else {
                    requestBids.forEach { bid ->
                        val tutor = tutors.find { it.id == bid.tutorId }
                        if (tutor != null) {
                            IncomingBidCard(
                                bid = bid,
                                tutor = tutor,
                                onAccept = { onAcceptBid(bid.id) },
                                onReject = { onRejectBid(bid.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IncomingBidCard(
    bid: BidEntity,
    tutor: TutorEntity,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val isAccepted = bid.status == TutorConstants.BID_ACCEPTED
    val isRejectedOrClosed =
        bid.status == TutorConstants.BID_REJECTED || bid.status == TutorConstants.BID_CLOSED

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isAccepted -> Emerald50.copy(alpha = 0.7f)
            isRejectedOrClosed -> Slate50
            else -> PureWhite
        },
        border = BorderStroke(
            width = if (isAccepted) 1.5.dp else 1.dp,
            color = if (isAccepted) Emerald200 else Slate200
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isRejectedOrClosed) 0.72f else 1f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.weight(1f)
                ) {
                    TutorAvatar(
                        initials = tutor.avatarInitials,
                        colorKey = tutor.avatarColorKey,
                        size = 42.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tutor.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900
                            )
                            VerifiedDiplomaBadge()
                        }
                        Text(
                            text = "${tutor.university} • ${tutor.department}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = stringResource(R.string.cd_rating_star),
                                tint = Amber500,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${if (tutor.rating > 0) tutor.rating else 5.0} (${if (tutor.reviewCount > 0) tutor.reviewCount else 1} değerlendirme)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Amber700
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = "${bid.price} TL",
                        style = MaterialTheme.typography.titleLarge,
                        color = Indigo950
                    )
                    Text(
                        text = "/ Saat",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isAccepted) PureWhite else Slate50,
                border = BorderStroke(1.dp, Slate100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "“${bid.message}”",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate700,
                    modifier = Modifier.padding(10.dp)
                )
            }

            when {
                isAccepted -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Emerald200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Emerald600,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Eşleşme Tamamlandı! İletişim:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Emerald700
                                    )
                                }
                                StatusBadge(status = TutorConstants.BID_ACCEPTED)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = null,
                                        tint = Emerald600,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = tutor.phone,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Slate700
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Email,
                                        contentDescription = null,
                                        tint = Emerald600,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = tutor.email,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Slate700
                                    )
                                }
                            }
                        }
                    }
                }

                isRejectedOrClosed -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        StatusBadge(status = bid.status)
                    }
                }

                else -> {
                    HorizontalDivider(color = Slate100)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bid.createdAt,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onReject,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Slate300),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("reject_bid_${bid.id}")
                            ) {
                                Text(
                                    text = "Reddet",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate700
                                )
                            }
                            Button(
                                onClick = onAccept,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("accept_bid_${bid.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Teklifi Kabul Et",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
