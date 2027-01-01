package com.example.mirrormeai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
 import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.mirrormeai.data.BodyProfile
import com.example.mirrormeai.data.Product
import com.example.mirrormeai.data.WardrobeItem
import com.example.mirrormeai.presentation.MirrorMeUiState
import com.example.mirrormeai.presentation.MirrorMeViewModel
import com.example.mirrormeai.presentation.WardrobeFilter
import com.example.mirrormeai.ui.theme.MirrorMeAITheme
import dagger.hilt.android.AndroidEntryPoint

private val LuxuryBlack = Color(0xFF141414)
private val ChampagneGold = Color(0xFFC5A572)
private val WarmIvory = Color(0xFFF7F3EB)
private val PureWhite = Color.White
private val Ink = Color(0xFF211F1B)
private val MutedInk = Color(0xFF6E665A)
private val Line = Color(0xFFE5DED2)

private data class QuickAction(val label: String, val icon: ImageVector, val route: String)

private object Routes {
    const val onboarding = "onboarding"
    const val login = "login"
    const val register = "register"
    const val home = "home"
    const val twin = "twin"
    const val trial = "trial"
    const val eyewear = "eyewear"
    const val stylist = "stylist"
    const val wardrobe = "wardrobe"
    const val compare = "compare"
    const val shopping = "shopping"
    const val friends = "friends"
    const val profile = "profile"
    const val settings = "settings"
    const val privacy = "privacy"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MirrorMeViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MirrorMeAITheme { MirrorMeApp(viewModel) } }
    }
}

