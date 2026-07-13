package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

class Repository(private val db: AppDatabase) {
    private val settingsDao = db.appSettingsDao()
    private val emailDao = db.emailSequenceDao()
    private val socialDao = db.socialPostDao()
    private val landingDao = db.landingPageDao()
    private val profileDao = db.customerProfileDao()
    private val personalizedContentDao = db.personalizedContentDao()

    val settingsFlow: Flow<AppSettings?> = settingsDao.getSettingsFlow()
    val emailSequencesFlow: Flow<List<EmailSequence>> = emailDao.getAllSequencesFlow()
    val socialPostsFlow: Flow<List<SocialPost>> = socialDao.getAllPostsFlow()
    val landingPagesFlow: Flow<List<LandingPage>> = landingDao.getAllPagesFlow()
    val customerProfilesFlow: Flow<List<CustomerProfile>> = profileDao.getAllProfilesFlow()
    val personalizedContentFlow: Flow<List<PersonalizedContent>> = personalizedContentDao.getAllPersonalizedContentFlow()

    suspend fun getSettings(): AppSettings? = settingsDao.getSettings()

    suspend fun updateSettings(settings: AppSettings) {
        settingsDao.insertOrUpdate(settings)
    }

    suspend fun insertEmailSequence(sequence: EmailSequence): Long {
        return emailDao.insert(sequence)
    }

    suspend fun updateEmailSequence(sequence: EmailSequence) {
        emailDao.update(sequence)
    }

    suspend fun deleteEmailSequence(id: Int) {
        emailDao.deleteById(id)
    }

    suspend fun getEmailSequenceById(id: Int): EmailSequence? {
        return emailDao.getSequenceById(id)
    }

    suspend fun insertSocialPost(post: SocialPost): Long {
        return socialDao.insert(post)
    }

    suspend fun updateSocialPost(post: SocialPost) {
        socialDao.update(post)
    }

    suspend fun deleteSocialPost(id: Int) {
        socialDao.deleteById(id)
    }

    suspend fun insertLandingPage(page: LandingPage): Long {
        return landingDao.insert(page)
    }

    suspend fun updateLandingPage(page: LandingPage) {
        landingDao.update(page)
    }

    suspend fun deleteLandingPage(id: Int) {
        landingDao.deleteById(id)
    }

    suspend fun getLandingPageBySlug(slug: String): LandingPage? {
        return landingDao.getPageBySlug(slug)
    }

    suspend fun getLandingPageById(id: Int): LandingPage? {
        return landingDao.getPageById(id)
    }

    suspend fun insertCustomerProfile(profile: CustomerProfile): Long {
        return profileDao.insert(profile)
    }

    suspend fun updateCustomerProfile(profile: CustomerProfile) {
        profileDao.update(profile)
    }

    suspend fun deleteCustomerProfile(id: Int) {
        profileDao.deleteById(id)
    }

    suspend fun insertPersonalizedContent(content: PersonalizedContent): Long {
        return personalizedContentDao.insert(content)
    }

    suspend fun deletePersonalizedContent(id: Int) {
        personalizedContentDao.deleteById(id)
    }


