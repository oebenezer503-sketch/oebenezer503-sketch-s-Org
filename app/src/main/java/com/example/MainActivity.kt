package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.BorderStroke
import com.example.data.*
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            FirebaseApp.initializeApp(this)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error initializing Firebase: ${e.message}")
        }
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    EliteDriveApp()
                }
            }
        }
    }
}

@Composable
fun EliteDriveApp() {
    val viewModel: MainViewModel = viewModel()
    
    // Manage local Splash transition
    LaunchedEffect(Unit) {
        if (viewModel.currentScreen == "splash") {
            delay(3500)
            viewModel.currentScreen = "auth"
        }
    }

    when (viewModel.currentScreen) {
        "splash" -> SplashScreen()
        "auth" -> AuthScreen(viewModel)
        "main" -> MainDashboardScreen(viewModel)
        else -> SplashScreen()
    }
}

// -------------------------------------------------------------
// 1. SPLASH SCREEN (Animated Elite/Ell-it logo & sliding bus)
// -------------------------------------------------------------
@Composable
fun SplashScreen() {
    var startAnimation by remember { mutableStateOf(false) }
    val logoScale by animateFloatAsState(
        targetValue = if (startAnimation) 1.15f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LogoScale"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GreenPrimary, CharcoalDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Starry night with abstract speed light-trails representing public transport connections
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Star dust particles
            drawCircle(color = Color.White.copy(alpha = 0.15f), radius = 8f, center = Offset(200f, 300f))
            drawCircle(color = Color.White.copy(alpha = 0.2f), radius = 12f, center = Offset(800f, 500f))
            drawCircle(color = Color.White.copy(alpha = 0.1f), radius = 6f, center = Offset(400f, 1100f))
            drawCircle(color = Color.White.copy(alpha = 0.25f), radius = 14f, center = Offset(150f, 1400f))
            drawCircle(color = Color.White.copy(alpha = 0.15f), radius = 10f, center = Offset(900f, 1300f))
            drawCircle(color = Color.White.copy(alpha = 0.18f), radius = 7f, center = Offset(600f, 750f))

            // Speed light trails
            drawLine(
                color = GreenAccent.copy(alpha = 0.08f),
                start = Offset(-100f, 250f),
                end = Offset(size.width + 100f, 650f),
                strokeWidth = 36f
            )
            drawLine(
                color = GoldAccent.copy(alpha = 0.05f),
                start = Offset(-100f, 850f),
                end = Offset(size.width + 100f, 1250f),
                strokeWidth = 24f
            )
            drawLine(
                color = GreenAccent.copy(alpha = 0.06f),
                start = Offset(-100f, 1450f),
                end = Offset(size.width + 100f, 1850f),
                strokeWidth = 30f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Animated Elite Logo with surrounding glow
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .animateContentSize()
                    .drawBehind {
                        drawCircle(
                            color = GoldAccent.copy(alpha = 0.12f),
                            radius = (size.minDimension / 1.4f) * logoScale
                        )
                        drawCircle(
                            color = GreenAccent.copy(alpha = 0.06f),
                            radius = (size.minDimension / 1.1f) * logoScale
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(GoldAccent, Color(0xFFFFD54F), GoldAccent)
                            ),
                            shape = CircleShape
                        )
                        .drawBehind {
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.08f),
                                radius = size.minDimension / 2.1f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ED",
                        color = CharcoalDark,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.5).sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Elite Drive",
                fontSize = 34.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp
            )

            Text(
                text = "Transit Companion for Accra & Kumasi",
                fontSize = 14.sp,
                color = GreenAccent,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(70.dp))

            // Animated Bus/Trotro animation moving continuously & responsively
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                val screenWidthDp = maxWidth.value
                val infiniteTransition = rememberInfiniteTransition(label = "busMovement")
                val busPosition by infiniteTransition.animateFloat(
                    initialValue = -120f,
                    targetValue = screenWidthDp + 80f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3800, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "BusLoop"
                )

                // Ground Line
                Divider(
                    color = Color.White.copy(alpha = 0.25f),
                    thickness = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                )

                // Bus Icon moving
                Card(
                    modifier = Modifier
                        .offset(x = busPosition.dp)
                        .align(Alignment.BottomStart)
                        .padding(bottom = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🚐", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Elite Drive",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            CircularProgressIndicator(
                color = GoldAccent,
                strokeWidth = 3.dp,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// 2. AUTHENTICATION (Login, Ghana +233, OTP, Socials)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    var inputPhone by remember { mutableStateOf("") }
    var inputOtp by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CharcoalDark)
    ) {
        // Hero background image with dynamic gradient overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_trotro_hero),
                contentDescription = "Ghana Transit Hero Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, CharcoalDark.copy(alpha = 0.4f), CharcoalDark)
                        )
                    )
            )
        }

        // Login Card Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 220.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Elite Drive",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Accra & Kumasi Smart Public Transport",
                fontSize = 13.sp,
                color = Color.LightGray,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            // Form container
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    if (!viewModel.isCodeSent) {
                        Text(
                            text = "Login with Phone Number",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Ghana Flag + Country Code Field
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Ghana flag display
                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .background(SlateGray, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🇬🇭", fontSize = 22.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("+233", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Phone input field
                            OutlinedTextField(
                                value = inputPhone,
                                onValueChange = {
                                    if (it.length <= 10) {
                                        inputPhone = it
                                        viewModel.phoneNumber = it
                                    }
                                },
                                placeholder = { Text("024 123 4567") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GreenAccent,
                                    unfocusedBorderColor = Color.Gray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }

                        if (viewModel.authError != null) {
                            Text(
                                text = viewModel.authError ?: "",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (inputPhone.isBlank()) {
                                    Toast.makeText(context, "Enter a valid phone number", Toast.LENGTH_SHORT).show()
                                } else {
                                    val activity = context as? android.app.Activity
                                    viewModel.requestOtp(activity)
                                }
                            },
                            enabled = !viewModel.isAuthLoading && inputPhone.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenAccent, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (viewModel.isAuthLoading) {
                                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                            } else {
                                Text("Get One-Time PIN (OTP)", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // OTP verification state
                        Text(
                            text = "Verify OTP Code",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Sent to +233 $inputPhone. (Hint: code is 5621)",
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = inputOtp,
                            onValueChange = {
                                inputOtp = it
                                viewModel.otpCode = it
                            },
                            placeholder = { Text("Enter 4-digit code") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        if (viewModel.authError != null) {
                            Text(
                                text = viewModel.authError ?: "",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.verifyOtp()
                            },
                            enabled = !viewModel.isAuthLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (viewModel.isAuthLoading) {
                                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                            } else {
                                Text("Confirm & Login", fontWeight = FontWeight.Bold)
                            }
                        }

                        TextButton(
                            onClick = { 
                                viewModel.isCodeSent = false
                                viewModel.authError = null
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Change phone number", color = GreenAccent)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social Sign Ins
            Text(
                text = "— OR CONNECT WITH —",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Google Login Button
                OutlinedButton(
                    onClick = { viewModel.loginWithGoogle() },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp)
                ) {
                    Text("🌐 Google", fontSize = 13.sp)
                }

                // Apple Login Button
                OutlinedButton(
                    onClick = { viewModel.loginWithApple() },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp)
                ) {
                    Text("🍏 Apple Sign In", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Legal T&C
            Text(
                text = "By logging in, you agree to the Elite Drive Road Safety Terms of Service.",
                fontSize = 10.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// 3. MAIN DASHBOARD CORE SHELL (Top Header dropdown & Tabs)
// -------------------------------------------------------------
@Composable
fun MainDashboardScreen(viewModel: MainViewModel) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBarSection(viewModel)
        },
        bottomBar = {
            BottomNavBarSection(viewModel)
        },
        containerColor = CharcoalDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (viewModel.currentTab) {
                "map" -> MapRoutingTab(viewModel)
                "fare" -> FareEstimatorTab(viewModel)
                "stations" -> StationsCrowdTab(viewModel)
                "assistant" -> JourneyAssistantTab(viewModel)
                "settings" -> SettingsAndSosTab(viewModel)
                else -> MapRoutingTab(viewModel)
            }

            // Global SOS alarm overlay banner
            if (viewModel.isSosTriggered) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red.copy(alpha = 0.62f))
                        .clickable { viewModel.dismissSos() },
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CharcoalDark),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(Color.Red.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "SOS Danger Icon",
                                    tint = Color.Red,
                                    modifier = Modifier.size(40.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "SOS BROADCAST ACTIVE",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Emergency response dispatchers have been alerted with your live location. Shared to contact $viewModel.sosContactPhone.",
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { viewModel.dismissSos() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
                            ) {
                                Text("Cancel SOS Trigger", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopAppBarSection(viewModel: MainViewModel) {
    var expandedDropdown by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(WarmCardDark)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo & Title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(GoldAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("ED", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Elite Drive",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Smart Transit Ghana v1.0",
                    color = GreenAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // City Selector Dropdown Trigger
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(SlateGray, RoundedCornerShape(20.dp))
                .clickable { expandedDropdown = !expandedDropdown }
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = "🟢 ${viewModel.selectedCity.displayName}",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Drop arrow",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )

            // Actual City dropdown menu
            DropdownMenu(
                expanded = expandedDropdown,
                onDismissRequest = { expandedDropdown = false },
                modifier = Modifier.background(WarmCardDark)
            ) {
                DropdownMenuItem(
                    text = { Text("Kumasi (Garden City)", color = Color.White) },
                    onClick = {
                        viewModel.selectCity(City.KUMASI)
                        expandedDropdown = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Accra (Capital City)", color = Color.White) },
                    onClick = {
                        viewModel.selectCity(City.ACCRA)
                        expandedDropdown = false
                    }
                )
            }
        }
    }
}

@Composable
fun BottomNavBarSection(viewModel: MainViewModel) {
    NavigationBar(
        containerColor = WarmCardDark,
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            Triple("map", "Map", Icons.Default.Directions),
            Triple("fare", "Fares", Icons.Default.AttachMoney),
            Triple("stations", "Stations", Icons.Default.LocationOn),
            Triple("assistant", "AI Guide", Icons.Default.Campaign),
            Triple("settings", "Safety & Room", Icons.Default.Security)
        )

        navItems.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = viewModel.currentTab == route,
                onClick = { viewModel.currentTab = route },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (viewModel.currentTab == route) Color.Black else Color.Gray
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (viewModel.currentTab == route) FontWeight.Bold else FontWeight.Normal,
                        color = if (viewModel.currentTab == route) Color.White else Color.Gray
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = GoldAccent
                )
            )
        }
    }
}

// -------------------------------------------------------------
// TAB 1: SMART NAVIGATION & LIVE MAP (Simulated tracking grid)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapRoutingTab(viewModel: MainViewModel) {
    val context = LocalContext.current
    val cityStations = TransitDatabase.stations.filter { it.city == viewModel.selectedCity }
    var selectedVehicleTracking by remember { mutableStateOf<String?>(null) }
    
    // Animate map coordinates for live tracking
    val infiniteTransition = rememberInfiniteTransition(label = "MapTrack")
    val livePositionOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "MarkerMove"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Search routing inputs
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = WarmCardDark),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = GreenAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Smart Direction & Routing", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                // Source field dropdown/input
                OutlinedTextField(
                    value = viewModel.searchSource,
                    onValueChange = { viewModel.searchSource = it },
                    placeholder = { Text("Starting from...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenAccent,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            if (cityStations.isNotEmpty()) viewModel.searchSource = cityStations[0].name
                        }) {
                            Icon(Icons.Default.MyLocation, "Loc", tint = Color.LightGray)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Destination field dropdown/input
                OutlinedTextField(
                    value = viewModel.searchDestination,
                    onValueChange = { viewModel.searchDestination = it },
                    placeholder = { Text("Search any destination in Ghana...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenAccent,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            if (cityStations.size >= 2) viewModel.searchDestination = cityStations[1].name
                        }) {
                            Icon(Icons.Default.PinDrop, "Dest", tint = Color.LightGray)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row {
                    Button(
                        onClick = { viewModel.searchDirections() },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenAccent, contentColor = Color.Black),
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Calculate Optimal Routes", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.searchSource = ""
                            viewModel.searchDestination = ""
                            viewModel.showRouteDetails = false
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.weight(0.8f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Clear", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Simulated Live Tracking Interactive Map Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SlateGray)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // Draw transit grid roads
                // Road 1 (Accra Ring Road / Kumasi High Street)
                drawLine(
                    color = Color.DarkGray,
                    start = Offset(0f, canvasHeight * 0.3f),
                    end = Offset(canvasWidth, canvasHeight * 0.4f),
                    strokeWidth = 36f
                )
                drawLine(
                    color = Color.White,
                    start = Offset(0f, canvasHeight * 0.3f + 2f),
                    end = Offset(canvasWidth, canvasHeight * 0.4f + 2f),
                    strokeWidth = 3f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )

                // Road 2 (Circle-Madina Expressway / Bantama Tech Junction Route)
                drawLine(
                    color = Color.DarkGray,
                    start = Offset(canvasWidth * 0.4f, 0f),
                    end = Offset(canvasWidth * 0.5f, canvasHeight),
                    strokeWidth = 36f
                )
                drawLine(
                    color = Color.White,
                    start = Offset(canvasWidth * 0.4f, 0f),
                    end = Offset(canvasWidth * 0.5f, canvasHeight),
                    strokeWidth = 3f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )

                // Water Body (Simulating Lake Bosomtwe in Kumasi or Gulf of Guinea coast in Accra)
                drawCircle(
                    color = Color(0xFF1976D2).copy(alpha = 0.3f),
                    radius = 120f,
                    center = Offset(canvasWidth * 0.85f, canvasHeight * 0.8f)
                )

                // Render Stations along roads
                cityStations.forEachIndexed { idx, st ->
                    val x = if (idx % 2 == 0) canvasWidth * 0.45f else canvasWidth * (0.2f + (idx * 0.15f))
                    val y = if (idx % 2 == 0) canvasHeight * (0.15f + (idx * 0.16f)) else canvasHeight * 0.35f
                    
                    // Outer signal pulse based on crowd level
                    val pColor = when (st.crowdLevel) {
                        CrowdLevel.LOW -> Color.Green
                        CrowdLevel.MEDIUM -> Color.Yellow
                        CrowdLevel.HIGH -> Color.Red
                    }
                    drawCircle(
                        color = pColor.copy(alpha = 0.25f),
                        radius = 24f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = pColor,
                        radius = 10f,
                        center = Offset(x, y)
                    )
                }

                // Render moving Trotro 🚐 tracker along the route path
                val road1X = canvasWidth * livePositionOffset
                val road1Y = canvasHeight * 0.3f + (canvasHeight * 0.1f * livePositionOffset)
                drawCircle(
                    color = GoldAccent,
                    radius = 15f,
                    center = Offset(road1X, road1Y)
                )

                // Render moving Okada 🛺 tracker on the perpendicular road
                val road2X = canvasWidth * 0.4f + (canvasWidth * 0.1f * livePositionOffset)
                val road2Y = canvasHeight * (1f - livePositionOffset)
                drawCircle(
                    color = Color.Cyan,
                    radius = 12f,
                    center = Offset(road2X, road2Y)
                )
            }

            // Quick Floating Widgets over map
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(WarmCardDark.copy(alpha = 0.82f), RoundedCornerShape(20.dp))
                        .clickable { selectedVehicleTracking = "trotro" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(GoldAccent, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("🚐 Accra-Circle Trotro #4", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(WarmCardDark.copy(alpha = 0.82f), RoundedCornerShape(20.dp))
                        .clickable { selectedVehicleTracking = "okada" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color.Cyan, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("🛺 Tech Junction Okada #12", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Map Calibration details
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(WarmCardDark.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                    .padding(6.dp)
            ) {
                Text(
                    text = "GPS Signal Lock 🟢 | Auto Detect: ${viewModel.selectedCity.displayName}",
                    color = Color.Green,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Live active tracking details sheet overlay
            if (selectedVehicleTracking != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (selectedVehicleTracking == "trotro") "🚐" else "🛺", fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (selectedVehicleTracking == "trotro") "Trotro: Kejetia Express" else "Okada Dispatch",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "Reg No: GW-4521-26 | Driver Verified",
                                            color = Color.LightGray,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                IconButton(onClick = { selectedVehicleTracking = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                                }
                            }
                            
                            Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("ETA COUNTDOWN", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("3 mins remaining", color = GoldAccent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                }
                                Column {
                                    Text("OCCUPANCY LEVEL", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text(if (selectedVehicleTracking == "trotro") "2 Seats Left (🟢 Green)" else "Available (🟢 Low Queue)", color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column {
                                    Text("AVERAGE SPEED", fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Text("42 km/h", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Calculated Route steps
        AnimatedVisibility(visible = viewModel.showRouteDetails) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                colors = CardDefaults.cardColors(containerColor = SlateGray),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Route, contentDescription = "Route", tint = GoldAccent)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fastest Travel Route Guidance", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        // Mock Voice navigation playback
                        IconButton(onClick = { viewModel.playVoiceNavigation() }) {
                            Icon(
                                imageVector = if (viewModel.isVoicePlaying) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                                contentDescription = "Voice",
                                tint = if (viewModel.isVoicePlaying) Color.Green else Color.LightGray
                            )
                        }
                    }

                    if (viewModel.isVoicePlaying) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "🗣️ Voice assistant: \"${viewModel.voiceMessageText}\"",
                                color = GoldAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = "1. Walk ${cityStations.firstOrNull()?.distanceMeters ?: 350}m to nearest station: ${cityStations.firstOrNull()?.name ?: "Kejetia"}.",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "2. Board a Trotro (🚐 Route 4B) direct to ${viewModel.searchDestination}.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "3. Fare GH₵12.00 | Walking: ${cityStations.firstOrNull()?.walkingTimeMinutes ?: 5} mins.",
                        color = GreenAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 2: SMART FARE CALCULATOR (Accra & Kumasi database compare)
// -------------------------------------------------------------
@Composable
fun FareEstimatorTab(viewModel: MainViewModel) {
    val cityStations = TransitDatabase.stations.filter { it.city == viewModel.selectedCity }
    val stationNames = cityStations.map { it.name }

    var fromExpanded by remember { mutableStateOf(false) }
    var toExpanded by remember { mutableStateOf(false) }

    // Synchronize initial selections
    LaunchedEffect(viewModel.selectedCity) {
        if (stationNames.size >= 2) {
            viewModel.fareFromStation = stationNames[0]
            viewModel.fareToStation = stationNames[1]
            viewModel.calculateFare()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Smart Fare Calculator",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Calculate costs in real-time before boarding public transit.",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Selector form
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // From Station Dropdown
                    Text("Starting Point", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(SlateGray, RoundedCornerShape(8.dp))
                            .clickable { fromExpanded = true }
                            .padding(14.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(viewModel.fareFromStation.ifBlank { "Select starting terminal..." }, color = Color.White, fontSize = 14.sp)
                            Icon(Icons.Default.ArrowDropDown, "drop", tint = Color.LightGray)
                        }
                        DropdownMenu(
                            expanded = fromExpanded,
                            onDismissRequest = { fromExpanded = false },
                            modifier = Modifier.background(WarmCardDark)
                        ) {
                            stationNames.forEach { name ->
                                DropdownMenuItem(
                                    text = { Text(name, color = Color.White) },
                                    onClick = {
                                        viewModel.fareFromStation = name
                                        fromExpanded = false
                                        viewModel.calculateFare()
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // To Station Dropdown
                    Text("Destination Point", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(SlateGray, RoundedCornerShape(8.dp))
                            .clickable { toExpanded = true }
                            .padding(14.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(viewModel.fareToStation.ifBlank { "Select destination..." }, color = Color.White, fontSize = 14.sp)
                            Icon(Icons.Default.ArrowDropDown, "drop", tint = Color.LightGray)
                        }
                        DropdownMenu(
                            expanded = toExpanded,
                            onDismissRequest = { toExpanded = false },
                            modifier = Modifier.background(WarmCardDark)
                        ) {
                            stationNames.forEach { name ->
                                DropdownMenuItem(
                                    text = { Text(name, color = Color.White) },
                                    onClick = {
                                        viewModel.fareToStation = name
                                        toExpanded = false
                                        viewModel.calculateFare()
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Vehicle Modes Selector
                    Text("Vehicle Mode Preference", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TransportType.values().forEach { mode ->
                            val isSelected = viewModel.fareTransportType == mode
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                                    .background(
                                        if (isSelected) GreenAccent else SlateGray,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        viewModel.fareTransportType = mode
                                        viewModel.calculateFare()
                                    }
                                    .padding(vertical = 10.dp)
                            ) {
                                Text(mode.iconRes, fontSize = 24.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = mode.displayName,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Calculation output details
        item {
            Spacer(modifier = Modifier.height(16.dp))

            val fare = viewModel.computedFare
            if (fare != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateGray),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Estimated Fare", fontWeight = FontWeight.Bold, color = Color.LightGray, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .background(GoldAccent, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("GH₵ ${fare.fareGhs}0", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            }
                        }

                        Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("DISTANCE", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("${fare.distanceKm} km", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Column {
                                Text("TRAVEL TIME", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("${fare.travelTimeMinutes} mins", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Column {
                                Text("TRAFFIC LEVEL", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text("🟢 Low-Mod", color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            } else {
                // If From and To are identical or route not found in matrix
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateGray)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("💡 Select Different Terminals", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = "Ensure Starting Point and Destination are different to compute exact Ghanaian public transit fares.",
                            color = Color.LightGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        // Static Ghana standard transit rate info card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Ghana GPRTU Transit Regulation Advice",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fares are subject to GPRTU approved rates. Trotros and buses charge standardized pricing. Okada and taxis allow minor driver negotiation based on weather or evening hours.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 3: NEARBY STATIONS & CROWD LEVEL INDICATORS (Map sync lists)
// -------------------------------------------------------------
@Composable
fun StationsCrowdTab(viewModel: MainViewModel) {
    val cityStations = TransitDatabase.stations.filter { it.city == viewModel.selectedCity }
    var selectedStationDetails by remember { mutableStateOf<Station?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "📍 Nearby Station Finder",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Real-time crowds, walking times, and vehicle queues in ${viewModel.selectedCity.displayName}.",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cityStations) { station ->
                val isSelected = selectedStationDetails?.id == station.id
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedStationDetails = if (isSelected) null else station
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) SlateGray else WarmCardDark
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = station.name,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "🚶 ${station.distanceMeters}m away | ~${station.walkingTimeMinutes} mins walk",
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            // Crowd level indicator pill
                            val crowdColor = Color(android.graphics.Color.parseColor(station.crowdLevel.colorHex))
                            Box(
                                modifier = Modifier
                                    .background(crowdColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .drawBehind {
                                        drawCircle(color = crowdColor, radius = 6f, center = Offset(20f, size.height / 2))
                                    }
                                    .padding(start = 20.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                Text(
                                    text = station.crowdLevel.displayName,
                                    color = crowdColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Vehicle availability row preview
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Available: ", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            station.availableVehicles.forEach { type ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .background(SlateGray, CircleShape)
                                        .padding(4.dp)
                                ) {
                                    Text(type.iconRes, fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "⭐ ${station.safetyRating}",
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Expanded station information (Hourly Crowd Level prediction and graphs!)
                        AnimatedVisibility(visible = isSelected) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Live Status & Dispatch",
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "• Vehicle Queue: ${station.vehicleStatus}",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = "• Est. Departure Delay: ~${station.waitingTimeMinutes} minutes",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "• Loading Status: ${station.estimatedOccupancy}",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // AI Busy Period Predictions Graph
                                Text(
                                    text = "AI Predicted Busy Periods Timeline",
                                    color = Color.LightGray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    station.hourlyCrowdPrediction.forEach { (time, crowd) ->
                                        val barHeight = when (crowd) {
                                            CrowdLevel.LOW -> 20.dp
                                            CrowdLevel.MEDIUM -> 40.dp
                                            CrowdLevel.HIGH -> 60.dp
                                        }
                                        val barColor = Color(android.graphics.Color.parseColor(crowd.colorHex))
                                        
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(16.dp)
                                                    .height(barHeight)
                                                    .background(barColor, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                            )
                                            Text(
                                                text = time,
                                                color = Color.Gray,
                                                fontSize = 9.sp,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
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

// -------------------------------------------------------------
// TAB 4: AI JOURNEY ASSISTANT (Gemini API chatbot)
// -------------------------------------------------------------
@Composable
fun JourneyAssistantTab(viewModel: MainViewModel) {
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // AI Greetings
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(GreenAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🤖", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "AI Journey Assistant",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Powered by Gemini • Commute Habit Predictor",
                    fontSize = 11.sp,
                    color = GreenAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat logs viewport
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(WarmCardDark, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.chatMessages) { msg ->
                val alignEnd = msg.isUser
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .background(
                                if (alignEnd) GreenPrimary else SlateGray,
                                RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (alignEnd) 12.dp else 0.dp,
                                    bottomEnd = if (alignEnd) 0.dp else 12.dp
                                )
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = Color.White,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            if (viewModel.isAiLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini is predicting your routes...", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Smart predefined query chips
        Text("Suggestions", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        LazyRow(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val chips = if (viewModel.selectedCity == City.KUMASI) {
                listOf(
                    "KNUST to Kejetia fare",
                    "Is Sofoline busy right now?",
                    "Fastest route to Adum"
                )
            } else {
                listOf(
                    "Circle to Madina Okada cost",
                    "Is Circle VIP terminal busy?",
                    "Safe walking route near Kaneshie"
                )
            }

            items(chips) { chip ->
                Box(
                    modifier = Modifier
                        .background(SlateGray, RoundedCornerShape(16.dp))
                        .clickable {
                            viewModel.aiQuery = chip
                            viewModel.sendAiMessage()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(chip, color = Color.White, fontSize = 11.sp)
                }
            }
        }

        // Input row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = viewModel.aiQuery,
                onValueChange = { viewModel.aiQuery = it },
                placeholder = { Text("Ask Elite AI Guide anything...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenAccent,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            FloatingActionButton(
                onClick = { viewModel.sendAiMessage() },
                containerColor = GoldAccent,
                contentColor = Color.Black,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send query")
            }
        }
    }
}

// -------------------------------------------------------------
// TAB 5: SAFETY CONSOLE, SOS & ROOM PERSISTENCE LOGS
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndSosTab(viewModel: MainViewModel) {
    val favorites by viewModel.favoritePlaces.collectAsStateWithLifecycle()
    val tripLog by viewModel.tripHistory.collectAsStateWithLifecycle()
    val notifyLog by viewModel.notifications.collectAsStateWithLifecycle()

    var showAddFavDialog by remember { mutableStateOf(false) }
    var favLabel by remember { mutableStateOf("") }
    var favStation by remember { mutableStateOf("") }
    var favEmoji by remember { mutableStateOf("🏠") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SOS Danger Console
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF330B0B)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.Red)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = "Safety", tint = Color.Red)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("🚨 Road Emergency Safety Console", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Text(
                        text = "Instant panic triggers broadcast your GPS telemetry, driver information, and sound alarms.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.triggerSos() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("TRIGGER SOS ALERT", fontWeight = FontWeight.Black)
                        }

                        // Live Location toggle
                        Box(
                            modifier = Modifier
                                .background(if (viewModel.isSharingLiveLocation) GreenPrimary else SlateGray, RoundedCornerShape(20.dp))
                                .clickable { viewModel.toggleLocationSharing() }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (viewModel.isSharingLiveLocation) "📡 Sharing Live" else "📡 Location Off",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Saved Places (Room Favorites)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "Fav", tint = GoldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("⭐ Favorite Saved Terminals", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        IconButton(onClick = { showAddFavDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = GreenAccent)
                        }
                    }

                    if (favorites.isEmpty()) {
                        Text(
                            text = "No saved locations yet. Tap the '+' to add your Home, Work or School for quick route estimations.",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                            for (fav in favorites) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SlateGray, RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(fav.iconEmoji, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(fav.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("${fav.stationName} (${fav.cityName})", color = Color.LightGray, fontSize = 11.sp)
                                        }
                                    }
                                    
                                    IconButton(onClick = { viewModel.removeFavoritePlace(fav.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reckless Driver report form
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Report, contentDescription = "Report", tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Report Unsafe Driving Behaviour", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(
                        text = "Report over-speeding, overload, or reckless Trotros to Ghana National Road Safety Commission.",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = viewModel.unsafeReportDetails,
                        onValueChange = { viewModel.unsafeReportDetails = it },
                        placeholder = { Text("Enter bus registration number, location, and issue...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.submitDriverReport() },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color.Black),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Submit Report", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (viewModel.isReportSubmitted) {
                        Text("✅ Report submitted successfully to GNRSC.", color = GreenAccent, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
        }

        // Live Trip history database records
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = "History", tint = GreenAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recent Searched Travel Logs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        TextButton(onClick = { viewModel.clearHistory() }) {
                            Text("Clear", color = Color.Red, fontSize = 12.sp)
                        }
                    }

                    if (tripLog.isEmpty()) {
                        Text("No computed trips recorded yet. Use search routing on Tab 1 to fill logs.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                            for (log in tripLog.take(5)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SlateGray, RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${log.fromStation} ➔ ${log.toStation}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${log.transportType} | ${log.travelTimeMinutes} mins | ${log.cityName}", color = Color.LightGray, fontSize = 10.sp)
                                    }
                                    Text("GH₵ ${log.fareGhs}", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Notifications history database records
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WarmCardDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notify", tint = GoldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recent System Transit Alerts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        TextButton(onClick = { viewModel.clearAllNotifications() }) {
                            Text("Clear", color = Color.Red, fontSize = 12.sp)
                        }
                    }

                    if (notifyLog.isEmpty()) {
                        Text("No recent notifications.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                            for (alert in notifyLog.take(4)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SlateGray, RoundedCornerShape(6.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(alert.title, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(alert.message, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Favorite dialog pop-up
    if (showAddFavDialog) {
        AlertDialog(
            onDismissRequest = { showAddFavDialog = false },
            title = { Text("Add Favorite Place", color = Color.White) },
            containerColor = WarmCardDark,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = favLabel,
                        onValueChange = { favLabel = it },
                        placeholder = { Text("Label (e.g. Home, Work, Gym)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = favStation,
                        onValueChange = { favStation = it },
                        placeholder = { Text("Station Terminal Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GreenAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Simple emoji label selector list
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("🏠", "💼", "🎓", "❤️", "📍").forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .background(if (favEmoji == emoji) GreenAccent else SlateGray, CircleShape)
                                    .clickable { favEmoji = emoji }
                                    .padding(10.dp)
                            ) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (favLabel.isNotBlank() && favStation.isNotBlank()) {
                            viewModel.addNewFavorite(favLabel, favStation, favEmoji)
                            favLabel = ""
                            favStation = ""
                            showAddFavDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent, contentColor = Color.Black)
                ) {
                    Text("Save Favorite", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFavDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}