@Composable
private fun MirrorMeApp(viewModel: MirrorMeViewModel) {
    val navController = rememberNavController()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val route = navController.currentBackStackEntryAsState().value?.destination?.route
    val primary = setOf(Routes.home, Routes.trial, Routes.stylist, Routes.wardrobe, Routes.profile)
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600
    val navigate: (String) -> Unit = { destination ->
        navController.navigate(destination) {
            popUpTo(Routes.home) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    Scaffold(
        containerColor = WarmIvory,
        bottomBar = {
            if (!isWideScreen && route in primary) MirrorMeBottomBar(route ?: Routes.home, navigate)
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            if (isWideScreen && route in primary) MirrorMeNavigationRail(route ?: Routes.home, navigate)
            NavHost(navController, Routes.onboarding, Modifier.weight(1f)) {
                composable(Routes.onboarding) { Onboarding { navController.navigate(Routes.login) { popUpTo(Routes.onboarding) { inclusive = true } } } }
                composable(Routes.login) { Auth(false, { navController.navigate(Routes.home) { popUpTo(Routes.login) { inclusive = true } } }, { navController.navigate(Routes.register) }) }
                composable(Routes.register) { Auth(true, { navController.navigate(Routes.home) { popUpTo(Routes.register) { inclusive = true } } }, { navController.popBackStack() }) }
                composable(Routes.home) { Home(state) { navController.navigate(it) } }
                composable(Routes.twin) { Twin(state, viewModel, navController) }
                composable(Routes.trial) { TrialRoom(state, viewModel, navController) }
                composable(Routes.eyewear) { Eyewear(navController) }
                composable(Routes.stylist) { Stylist(state, viewModel) }
                composable(Routes.wardrobe) { Wardrobe(state, viewModel, navController) }
                composable(Routes.compare) { Compare(navController) }
                composable(Routes.shopping) { Shopping(state, viewModel, navController) }
                composable(Routes.friends) { Friends(navController) }
                composable(Routes.profile) { Profile(navController, viewModel) }
                composable(Routes.settings) { Simple("Settings", navController, listOf("Language: English", "Notifications: On", "Approximate fit disclaimer: On")) }
                composable(Routes.privacy) { Privacy(navController, viewModel) }
            }
        }
    }
}


@Composable private fun Onboarding(onComplete: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val pages = listOf(
        "Discover your digital twin" to "One selfie and your words. Never a full-body photograph.",
        "Try before you buy" to "Explore outfits, eyewear and accessories with approximate fit.",
        "Find your signature style" to "Get thoughtful recommendations for the moments that matter."
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp), Arrangement.SpaceBetween) {
        Text("MIRRORME AI", color = LuxuryBlack, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Column(Modifier.padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(190.dp).background(LuxuryBlack, RoundedCornerShape(32.dp)), Alignment.Center) {
                Text((page + 1).toString() + "/3", color = ChampagneGold, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
            Text(pages[page].first, color = LuxuryBlack, fontSize = 27.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(pages[page].second, color = MutedInk, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PremiumButton({ if (page == 2) onComplete() else page++ }, if (page == 2) "Get started" else "Next")
            TextButton(onComplete, Modifier.fillMaxWidth()) { Text("Skip", color = MutedInk) }
        }
    }
}

@Composable private fun Auth(register: Boolean, success: () -> Unit, registerClick: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(24.dp), Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(20.dp))
        Text("MIRRORME AI", color = ChampagneGold, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text(if (register) "Create your account" else "Welcome back", color = LuxuryBlack, fontSize = 31.sp, fontWeight = FontWeight.Bold)
        Text("Your private personal style studio.", color = MutedInk, fontSize = 16.sp)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true)
        PremiumButton(success, if (register) "Create account" else "Log in")
        TextButton(success, Modifier.fillMaxWidth()) { Text("Continue as guest", color = LuxuryBlack) }
        if (!register) TextButton(registerClick, Modifier.fillMaxWidth()) { Text("Create a new account", color = ChampagneGold) }
    }
}

@Composable private fun Home(state: MirrorMeUiState, open: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Text("Good evening,", color = MutedInk, fontSize = 14.sp)
            Text("Your style, reflected.", color = LuxuryBlack, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("MIRRORME AI", color = ChampagneGold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }
        item { TwinHero(state.twin != null) { open(Routes.twin) } }
        item { SectionHeader("Explore the studio", "Four ways to style your day") }
        item {
            val actions = listOf(
                QuickAction("Try-On", Icons.Filled.ShoppingBag, Routes.trial),
                QuickAction("Eyewear", Icons.Filled.CameraAlt, Routes.eyewear),
                QuickAction("Scan item", Icons.Filled.PhotoLibrary, Routes.shopping),
                QuickAction("AI Stylist", Icons.Filled.AutoAwesome, Routes.stylist)
            )
            LazyVerticalGrid(GridCells.Adaptive(145.dp), Modifier.fillMaxWidth().height(180.dp), userScrollEnabled = false, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(actions) { action -> ActionCard(action.label, action.icon, action.route) { open(action.route) } }
            }
        }
        item { SectionHeader("Recommended for you", "Demo edits · personalized results arrive with AI") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listOf(
                    Product("demo-1", "Ivory tailored shirt", "Formal", "₹2,499", "Ivory"),
                    Product("demo-2", "Black relaxed blazer", "Formal", "₹4,999", "Black"),
                    Product("demo-3", "Champagne silk kurta", "Ethnic", "₹3,299", "Champagne")
                )) { ProductCard(it, false) {} }
            }
        }
        if (state.wardrobe.isNotEmpty()) {
            item { SectionHeader("Recent saved looks", "From your wardrobe") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.wardrobe.take(5), key = { it.id }) { WardrobeGridCard(it, {}, {}) }
                }
            }
        }
        item { NoticeCard("Demo imagery and recommendations are clearly labeled. No full-body photo is required.") }
    }
}

@Composable private fun TwinHero(hasTwin: Boolean, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().clickable(onClick = onClick), color = LuxuryBlack, shape = RoundedCornerShape(22.dp)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            FashionIllustration(Modifier.size(118.dp), "DEMO")
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("THE MIRROR EDIT", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text(if (hasTwin) "Your twin is ready for a new look." else "Build your digital twin from one selfie and your words.", color = PureWhite, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Approximate proportions · private by design", color = PureWhite.copy(.68f), fontSize = 12.sp)
                PremiumButton(onClick, if (hasTwin) "Customize my twin" else "Create my twin", Modifier.height(42.dp))
            }
        }
    }
}