    suspend fun prepopulateIfEmpty() {
        // App Settings
        val existingSettings = settingsDao.getSettings()
        if (existingSettings == null) {
            settingsDao.insertOrUpdate(
                AppSettings(
                    id = 1,
                    isPremium = false,
                    businessName = "ApexSaaS",
                    businessDescription = "A lightweight billing and user management portal for indie developers to launch micro-SaaS in minutes."
                )
            )
        }

        // Email Sequences
        val sequences = emailDao.getAllSequencesFlow().first()
        if (sequences.isEmpty()) {
            val welcomeSteps = listOf(
                EmailStep(
                    dayDelay = 0,
                    subject = "Welcome to ApexSaaS! 🚀 Let's set up your micro-SaaS",
                    content = "Hey there!\n\nThanks for choosing ApexSaaS. We're incredibly excited to help you get your billing integration up and running so you can focus on building what you love.\n\nHere are your first 3 steps:\n1. Log into your dashboard\n2. Create a pricing plan\n3. Copy-paste the 5 lines of SDK code\n\nThat's it! Let us know if you run into any issues. We're here to help.\n\nBest,\nThe ApexSaaS Team"
                ),
                EmailStep(
                    dayDelay = 2,
                    subject = "Save 20 hours with pre-built user profile components",
                    content = "Hey founder,\n\nDid you know that ApexSaaS comes with fully styled React, Vue, and Tailwind profile templates?\n\nYou don't have to code a settings page, profile editor, or update payment modal. Simply import them and they sync seamlessly with your Stripe customer portal.\n\nCheck out the docs here: apexsaas.dev/docs/profile-components\n\nKeep shipping!\nThe ApexSaaS Team"
                ),
                EmailStep(
                    dayDelay = 5,
                    subject = "Founder offer: 20% off your first 6 months",
                    content = "Hey,\n\nReady to launch to production? Move from sandboxed testing to live payments today and use the coupon 'INDIE20' to get 20% off your first 6 months.\n\nUnlock unlimited checkouts, customized email receipts, and multi-currency support instantly.\n\nUpgrade now: apexsaas.dev/billing/upgrade\n\nBest,\nThe ApexSaaS Team"
                )
            )
            emailDao.insert(
                EmailSequence(
                    name = "Onboarding Welcome Sequence",
                    objective = "Convert free trial signups to premium customers.",
                    targetAudience = "Micro-SaaS founders and developers",
                    stepsJson = MoshiHelper.serializeEmailSteps(welcomeSteps),
                    status = "Active",
                    sentCount = 384,
                    openCount = 288, // 75%
                    clickCount = 98,  // 25.5%
                    conversionCount = 22 // 5.7%
                )
            )

            val trialAbandonSteps = listOf(
                EmailStep(
                    dayDelay = 1,
                    subject = "Need help completing your integration?",
                    content = "Hey founder,\n\nI noticed you started setting up ApexSaaS but didn't finish configuring your webhook endpoints.\n\nWebhooks are crucial to handle real-time payment success, renewals, or trial expirations. Need some direct support? Reply to this email and our engineer will hop on a quick 10-minute huddle with you.\n\nLet's get this shipped!\n\nCheers,\nAlex, Founder of ApexSaaS"
                )
            )
            emailDao.insert(
                EmailSequence(
                    name = "Webhook Integration Rescue",
                    objective = "Re-engage users who dropped off during API integration.",
                    targetAudience = "Developers struggling with webhook setup",
                    stepsJson = MoshiHelper.serializeEmailSteps(trialAbandonSteps),
                    status = "Draft",
                    sentCount = 0,
                    openCount = 0,
                    clickCount = 0,
                    conversionCount = 0
                )
            )
        }

        // Social Posts
        val posts = socialDao.getAllPostsFlow().first()
        if (posts.isEmpty()) {
            socialDao.insert(
                SocialPost(
                    platform = "Twitter",
                    content = "Why are we still spending 3 days building a custom Stripe checkout flow for every single micro-project? Just ship the product. Let ApexSaaS handle the rest in 1 line of code. ⚡️ #indiehackers #buildinpublic",
                    scheduledTime = "Yesterday, 3:00 PM",
                    status = "Published",
                    clicks = 73
                )
            )
            socialDao.insert(
                SocialPost(
                    platform = "LinkedIn",
                    content = "Solo founders wear 10 hats. You are the engineer, product manager, salesperson, customer success, and accountant.\n\nStop wasting valuable engineering hours building subscription billing logic, invoice PDFs, and coupon codes from scratch. Outsource it to ApexSaaS so you can spend your energy on what actually makes your product unique.",
                    scheduledTime = "Tomorrow, 9:00 AM",
                    status = "Scheduled",
                    clicks = 0
                )
            )
        }

        // Landing Pages
        val pages = landingDao.getAllPagesFlow().first()
        if (pages.isEmpty()) {
            landingDao.insert(
                LandingPage(
                    title = "ApexSaaS Billing Portal",
                    pageSlug = "apex-billing",
                    headline = "Launch your micro-SaaS with Stripe billing in under 5 minutes",
                    subheadline = "Forget spending days wrestling with Stripe webhooks and API limits. Copy, paste, and start accepting global subscription payments instantly.",
                    ctaText = "Start Billing for Free",
                    benefitsJson = MoshiHelper.serializeBenefits(
                        listOf(
                            "Instant Stripe SDK integration",
                            "Sleek pre-styled pricing widgets",
                            "Auto-generated customer portal",
                            "Beautiful receipt and tax PDFs",
                            "Global currency & tax compliance"
                        )
                    ),
                    views = 1450,
                    conversions = 112,
                    isPublished = true
                )
            )
        }

        // Customer Profiles
        val profiles = profileDao.getAllProfilesFlow().first()
        if (profiles.isEmpty()) {
            profileDao.insert(
                CustomerProfile(
                    name = "Sarah Jenkins",
                    email = "sarah@saasify.io",
                    segment = "SaaS Founder",
                    pastPurchases = "None (Free Trial User)",
                    websiteBehavior = "Visited pricing page twice, viewed API webhooks guide, spent 12 mins on dev docs",
                    demographics = "United States, Age 31, Technical Indie Hacker",
                    notes = "Highly engaged. Needs a small push regarding webhook security and automated billing to convert to Premium."
                )
            )
            profileDao.insert(
                CustomerProfile(
                    name = "David Chen",
                    email = "david@curatedcoffee.co",
                    segment = "E-commerce Brand",
                    pastPurchases = "E-book: 'Scale your Shopify Store' ($19)",
                    websiteBehavior = "Clicked Checkout once, downloaded marketing checklist, opened last 3 weekly newsletters",
                    demographics = "Canada, Age 28, Non-technical Solopreneur",
                    notes = "Prefers business-focused copy with zero complex developer jargon. Highlight speed and simple widgets."
                )
            )
            profileDao.insert(
                CustomerProfile(
                    name = "Elena Rostova",
                    email = "elena@apexagency.digital",
                    segment = "Marketing Agency",
                    pastPurchases = "Premium SaaS Templates Bundle ($149)",
                    websiteBehavior = "Visited Agency Pricing tier page, downloaded multi-tenant documentation",
                    demographics = "United Kingdom, Age 34, Agency Owner (12 clients)",
                    notes = "Interested in white-labeling billing systems and bulk client accounts. Highlight productivity and client billing control."
                )
            )
        }
    }
}
