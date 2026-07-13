package com.example

import com.example.data.CustomerProfile
import com.example.data.PersonalizedContent
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests verifying the data models and constraints of the AI content personalization engine.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testCustomerProfileInitialization() {
    val profile = CustomerProfile(
      id = 10,
      name = "Sarah Jenkins",
      email = "sarah@saasify.io",
      segment = "SaaS Founder",
      pastPurchases = "Apex Plan",
      websiteBehavior = "Viewed integrations page",
      demographics = "US, 28, Developer",
      notes = "Highly active user"
    )

    assertEquals(10, profile.id)
    assertEquals("Sarah Jenkins", profile.name)
    assertEquals("sarah@saasify.io", profile.email)
    assertEquals("SaaS Founder", profile.segment)
    assertEquals("Apex Plan", profile.pastPurchases)
    assertEquals("Viewed integrations page", profile.websiteBehavior)
    assertEquals("US, 28, Developer", profile.demographics)
    assertEquals("Highly active user", profile.notes)
  }

  @Test
  fun testPersonalizedContentInitialization() {
    val personalized = PersonalizedContent(
      id = 5,
      customerProfileId = 10,
      customerName = "Sarah Jenkins",
      customerEmail = "sarah@saasify.io",
      contentType = "Landing Page",
      sourceId = 1,
      sourceTitle = "Default SaaS Offer",
      personalizedTitle = "Sarah, accelerate saasify.io with Stripe automation",
      personalizedBodyJson = "{\"headline\":\"Custom Head\",\"benefits\":[]}"
    )

    assertEquals(5, personalized.id)
    assertEquals(10, personalized.customerProfileId)
    assertEquals("Sarah Jenkins", personalized.customerName)
    assertEquals("sarah@saasify.io", personalized.customerEmail)
    assertEquals("Landing Page", personalized.contentType)
    assertEquals(1, personalized.sourceId)
    assertEquals("Default SaaS Offer", personalized.sourceTitle)
    assertEquals("Sarah, accelerate saasify.io with Stripe automation", personalized.personalizedTitle)
    assertEquals("{\"headline\":\"Custom Head\",\"benefits\":[]}", personalized.personalizedBodyJson)
  }
}