@Composable private fun ActionCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, route: String, onClick: () -> Unit) {
    Surface(Modifier.fillMaxSize().clickable(onClick = onClick), color = PureWhite, shape = RoundedCornerShape(16.dp), tonalElevation = 1.dp) {
        Column(Modifier.padding(14.dp), Arrangement.SpaceBetween) {
            Icon(icon, label, tint = ChampagneGold, modifier = Modifier.size(28.dp))
            Text(label, color = LuxuryBlack, fontWeight = FontWeight.Bold)
            Text(if (route == Routes.trial) "Style a piece" else if (route == Routes.eyewear) "Frame the look" else if (route == Routes.shopping) "Use a photo" else "Find your edit", color = MutedInk, fontSize = 12.sp)
        }
    }
}

@Composable private fun Twin(state: MirrorMeUiState, viewModel: MirrorMeViewModel, nav: NavHostController) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    var description by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("170") }
    var weight by rememberSaveable { mutableStateOf("65") }
    var shape by rememberSaveable { mutableStateOf("Balanced") }
    var tone by rememberSaveable { mutableStateOf("Warm") }
    var hair by rememberSaveable { mutableStateOf("Natural") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> viewModel.setSelfie(uri?.toString()) }
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { description = it }
    }
    fun saveProfile() { viewModel.updateProfile(BodyProfile(height.toIntOrNull()?.coerceIn(140, 220) ?: 170, weight.toIntOrNull()?.coerceIn(35, 180) ?: 65, shape, hair, tone)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp), Arrangement.spacedBy(14.dp)) {
        SecondaryHeader("Create your digital twin") { nav.popBackStack() }
        Text("Step " + step + " of 3", color = ChampagneGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        when (step) {
            1 -> {
                Text("One selfie. No full-body photo.", color = LuxuryBlack, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("The selfie is optional for this demo and never used to infer body proportions.", color = MutedInk, fontSize = 15.sp)
                PremiumButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, "Choose selfie")
                OutlinedButton({ step = 2 }, Modifier.fillMaxWidth().height(52.dp)) { Text("Continue with demo face") }
                if (state.selfieUri != null) NoticeCard("Selfie selected. Full-body photography is never required.")
            }
            2 -> {
                Text("Describe your proportions", color = LuxuryBlack, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Use text or voice to describe your body. Values remain editable.", color = MutedInk, fontSize = 15.sp)
                OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth().heightIn(min = 120.dp), label = { Text("Body and style description") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({
                        speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                        })
                    }, Modifier.weight(1f).height(52.dp)) { Text("Voice input") }
                    OutlinedButton({ description = "Balanced proportions, natural hairstyle, warm skin tone"; step = 3 }, Modifier.weight(1f).height(52.dp)) { Text("Use demo") }
                }
                PremiumButton({ step = 3 }, "Continue")
            }
            else -> {
                val profile = BodyProfile(height.toIntOrNull()?.coerceIn(140, 220) ?: 170, weight.toIntOrNull()?.coerceIn(35, 180) ?: 65, shape, hair, tone)
                Text("Customize your twin", color = LuxuryBlack, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                TwinPreview(profile)
                OutlinedTextField(height, { height = it; saveProfile() }, Modifier.fillMaxWidth(), label = { Text("Height (cm)") }, singleLine = true)
                OutlinedTextField(weight, { weight = it; saveProfile() }, Modifier.fillMaxWidth(), label = { Text("Weight (kg)") }, singleLine = true)
                Text("Body shape", color = LuxuryBlack, fontWeight = FontWeight.Bold); ChoiceChips(listOf("Balanced", "Athletic", "Curvy", "Relaxed"), shape) { shape = it; saveProfile() }
                Text("Skin tone", color = LuxuryBlack, fontWeight = FontWeight.Bold); ChoiceChips(listOf("Warm", "Neutral", "Cool"), tone) { tone = it; saveProfile() }
                Text("Hairstyle", color = LuxuryBlack, fontWeight = FontWeight.Bold); ChoiceChips(listOf("Natural", "Short", "Long", "Textured"), hair) { hair = it; saveProfile() }
                NoticeCard("Fit guide: " + profile.heightCm + " cm · " + profile.weightKg + " kg · " + profile.bodyShape + " · " + profile.skinTone + " tone")
                PremiumButton({ saveProfile(); viewModel.generateTwin() }, if (state.isLoading) "Generating..." else "Save this twin")
                state.twin?.let { NoticeCard("Twin saved locally. This is an editable approximation, not a medical or measurement scan.") }
            }
        }
    }
}

