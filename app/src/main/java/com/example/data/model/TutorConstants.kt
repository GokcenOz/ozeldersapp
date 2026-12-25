package com.example.data.model

enum class AppTab(val label: String, val testTag: String) {
    LANDING("Ana Sayfa", "tab_landing"),
    STUDENT("Öğrenci", "tab_student"),
    TUTOR("Öğretmen", "tab_tutor"),
    ADMIN("Admin", "tab_admin")
}

object TutorConstants {
    val SUBJECTS = listOf(
        "Matematik",
        "Fizik",
        "Kimya",
        "Biyoloji",
        "İngilizce",
        "Türkçe & Edebiyat",
        "LGS Hazırlık",
        "YKS (TYT/AYT) Hazırlık",
        "İlkokul Takviye",
        "Yazılım & Kodlama"
    )

    val EDUCATION_LEVELS = listOf(
        "İlkokul",
        "Ortaokul",
        "Lise",
        "Üniversite",
        "Yetişkin"
    )

    val FREQUENCIES = listOf(
        "Haftada 1 Saat",
        "Haftada 2 Saat",
        "Haftada 3+ Saat",
        "Sınav Öncesi Yoğun Kamp"
    )

    val CITIES: Map<String, List<String>> = linkedMapOf(
        "İstanbul" to listOf("Kadıköy", "Beşiktaş", "Üsküdar", "Şişli", "Bakırköy", "Ataşehir"),
        "Ankara" to listOf("Çankaya", "Yenimahalle", "Keçiören", "Etimesgut", "Gölbaşı"),
        "İzmir" to listOf("Karşıyaka", "Bornova", "Konak", "Buca", "Urla"),
        "Bursa" to listOf("Nilüfer", "Osmangazi", "Yıldırım"),
        "Antalya" to listOf("Muratpaşa", "Konyaaltı", "Kepez")
    )

    val LESSON_FORMATS = listOf("Online", "Yüz Yüze")

    const val STATUS_APPROVED = "Onaylandı"
    const val STATUS_PENDING = "Onay Bekliyor"
    const val STATUS_REJECTED = "Reddedildi"

    const val REQUEST_OPEN = "Açık"
    const val REQUEST_MATCHED = "Eşleşti"

    const val BID_PENDING = "Beklemede"
    const val BID_ACCEPTED = "Kabul Edildi"
    const val BID_REJECTED = "Reddedildi"
    const val BID_CLOSED = "Kapatıldı"

    const val NEW_TUTOR_ID = "new"
}
