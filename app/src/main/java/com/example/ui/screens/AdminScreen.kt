package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.TutorConstants
import com.example.data.model.TutorEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TagPill
import com.example.ui.components.TutorAvatar
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo800
import com.example.ui.theme.Indigo950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900

@Composable
fun AdminScreen(
    tutors: List<TutorEntity>,
    totalBidsCount: Int,
    activeRequestsCount: Int,
    completedMatchesCount: Int,
    onPreviewDiploma: (TutorEntity) -> Unit,
    onApproveTutor: (TutorEntity) -> Unit,
    onOpenRejectModal: (TutorEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var queueFilter by remember { mutableStateOf(TutorConstants.STATUS_PENDING) }
    val pendingCount = tutors.count { it.status == TutorConstants.STATUS_PENDING }
    val approvedCount = tutors.count { it.status == TutorConstants.STATUS_APPROVED }

    val filteredTutors = if (queueFilter == "Tümü") {
        tutors
    } else {
        tutors.filter { it.status == queueFilter }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Admin Yönetim & Diploma Onay Paneli",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900
                )
                Text(
                    text = "Öğretmen başvurularının mezuniyet belgelerini inceleyin, onaylayın veya reddedin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
            }
        }

        // 2x2 KPI Cards Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = "Bekleyen Başvurular",
                        value = pendingCount.toString(),
                        subtitle = "İnceleme bekliyor",
                        icon = Icons.Rounded.Schedule,
                        iconTint = Amber600,
                        borderColor = Amber200,
                        subtitleColor = Amber700,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Onaylı Öğretmenler",
                        value = approvedCount.toString(),
                        subtitle = "Teklif verebilir",
                        icon = Icons.Rounded.VerifiedUser,
                        iconTint = Emerald600,
                        borderColor = Emerald200,
                        subtitleColor = Emerald700,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(
                        title = "Aktif Talepler",
                        value = activeRequestsCount.toString(),
                        subtitle = "Toplam $totalBidsCount teklif",
                        icon = Icons.Rounded.MenuBook,
                        iconTint = Indigo700,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Eşleşmeler",
                        value = completedMatchesCount.toString(),
                        subtitle = "Tamamlanan ders",
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = Emerald600,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Queue Header & Filter Tabs
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(18.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Öğretmen Onay Kuyruğu",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900
                        )
                        Text(
                            text = "Onaylanan öğretmenler Öğretmen Paneli’nde anında teklif verme yetkisi kazanır.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate100, RoundedCornerShape(12.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            TutorConstants.STATUS_PENDING,
                            TutorConstants.STATUS_APPROVED,
                            TutorConstants.STATUS_REJECTED,
                            "Tümü"
                        ).forEach { tab ->
                            val selected = queueFilter == tab
                            Surface(
                                onClick = { queueFilter = tab },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PureWhite else Slate100,
                                shadowElevation = if (selected) 1.dp else 0.dp,
                                modifier = Modifier.testTag("admin_filter_$tab")
                            ) {
                                Text(
                                    text = tab,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Indigo950 else Slate600,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Queue Items
        if (filteredTutors.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Kuyrukta başvuru yok",
                    subtitle = "“$queueFilter” kategorisinde öğretmen başvurusu bulunmuyor.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
            }
        } else {
            items(items = filteredTutors, key = { it.id }) { tutor ->
                AdminTutorQueueCard(
                    tutor = tutor,
                    onPreviewDiploma = { onPreviewDiploma(tutor) },
                    onApprove = { onApproveTutor(tutor) },
                    onReject = { onOpenRejectModal(tutor) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminTutorQueueCard(
    tutor: TutorEntity,
    onPreviewDiploma: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                TutorAvatar(
                    initials = tutor.avatarInitials,
                    colorKey = tutor.avatarColorKey,
                    size = 48.dp,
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
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900
                        )
                        StatusBadge(status = tutor.status)
                    }
                    Text(
                        text = "Başvuru: ${tutor.appliedAt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                    Text(
                        text = "${tutor.university} — ${tutor.department} (${tutor.graduationYear})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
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
                        containerColor = Indigo50,
                        contentColor = Indigo800
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = Indigo700,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Yüklenen Belge: ${tutor.diplomaFileName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }

            if (tutor.status == TutorConstants.STATUS_REJECTED && tutor.rejectionReason.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Rose50,
                    border = BorderStroke(1.dp, Rose200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Red Notu: ${tutor.rejectionReason}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Rose700,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            HorizontalDivider(color = Slate100)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onPreviewDiploma,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Slate300),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("preview_diploma_${tutor.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = Indigo700,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Belgeyi Önizle",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate700
                    )
                }

                if (tutor.status != TutorConstants.STATUS_APPROVED) {
                    Button(
                        onClick = onApprove,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("approve_tutor_${tutor.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Onayla",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                if (tutor.status != TutorConstants.STATUS_REJECTED) {
                    OutlinedButton(
                        onClick = onReject,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Rose200),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Rose50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("reject_tutor_${tutor.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = Rose700,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Reddet",
                            style = MaterialTheme.typography.labelMedium,
                            color = Rose700
                        )
                    }
                }
            }
        }
    }
}