@Composable private fun TwinPreview(profile: BodyProfile) {
    Surface(Modifier.fillMaxWidth().height(250.dp), color = LuxuryBlack, shape = RoundedCornerShape(18.dp)) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Canvas(Modifier.size(160.dp)) {
                val cx = size.width / 2f
                drawCircle(Color(0xFFD09A78), size.width * .13f, Offset(cx, size.height * .18f))
                drawRoundRect(brush = Brush.horizontalGradient(listOf(Color(0xFF6B5144), Color(0xFFD8B08C), Color(0xFF5A4438))), topLeft = Offset(cx - size.width * .26f, size.height * .32f), size = Size(size.width * .52f, size.height * .34f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(24f, 24f))
                drawLine(Color(0xFF453A32), Offset(cx - 24f, size.height * .64f), Offset(cx - 34f, size.height * .94f), 14f, StrokeCap.Round)
                drawLine(Color(0xFF453A32), Offset(cx + 24f, size.height * .64f), Offset(cx + 34f, size.height * .94f), 14f, StrokeCap.Round)
            }
            Text("EDITABLE TWIN · " + profile.bodyShape, Modifier.align(Alignment.BottomCenter).padding(14.dp), color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun TrialRoom(state: MirrorMeUiState, viewModel: MirrorMeViewModel, nav: NavHostController) {
    var category by rememberSaveable { mutableStateOf("Clothes") }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val products = listOf(
        Product("p1", "Ivory tailored shirt", "Clothes", "₹2,499", "Ivory"),
        Product("p2", "Black relaxed blazer", "Clothes", "₹4,999", "Black"),
        Product("p3", "Champagne silk kurta", "Clothes", "₹3,299", "Champagne"),
        Product("p4", "Round gold frame", "Glasses", "₹1,999", "Gold"),
        Product("p5", "Structured leather belt", "Accessories", "₹1,299", "Black")
    )
    val visible = products.filter { it.category == category }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { viewModel.importProduct(it.toString()) } }
    val selected = visible.firstOrNull { it.id == selectedId }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp), Arrangement.spacedBy(14.dp)) {
        TopLevelHeader("Virtual trial room", "Style, compare and save") { nav.navigate(Routes.twin) }
        TrialPreview(hasTwin = state.twin != null, product = selected)
        Text("Shop the edit", color = LuxuryBlack, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        ChoiceChips(listOf("Clothes", "Glasses", "Accessories"), category) { category = it; selectedId = null }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) { items(visible, key = { it.id }) { ProductCard(it, it.id == selectedId) { selectedId = it.id } } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, Modifier.weight(1f).height(52.dp)) { Icon(Icons.Filled.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text("Import item") }
            OutlinedButton({ nav.navigate(Routes.compare) }, Modifier.weight(1f).height(52.dp)) { Text("Compare looks") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PremiumButton({ if (selected != null && state.twin != null) viewModel.saveProduct(selected) }, "Save look", Modifier.weight(1f).height(52.dp), enabled = selected != null && state.twin != null)
            ShareButton("Share preview", Modifier.weight(1f).height(52.dp))
        }
        NoticeCard("Simulated try-on preview. Smart Shopping and Outfit Battle now live inside this trial-room workflow.")
    }
}

@Composable private fun TrialPreview(hasTwin: Boolean, product: Product?) {
    Surface(Modifier.fillMaxWidth().height(280.dp), color = LuxuryBlack, shape = RoundedCornerShape(22.dp)) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            if (!hasTwin) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CREATE YOUR TWIN FIRST", color = ChampagneGold, fontWeight = FontWeight.Bold)
                    Text("A selfie plus voice or text description is enough.", color = PureWhite.copy(.75f), textAlign = TextAlign.Center)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FashionIllustration(Modifier.size(160.dp), "DEMO")
                    Text(if (product == null) "Choose a piece to preview" else product.name, color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Approximate simulation · not a generated AI result", color = ChampagneGold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable private fun Eyewear(nav: NavHostController) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp), Arrangement.spacedBy(14.dp)) {
        SecondaryHeader("Eyewear studio") { nav.popBackStack() }
        Text("Camera preview is available where permission is granted. Face tracking is not implemented in this demo.", color = MutedInk, fontSize = 14.sp)
        if (!granted) PremiumButton({ request.launch(Manifest.permission.CAMERA) }, "Enable camera")
        DemoAvatar()
        ChoiceChips(listOf("Round", "Classic", "Sunglasses"), null)
        ChoiceChips(listOf("Gold", "Black", "Tortoise"), null)
        NoticeCard("Use the demo avatar fallback when camera or face tracking is unavailable.")
    }
}

@Composable private fun Stylist(state: MirrorMeUiState, viewModel: MirrorMeViewModel) {
    var input by rememberSaveable { mutableStateOf("") }
    var occasion by rememberSaveable { mutableStateOf("Casual") }
    var budget by rememberSaveable { mutableStateOf("₹5,000") }
    Scaffold(containerColor = WarmIvory, topBar = { TopLevelHeader("AI personal stylist", "A conversation for your next look") {} }, bottomBar = {
        Row(Modifier.fillMaxWidth().background(WarmIvory).imePadding().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(input, { input = it }, Modifier.weight(1f), label = { Text("Ask for a look") }, singleLine = true)
            IconButton({ viewModel.sendStylist(input, occasion, budget); input = "" }, Modifier.size(52.dp).semantics { contentDescription = "Send style question" }) { Icon(Icons.Filled.AutoAwesome, "Send", tint = ChampagneGold) }
        }
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp), contentPadding = PaddingValues(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { NoticeCard("Rule-based demo recommendations. Connect StylistRepository for real AI.") }
            item { Text("What are you dressing for?", color = LuxuryBlack, fontWeight = FontWeight.Bold) }
            item { ChoiceChips(listOf("Casual", "Interview", "Wedding", "Travel"), occasion) { occasion = it } }
            item { Text("Budget", color = LuxuryBlack, fontWeight = FontWeight.Bold) }
            item { ChoiceChips(listOf("₹2,000", "₹5,000", "₹10,000+"), budget) { budget = it } }
            item { WelcomeCard() }
            items(state.stylistMessages) { message -> MessageBubble(message.fromUser, message.text) }
            item { RecommendationCard { viewModel.sendStylist("Try this look", occasion, budget) } }
        }
    }
}

@Composable private fun WelcomeCard() {
    Surface(Modifier.fillMaxWidth(), color = PureWhite, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Hello, I’m your style editor.", color = LuxuryBlack, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text("Tell me the occasion, mood or piece you want to build around.", color = MutedInk)
        }
    }
}

