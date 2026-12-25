package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.LessonRequestEntity
import com.example.data.model.TutorConstants
import com.example.data.model.TutorEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.Amber300
import com.example.ui.theme.DiplomaPaper
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo950
import com.example.ui.theme.PlayfairDisplayFontFamily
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

@Composable
fun BidModalDialog(
    request: LessonRequestEntity,
    onDismiss: () -> Unit,
    onSubmit: (price: Int, message: String) -> Unit
) {
    var priceText by remember(request.id) { mutableStateOf(request.budgetMin.toString()) }
    var message by remember(request.id) { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Slate200),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ders Talebine Teklif Ver",
                            style = MaterialTheme.typography.titleLarge,
                            color = Slate900
                        )
                        Text(
                            text = "${request.subject} • ${request.level} • ${request.studentName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = Slate500
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate50,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Öğrenci Notu:",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate700
                        )
                        Text(
                            text = "“${request.description}”",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                        Text(
                            text = "Tahmini Bütçe: ${request.budgetMin}–${request.budgetMax} TL / Saat",
                            style = MaterialTheme.typography.labelMedium,
                            color = Indigo700,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                if (error != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Rose50,
                        border = BorderStroke(1.dp, Rose200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Rose700,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                    label = { Text("Saatlik Ücret Teklifiniz (TL)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bid_price_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Öğrenci / Veliye Mesajınız") },
                    placeholder = {
                        Text("Deneyiminizden, ders planınızdan ve müsait günlerinizden bahsedin...")
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bid_message_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Slate300),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("İptal", color = Slate700)
                    }
                    Button(
                        onClick = {
                            val parsedPrice = priceText.toIntOrNull() ?: 0
                            if (parsedPrice <= 0 || message.isBlank()) {
                                error = "Lütfen saatlik ücret ve öğrenciye kısa bir mesaj girin."
                            } else {
                                onSubmit(parsedPrice, message.trim())
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("confirm_send_bid_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Teklifi Gönder")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiplomaPreviewDialog(
    tutor: TutorEntity,
    onDismiss: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = PureWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = Indigo700,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Mezuniyet Belgesi Önizleme",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900
                            )
                            Text(
                                text = tutor.diplomaFileName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = Slate500
                        )
                    }
                }

                // Simulated Official Turkish Diploma Parchment Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DiplomaPaper)
                        .border(2.dp, Indigo950.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(6.dp)
                        .border(1.dp, Indigo950.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .padding(18.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Indigo950),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = Amber300,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "T.C. YÜKSEKÖĞRETİM KURULU",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                                Text(
                                    text = tutor.university,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Indigo950
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Emerald100,
                            border = BorderStroke(1.dp, Emerald200)
                        ) {
                            Text(
                                text = "E-DEVLET DOĞRULAMA SİMÜLASYONU",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald700,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        HorizontalDivider(color = Slate300.copy(alpha = 0.7f))

                        Text(
                            text = "LİSANS MEZUNİYET BELGESİ",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                            letterSpacing = 1.5.sp
                        )

                        Text(
                            text = tutor.name,
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            color = Slate900,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = buildAnnotatedString {
                                append("Yukarıda kimlik bilgileri yer alan mezunumuz, üniversitemizin ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Slate900)) {
                                    append(tutor.department)
                                }
                                append(" programındaki tüm akademik yükümlülüklerini başarıyla tamamlayarak ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Slate900)) {
                                    append(tutor.graduationYear)
                                }
                                append(" yılında mezun olmaya hak kazanmıştır.")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate700,
                            textAlign = TextAlign.Center
                        )

                        HorizontalDivider(color = Slate300.copy(alpha = 0.7f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Doğrulama Kodu",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                                Text(
                                    text = "YOK-${tutor.graduationYear}-TR-${tutor.id.uppercase()}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Slate700
                                )
                            }
                            StatusBadge(status = tutor.status)
                        }
                    }
                }

                // Dialog Actions
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Slate300)
                    ) {
                        Text("Kapat", color = Slate700)
                    }
                    if (tutor.status != TutorConstants.STATUS_REJECTED) {
                        OutlinedButton(
                            onClick = onReject,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Rose200),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Rose50)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = Rose700,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Reddet", color = Rose700)
                        }
                    }
                    if (tutor.status != TutorConstants.STATUS_APPROVED) {
                        Button(
                            onClick = onApprove,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            modifier = Modifier.testTag("diploma_modal_approve_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Belgeyi Onayla & Yetki Ver")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RejectTutorDialog(
    tutor: TutorEntity,
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit
) {
    var reason by remember(tutor.id) {
        mutableStateOf("Yüklenen mezuniyet belgesi okunaksız. Lütfen e-Devlet barkodlu PDF belgesi yükleyin.")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Başvuruyu Reddet",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate900
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = Slate500
                        )
                    }
                }

                Text(
                    text = "${tutor.name} adlı öğretmenin başvurusunu neden reddettiğinizi belirtin. Bu not öğretmen panelinde görüntülenecektir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Red Gerekçesi") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reject_reason_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Slate300),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Vazgeç", color = Slate700)
                    }
                    Button(
                        onClick = { onConfirm(reason) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("confirm_reject_tutor_button")
                    ) {
                        Text("Başvuruyu Reddet")
                    }
                }
            }
        }
    }
}
