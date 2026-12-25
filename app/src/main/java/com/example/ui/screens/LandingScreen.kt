package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.TutorAvatar
import com.example.ui.components.VerifiedDiplomaBadge
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo50
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Indigo900
import com.example.ui.theme.Indigo950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

@Composable
fun LandingScreen(
    verifiedTutorsCount: Int,
    activeRequestsCount: Int,
    onStartStudent: () -> Unit,
    onStartTutor: () -> Unit,
    onGoStudent: () -> Unit,
    onGoAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Banner with Generated Illustration
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Indigo950)
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_hero_tutoring_1798206031254)
                } else null

                AsyncImage(
                    model = R.drawable.img_hero_tutoring_1798206031254,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )

                // Dark scrim gradient to guarantee crisp Turkish headline contrast
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Indigo950.copy(alpha = 0.94f),
                                    Indigo950.copy(alpha = 0.80f),
                                    Indigo900.copy(alpha = 0.55f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Emerald500.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Emerald400.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Emerald400,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "%100 Diploma Doğrulamalı Platform",
                                style = MaterialTheme.typography.labelMedium,
                                color = Emerald100
                            )
                        }
                    }

                    Text(
                        text = buildAnnotatedString {
                            append("Onaylı Öğretmenlerden ")
                            withStyle(SpanStyle(color = Emerald400)) {
                                append("Özel Ders Teklifleri")
                            }
                            append(" Al")
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = PureWhite
                    )

                    Text(
                        text = "İhtiyacını 1 dakikada anlat; yalnızca üniversite diploması ve uzmanlığı ekibimizce onaylanmış öğretmenlerden şeffaf fiyat teklifleri topla, karşılaştır ve güvenle derse başla.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite.copy(alpha = 0.86f)
                    )

                    // Primary CTAs
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = onStartStudent,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Emerald500,
                                contentColor = Slate950
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hero_student_cta")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Özel Ders Talebi Oluştur",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = onStartTutor,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureWhite.copy(alpha = 0.12f),
                                contentColor = PureWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hero_tutor_cta")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Öğretmen Olarak Başvur",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    HorizontalDivider(
                        color = PureWhite.copy(alpha = 0.16f),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    // Live Trust Counters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroMetric(value = "${verifiedTutorsCount}+", label = "Onaylı Öğretmen")
                        HeroMetric(value = "%100", label = "Diploma Kontrolü", valueColor = Emerald400)
                        HeroMetric(value = "$activeRequestsCount", label = "Aktif Ders Talebi")
                    }
                }
            }
        }

        // Sample Verified Bid Preview Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, Slate200),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ÖRNEK ONAYLI TEKLİF",
                                style = MaterialTheme.typography.labelSmall,
                                color = Indigo700
                            )
                            VerifiedDiplomaBadge()
                        }
                        HorizontalDivider(color = Slate100)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TutorAvatar(initials = "AY", colorKey = "indigo", size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ayşe Yılmaz",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900
                                )
                                Text(
                                    text = "ODTÜ • İlköğretim Matematik Öğretmenliği",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate600
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = stringResource(R.string.cd_rating_star),
                                        tint = Amber500,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "4.9 (34 değerlendirme)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Amber700
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, Slate100)
                        ) {
                            Text(
                                text = "“LGS yeni nesil sorularda öğrencilerin en çok zorlandığı okuma-anlama adımlarını sadeleştirerek çalışıyoruz.”",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate600,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Teklif Edilen Ücret",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "800 TL",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Indigo950
                                    )
                                    Text(
                                        text = " / Saat",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = onGoStudent,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo950),
                                modifier = Modifier.testTag("preview_view_bids_button")
                            ) {
                                Text(
                                    text = "Teklifleri İncele",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // 3-Step Section
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Indigo50
                    ) {
                        Text(
                            text = "NASIL ÇALIŞIR?",
                            style = MaterialTheme.typography.labelSmall,
                            color = Indigo700,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "3 Adımda Güvenilir Özel Ders Öğretmenini Bul",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Slate900
                    )
                    Text(
                        text = "Binlerce ilan arasında kaybolmadan, ihtiyacına uygun doğrulanmış öğretmenler sana ulaşsın.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )

                    StepCard(
                        number = "1",
                        title = "Talep Oluştur",
                        description = "Ders branşını, sınıf seviyeni, Online veya Yüz Yüze tercihini ve bütçe aralığını 1 dakikada belirt.",
                        badgeBg = Indigo50,
                        badgeColor = Indigo700
                    )
                    StepCard(
                        number = "2",
                        title = "Onaylı Öğretmenlerden Teklif Al",
                        description = "Sadece diploması ve mezuniyeti Admin ekibimizce onaylanmış öğretmenler talebine özel fiyat ve mesaj ile teklif gönderir.",
                        badgeBg = Emerald50,
                        badgeColor = Emerald700
                    )
                    StepCard(
                        number = "3",
                        title = "Karşılaştır ve Derse Başla",
                        description = "Öğretmenlerin üniversite geçmişini, puanlarını ve saatlik ücretlerini karşılaştır; beğendiğin teklifi kabul edip hemen iletişime geç.",
                        badgeBg = Amber50,
                        badgeColor = Amber700
                    )
                }

                // MVP Quick Test Guide
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Indigo50,
                    border = BorderStroke(1.dp, Indigo100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Emerald600,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "MVP Test Senaryosu Önerisi",
                                style = MaterialTheme.typography.titleMedium,
                                color = Indigo950
                            )
                        }
                        Text(
                            text = "Admin sekmesine geçerek bekleyen öğretmen başvurularının diplomasını inceleyip onaylayabilir, ardından Öğretmen sekmesinde o öğretmeni seçerek açık ders taleplerine anında teklif gönderebilirsiniz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Indigo950.copy(alpha = 0.8f)
                        )
                        Button(
                            onClick = onGoAdmin,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo950),
                            modifier = Modifier.testTag("landing_go_admin_button")
                        ) {
                            Text(
                                text = "Admin Onay Kuyruğuna Git",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(
    value: String,
    label: String,
    valueColor: Color = PureWhite
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = PureWhite.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun StepCard(
    number: String,
    title: String,
    description: String,
    badgeBg: Color,
    badgeColor: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, Slate200),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleLarge,
                    color = badgeColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate900
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
            }
        }
    }
}