@Composable private fun MessageBubble(fromUser: Boolean, text: String) {
    Surface(Modifier.fillMaxWidth(), color = if (fromUser) ChampagneGold.copy(.25f) else PureWhite, shape = RoundedCornerShape(16.dp)) {
        Text(text, Modifier.padding(15.dp), color = Ink)
    }
}

@Composable private fun RecommendationCard(onTry: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = LuxuryBlack, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("DEMO LOOK · CITY MINIMAL", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Ivory shirt · black trousers · gold frame", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("A polished edit for a smart-casual occasion.", color = PureWhite.copy(.72f), fontSize = 13.sp)
            Button(onTry, colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = LuxuryBlack)) { Text("Try this look") }
        }
    }
}

@Composable private fun Wardrobe(state: MirrorMeUiState, viewModel: MirrorMeViewModel, nav: NavHostController) {
    val wardrobe = state.wardrobe
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }
    val categories = wardrobe.map { it.category }.distinct().sorted()
    val results = wardrobe.filter(WardrobeFilter(query, category, null, favoritesOnly)::matches)
    val rows = results.chunked(2)
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Digital wardrobe", color = LuxuryBlack, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text(wardrobe.size.toString() + " saved items · " + wardrobe.count { it.favorite } + " favorites", color = MutedInk, fontSize = 13.sp)
            }
            var menu by remember { mutableStateOf(false) }
            Box {
                IconButton({ menu = true }) { Text("⋮", color = LuxuryBlack, fontSize = 28.sp) }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem({ Text("Clear wardrobe") }, { menu = false; showClear = true }, enabled = wardrobe.isNotEmpty())
                }
            }
        }
        LazyColumn(Modifier.fillMaxSize().imePadding(), contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search wardrobe") }, singleLine = true) }
            item { ChoiceChips(listOf("All") + categories, category ?: "All") { category = if (it == "All") null else it } }
            item { FilterChip(favoritesOnly, { favoritesOnly = !favoritesOnly }, { Text("★ Favorites") }) }
            if (results.isEmpty()) item { EmptyStateCard(if (wardrobe.isEmpty()) "Your wardrobe is ready for its first look." else "No matching pieces. Try another filter.") }
            items(rows) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { WardrobeGridCard(it, { viewModel.toggleFavorite(it.id) }, { viewModel.deleteItem(it) }, Modifier.weight(1f)) }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    if (showClear) AlertDialog(
        onDismissRequest = { showClear = false },
        title = { Text("Clear wardrobe?") },
        text = { Text("This removes saved wardrobe items from local storage. This action cannot be undone.") },
        confirmButton = { TextButton({ showClear = false; viewModel.clearWardrobe() }) { Text("Clear", color = Color.Red) } },
        dismissButton = { TextButton({ showClear = false }) { Text("Cancel") } }
    )
}

