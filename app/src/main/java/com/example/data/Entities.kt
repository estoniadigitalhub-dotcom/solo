package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val isPremium: Boolean = false,
    val businessName: String = "",
    val businessDescription: String = ""
)

@Entity(tableName = "email_sequences")
data class EmailSequence(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val objective: String,
    val targetAudience: String,
    val stepsJson: String, // List of EmailStep
    val status: String, // "Active", "Draft"
    val sentCount: Int = 0,
    val openCount: Int = 0,
    val clickCount: Int = 0,
    val conversionCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class EmailStep(
    val dayDelay: Int,
    val subject: String,
    val content: String
)

@Entity(tableName = "social_posts")
data class SocialPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val platform: String, // "Twitter" or "LinkedIn"
    val content: String,
    val scheduledTime: String, // Format: e.g. "Tomorrow, 10:00 AM"
    val status: String, // "Scheduled", "Published"
    val clicks: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "landing_pages")
data class LandingPage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val pageSlug: String,
    val headline: String,
    val subheadline: String,
    val ctaText: String,
    val benefitsJson: String, // List of Strings
    val views: Int = 0,
    val conversions: Int = 0,
    val isPublished: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_profiles")
data class CustomerProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val segment: String, // e.g., "SaaS Founder", "E-commerce Brand", "Marketing Agency"
    val pastPurchases: String, // e.g., "Stripe Course ($49)", "None", etc.
    val websiteBehavior: String, // e.g., "Viewed checkout page 3 times, read API webhooks guide"
    val demographics: String, // e.g., "US, Age 30, Remote solopreneur"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "personalized_content")
data class PersonalizedContent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerProfileId: Int,
    val customerName: String,
    val customerEmail: String,
    val contentType: String, // "Email Sequence" or "Landing Page"
    val sourceId: Int,
    val sourceTitle: String,
    val personalizedTitle: String, // Dynamic subject line or personalized headline
    val personalizedBodyJson: String, // JSON string containing either customized email steps or personalized landing details
    val createdAt: Long = System.currentTimeMillis()
)

