package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val zodiacSign: String = "Aries",
    val moonSign: String? = null,
    val activeChartId: String? = null,
    val dailyHoroscopeEnabled: Boolean = true,
    val retrogradeAlertsEnabled: Boolean = true,
    val moonPhaseAlertsEnabled: Boolean = true,
    val transitAlertsEnabled: Boolean = true,
    val preferredHour: Long = 7L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KundaliChart(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "My Kundali",
    val birthYear: Long = 1998L,
    val birthMonth: Long = 8L,
    val birthDay: Long = 15L,
    val birthHour: Long = 10L,
    val birthMinute: Long = 30L,
    val birthPlace: String = "New Delhi, India",
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val timezoneOffsetHours: Double = 5.5,
    val gender: String = "Unspecified",
    val ayanamsha: String = "Lahiri",
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chartId: String = "",
    val role: String = "user",
    val text: String = "",
    val topic: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedReading(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kind: String = "horoscope",
    val title: String = "",
    val summary: String = "",
    val metaTag: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)