@Composable private fun Compare(nav: NavHostController) {
    var selected by rememberSaveable { mutableStateOf("A") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(14.dp)) {
        SecondaryHeader("Outfit comparison") { nav.popBackStack() }
        Text("Which look feels more you?", color = LuxuryBlack, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ComparisonCard("LOOK A", "Ivory edit", "₹2,499", selected == "A", Modifier.weight(1f)) { selected = "A" }
            ComparisonCard("LOOK B", "Black edit", "₹3,999", selected == "B", Modifier.weight(1f)) { selected = "B" }
        }
        NoticeCard("Simulated comparison vote: Look A 62% · Look B 38%")
        ShareButton("Share comparison")
    }
}

@Composable private fun Shopping(state: MirrorMeUiState, viewModel: MirrorMeViewModel, nav: NavHostController) {
    var input by rememberSaveable { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let { viewModel.importProduct(it.toString()) } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(20.dp), Arrangement.spacedBy(12.dp)) {
        SecondaryHeader("Smart shopping") { nav.popBackStack() }
        Text("Import a product into your trial-room edit.", color = LuxuryBlack, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        NoticeCard("Mock importer. No live retailer API is connected.")
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Product URL or description") })
        PremiumButton({ viewModel.importProduct(input) }, "Import mock product")
        OutlinedButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, Modifier.fillMaxWidth().height(52.dp)) { Icon(Icons.Filled.PhotoLibrary, null); Spacer(Modifier.width(8.dp)); Text("Upload garment photo") }
        state.importedProduct?.let { ProductCard(it, true) { viewModel.saveProduct(it) } }
    }
}

@Composable private fun Friends(nav: NavHostController) {
    Column(Modifier.fillMaxSize().padding(20.dp), Arrangement.spacedBy(14.dp)) {
        SecondaryHeader("Friends room") { nav.popBackStack() }
        NoticeCard("Friends Room is hidden from primary navigation behind a reversible route flag. Existing functionality is preserved.")
        ShareButton("Share voting room")
    }
}

@Composable private fun Profile(nav: NavHostController, viewModel: MirrorMeViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(12.dp)) {
        TopLevelHeader("Profile", "Your private style studio") {}
        Text("Guest profile", color = LuxuryBlack, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Your data stays local in this MVP.", color = MutedInk, fontSize = 15.sp)
        PremiumButton({ nav.navigate(Routes.twin) }, "Manage digital twin")
        OutlinedButton({ nav.navigate(Routes.settings) }, Modifier.fillMaxWidth().height(52.dp)) { Text("Settings") }
        OutlinedButton({ nav.navigate(Routes.privacy) }, Modifier.fillMaxWidth().height(52.dp)) { Text("Privacy controls") }
    }
}

@Composable private fun Privacy(nav: NavHostController, viewModel: MirrorMeViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(12.dp)) {
        SecondaryHeader("Privacy controls") { nav.popBackStack() }
        listOf("Selfie storage: private app storage", "Full-body photo: never required", "AI processing: simulated locally").forEach { NoticeCard(it) }
        OutlinedButton(viewModel::clearWardrobe, Modifier.fillMaxWidth().height(52.dp)) { Text("Delete saved data") }
    }
}

