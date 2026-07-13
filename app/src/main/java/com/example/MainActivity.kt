@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.SoloMarketerViewModel
import com.example.ui.LandingPageResponseJson
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.rememberPaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult

sealed interface Screen {
    object Dashboard : Screen
    object EmailSequences : Screen
    object SocialScheduler : Screen
    object LandingPageBuilder : Screen
    object PricingPlans : Screen
    object PersonalizationStudio : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            val publishableKey = BuildConfig.STRIPE_PUBLISHABLE_KEY
            if (publishableKey.isNotEmpty() && publishableKey != "pk_test_placeholder_key") {
                PaymentConfiguration.init(applicationContext, publishableKey)
            } else {
                PaymentConfiguration.init(applicationContext, "pk_test_51PlaceholderPublishableKey")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer() {
    val context = LocalContext.current
    val viewModel: SoloMarketerViewModel = viewModel()

    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val emailSequences by viewModel.emailSequencesState.collectAsStateWithLifecycle()
    val socialPosts by viewModel.socialPostsState.collectAsStateWithLifecycle()
    val landingPages by viewModel.landingPagesState.collectAsStateWithLifecycle()
    val customerProfiles by viewModel.customerProfilesState.collectAsStateWithLifecycle()
    val personalizedContents by viewModel.personalizedContentState.collectAsStateWithLifecycle()

    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUiMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "SoloMarketer",
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 18.sp,
                            letterSpacing = (-0.2).sp
                        )
                    }
                },
                actions = {
                    val premium = settings?.isPremium == true
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (premium) Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFF59E0B),
                                        Color(0xFFD97706)
                                    )
                                )
                                else Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF64748B),
                                        Color(0xFF475569)
                                    )
                                )
                            )
                            .clickable { currentScreen = Screen.PricingPlans }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (premium) Icons.Default.WorkspacePremium else Icons.Default.Info,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (premium) "GROWTH PRO" else "FREE TIER",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen is Screen.Dashboard,
                    onClick = { currentScreen = Screen.Dashboard },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = currentScreen is Screen.EmailSequences,
                    onClick = { currentScreen = Screen.EmailSequences },
                    icon = { Icon(Icons.Default.Email, contentDescription = "Emails") },
                    label = { Text("Emails", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_emails")
                )
                NavigationBarItem(
                    selected = currentScreen is Screen.SocialScheduler,
                    onClick = { currentScreen = Screen.SocialScheduler },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = "Socials") },
                    label = { Text("Socials", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_socials")
                )
                NavigationBarItem(
                    selected = currentScreen is Screen.LandingPageBuilder,
                    onClick = { currentScreen = Screen.LandingPageBuilder },
                    icon = { Icon(Icons.Default.Web, contentDescription = "Landing Pages") },
                    label = { Text("Pages", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_pages")
                )
                NavigationBarItem(
                    selected = currentScreen is Screen.PersonalizationStudio,
                    onClick = { currentScreen = Screen.PersonalizationStudio },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Personalization") },
                    label = { Text("AI Tailor", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_personalization")
                )
                NavigationBarItem(
                    selected = currentScreen is Screen.PricingPlans,
                    onClick = { currentScreen = Screen.PricingPlans },
                    icon = { Icon(Icons.Default.MonetizationOn, contentDescription = "Pricing") },
                    label = { Text("Plans", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("nav_plans")
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                Screen.Dashboard -> DashboardScreen(
                    viewModel = viewModel,
                    settings = settings ?: AppSettings(),
                    emailSequences = emailSequences,
                    socialPosts = socialPosts,
                    landingPages = landingPages,
                    onNavigateToPlans = { currentScreen = Screen.PricingPlans }
                )
                Screen.EmailSequences -> EmailSequencesScreen(
                    viewModel = viewModel,
                    emailSequences = emailSequences
                )
                Screen.SocialScheduler -> SocialSchedulerScreen(
                    viewModel = viewModel,
                    socialPosts = socialPosts
                )
                Screen.LandingPageBuilder -> LandingPageBuilderScreen(
                    viewModel = viewModel,
                    landingPages = landingPages
                )
                Screen.PersonalizationStudio -> PersonalizationStudioScreen(
                    viewModel = viewModel,
                    customerProfiles = customerProfiles,
                    personalizedContents = personalizedContents,
                    emailSequences = emailSequences,
                    landingPages = landingPages
                )
                Screen.PricingPlans -> PricingPlansScreen(
                    viewModel = viewModel,
                    settings = settings ?: AppSettings()
                )
            }

            if (isGenerating) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "AI Copywriter is drafting...",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Using Gemini 3.5-Flash model to generate conversion-focused marketing copy.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(
    viewModel: SoloMarketerViewModel,
    settings: AppSettings,
    emailSequences: List<EmailSequence>,
    socialPosts: List<SocialPost>,
    landingPages: List<LandingPage>,
    onNavigateToPlans: () -> Unit
) {
    var isEditingProfile by remember { mutableStateOf(false) }
    var businessNameInput by remember { mutableStateOf(settings.businessName) }
    var businessDescInput by remember { mutableStateOf(settings.businessDescription) }

    LaunchedEffect(settings) {
        businessNameInput = settings.businessName
        businessDescInput = settings.businessDescription
    }

    val totalLandingViews = landingPages.sumOf { it.views }
    val totalLandingConversions = landingPages.sumOf { it.conversions }
    val emailConversions = emailSequences.sumOf { it.conversionCount }
    val totalConversions = totalLandingConversions + emailConversions

    val conversionRatePercent = if (totalLandingViews > 0) {
        (totalLandingConversions.toFloat() / totalLandingViews.toFloat() * 100f)
    } else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                val annotatedString = androidx.compose.ui.text.buildAnnotatedString {
                    append("The ")
                    pushStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic))
                    append("Founders")
                    pop()
                    append("\nGrowth Loop.")
                }
                Text(
                    text = annotatedString,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 34.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "ALL-IN-ONE AUTOMATION • $19/MO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_hero_1783937222875),
                    contentDescription = "Marketing Automation Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Growth Command Center",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Simultaneous automated emails, social content & web landing pages",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Configure Your Business Profile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = {
                                if (isEditingProfile) {
                                    viewModel.updateBusinessProfile(businessNameInput, businessDescInput)
                                }
                                isEditingProfile = !isEditingProfile
                            },
                            modifier = Modifier.testTag("edit_profile_btn")
                        ) {
                            Icon(
                                imageVector = if (isEditingProfile) Icons.Default.Check else Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isEditingProfile) {
                        OutlinedTextField(
                            value = businessNameInput,
                            onValueChange = { businessNameInput = it },
                            label = { Text("Venture Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("business_name_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = businessDescInput,
                            onValueChange = { businessDescInput = it },
                            label = { Text("What your business does (SaaS, product, etc.)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("business_desc_input"),
                            minLines = 3,
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 Enter descriptive terms. Our AI copywriter will reference this to generate tailored scripts.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    } else {
                        val isConfigured = settings.businessName.isNotEmpty()
                        Column {
                            Text(
                                text = if (isConfigured) settings.businessName else "No Venture Name Configured",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isConfigured) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isConfigured) settings.businessDescription else "Click Edit to define your product. This feeds directly into the AI copy generator to write laser-focused email campaigns and social posts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isConfigured) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Conversion Analytics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "$totalLandingViews",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Landing Page Views",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Default.GolfCourse,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "$totalConversions",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Total Leads Captured",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoGraph,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = String.format("%.1f%%", conversionRatePercent),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Conversion Rate",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Current Asset Counts",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${emailSequences.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("Sequences", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${socialPosts.filter { it.status == "Scheduled" }.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("Scheduled Posts", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${landingPages.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("Landing Pages", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }

        if (!settings.isPremium) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .clickable { onNavigateToPlans() }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Unlock Unlimited Campaigns",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Get unlimited emails, post scheduler, landing pages, and full AI copywriting for just $19/mo.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. EMAIL SEQUENCES SCREEN
// ==========================================
@Composable
fun EmailSequencesScreen(
    viewModel: SoloMarketerViewModel,
    emailSequences: List<EmailSequence>
) {
    var isCreatingNew by remember { mutableStateOf(false) }

    var campaignName by remember { mutableStateOf("") }
    var objective by remember { mutableStateOf("Welcome Series") }
    var targetAudience by remember { mutableStateOf("") }
    var stepCount by remember { mutableStateOf(3) }
    var stepsDraft by remember { mutableStateOf<List<EmailStep>>(emptyList()) }

    var selectedSequenceForDetails by remember { mutableStateOf<EmailSequence?>(null) }

    if (isCreatingNew) {
        Dialog(
            onDismissRequest = { isCreatingNew = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                topBar = {
                    OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = { Text("New AI Email Sequence", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { isCreatingNew = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = campaignName,
                            onValueChange = { campaignName = it },
                            label = { Text("Campaign Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("campaign_name_input")
                        )
                    }

                    item {
                        Text("Campaign Objective", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        val objectives = listOf("Welcome Series", "Trial Conversion", "Win-Back Promo", "Feature Launch")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(objectives) { obj ->
                                FilterChip(
                                    selected = objective == obj,
                                    onClick = { objective = obj },
                                    label = { Text(obj) }
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = targetAudience,
                            onValueChange = { targetAudience = it },
                            label = { Text("Target Audience (e.g., developers, busy moms, CFOs)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("audience_input")
                        )
                    }

                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Email Steps Count", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("$stepCount steps", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = stepCount.toFloat(),
                                onValueChange = { stepCount = it.toInt() },
                                valueRange = 1f..5f,
                                steps = 3
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                viewModel.generateEmailSequenceWithAI(campaignName, objective, targetAudience, stepCount) { steps ->
                                    stepsDraft = steps
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_email_ai_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                Text("Generate Email Copy with AI")
                            }
                        }
                    }

                    if (stepsDraft.isNotEmpty()) {
                        item {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Generated Copy Draft Review",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        items(stepsDraft.size) { index ->
                            val step = stepsDraft[index]
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Email #${index + 1} (Day Delay: ${step.dayDelay})",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 14.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = step.subject,
                                        onValueChange = { newSub ->
                                            stepsDraft = stepsDraft.toMutableList().apply {
                                                this[index] = this[index].copy(subject = newSub)
                                            }
                                        },
                                        label = { Text("Subject Line") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = step.content,
                                        onValueChange = { newContent ->
                                            stepsDraft = stepsDraft.toMutableList().apply {
                                                this[index] = this[index].copy(content = newContent)
                                            }
                                        },
                                        label = { Text("Email Copy Content") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 4,
                                        maxLines = 8
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { isCreatingNew = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Discard")
                                }
                                Button(
                                    onClick = {
                                        if (campaignName.isNotEmpty()) {
                                            viewModel.createEmailSequence(
                                                name = campaignName,
                                                objective = objective,
                                                targetAudience = targetAudience,
                                                steps = stepsDraft,
                                                isDraft = false
                                            )
                                            isCreatingNew = false
                                            campaignName = ""
                                            targetAudience = ""
                                            stepsDraft = emptyList()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .testTag("save_email_seq_btn")
                                ) {
                                    Text("Publish Sequence")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedSequenceForDetails != null) {
        val seq = selectedSequenceForDetails!!
        val steps = MoshiHelper.deserializeEmailSteps(seq.stepsJson)

        Dialog(
            onDismissRequest = { selectedSequenceForDetails = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                topBar = {
                    OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            Column {
                                Text(seq.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(seq.status, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { selectedSequenceForDetails = null }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Campaign Metrics", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${seq.sentCount}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                        Text("Sent", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${seq.openCount}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                        Text("Opened", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${seq.clickCount}", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                        Text("Clicked", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${seq.conversionCount}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.secondary)
                                        Text("Converts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val extraSent = (20..50).random()
                                            val extraOpened = (extraSent * 0.7f).toInt()
                                            val extraClicked = (extraOpened * 0.3f).toInt()
                                            val extraConverts = (extraClicked * 0.2f).toInt()

                                            val updated = seq.copy(
                                                sentCount = seq.sentCount + extraSent,
                                                openCount = seq.openCount + extraOpened,
                                                clickCount = seq.clickCount + extraClicked,
                                                conversionCount = seq.conversionCount + extraConverts
                                            )
                                            viewModel.updateSequenceStatus(updated, seq.status)
                                            selectedSequenceForDetails = updated
                                        },
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Simulate Run")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            viewModel.deleteSequence(seq.id)
                                            selectedSequenceForDetails = null
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Delete")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("Sequence Steps Flow", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }

                    items(steps.size) { index ->
                        val step = steps[index]
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Day Delay: ${step.dayDelay} Days",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Subject: ${step.subject}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    step.content,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (emailSequences.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MarkEmailRead,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No Email Sequences Yet",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Create your first marketing sequence. Use our AI assistant to write eye-catching welcome copy sequences in seconds.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { isCreatingNew = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Draft Campaign")
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "My Automated Email Sequences",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { isCreatingNew = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Campaign", fontSize = 12.sp)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(emailSequences) { seq ->
                        val stepCountLocal = MoshiHelper.deserializeEmailSteps(seq.stepsJson).size
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSequenceForDetails = seq },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            seq.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            "Objective: ${seq.objective}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (seq.status == "Active") MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = seq.status,
                                            color = if (seq.status == "Active") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "$stepCountLocal email steps",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${seq.sentCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${seq.conversionCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. SOCIAL MEDIA SCHEDULER SCREEN
// ==========================================
@Composable
fun SocialSchedulerScreen(
    viewModel: SoloMarketerViewModel,
    socialPosts: List<SocialPost>
) {
    var platformSelected by remember { mutableStateOf("Twitter") }
    var postContent by remember { mutableStateOf("") }
    var topicInput by remember { mutableStateOf("") }
    var toneSelected by remember { mutableStateOf("Professional") }
    var scheduleTime by remember { mutableStateOf("Tomorrow, 10:00 AM") }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Compose New Social Post",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("Twitter", "LinkedIn").forEach { plat ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { platformSelected = plat }
                                        .background(
                                            if (platformSelected == plat) MaterialTheme.colorScheme.primary
                                            else Color.Transparent
                                        )
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = plat,
                                        color = if (platformSelected == plat) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Text("AI Post Draft Generator", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = topicInput,
                                    onValueChange = { topicInput = it },
                                    placeholder = { Text("What do you want to post about? (e.g. building in public, launch, tip)") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("social_topic_input"),
                                    singleLine = true,
                                    textStyle = TextStyle(fontSize = 12.sp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val tones = listOf("Hype", "Professional", "Casual", "Insightful")
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(tones) { tone ->
                                            FilterChip(
                                                selected = toneSelected == tone,
                                                onClick = { toneSelected = tone },
                                                label = { Text(tone, fontSize = 10.sp) },
                                                modifier = Modifier.height(28.dp)
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.generateSocialPostWithAI(topicInput, platformSelected, toneSelected) { generated ->
                                                postContent = generated
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .height(32.dp)
                                            .testTag("gen_social_ai_btn")
                                    ) {
                                        Text("Write Copy", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = postContent,
                            onValueChange = { postContent = it },
                            label = { Text("Post Copy Content") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("social_content_input"),
                            minLines = 3,
                            maxLines = 6
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${postContent.length} chars" + if (platformSelected == "Twitter") " / 280 max" else "",
                                fontSize = 11.sp,
                                color = if (platformSelected == "Twitter" && postContent.length > 280) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )

                            var expandedTimeDropdown by remember { mutableStateOf(false) }
                            Box {
                                Text(
                                    text = "Delay: $scheduleTime ▾",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { expandedTimeDropdown = true }
                                        .padding(4.dp)
                                )
                                DropdownMenu(
                                    expanded = expandedTimeDropdown,
                                    onDismissRequest = { expandedTimeDropdown = false }
                                ) {
                                    val times = listOf("In 1 hour", "Tomorrow, 9:00 AM", "Tomorrow, 3:00 PM", "Next Monday, 10:00 AM")
                                    times.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t) },
                                            onClick = {
                                                scheduleTime = t
                                                expandedTimeDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                if (postContent.isNotEmpty()) {
                                    viewModel.scheduleSocialPost(platformSelected, postContent, scheduleTime)
                                    postContent = ""
                                    topicInput = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("schedule_post_btn")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Schedule Post To Queue")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Upcoming Queue & History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (socialPosts.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No queued or history posts found. Schedule a post above to get automated traffic started!",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(socialPosts) { post ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (post.platform == "Twitter") Color(0xFF1DA1F2) else Color(0xFF0A66C2)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = post.platform.take(1),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text(
                                        post.platform,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (post.status == "Scheduled") MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = post.status,
                                        color = if (post.status == "Scheduled") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                post.content,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (post.status == "Scheduled") "Scheduled for:" else "Published:",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    Text(
                                        post.scheduledTime,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (post.status == "Scheduled") {
                                        Button(
                                            onClick = { viewModel.publishSocialPostNow(post) },
                                            contentPadding = PaddingValues(horizontal = 12.dp),
                                            modifier = Modifier.height(30.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                        ) {
                                            Text("Post Now", fontSize = 11.sp)
                                        }
                                    } else {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.AdsClick, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${post.clicks} Clicks", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteSocialPost(post.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. LANDING PAGE BUILDER SCREEN
// ==========================================
@Composable
fun LandingPageBuilderScreen(
    viewModel: SoloMarketerViewModel,
    landingPages: List<LandingPage>
) {
    var isBuildingPage by remember { mutableStateOf(false) }

    var titleInput by remember { mutableStateOf("") }
    var slugInput by remember { mutableStateOf("") }
    var headlineInput by remember { mutableStateOf("") }
    var subheadlineInput by remember { mutableStateOf("") }
    var ctaTextInput by remember { mutableStateOf("Get Started Now") }
    var currentBenefitInput by remember { mutableStateOf("") }
    var benefitsList by remember { mutableStateOf<List<String>>(emptyList()) }

    var activeLandingPageForPreview by remember { mutableStateOf<LandingPage?>(null) }

    if (activeLandingPageForPreview != null) {
        val page = activeLandingPageForPreview!!
        val benefits = MoshiHelper.deserializeBenefits(page.benefitsJson)
        var mockEmailCapture by remember { mutableStateOf("") }

        Dialog(
            onDismissRequest = { activeLandingPageForPreview = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                topBar = {
                    OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = {
                            Column {
                                Text("Live Preview Emulator", fontWeight = FontWeight.Bold)
                                Text("slug: /p/${page.pageSlug}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { activeLandingPageForPreview = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(Color(0xFF0F172A))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFF1E293B))
                            .padding(16.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(20.dp))
                                    Text(page.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            item {
                                Text(
                                    text = page.headline,
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 28.sp,
                                    modifier = Modifier.padding(top = 16.dp)
                                )
                            }

                            item {
                                Text(
                                    text = page.subheadline,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 18.sp
                                )
                            }

                            items(benefits) { ben ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                    Text(ben, color = Color(0xFFE2E8F0), fontSize = 12.sp)
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF334155)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "Secure your early bird access",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )

                                        OutlinedTextField(
                                            value = mockEmailCapture,
                                            onValueChange = { mockEmailCapture = it },
                                            placeholder = { Text("Enter your email address", color = Color(0xFF94A3B8), fontSize = 12.sp) },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("lead_email_input"),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF6366F1),
                                                unfocusedBorderColor = Color(0xFF475569),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            ),
                                            textStyle = TextStyle(fontSize = 12.sp)
                                        )

                                        Button(
                                            onClick = {
                                                if (mockEmailCapture.isNotEmpty()) {
                                                    viewModel.recordLandingPageConversion(page)
                                                    mockEmailCapture = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("lead_cta_submit_btn")
                                        ) {
                                            Text(page.ctaText, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Simulate Lead Activity", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Input any email inside the emulator and click the CTA to record a live conversion.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            Button(
                                onClick = { viewModel.simulateTraffic(page) },
                                modifier = Modifier.testTag("simulate_traffic_btn")
                            ) {
                                Text("Mock 100 Views")
                            }
                        }
                    }
                }
            }
        }
    }

    if (isBuildingPage) {
        Dialog(
            onDismissRequest = { isBuildingPage = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                topBar = {
                    OptIn(ExperimentalMaterial3Api::class)
                    TopAppBar(
                        title = { Text("Build New Landing Page", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { isBuildingPage = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Internal Page Title") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("page_title_input")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = slugInput,
                            onValueChange = { slugInput = it },
                            label = { Text("URL Slug (e.g., 'billing-integration')") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("page_slug_input")
                        )
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("AI Copywriter Copilot", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Generate a high-conversion headline, subheadline, CTA, and outcome bullets based on your Profile.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        viewModel.generateLandingPageWithAI(titleInput) { h, s, c, b ->
                                            headlineInput = h
                                            subheadlineInput = s
                                            ctaTextInput = c
                                            benefitsList = b
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("generate_web_ai_btn")
                                ) {
                                    Text("Draft Landing Page with AI")
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = headlineInput,
                            onValueChange = { headlineInput = it },
                            label = { Text("Landing Page Headline") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("page_headline_input")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = subheadlineInput,
                            onValueChange = { subheadlineInput = it },
                            label = { Text("Subheadline") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("page_subheadline_input"),
                            minLines = 2,
                            maxLines = 4
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = ctaTextInput,
                            onValueChange = { ctaTextInput = it },
                            label = { Text("CTA Button Text") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("page_cta_input")
                        )
                    }

                    item {
                        Column {
                            Text("Core Benefit Bullets", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = currentBenefitInput,
                                    onValueChange = { currentBenefitInput = it },
                                    label = { Text("Benefit Description") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("benefit_input_field"),
                                    singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (currentBenefitInput.isNotEmpty()) {
                                            benefitsList = benefitsList + currentBenefitInput
                                            currentBenefitInput = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("add_benefit_btn")
                                ) {
                                    Text("Add")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            benefitsList.forEach { ben ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                        Text(ben, fontSize = 13.sp)
                                    }
                                    IconButton(
                                        onClick = { benefitsList = benefitsList.filter { it != ben } },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.RemoveCircle, contentDescription = "Remove", tint = Color.Red.copy(alpha = 0.8f))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { isBuildingPage = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    if (titleInput.isNotEmpty() && slugInput.isNotEmpty()) {
                                        viewModel.createLandingPage(
                                            title = titleInput,
                                            slug = slugInput,
                                            headline = headlineInput,
                                            subheadline = subheadlineInput,
                                            ctaText = ctaTextInput,
                                            benefits = benefitsList
                                        )
                                        isBuildingPage = false
                                        titleInput = ""
                                        slugInput = ""
                                        headlineInput = ""
                                        subheadlineInput = ""
                                        benefitsList = emptyList()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .testTag("publish_landing_page_btn")
                            ) {
                                Text("Publish Page Live")
                            }
                        }
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "My Live Landing Pages",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { isBuildingPage = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Build Page", fontSize = 12.sp)
            }
        }

        if (landingPages.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WebAsset,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "No Landing Pages Built",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Design responsive lead capture landing pages optimized with AI. Track views, clicks, and captured leads inside the emulator easily.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { isBuildingPage = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Build Page Now")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(landingPages) { page ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        page.title,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "/p/${page.pageSlug}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = { activeLandingPageForPreview = page },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = "Preview", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteLandingPage(page.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                page.headline,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                page.subheadline,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column {
                                        Text("Page Views", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text("${page.views}", fontWeight = FontWeight.Bold)
                                    }
                                    Column {
                                        Text("Conversions", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text("${page.conversions}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Column {
                                        val convRate = if (page.views > 0) (page.conversions.toFloat() / page.views.toFloat() * 100f) else 0f
                                        Text("Conv. Rate", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                        Text(String.format("%.1f%%", convRate), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }

                                Button(
                                    onClick = { viewModel.simulateTraffic(page) },
                                    modifier = Modifier.height(30.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Text("Simulate Traffic", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. PRICING PLANS SCREEN
// ==========================================
@Composable
fun PricingPlansScreen(
    viewModel: SoloMarketerViewModel,
    settings: AppSettings
) {
    val premium = settings.isPremium
    val context = LocalContext.current
    val stripeLoading by viewModel.stripeLoading.collectAsStateWithLifecycle()
    var showStripeConfigDialog by remember { mutableStateOf(false) }

    val paymentSheet = rememberPaymentSheet { paymentResult ->
        when (paymentResult) {
            is PaymentSheetResult.Completed -> {
                viewModel.activatePremiumSubscription()
            }
            is PaymentSheetResult.Canceled -> {
                android.widget.Toast.makeText(context, "Payment Canceled", android.widget.Toast.LENGTH_SHORT).show()
            }
            is PaymentSheetResult.Failed -> {
                val errorMsg = paymentResult.error.localizedMessage ?: "Payment failed"
                android.widget.Toast.makeText(context, errorMsg, android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val isStripeConfigured = BuildConfig.STRIPE_PUBLISHABLE_KEY.isNotEmpty() &&
            BuildConfig.STRIPE_PUBLISHABLE_KEY != "pk_test_placeholder_key" &&
            BuildConfig.STRIPE_SECRET_KEY.isNotEmpty() &&
            BuildConfig.STRIPE_SECRET_KEY != "sk_test_placeholder_key"

    if (showStripeConfigDialog) {
        AlertDialog(
            onDismissRequest = { showStripeConfigDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Payment,
                        contentDescription = "Stripe",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Stripe Setup & Mode", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "This application has Stripe Payments fully integrated using the Stripe Android SDK.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "To process live or test cards via the official Stripe PaymentSheet, add your API keys to the Secrets panel in AI Studio:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("1. Open Secrets panel in AI Studio", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text("2. Add STRIPE_PUBLISHABLE_KEY (pk_test_...)", fontSize = 11.sp)
                            Text("3. Add STRIPE_SECRET_KEY (sk_test_...)", fontSize = 11.sp)
                        }
                    }

                    Text(
                        "Alternatively, click below to simulate a successful payment and unlock the Solo Growth Plan.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStripeConfigDialog = false
                        viewModel.activatePremiumSubscription()
                    }
                ) {
                    Text("Simulate Payment")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStripeConfigDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Text(
                    "Transparent Pricing for Solo Builders",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "All-in-one suite. Upgrade or cancel with a single button tap.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "MOST POPULAR",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Solo Growth Plan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "$19",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 36.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "/month",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Designed exclusively for indie hackers, solo founders, and builders who want to launch, distribute, and convert without enterprise bloat.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(20.dp))

                    val features = listOf(
                        "Unlimited automated email sequences",
                        "Unlimited social media scheduled queue",
                        "Unlimited responsive landing pages",
                        "Full 1-click AI copywriter (Gemini)",
                        "Simulated analytics & conversion tracking",
                        "Premium Priority Founder Support"
                    )

                    features.forEach { feat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                feat,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (premium) {
                                viewModel.togglePremiumSubscription()
                            } else {
                                if (isStripeConfigured) {
                                    viewModel.initiateStripeCheckout(
                                        amountCents = 1900,
                                        onSuccess = { clientSecret ->
                                            try {
                                                paymentSheet.presentWithPaymentIntent(clientSecret)
                                            } catch (e: Exception) {
                                                android.widget.Toast.makeText(context, "Failed to present PaymentSheet: ${e.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
                                            }
                                        },
                                        onError = { error ->
                                            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_LONG).show()
                                        }
                                    )
                                } else {
                                    showStripeConfigDialog = true
                                }
                            }
                        },
                        enabled = !stripeLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("subscribe_plan_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (premium) Color.Red.copy(alpha = 0.8f) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (stripeLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = if (premium) "Cancel Subscription" else "Subscribe for $19/mo with Stripe",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Free Tier Limits",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val limits = listOf(
                        "Max 1 Email Sequence Campaign",
                        "Max 2 Scheduled Social Posts",
                        "Max 1 Published Landing Page",
                        "Standard AI Copy Generation"
                    )
                    limits.forEach { lim ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
                            Text(lim, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. AI PERSONALIZATION STUDIO SCREEN
// ==========================================
@Composable
fun PersonalizationStudioScreen(
    viewModel: SoloMarketerViewModel,
    customerProfiles: List<CustomerProfile>,
    personalizedContents: List<PersonalizedContent>,
    emailSequences: List<EmailSequence>,
    landingPages: List<LandingPage>
) {
    var activeTab by remember { mutableStateOf(0) } // 0: CRM, 1: Personalize, 2: Library
    var showAddProfileDialog by remember { mutableStateOf(false) }

    // Dialog state for viewing personalized details
    var selectedPersonalizedContent by remember { mutableStateOf<PersonalizedContent?>(null) }

    // Input fields for adding custom customer profiles
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var segmentInput by remember { mutableStateOf("SaaS Founder") }
    var pastPurchasesInput by remember { mutableStateOf("None") }
    var websiteBehaviorInput by remember { mutableStateOf("Visited pricing page") }
    var demographicsInput by remember { mutableStateOf("US, Age 30") }
    var notesInput by remember { mutableStateOf("") }

    // State for the "Tailor Copy" interactive generator
    var selectedProfileForTailoring by remember { mutableStateOf<CustomerProfile?>(null) }
    var tailoringContentType by remember { mutableStateOf("Email Sequence") } // "Email Sequence" or "Landing Page"
    var selectedEmailSequence by remember { mutableStateOf<EmailSequence?>(null) }
    var selectedLandingPage by remember { mutableStateOf<LandingPage?>(null) }

    // Auto-select defaults
    LaunchedEffect(customerProfiles) {
        if (selectedProfileForTailoring == null && customerProfiles.isNotEmpty()) {
            selectedProfileForTailoring = customerProfiles.firstOrNull()
        }
    }
    LaunchedEffect(emailSequences) {
        if (selectedEmailSequence == null && emailSequences.isNotEmpty()) {
            selectedEmailSequence = emailSequences.firstOrNull()
        }
    }
    LaunchedEffect(landingPages) {
        if (selectedLandingPage == null && landingPages.isNotEmpty()) {
            selectedLandingPage = landingPages.firstOrNull()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Hero Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "AI Personalization Studio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = (-0.5).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Analyze subscriber behavior & past purchases to dynamically tailor conversions.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // Sub Navigation Tabs
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Customer CRM", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("tab_crm")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Tailor Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("tab_tailor")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Library", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("tab_library")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content Area
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                0 -> {
                    // TAB 0: CUSTOMER CRM
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Available Customer Data (${customerProfiles.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Button(
                                onClick = { showAddProfileDialog = true },
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("add_profile_btn"),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("Add Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (customerProfiles.isEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("No customer profiles found.", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Create a profile or populate mock data to begin.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(customerProfiles) { profile ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(16.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = profile.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = profile.email,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = profile.segment,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            HorizontalDivider(modifier = Modifier.alpha(0.5f))
                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Demographics
                                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text("Demographics: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.width(95.dp))
                                                Text(profile.demographics, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                            }

                                            // Purchases
                                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text("Past Purchases: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.width(95.dp))
                                                Text(profile.pastPurchases, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                            }

                                            // Behavior
                                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 2.dp)) {
                                                Text("Website Path: ", fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.width(95.dp))
                                                Text(profile.websiteBehavior, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                            }

                                            if (profile.notes.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                                        .padding(8.dp)
                                                ) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                                        Text("Notes: ${profile.notes}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                IconButton(
                                                    onClick = { viewModel.deleteCustomerProfile(profile.id) },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: TAILOR COPY (AI PERSONALIZATION ENGINE)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 24.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "AI Dynamic Content Customization",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        // 1. Select Customer Target Profile
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("1. Select Customer Target", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                if (customerProfiles.isEmpty()) {
                                    Text("Please add a profile in the CRM tab first.", fontSize = 11.sp, color = Color.Red)
                                } else {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(customerProfiles) { profile ->
                                            val isSelected = selectedProfileForTailoring?.id == profile.id
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) MaterialTheme.colorScheme.primary
                                                        else Color.Transparent,
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { selectedProfileForTailoring = profile }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        if (isSelected) {
                                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                                        }
                                                        Text(profile.name, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                    }
                                                    Text(profile.segment, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Select Content Type to Personalize
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("2. Select Content Asset Type", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    listOf("Email Sequence", "Landing Page").forEach { type ->
                                        val isSelected = tailoringContentType == type
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) MaterialTheme.colorScheme.secondary
                                                    else Color.Transparent,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable { tailoringContentType = type }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(type, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // 3. Select Source Asset
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("3. Select Marketing Asset Source", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))

                                if (tailoringContentType == "Email Sequence") {
                                    if (emailSequences.isEmpty()) {
                                        Text("No Email Sequences available. Please create one first in the Emails tab.", fontSize = 11.sp, color = Color.Red)
                                    } else {
                                        emailSequences.forEach { seq ->
                                            val isSelected = selectedEmailSequence?.id == seq.id
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                                        else Color.Transparent
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { selectedEmailSequence = seq }
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(seq.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text("Objective: ${seq.objective}", fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                if (isSelected) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (landingPages.isEmpty()) {
                                        Text("No Landing Pages available. Please create one in the Web Builder tab.", fontSize = 11.sp, color = Color.Red)
                                    } else {
                                        landingPages.forEach { page ->
                                            val isSelected = selectedLandingPage?.id == page.id
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                                        else Color.Transparent
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { selectedLandingPage = page }
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(page.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text("Slug: /p/${page.pageSlug}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                if (isSelected) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Trigger Personalization Button
                        Button(
                            onClick = {
                                val targetProfile = selectedProfileForTailoring ?: return@Button
                                if (tailoringContentType == "Email Sequence") {
                                    val sourceSeq = selectedEmailSequence ?: return@Button
                                    viewModel.generatePersonalizedContentWithAI(
                                        profile = targetProfile,
                                        contentType = "Email Sequence",
                                        sourceId = sourceSeq.id,
                                        sourceTitle = sourceSeq.name,
                                        originalTitle = sourceSeq.name,
                                        originalBodyJson = sourceSeq.stepsJson,
                                        onSuccess = { activeTab = 2 }
                                    )
                                } else {
                                    val sourcePage = selectedLandingPage ?: return@Button
                                    viewModel.generatePersonalizedContentWithAI(
                                        profile = targetProfile,
                                        contentType = "Landing Page",
                                        sourceId = sourcePage.id,
                                        sourceTitle = sourcePage.title,
                                        originalTitle = sourcePage.headline,
                                        originalBodyJson = sourcePage.benefitsJson,
                                        onSuccess = { activeTab = 2 }
                                    )
                                }
                            },
                            enabled = selectedProfileForTailoring != null && 
                                    (if (tailoringContentType == "Email Sequence") selectedEmailSequence != null else selectedLandingPage != null),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_personalized_copy_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Generate Personalized Asset 🪄", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: PERSONALIZED LIBRARY
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "Your Personalized Copy Library (${personalizedContents.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (personalizedContents.isEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("No personalized copies generated yet.", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Go to the 'Tailor Copy' tab to create dynamic campaigns.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), textAlign = TextAlign.Center)
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(personalizedContents) { copyItem ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(16.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (copyItem.contentType == "Email Sequence") Icons.Default.Email else Icons.Default.Web,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = copyItem.contentType,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = "For: ${copyItem.customerName}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 15.sp,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = copyItem.customerEmail,
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "Source Asset: ${copyItem.sourceTitle}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = { selectedPersonalizedContent = copyItem },
                                                    modifier = Modifier
                                                        .height(36.dp)
                                                        .testTag("preview_personalized_btn"),
                                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(Icons.Default.RemoveRedEye, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Text("View Tailored Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                IconButton(
                                                    onClick = { viewModel.deletePersonalizedContent(copyItem.id) },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete Copy", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS ---

    // 1. ADD PROFILE DIALOG
    if (showAddProfileDialog) {
        Dialog(
            onDismissRequest = { showAddProfileDialog = false }
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Add Customer Profile",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Customer Name") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_field"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Customer Email") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_email_field"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = segmentInput,
                        onValueChange = { segmentInput = it },
                        label = { Text("Customer Segment (e.g. SaaS Founder)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = pastPurchasesInput,
                        onValueChange = { pastPurchasesInput = it },
                        label = { Text("Past Purchases") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = websiteBehaviorInput,
                        onValueChange = { websiteBehaviorInput = it },
                        label = { Text("Website Behavior") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = demographicsInput,
                        onValueChange = { demographicsInput = it },
                        label = { Text("Demographics") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Internal Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddProfileDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (nameInput.isNotEmpty() && emailInput.isNotEmpty()) {
                                    viewModel.createCustomerProfile(
                                        name = nameInput,
                                        email = emailInput,
                                        segment = segmentInput,
                                        pastPurchases = pastPurchasesInput,
                                        websiteBehavior = websiteBehaviorInput,
                                        demographics = demographicsInput,
                                        notes = notesInput
                                    )
                                    // Reset fields
                                    nameInput = ""
                                    emailInput = ""
                                    segmentInput = "SaaS Founder"
                                    pastPurchasesInput = "None"
                                    websiteBehaviorInput = "Visited pricing page"
                                    demographicsInput = "US, Age 30"
                                    notesInput = ""
                                    showAddProfileDialog = false
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("save_profile_submit_btn"),
                            enabled = nameInput.isNotEmpty() && emailInput.isNotEmpty()
                        ) {
                            Text("Save Profile")
                        }
                    }
                }
            }
        }
    }

    // 2. VIEW SIDE-BY-SIDE PERSONALIZED COPY DIALOG
    selectedPersonalizedContent?.let { contentItem ->
        var showActionSimulatedSuccess by remember { mutableStateOf(false) }

        Dialog(
            onDismissRequest = { selectedPersonalizedContent = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .padding(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = "Tailored for ${contentItem.customerName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Asset: ${contentItem.sourceTitle}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { selectedPersonalizedContent = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))

                    // Main Side-by-Side Content Area
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (contentItem.contentType == "Email Sequence") {
                            val personalizedSteps = MoshiHelper.deserializeEmailSteps(contentItem.personalizedBodyJson)

                            personalizedSteps.forEachIndexed { index, step ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                "EMAIL STEP ${index + 1} (Day ${step.dayDelay})",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Subject: ${step.subject}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = step.content,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        } else {
                            // Landing Page
                            val moshi = remember { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }
                            val adapter = remember { moshi.adapter(LandingPageResponseJson::class.java) }
                            val personalizedData = try {
                                adapter.fromJson(contentItem.personalizedBodyJson)
                            } catch (e: Exception) {
                                null
                            }

                            if (personalizedData != null) {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Personalized Headline:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(personalizedData.headline, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 21.sp)

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Personalized Subheadline:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(personalizedData.subheadline, fontSize = 12.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Action Button Label:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.secondary)
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(personalizedData.ctaText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text("Personalized Tailored Benefits:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        personalizedData.benefits.forEach { benefit ->
                                            Row(
                                                modifier = Modifier.padding(vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                                Text(benefit, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text("Error loading landing page copy structures.", color = Color.Red)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (showActionSimulatedSuccess) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(
                                    text = if (contentItem.contentType == "Email Sequence") {
                                        "Simulated outbox: Email campaign dispatched to ${contentItem.customerEmail}! 📩"
                                    } else {
                                        "Personalized dynamic web routing configuration is live! 🌐"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Dialog Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedPersonalizedContent = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back to Library")
                        }
                        Button(
                            onClick = { showActionSimulatedSuccess = true },
                            modifier = Modifier.weight(1.5f).testTag("action_simulation_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (contentItem.contentType == "Email Sequence") Icons.Default.Send else Icons.Default.CloudQueue,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (contentItem.contentType == "Email Sequence") "Simulate Campaign Send" else "Publish Dynamic Page",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

