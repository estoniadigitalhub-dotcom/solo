package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.JsonClass
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SoloMarketerViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = Repository(database)

    val settingsState = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings()
    )

    val emailSequencesState = repository.emailSequencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val socialPostsState = repository.socialPostsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val landingPagesState = repository.landingPagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val customerProfilesState = repository.customerProfilesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val personalizedContentState = repository.personalizedContentFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage = _uiMessage.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating = _isGenerating.asStateFlow()

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    fun updateBusinessProfile(name: String, description: String) {
        viewModelScope.launch {
            val current = settingsState.value ?: AppSettings()
            repository.updateSettings(current.copy(businessName = name, businessDescription = description))
            _uiMessage.value = "Business profile updated successfully!"
        }
    }

    private val _stripeLoading = MutableStateFlow(false)
    val stripeLoading = _stripeLoading.asStateFlow()

    fun initiateStripeCheckout(amountCents: Int, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _stripeLoading.value = true
            try {
                val clientSecret = StripeClient.createPaymentIntent(amountCents)
                if (clientSecret != null) {
                    onSuccess(clientSecret)
                } else {
                    onError("Failed to create Stripe PaymentIntent: client_secret was null.")
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Unknown error creating PaymentIntent")
            } finally {
                _stripeLoading.value = false
            }
        }
    }

    fun activatePremiumSubscription() {
        viewModelScope.launch {
            val current = settingsState.value ?: AppSettings()
            repository.updateSettings(current.copy(isPremium = true))
            _uiMessage.value = "Stripe Payment successful! Premium features unlocked."
        }
    }

    fun togglePremiumSubscription() {
        viewModelScope.launch {
            val current = settingsState.value ?: AppSettings()
            val nextState = !current.isPremium
            repository.updateSettings(current.copy(isPremium = nextState))
            _uiMessage.value = if (nextState) {
                "Subscribed to $19/mo Solo Growth Plan! Premium features unlocked."
            } else {
                "Subscription cancelled. Downgraded to free plan."
            }
        }
    }

    // --- EMAIL SEQUENCE ACTIONS ---
    fun createEmailSequence(name: String, objective: String, targetAudience: String, steps: List<EmailStep>, isDraft: Boolean = true) {
        viewModelScope.launch {
            val isPremium = settingsState.value?.isPremium == true
            val currentCount = emailSequencesState.value.size
            if (!isPremium && currentCount >= 1) {
                _uiMessage.value = "Free Tier limit reached (max 1 email sequence). Upgrade to $19/mo for unlimited access!"
                return@launch
            }

            val sequence = EmailSequence(
                name = name,
                objective = objective,
                targetAudience = targetAudience,
                stepsJson = MoshiHelper.serializeEmailSteps(steps),
                status = if (isDraft) "Draft" else "Active",
                sentCount = 0,
                openCount = 0,
                clickCount = 0,
                conversionCount = 0
            )
            repository.insertEmailSequence(sequence)
            _uiMessage.value = "Email sequence '$name' created!"
        }
    }

    fun updateSequenceStatus(sequence: EmailSequence, newStatus: String) {
        viewModelScope.launch {
            repository.updateEmailSequence(sequence.copy(status = newStatus))
            _uiMessage.value = "Sequence is now in $newStatus mode."
        }
    }

    fun deleteSequence(id: Int) {
        viewModelScope.launch {
            repository.deleteEmailSequence(id)
            _uiMessage.value = "Email sequence deleted."
        }
    }

    fun generateEmailSequenceWithAI(campaignName: String, objective: String, audience: String, stepCount: Int = 3, onSuccess: (List<EmailStep>) -> Unit) {
        viewModelScope.launch {
            _isGenerating.value = true
            val business = settingsState.value
            val businessName = business?.businessName ?: "My Business"
            val businessDesc = business?.businessDescription ?: "SaaS startup"

            val systemPrompt = """
                You are an elite, conversion-focused direct response email marketer and copywriter.
                Your task is to generate an email sequence for a startup.
                The sequence should consist of exactly $stepCount emails, separated clearly.
                For each email, provide:
                - Day delay (e.g. Day 0, Day 2, Day 5)
                - A highly clickable, catchy Subject Line
                - Engaging, premium, direct email content that focuses on solving the user's problem. Use placeholders like [Founder Name] or [Your Product] where appropriate.
                
                Respond ONLY in a structured JSON array format. No markdown blocks, no formatting outside the JSON list.
                Example structure:
                [
                  {
                    "dayDelay": 0,
                    "subject": "Welcome to [Product]!",
                    "content": "Hi [Name],\n\nThanks for signing up..."
                  },
                  {
                    "dayDelay": 2,
                    "subject": "Quick tip...",
                    "content": "Hi [Name],\n\nHere is how to get started..."
                  }
                ]
            """.trimIndent()

            val userPrompt = """
                Generate a $stepCount-step email sequence for the business '$businessName' which does: '$businessDesc'.
                Campaign Name: '$campaignName'
                Campaign Objective: '$objective'
                Target Audience: '$audience'
                Please tailor the copy specifically to solve the problems of the target audience and achieve the objective.
            """.trimIndent()

            val response = GeminiClient.generateMarketingCopy(systemPrompt, userPrompt)
            _isGenerating.value = false

            // Sanitize raw text to find JSON bounds if Gemini includes markdown
            val cleaned = cleanJsonResponse(response)
            val generatedSteps = MoshiHelper.deserializeEmailSteps(cleaned)

            if (generatedSteps.isNotEmpty()) {
                onSuccess(generatedSteps)
                _uiMessage.value = "AI successfully wrote your $stepCount-step email sequence!"
            } else {
                _uiMessage.value = "Failed to parse AI response. Using a generated mock template instead."
                // Fallback elegant mock template
                val fallback = (1..stepCount).map { step ->
                    EmailStep(
                        dayDelay = (step - 1) * 2,
                        subject = "A Special Message from $businessName (Step $step) 🚀",
                        content = "Hey there,\n\nThis is a beautifully structured auto-fallback template for step $step of your onboarding.\n\nWe would love to introduce you to our core features that solve your biggest pain points around '$objective'.\n\nTake action today!\n\nBest,\nThe $businessName Team"
                    )
                }
                onSuccess(fallback)
            }
        }
    }

    // --- SOCIAL MEDIA SCHEDULER ACTIONS ---
    fun scheduleSocialPost(platform: String, content: String, scheduledTime: String) {
        viewModelScope.launch {
            val isPremium = settingsState.value?.isPremium == true
            val currentCount = socialPostsState.value.filter { it.status == "Scheduled" }.size
            if (!isPremium && currentCount >= 2) {
                _uiMessage.value = "Free Tier limit reached (max 2 scheduled posts). Upgrade to $19/mo to schedule unlimited posts!"
                return@launch
            }

            val post = SocialPost(
                platform = platform,
                content = content,
                scheduledTime = scheduledTime,
                status = "Scheduled"
            )
            repository.insertSocialPost(post)
            _uiMessage.value = "Post scheduled for $platform successfully!"
        }
    }

    fun deleteSocialPost(id: Int) {
        viewModelScope.launch {
            repository.deleteSocialPost(id)
            _uiMessage.value = "Social post removed."
        }
    }

    fun publishSocialPostNow(post: SocialPost) {
        viewModelScope.launch {
            repository.updateSocialPost(
                post.copy(
                    status = "Published",
                    scheduledTime = "Just Now",
                    clicks = (10..45).random()
                )
            )
            _uiMessage.value = "Post successfully published to ${post.platform}!"
        }
    }

    fun generateSocialPostWithAI(topic: String, platform: String, tone: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _isGenerating.value = true
            val business = settingsState.value
            val businessName = business?.businessName ?: "My Business"
            val businessDesc = business?.businessDescription ?: "SaaS startup"

            val systemPrompt = """
                You are a social media copywriter expert at generating high-engagement, viral social media posts for solo founders and micro-SaaS.
                Your tone should be: $tone.
                Format the post specifically for the platform: $platform.
                If Twitter: Keep it short (under 280 characters), use spaced formatting, and include 1-2 relevant hashtags.
                If LinkedIn: Make it professional yet conversational, use a hook line at the start, spacing between paragraphs, and 3 relevant hashtags at the end.
                Return ONLY the post copy, with no extra intro, quotes, or conversational explanations.
            """.trimIndent()

            val userPrompt = """
                Generate a $platform post about '$topic' for our business '$businessName' which does '$businessDesc'.
            """.trimIndent()

            val response = GeminiClient.generateMarketingCopy(systemPrompt, userPrompt)
            _isGenerating.value = false

            if (!response.startsWith("Error:")) {
                onSuccess(response.trim())
                _uiMessage.value = "AI drafted a viral social post!"
            } else {
                _uiMessage.value = "API Error. Custom template generated instead."
                val fallback = when (platform) {
                    "Twitter" -> "We wear many hats as solo founders. 🧢 Save hours of manual overhead for your business using $businessName. Let's build together! 🚀 #buildinpublic #solofounder"
                    else -> "As solo founders, our most valuable asset is time. ⏱️\n\nStop spending hours on manual operations. At $businessName, we help solo builders automate their growth, allowing you to focus purely on product-market fit.\n\nLearn more today!\n\n#solopreneur #startups #growth"
                }
                onSuccess(fallback)
            }
        }
    }

    // --- LANDING PAGE BUILDER ACTIONS ---
    fun createLandingPage(title: String, slug: String, headline: String, subheadline: String, ctaText: String, benefits: List<String>) {
        viewModelScope.launch {
            val isPremium = settingsState.value?.isPremium == true
            val currentCount = landingPagesState.value.size
            if (!isPremium && currentCount >= 1) {
                _uiMessage.value = "Free Tier limit reached (max 1 landing page). Upgrade to $19/mo for unlimited landing pages!"
                return@launch
            }

            val page = LandingPage(
                title = title,
                pageSlug = slug.lowercase().replace(" ", "-"),
                headline = headline,
                subheadline = subheadline,
                ctaText = ctaText,
                benefitsJson = MoshiHelper.serializeBenefits(benefits),
                isPublished = true
            )
            repository.insertLandingPage(page)
            _uiMessage.value = "Landing page '$title' published live!"
        }
    }

    fun updateLandingPage(page: LandingPage) {
        viewModelScope.launch {
            repository.updateLandingPage(page)
            _uiMessage.value = "Landing page updated successfully."
        }
    }

    fun deleteLandingPage(id: Int) {
        viewModelScope.launch {
            repository.deleteLandingPage(id)
            _uiMessage.value = "Landing page deleted."
        }
    }

    fun recordLandingPageVisit(page: LandingPage) {
        viewModelScope.launch {
            repository.updateLandingPage(page.copy(views = page.views + 1))
        }
    }

    fun recordLandingPageConversion(page: LandingPage) {
        viewModelScope.launch {
            repository.updateLandingPage(page.copy(conversions = page.conversions + 1))
            _uiMessage.value = "Lead captured successfully! simulated conversion tracked. 🎯"
        }
    }

    fun simulateTraffic(page: LandingPage) {
        viewModelScope.launch {
            val extraViews = (50..150).random()
            val conversionRate = if (page.headline.length > 20) 0.06 else 0.02
            val extraConversions = (extraViews * conversionRate).toInt().coerceAtLeast(1)

            repository.updateLandingPage(
                page.copy(
                    views = page.views + extraViews,
                    conversions = page.conversions + extraConversions
                )
            )
            _uiMessage.value = "Simulated $extraViews visits and $extraConversions new conversions! Analytics updated."
        }
    }

    fun generateLandingPageWithAI(businessType: String, onSuccess: (String, String, String, List<String>) -> Unit) {
        viewModelScope.launch {
            _isGenerating.value = true
            val business = settingsState.value
            val businessName = business?.businessName ?: "My Business"
            val businessDesc = business?.businessDescription ?: "SaaS startup"

            val systemPrompt = """
                You are a landing page optimization specialist expert at direct response and high conversion.
                Based on the business description, generate:
                1. Headline (Attention-grabbing, focus on value proposition)
                2. Subheadline (Descriptive, outlines how it works)
                3. CTA Button Text (Action-oriented, e.g., 'Claim My Discount', 'Start Shipping Free')
                4. Benefits (List of 3-5 benefit bullets, clear and outcomes-focused)
                
                Respond ONLY in a structured JSON format. No conversational text.
                Example structure:
                {
                  "headline": "Stripe Billing for Solo Founders in 5 mins",
                  "subheadline": "Copy and paste simple payment widgets without writing backend webhooks.",
                  "ctaText": "Start Free Trial",
                  "benefits": [
                    "No-code billing portal",
                    "Dynamic global pricing tables",
                    "Auto-synced receipts & invoices"
                  ]
                }
            """.trimIndent()

            val userPrompt = """
                Generate a landing page for '$businessName' which does '$businessDesc'.
                Landing Page theme target: '$businessType'
            """.trimIndent()

            val response = GeminiClient.generateMarketingCopy(systemPrompt, userPrompt)
            _isGenerating.value = false

            val cleaned = cleanJsonResponse(response)
            try {
                val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                val adapter = moshi.adapter(LandingPageResponseJson::class.java)
                val data = adapter.fromJson(cleaned)
                if (data != null && data.headline.isNotEmpty()) {
                    onSuccess(data.headline, data.subheadline, data.ctaText, data.benefits)
                    _uiMessage.value = "AI generated high-conversion copy for your landing page!"
                } else {
                    throw Exception("Invalid parse")
                }
            } catch (e: Exception) {
                _uiMessage.value = "Using high-converting default templates for your product."
                val headline = "Scale your sales with $businessName"
                val subheadline = "The comprehensive marketing automation platform built exclusively for solo founders and micro-teams."
                val ctaText = "Automate My Marketing"
                val benefits = listOf(
                    "Launch automated email campaign sequences",
                    "AI copywriting assistant for social & web",
                    "Instant landing pages with robust conversion tracking",
                    "Beautiful Material 3 visual design analytics"
                )
                onSuccess(headline, subheadline, ctaText, benefits)
            }
        }
    }

    private fun cleanJsonResponse(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.removePrefix("```json")
        } else if (text.startsWith("```")) {
            text = text.removePrefix("```")
        }
        if (text.endsWith("```")) {
            text = text.removeSuffix("```")
        }
        return text.trim()
    }

    fun createCustomerProfile(
        name: String,
        email: String,
        segment: String,
        pastPurchases: String,
        websiteBehavior: String,
        demographics: String,
        notes: String
    ) {
        viewModelScope.launch {
            val profile = CustomerProfile(
                name = name,
                email = email,
                segment = segment,
                pastPurchases = pastPurchases,
                websiteBehavior = websiteBehavior,
                demographics = demographics,
                notes = notes
            )
            repository.insertCustomerProfile(profile)
            _uiMessage.value = "Customer profile for '$name' created successfully!"
        }
    }

    fun deleteCustomerProfile(id: Int) {
        viewModelScope.launch {
            repository.deleteCustomerProfile(id)
            _uiMessage.value = "Customer profile deleted."
        }
    }

    fun deletePersonalizedContent(id: Int) {
        viewModelScope.launch {
            repository.deletePersonalizedContent(id)
            _uiMessage.value = "Personalized content deleted."
        }
    }

    fun generatePersonalizedContentWithAI(
        profile: CustomerProfile,
        contentType: String, // "Email Sequence" or "Landing Page"
        sourceId: Int,
        sourceTitle: String,
        originalTitle: String, // e.g. Subject or Headline
        originalBodyJson: String, // steps JSON or benefits JSON
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isGenerating.value = true
            val business = settingsState.value
            val businessName = business?.businessName ?: "My Business"
            val businessDesc = business?.businessDescription ?: "SaaS startup"

            val systemPrompt = """
                You are an elite AI conversion optimization copywriter. Your job is to dynamically personalize marketing assets for an individual customer profile to maximize interest and conversion.
                
                CUSTOMER DATA:
                - Name: ${profile.name}
                - Segment: ${profile.segment}
                - Demographics: ${profile.demographics}
                - Past Purchases: ${profile.pastPurchases}
                - Website Behavior: ${profile.websiteBehavior}
                - Notes: ${profile.notes}
                
                The business name is: '$businessName' and they do: '$businessDesc'.
                
                You are personalizing a: '$contentType'.
                
                IF PERSONALIZING AN 'Email Sequence':
                - You will receive a JSON list of email steps.
                - Rewrite EACH email step (subject line and content body) to speak DIRECTLY to this customer's segment, demographics, behavior, and notes.
                - Refer to the customer by name (${profile.name}) naturally in the emails.
                - Reference their specific website behavior or notes if relevant, but make it feel warm, helpful, and not creepy.
                - Keep the EXACT same number of emails and structure.
                - Return ONLY a valid JSON list of email steps. 
                Example JSON array structure:
                [
                  {
                    "dayDelay": 0,
                    "subject": "Tailored subject line...",
                    "content": "Hi ${profile.name},\n\nWe saw you were checking out..."
                  }
                ]
                
                IF PERSONALIZING A 'Landing Page':
                - You will receive a JSON list of benefits, alongside the original headline and subheadline.
                - Rewrite the headline, subheadline, ctaText, and benefits list to directly match this user's specific context.
                - Ensure the benefits highlight solutions to their pain points as outlined in notes/behavior.
                - Return ONLY a valid JSON object.
                Example JSON structure:
                {
                  "headline": "...",
                  "subheadline": "...",
                  "ctaText": "...",
                  "benefits": ["benefit 1", "benefit 2", "benefit 3"]
                }
                
                Do NOT include markdown formatting wrappers like ```json. Return raw JSON only.
            """.trimIndent()

            val userPrompt = when (contentType) {
                "Email Sequence" -> """
                    Personalize the following email sequence:
                    Original Title: $originalTitle
                    Original Steps JSON: $originalBodyJson
                """.trimIndent()
                else -> """
                    Personalize the following landing page:
                    Original Title: $originalTitle
                    Original Headline: $originalTitle
                    Original Benefits JSON: $originalBodyJson
                """.trimIndent()
            }

            val response = GeminiClient.generateMarketingCopy(systemPrompt, userPrompt)
            _isGenerating.value = false

            val cleaned = cleanJsonResponse(response)
            
            // Validate if we can parse it before saving
            val parseSucceeded = try {
                if (contentType == "Email Sequence") {
                    val steps = MoshiHelper.deserializeEmailSteps(cleaned)
                    steps.isNotEmpty()
                } else {
                    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                    val adapter = moshi.adapter(LandingPageResponseJson::class.java)
                    val data = adapter.fromJson(cleaned)
                    data != null && data.headline.isNotEmpty()
                }
            } catch (e: Exception) {
                false
            }

            if (parseSucceeded) {
                val personalized = PersonalizedContent(
                    customerProfileId = profile.id,
                    customerName = profile.name,
                    customerEmail = profile.email,
                    contentType = contentType,
                    sourceId = sourceId,
                    sourceTitle = sourceTitle,
                    personalizedTitle = if (contentType == "Email Sequence") {
                        val firstStep = MoshiHelper.deserializeEmailSteps(cleaned).firstOrNull()
                        firstStep?.subject ?: originalTitle
                    } else {
                        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                        val adapter = moshi.adapter(LandingPageResponseJson::class.java)
                        adapter.fromJson(cleaned)?.headline ?: originalTitle
                    },
                    personalizedBodyJson = cleaned
                )
                repository.insertPersonalizedContent(personalized)
                _uiMessage.value = "AI successfully personalized '$sourceTitle' for ${profile.name}! Saved to Personalization Studio."
                onSuccess()
            } else {
                _uiMessage.value = "AI Personalization failed to parse or execute. Please verify your API key and retry."
            }
        }
    }
}

@JsonClass(generateAdapter = true)
data class LandingPageResponseJson(
    val headline: String,
    val subheadline: String,
    val ctaText: String,
    val benefits: List<String>
)