@Composable private fun Simple(title: String, nav: NavHostController, rows: List<String>) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(12.dp)) {
        SecondaryHeader(title) { nav.popBackStack() }
        rows.forEach { NoticeCard(it) }
    }
}

@Composable private fun PremiumButton(onClick: () -> Unit, label: String, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true) {
    Button(onClick, modifier.heightIn(min = 48.dp), enabled = enabled, colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = LuxuryBlack, disabledContainerColor = Line, disabledContentColor = MutedInk), shape = RoundedCornerShape(12.dp)) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun TopLevelHeader(title: String, subtitle: String, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = LuxuryBlack, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MutedInk, fontSize = 13.sp)
    }
}

@Composable private fun SecondaryHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Text("‹", color = LuxuryBlack, fontSize = 32.sp) }
        Text(title, color = LuxuryBlack, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = LuxuryBlack, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MutedInk, fontSize = 12.sp)
    }
}

@Composable private fun ChoiceChips(values: List<String>, selected: String?, onSelect: (String) -> Unit = {}) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        values.forEach { value -> FilterChip(selected == value, { onSelect(value) }, { Text(value) }) }
    }
}

@Composable private fun ProductCard(product: Product, selected: Boolean, onClick: () -> Unit) {
    Surface(Modifier.width(180.dp).clickable(onClick = onClick).border(if (selected) 2.dp else 1.dp, if (selected) ChampagneGold else Line, RoundedCornerShape(16.dp)), color = PureWhite, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FashionIllustration(Modifier.fillMaxWidth().height(125.dp), "DEMO")
            Text(product.name, color = LuxuryBlack, fontWeight = FontWeight.Bold, maxLines = 2)
            Text(product.category + " · " + product.color, color = MutedInk, fontSize = 12.sp)
            Text(product.price, color = LuxuryBlack, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun WardrobeGridCard(item: WardrobeItem, onFavorite: () -> Unit, onRemove: () -> Unit, modifier: Modifier = Modifier.width(180.dp)) {
    Surface(modifier, color = PureWhite, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FashionIllustration(Modifier.fillMaxWidth().height(110.dp), "DEMO")
            Text(item.name, color = LuxuryBlack, fontWeight = FontWeight.Bold, maxLines = 2)
            Text(item.category + " · " + item.color, color = MutedInk, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onFavorite, Modifier.size(40.dp).semantics { contentDescription = "Favorite " + item.name }) { Text(if (item.favorite) "★" else "☆", color = if (item.favorite) ChampagneGold else MutedInk, fontSize = 24.sp) }
                Spacer(Modifier.weight(1f))
                IconButton(onRemove, Modifier.size(40.dp).semantics { contentDescription = "Remove " + item.name }) { Text("×", color = MutedInk, fontSize = 20.sp) }
            }
        }
    }
}

@Composable private fun FashionIllustration(modifier: Modifier, badge: String) {
    Surface(modifier, color = Color(0xFFF1E9DD), shape = RoundedCornerShape(14.dp)) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize().padding(18.dp)) {
                val cx = size.width / 2f
                drawCircle(Color(0xFFD09A78), size.width * .13f, Offset(cx, size.height * .20f))
                drawRoundRect(brush = Brush.horizontalGradient(listOf(Color(0xFF6B5144), Color(0xFFC5A572), Color(0xFF5A4438))), topLeft = Offset(cx - size.width * .24f, size.height * .34f), size = Size(size.width * .48f, size.height * .42f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
                drawLine(Color(0xFF453A32), Offset(cx - 22f, size.height * .72f), Offset(cx - 30f, size.height * .95f), 12f, StrokeCap.Round)
                drawLine(Color(0xFF453A32), Offset(cx + 22f, size.height * .72f), Offset(cx + 30f, size.height * .95f), 12f, StrokeCap.Round)
            }
            Text(badge, Modifier.align(Alignment.TopEnd).padding(7.dp), color = MutedInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable private fun NoticeCard(text: String) {
    Surface(Modifier.fillMaxWidth(), color = ChampagneGold.copy(.16f), shape = RoundedCornerShape(14.dp)) { Text(text, Modifier.padding(14.dp), color = Ink, fontSize = 13.sp) }
}

@Composable private fun EmptyStateCard(text: String) {
    Surface(Modifier.fillMaxWidth().heightIn(min = 130.dp), color = PureWhite, shape = RoundedCornerShape(16.dp)) {
        Box(Modifier.padding(20.dp), Alignment.Center) { Text(text, color = MutedInk, textAlign = TextAlign.Center) }
    }
}

@Composable private fun DemoAvatar() {
    Surface(Modifier.fillMaxWidth().height(250.dp), color = LuxuryBlack, shape = RoundedCornerShape(18.dp)) { Box(Modifier.fillMaxSize(), Alignment.Center) { Text("DEMO AVATAR", color = ChampagneGold, fontSize = 22.sp, fontWeight = FontWeight.Bold) } }
}

@Composable private fun ShareButton(label: String, modifier: Modifier = Modifier.fillMaxWidth()) {
    val context = LocalContext.current
    OutlinedButton({ context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "MirrorMe AI: " + label) }, "Share")) }, modifier.heightIn(min = 48.dp)) {
        Icon(Icons.Filled.Share, null); Spacer(Modifier.width(6.dp)); Text(label)
    }
}

@Composable private fun ComparisonCard(label: String, name: String, price: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.height(180.dp).clickable(onClick = onClick).border(if (selected) 2.dp else 1.dp, if (selected) ChampagneGold else Line, RoundedCornerShape(16.dp)), color = LuxuryBlack, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), Arrangement.SpaceBetween) { Text(label, color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(name, color = PureWhite, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text(price, color = PureWhite.copy(.7f), fontSize = 14.sp) }
    }
}

@Composable private fun BottomBar(current: String, navigate: (String) -> Unit) {
    MirrorMeBottomBar(current, navigate)
}

@Composable
private fun MirrorMeNavigationRail(current: String, navigate: (String) -> Unit) {
    val destinations = listOf<Triple<String, String, ImageVector>>(
        Triple("Home", Routes.home, Icons.Filled.Home),
        Triple("Try-On", Routes.trial, Icons.Filled.ShoppingBag),
        Triple("Stylist", Routes.stylist, Icons.Filled.AutoAwesome),
        Triple("Wardrobe", Routes.wardrobe, Icons.Filled.Inventory2),
        Triple("Profile", Routes.profile, Icons.Filled.Person)
    )
    NavigationRail(
        containerColor = LuxuryBlack,
        contentColor = PureWhite,
        modifier = Modifier.navigationBarsPadding()
    ) {
        Spacer(Modifier.height(18.dp))
        destinations.forEach { destination ->
            NavigationRailItem(
                selected = current == destination.second,
                onClick = { navigate(destination.second) },
                icon = { Icon(destination.third, destination.first) },
                label = { Text(destination.first, fontSize = 11.sp) },
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = LuxuryBlack,
                    selectedTextColor = ChampagneGold,
                    indicatorColor = ChampagneGold,
                    unselectedIconColor = PureWhite.copy(.65f),
                    unselectedTextColor = PureWhite.copy(.65f)
                )
            )
        }
    }
}

@Composable private fun MirrorMeBottomBar(current: String, navigate: (String) -> Unit) {
    val destinations = listOf<Triple<String, String, ImageVector>>(
        Triple("Home", Routes.home, Icons.Filled.Home),
        Triple("Try-On", Routes.trial, Icons.Filled.ShoppingBag),
        Triple("Stylist", Routes.stylist, Icons.Filled.AutoAwesome),
        Triple("Wardrobe", Routes.wardrobe, Icons.Filled.Inventory2),
        Triple("Profile", Routes.profile, Icons.Filled.Person)
    )
    NavigationBar(containerColor = LuxuryBlack, contentColor = PureWhite, modifier = Modifier.navigationBarsPadding()) {
        destinations.forEach { destination ->
            NavigationBarItem(
                selected = current == destination.second,
                onClick = { navigate(destination.second) },
                icon = { Icon(destination.third, destination.first) },
                label = { Text(destination.first, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = LuxuryBlack,
                    selectedTextColor = ChampagneGold,
                    indicatorColor = ChampagneGold,
                    unselectedIconColor = PureWhite.copy(.65f),
                    unselectedTextColor = PureWhite.copy(.65f)
                )
            )
        }
    }
}
