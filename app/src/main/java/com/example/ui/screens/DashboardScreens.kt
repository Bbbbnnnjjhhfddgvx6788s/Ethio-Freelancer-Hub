@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Freelancer
import com.example.data.Job
import com.example.data.JobApplication
import com.example.data.gemini.GeminiClient
import com.example.ui.*

@Composable
fun FreelancerHubAppContent(viewModel: FreelancerHubViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    
    // Core Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (currentScreen) {
            "welcome" -> WelcomeScreen(
                viewModel = viewModel,
                onSelectFreelancerMode = { viewModel.navigateTo("freelancer_dashboard") },
                onSelectClientMode = { viewModel.navigateTo("client_dashboard") }
            )
            "freelancer_dashboard" -> FreelancerDashboardScreen(
                viewModel = viewModel,
                onBack = { viewModel.navigateTo("welcome") }
            )
            "client_dashboard" -> ClientDashboardScreen(
                viewModel = viewModel,
                onBack = { viewModel.navigateTo("welcome") }
            )
            "admin_dashboard" -> AdminDashboardScreen(
                viewModel = viewModel,
                onBack = { viewModel.navigateTo("welcome") }
            )
        }
    }
}

// ==========================================
// WELCOME SCREEN
// ==========================================
@Composable
fun WelcomeScreen(
    viewModel: FreelancerHubViewModel,
    onSelectFreelancerMode: () -> Unit,
    onSelectClientMode: () -> Unit
) {
    val freelancers by viewModel.freelancers.collectAsState()
    val clients by viewModel.clients.collectAsState()
    val isApiConfigured = remember { GeminiClient.isKeyConfigured() }

    var showAdminLoginDialog by remember { mutableStateOf(false) }
    var adminUserOrEmail by remember { mutableStateOf("") }
    var adminPhone by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminLoginError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Space header
        Spacer(modifier = Modifier.height(24.dp))

        // Branding Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Logo Accent
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TravelExplore,
                    contentDescription = "Globe Logo",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ethio Freelancer Hub",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Global Talent • Remote Careers",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = "Connecting Ethiopian technological remote talent with international clients using secure AI-powered vetting and compatibility matching.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .widthIn(max = 480.dp)
            )
        }

        // Mode Pickers
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Freelancer
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectFreelancerMode() }
                    .testTag("mode_freelancer_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Engineering,
                            contentDescription = "Freelancer Mode",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "I am a Freelancer",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Upload resume, complete AI Vetting, and find global remote gigs.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            // Mode Client
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectClientMode() }
                    .testTag("mode_client_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = "Client Mode",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "I am an International Client",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Post job openings and discover vetted remote talent with matching score.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            // Mode Super Admin (Requirement 1: Fixed Credentials check & Portal layout)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        adminUserOrEmail = ""
                        adminPhone = ""
                        adminPassword = ""
                        adminLoginError = ""
                        showAdminLoginDialog = true 
                    }
                    .testTag("mode_admin_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Mode",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Super Admin Terminal",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("SECURE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        Text(
                            text = "Monitor escrow security, manage payouts, resolve milestone issues, and verify users.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Select",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        if (showAdminLoginDialog) {
            AlertDialog(
                onDismissRequest = { showAdminLoginDialog = false },
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Super Admin Authentication", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Please enter your configured administrative credentials to unlock the escrow control room.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = adminUserOrEmail,
                            onValueChange = { adminUserOrEmail = it },
                            label = { Text("Admin Email or User ID", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("arebumuhammed050@gmail.com") }
                        )
                        OutlinedTextField(
                            value = adminPhone,
                            onValueChange = { adminPhone = it },
                            label = { Text("Admin Phone Number (Optional)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("+251946196065") }
                        )
                        OutlinedTextField(
                            value = adminPassword,
                            onValueChange = { adminPassword = it },
                            label = { Text("Admin Secret Password", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            placeholder = { Text("a@rebU0mu") }
                        )
                        if (adminLoginError.isNotEmpty()) {
                            Text(
                                text = adminLoginError,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        onClick = {
                            val inputUser = adminUserOrEmail.trim()
                            val inputPhone = adminPhone.trim()
                            val inputPass = adminPassword.trim()
                            
                            val userMatch = inputUser.equals("1000262934555", ignoreCase = true) || 
                                             inputUser.equals("arebumuhammed050@gmail.com", ignoreCase = true) ||
                                             inputUser.equals("+251946196065", ignoreCase = true) ||
                                             inputPhone.equals("+251946196065", ignoreCase = true) ||
                                             inputPhone.equals("1000262934555", ignoreCase = true) ||
                                             inputPhone.equals("arebumuhammed050@gmail.com", ignoreCase = true)
                            val passMatch = inputPass == "a@rebU0mu"
                            
                            if (userMatch && passMatch) {
                                showAdminLoginDialog = false
                                viewModel.navigateTo("admin_dashboard")
                            } else {
                                adminLoginError = "Invalid administrative credentials. Please verify your Auth ID or Secret Password."
                            }
                        }
                    ) {
                        Text("Verify Credentials", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAdminLoginDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // API Indicator / Connection details panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isApiConfigured) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isApiConfigured) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                    contentDescription = "Gemini Key Status",
                    tint = if (isApiConfigured) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isApiConfigured) "Gemini Cloud Vetting Engine: LIVE" else "Gemini Engine: Simulation Sandbox Enabled",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isApiConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ==========================================
// FREELANCER DASHBOARD SCREEN
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FreelancerDashboardScreen(
    viewModel: FreelancerHubViewModel,
    onBack: () -> Unit
) {
    val currentFreelancer by viewModel.currentFreelancer.collectAsState()
    val freelancersList by viewModel.freelancers.collectAsState()
    val recommendedJobsList by viewModel.recommendedJobs.collectAsState()
    val applicationsList by viewModel.applications.collectAsState()
    val vettingUiState by viewModel.vettingState.collectAsState()

    var showApplyDialogJob by remember { mutableStateOf<Job?>(null) }
    var showProfileCreator by remember { mutableStateOf(false) }

    // Forms states for profile creation
    var newfName by remember { mutableStateOf("") }
    var newfEmail by remember { mutableStateOf("") }
    var newfBio by remember { mutableStateOf("") }
    var newfResume by remember { mutableStateOf("") }

    // Communication & English Vetting States
    var showCommSettings by remember { mutableStateOf(false) }
    var textCommunication by remember { mutableStateOf("Dear Safaricom Team,\nI am writing to express my enthusiastic interest in your remote development opportunity. Over the past 4 years, I have successfully designed offline-first database systems and beautiful responsive layouts. I prioritize exceptional clarity and timely updates in text channel communication. Sincerely, candidates.") }
    var audioTranscript by remember { mutableStateOf("Hello! In my previous engineering role, I led standup meetings and regularly presented technical demos directly to US-based product managers. This experience has significantly trained my spoken English fluency, tone, and remote collaboration professionalism.") }

    val milestonesList by viewModel.milestones.collectAsState()
    val allJobsList by viewModel.jobs.collectAsState()
    val isScraping by viewModel.isScraping.collectAsState()

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Freelancer Hub", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Quick profile switcher dropdown representation
                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Switch Task Profile: ",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        IconButton(
                            onClick = { showProfileCreator = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Create Profile", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Horizontal quick profiles strip
                Text(
                    text = "Active Onboarding Session Profile",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    freelancersList.forEach { f ->
                        val isSelected = f.id == currentFreelancer?.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectFreelancer(f.id) },
                            label = { Text(f.fullName, fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (f.isVetted) Icons.Default.Verified else Icons.Default.AccountCircle,
                                    contentDescription = "State",
                                    tint = if (f.isVetted) MaterialTheme.colorScheme.secondary else Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                val freelancer = currentFreelancer
                if (freelancer != null) {
                    // Profile Banner Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Avatar circle representation
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = freelancer.fullName.split(" ").map { it.take(1) }.joinToString(""),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = freelancer.fullName,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (freelancer.isVetted) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = "AI Vetted Badge",
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = freelancer.email,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }

                                // Badging status
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (freelancer.isVetted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                            else Color.Gray.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (freelancer.isVetted) "AI-VETTED" else "UNVETTED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (freelancer.isVetted) MaterialTheme.colorScheme.secondary
                                        else Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = freelancer.bio,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )

                            if (freelancer.portfolioUrl.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { }
                                ) {
                                    Icon(
                                        Icons.Default.Link,
                                        contentDescription = "Portfolio Link",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = freelancer.portfolioUrl,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Vetting Portal Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "AI",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Automated AI Vetting System",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (freelancer.isVetted) {
                                // Display vetting summary results
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Circular Rating Arc / Meter
                                    Box(
                                        modifier = Modifier
                                            .size(70.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${freelancer.vettingScore}",
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "out of 10",
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Vetting Score: ${getScoreRatingText(freelancer.vettingScore)} Candidate",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Proficiently analyzed by Ethio Freelancer Hub's Gemini Core.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Skills extracted
                                Text(
                                    text = "Extracted Hard Skills (Core 5)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    freelancer.vettedHardSkills.split(",").forEach { s ->
                                        if (s.trim().isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(s.trim(), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }

                                // Soft skills extracted
                                Text(
                                    text = "Analyzed Soft Skills",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    freelancer.vettedSoftSkills.split(",").forEach { s ->
                                        if (s.trim().isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(s.trim(), fontSize = 11.sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }

                                // Vetting Summary Description
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "AI Vetting Evaluation Summary",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = freelancer.vettingSummary,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(top = 4.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                // Re-run Vetting button
                                TextButton(
                                    onClick = { 
                                        viewModel.startVettingProcess(
                                            freelancer.id, 
                                            freelancer.originalResume.ifEmpty { "Certified Developer" },
                                            freelancer.bio
                                        )
                                    },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Re-vet", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Re-evaluate Resume", fontSize = 13.sp)
                                }

                            } else {
                                // Request vetting view
                                Text(
                                    text = "Your profile is NOT vet-verified yet. Global remote clients prioritize 'AI-Vetted' badge accounts to prevent fraud and ensure immediate skills capability.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Resume Box
                                OutlinedTextField(
                                    value = freelancer.originalResume.ifEmpty { "EXPERIENCE SUMMARY:\n- 4 years backend / frontend engineer...\n- Deep knowledge of SQLite, Room database, Android development, REST API parsing.\n" },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Profile Resume Copy") },
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 5,
                                    textStyle = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Dynamic Soft Skills & English Vetting inputs (Requirement 2: AI Soft Skills & English Proficiency Analysis)
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable { showCommSettings = !showCommSettings },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.RecordVoiceOver, contentDescription = "Mic", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Communications & English Vetting Setup", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            }
                                            Icon(
                                                imageVector = if (showCommSettings) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = "Expand"
                                            )
                                        }

                                        if (showCommSettings) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Provide communicative text assets below. Gemini will evaluate text messages & transcripts for fluency, professionalism, tone, and active grammar alignment.",
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                            OutlinedTextField(
                                                value = textCommunication,
                                                onValueChange = { textCommunication = it },
                                                label = { Text("Client text communication sample", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                textStyle = TextStyle(fontSize = 11.sp),
                                                maxLines = 4
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            OutlinedTextField(
                                                value = audioTranscript,
                                                onValueChange = { audioTranscript = it },
                                                label = { Text("Simulated english audio transcript", fontSize = 11.sp) },
                                                modifier = Modifier.fillMaxWidth(),
                                                textStyle = TextStyle(fontSize = 11.sp),
                                                maxLines = 4
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = { 
                                        viewModel.startVettingProcess(
                                            freelancerId = freelancer.id, 
                                            resumeText = freelancer.originalResume.ifEmpty { "Experienced Android/Full-stack Dev with 4 years mobile experience" },
                                            bioText = freelancer.bio,
                                            textComm = textCommunication,
                                            audioTrans = audioTranscript
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("request_vetting_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Analyze Profile with English Vetting", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // --- ACTIVE MILESTONES & ESCROW BLOCK (Requirement 3: Milestone-Based Job Management & Requirement 1: Escrow) ---
                    val activeJobIds = applicationsList.filter { it.freelancerId == freelancer.id }.map { it.jobId }
                    val activeMilestones = milestonesList.filter { it.jobId in activeJobIds }

                    if (activeMilestones.isNotEmpty()) {
                        Text(
                            text = "My Milestone-Based Contracts & Escrows",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
                        )

                        activeMilestones.forEach { milestone ->
                            val linkedJob = allJobsList.find { it.id == milestone.jobId }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = milestone.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (linkedJob != null) {
                                                Text(
                                                    text = "Contract: ${linkedJob.title} (${linkedJob.companyName})",
                                                    fontSize = 11.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // Budget Text
                                        Text(
                                            text = "$${"%,.0f".format(milestone.budget)} USD",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Display Milestones deadline & Status row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Deadline & status
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Event,
                                                contentDescription = "Deadline",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Due: ${milestone.deadline}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }

                                        // Status & Escrow side
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Escrow badge (Requirement 1: Pending vs Approved)
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = if (milestone.escrowStatus == "APPROVED") Color(0xFF10B981).copy(alpha = 0.15f)
                                                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Escrow: ${milestone.escrowStatus}",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (milestone.escrowStatus == "APPROVED") Color(0xFF10B981)
                                                    else MaterialTheme.colorScheme.secondary
                                                )
                                            }

                                            // Progress status
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = when (milestone.status) {
                                                            "Completed" -> Color(0xFF10B981).copy(alpha = 0.15f)
                                                            "Under Review" -> Color(0xFF3B82F6).copy(alpha = 0.15f)
                                                            "In Progress" -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                                                            else -> Color.Gray.copy(alpha = 0.15f)
                                                        },
                                                        shape = RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = milestone.status.uppercase(),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (milestone.status) {
                                                        "Completed" -> Color(0xFF10B981)
                                                        "Under Review" -> Color(0xFF3B82F6)
                                                        "In Progress" -> Color(0xFFF59E0B)
                                                        else -> Color.Gray
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Freelancer actions (let them update milestone status!)
                                    if (milestone.status != "Completed" && milestone.status != "Under Review") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (milestone.status == "Not Started") {
                                                    TextButton(
                                                        onClick = { viewModel.updateMilestoneStatus(milestone, "In Progress") },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Start Milestone Work", fontSize = 11.sp)
                                                    }
                                                }
                                                if (milestone.status == "In Progress") {
                                                    Button(
                                                        onClick = { viewModel.updateMilestoneStatus(milestone, "Under Review") },
                                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Icon(Icons.Default.UploadFile, contentDescription = "Submit", modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Submit for Client Review", fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Recommended Gigs Feed & Global Scraper trigger
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Recommended Remote Gigs",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Button(
                            onClick = { viewModel.scrapeGlobalJobs() },
                            enabled = !isScraping,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f))
                        ) {
                            if (isScraping) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.Black, strokeWidth = 1.5.dp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scraping...", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.CloudQueue, contentDescription = "Scan", modifier = Modifier.size(12.dp), tint = Color.Black)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scan Global Jobs", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (recommendedJobsList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No jobs found.", color = Color.Gray)
                        }
                    } else {
                        recommendedJobsList.forEach { job ->
                            val app = applicationsList.find { it.jobId == job.id && it.freelancerId == freelancer.id }
                            
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = job.title,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${job.companyName} • Remote",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }

                                        Text(
                                            text = job.salaryRange,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = job.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Required: ${job.requiredSkills}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Application / Match State Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (app != null) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            color = if (app.matchPercentage >= 85) Color(0xFF10B981).copy(alpha = 0.15f)
                                                            else Color(0xFFF59E0B).copy(alpha = 0.15f),
                                                            shape = RoundedCornerShape(6.dp)
                                                        )
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${app.matchPercentage}% AI Compatability Match",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (app.matchPercentage >= 85) Color(0xFF10B981) else Color(0xFFD97706)
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        MaterialTheme.colorScheme.primaryContainer,
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = app.status.uppercase(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        } else {
                                            // Normal apply action
                                            Spacer(modifier = Modifier.width(1.dp))

                                            Button(
                                                onClick = { showApplyDialogJob = job },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.primary
                                                ),
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                            ) {
                                                Icon(Icons.Default.Send, contentDescription = "Apply", modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Apply via AI Smart Match", fontSize = 12.sp)
                                            }
                                        }
                                    }

                                    // Expand applied match reasoning
                                    if (app != null && app.matchExplanation.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Column(
                                            modifier = Modifier
                                                .background(
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = "Matchmaker Feedback:",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = app.matchExplanation,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Global Vetting Loading Modal overlay
            if (vettingUiState is VettingUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.padding(32.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Core Gemini Cloud Analysing...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Running automated technical resume evaluation, extracting competence scales, and compiling soft skills list.",
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to apply for job
    if (showApplyDialogJob != null) {
        val targetJob = showApplyDialogJob!!
        AlertDialog(
            onDismissRequest = { showApplyDialogJob = null },
            title = { Text("AI Matchmaker Core Apply") },
            text = {
                Text(
                    "Are you sure you want to apply for '${targetJob.title}' at ${targetJob.companyName}?\n\nThis will automatically invoke the remote Semantic AI Matchmaker to cross-reference your vetting parameters and skills against the job post to provide hiring recommendations."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentFreelancerId = currentFreelancer?.id
                        if (currentFreelancerId != null) {
                            viewModel.applyForJob(targetJob.id, currentFreelancerId)
                        }
                        showApplyDialogJob = null
                    }
                ) {
                    Text("Evaluate & Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApplyDialogJob = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Sheet representation to create custom profile
    if (showProfileCreator) {
        AlertDialog(
            onDismissRequest = { showProfileCreator = false },
            title = { Text("Create New Talent Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newfName,
                        onValueChange = { newfName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newfEmail,
                        onValueChange = { newfEmail = it },
                        label = { Text("Email Contact") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newfBio,
                        onValueChange = { newfBio = it },
                        label = { Text("Professional Title/Bio") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newfResume,
                        onValueChange = { newfResume = it },
                        label = { Text("Resume Copy Paste") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 6,
                        placeholder = { Text("Detail your background & tech stacks here...") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newfName.isNotEmpty() && newfEmail.isNotEmpty()) {
                            viewModel.createFreelancerProfile(
                                fullName = newfName,
                                email = newfEmail,
                                bio = newfBio,
                                resumeText = newfResume
                            )
                            // Reset
                            newfName = ""
                            newfEmail = ""
                            newfBio = ""
                            newfResume = ""
                            showProfileCreator = false
                        }
                    }
                ) {
                    Text("Create & Set Login")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileCreator = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun getScoreRatingText(score: Int): String {
    return when (score) {
        in 9..10 -> "Elite Platinum"
        in 7..8 -> "Verified Premium"
        in 5..6 -> "Verified Standard"
        else -> "Junior Assistant"
    }
}

// ==========================================
// CLIENT DASHBOARD SCREEN
// ==========================================
@Composable
fun ClientDashboardScreen(
    viewModel: FreelancerHubViewModel,
    onBack: () -> Unit
) {
    val currentClient by viewModel.currentClient.collectAsState()
    val clientsList by viewModel.clients.collectAsState()
    val freelancersList by viewModel.freelancers.collectAsState()
    val jobsList by viewModel.jobs.collectAsState()
    val applicationsList by viewModel.applications.collectAsState()
    val milestonesList by viewModel.milestones.collectAsState()

    var showPostJobDialog by remember { mutableStateOf(false) }

    // Selected job for candidate inspection
    var selectedJobForApplicationsId by remember { mutableStateOf<Int?>(null) }

    // Post job form states
    var jobTitle by remember { mutableStateOf("") }
    var jobDescription by remember { mutableStateOf("") }
    var jobSkillsRequired by remember { mutableStateOf("") }
    var jobBudget by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Client Dashboard", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                                onClick = { showPostJobDialog = true },
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.Black
                            ) {
                Icon(imageVector = Icons.Default.AddBusiness, contentDescription = "Post New Job")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Quick current company select
            Text(
                text = "My Business Profile",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                clientsList.forEach { c ->
                    val isSelected = c.id == currentClient?.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectClient(c.id) },
                        label = { Text(c.companyName) },
                        leadingIcon = {
                            Icon(Icons.Default.Business, contentDescription = "Active", modifier = Modifier.size(14.dp))
                        }
                    )
                }
            }

            val client = currentClient
            if (client != null) {
                // Client Details Hero Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.secondary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = client.logoText,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = client.companyName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${client.industry} • ${client.location}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = client.subscriptionTier.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Active Job Posts Listed
                Text(
                    text = "My Posted Gigs & Applicants",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val clientJobs = jobsList.filter { it.clientId == client.id }

                if (clientJobs.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.PostAdd, contentDescription = "Add", tint = Color.Gray, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No jobs posted yet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Post a new project using the floating action button to find candidates.", fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    clientJobs.forEach { job ->
                        val isInspected = selectedJobForApplicationsId == job.id
                        val jobsApps = applicationsList.filter { it.jobId == job.id }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clickable {
                                    selectedJobForApplicationsId = if (isInspected) null else job.id
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isInspected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.08f)
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isInspected) 1.5.dp else 1.dp,
                                color = if (isInspected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = job.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Required: ${job.requiredSkills}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${jobsApps.size} Applications",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // If click to inspect, display the smart matching applicants side
                                if (isInspected) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                                    // --- CLIENT SIDE PORTAL OF MILESTONES & ESCROW PAYOUTS (Requirement 3 & Requirement 1) ---
                                    val jobMilestones = milestonesList.filter { it.jobId == job.id }
                                    if (jobMilestones.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Split Job Milestones & Client Escrow Security",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        jobMilestones.forEach { milestone ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                                ),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = milestone.title,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                text = "Due: ${milestone.deadline}",
                                                                fontSize = 11.sp,
                                                                color = Color.Gray
                                                            )
                                                        }

                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        
                                                        Text(
                                                            text = "$${"%,.0f".format(milestone.budget)} USD",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.secondary
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        // Badges
                                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            // Escrow Status (PENDING or APPROVED)
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(
                                                                        color = if (milestone.escrowStatus == "APPROVED") Color(0xFF10B981).copy(alpha = 0.15f)
                                                                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                                                        shape = RoundedCornerShape(4.dp)
                                                                    )
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "Escrow: ${milestone.escrowStatus}",
                                                                    fontSize = 9.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (milestone.escrowStatus == "APPROVED") Color(0xFF10B981)
                                                                    else MaterialTheme.colorScheme.secondary
                                                                )
                                                            }

                                                            // Milestone Status (Not Started, In Progress, Under Review, Completed)
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(
                                                                        color = when (milestone.status) {
                                                                            "Completed" -> Color(0xFF10B981).copy(alpha = 0.15f)
                                                                            "Under Review" -> Color(0xFF3B82F6).copy(alpha = 0.15f)
                                                                            "In Progress" -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                                                                            else -> Color.Gray.copy(alpha = 0.15f)
                                                                        },
                                                                        shape = RoundedCornerShape(4.dp)
                                                                    )
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = milestone.status.uppercase(),
                                                                    fontSize = 9.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = when (milestone.status) {
                                                                        "Completed" -> Color(0xFF10B981)
                                                                        "Under Review" -> Color(0xFF3B82F6)
                                                                        "In Progress" -> Color(0xFFF59E0B)
                                                                        else -> Color.Gray
                                                                    }
                                                                )
                                                            }
                                                        }

                                                        // Escrow Action button for Cleared / Review state
                                                        if (milestone.escrowStatus == "PENDING" && (milestone.status == "Under Review" || milestone.status == "Completed")) {
                                                            Button(
                                                                onClick = { viewModel.approveMilestoneEscrow(milestone) },
                                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                                                shape = RoundedCornerShape(6.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                            ) {
                                                                Icon(Icons.Default.LockOpen, contentDescription = "Release", modifier = Modifier.size(12.dp), tint = Color.White)
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text("Release Escrow ($${"%.0f".format(milestone.budget)})", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "AI Smart Matchmaker Hiring Recommendations",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )

                                    if (jobsApps.isEmpty()) {
                                        Text(
                                            text = "No applications received. Switch to Freelancer view and apply for this job to trigger compatibility algorithms!",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    } else {
                                        jobsApps.forEach { app ->
                                            val candidate = freelancersList.find { it.id == app.freelancerId }
                                            if (candidate != null) {
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp),
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = MaterialTheme.colorScheme.surface
                                                    ),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(32.dp)
                                                                        .background(
                                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                                                            CircleShape
                                                                        ),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = candidate.fullName.split(" ").map { it.take(1) }.joinToString(""),
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                }
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Column {
                                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                                        Text(candidate.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                                        if (candidate.isVetted) {
                                                                            Spacer(modifier = Modifier.width(4.dp))
                                                                            Icon(
                                                                                Icons.Default.Verified,
                                                                                contentDescription = "Vetted",
                                                                                tint = MaterialTheme.colorScheme.secondary,
                                                                                modifier = Modifier.size(14.dp)
                                                                            )
                                                                        }
                                                                    }
                                                                    Text("Vetting Score: ${candidate.vettingScore}/10", fontSize = 11.sp, color = Color.Gray)
                                                                }
                                                            }

                                                            // Large Compat Match chip
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(
                                                                        color = if (app.matchPercentage >= 85) Color(0xFF10B981).copy(alpha = 0.15f)
                                                                        else Color(0xFFF59E0B).copy(alpha = 0.15f),
                                                                        shape = RoundedCornerShape(6.dp)
                                                                    )
                                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                                            ) {
                                                                Text(
                                                                    text = "${app.matchPercentage}% Compatibility",
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (app.matchPercentage >= 85) Color(0xFF10B981) else Color(0xFFD97706)
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        // Explanation Reasoning
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(
                                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f),
                                                                    RoundedCornerShape(6.dp)
                                                                )
                                                                .padding(8.dp)
                                                        ) {
                                                            Text(
                                                                text = app.matchExplanation,
                                                                fontSize = 11.sp,
                                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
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
            }
        }
    }

    // Post Job Form Dialog
    if (showPostJobDialog) {
        val client = currentClient
        AlertDialog(
            onDismissRequest = { showPostJobDialog = false },
            title = { Text("Post Remote Gig Opportunity", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("Job Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jobBudget,
                        onValueChange = { jobBudget = it },
                        label = { Text("Salary Range (e.g. $3,000 - $4,500 / mo)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = jobSkillsRequired,
                        onValueChange = { jobSkillsRequired = it },
                        label = { Text("Required Skill Tags (Comma-separated)") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Kotlin, Compose, Room DB") }
                    )
                    OutlinedTextField(
                        value = jobDescription,
                        onValueChange = { jobDescription = it },
                        label = { Text("Detailed Job Description") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clientId = client?.id
                        if (clientId != null && jobTitle.isNotEmpty() && jobDescription.isNotEmpty()) {
                            viewModel.postJob(
                                title = jobTitle,
                                description = jobDescription,
                                requiredSkills = jobSkillsRequired,
                                salaryRange = jobBudget,
                                clientId = clientId
                            )
                            // Reset
                            jobTitle = ""
                            jobBudget = ""
                            jobSkillsRequired = ""
                            jobDescription = ""
                            showPostJobDialog = false
                        }
                    }
                ) {
                    Text("Publish Gig")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPostJobDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==========================================
// SUPER ADMIN DASHBOARD SCREEN (Requirement 5)
// ==========================================
@Composable
fun AdminDashboardScreen(
    viewModel: FreelancerHubViewModel,
    onBack: () -> Unit
) {
    val jobsList by viewModel.jobs.collectAsState()
    val freelancersList by viewModel.freelancers.collectAsState()
    val milestonesList by viewModel.milestones.collectAsState()
    val isScraping by viewModel.isScraping.collectAsState()

    var selectedAdminTab by remember { mutableStateOf("metrics") } // "metrics", "escrow", "freelancers"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Area",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hub Control Room (Admin)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Log Out")
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ROLE: SUPER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Tab Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple("metrics", "Platform Stats", Icons.Default.InsertChart),
                    Triple("escrow", "Escrow & Payouts", Icons.Default.AccountBalanceWallet),
                    Triple("freelancers", "Vetted Talent", Icons.Default.SupervisorAccount)
                ).forEach { (tabId, label, icon) ->
                    val isSelected = selectedAdminTab == tabId
                    Button(
                        onClick = { selectedAdminTab = tabId },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary 
                                             else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary 
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedAdminTab) {
                    "metrics" -> {
                        // Header info
                        item {
                            Text(
                                text = "Platform Financials & Metrics",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Calculate totals
                        val exchangeRate = 120.50
                        val pendingMilestones = milestonesList.filter { it.escrowStatus == "PENDING" }
                        val approvedMilestones = milestonesList.filter { it.escrowStatus == "APPROVED" }

                        val totalPendingUsd = pendingMilestones.sumOf { it.budget }
                        val totalPendingEtb = totalPendingUsd * exchangeRate

                        val totalCommissionUsd = approvedMilestones.sumOf { it.budget * 0.10 }
                        val totalCommissionEtb = totalCommissionUsd * exchangeRate

                        val totalPayoutsUsd = approvedMilestones.sumOf { it.budget * 0.90 }
                        val totalPayoutsEtb = totalPayoutsUsd * exchangeRate

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Locked Card
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Icon(Icons.Default.Lock, contentDescription = "Hold", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Total Escrow Held", fontSize = 11.sp, color = Color.Gray)
                                        Text("$${"%,.0f".format(totalPendingUsd)} USD", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                        Text("${"%,.0f".format(totalPendingEtb)} ETB", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                    }
                                }

                                // Commission Card
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Icon(Icons.Default.MonetizationOn, contentDescription = "Fee", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Platform Commission (10%)", fontSize = 11.sp, color = Color.Gray)
                                        Text("$${"%,.1f".format(totalCommissionUsd)} USD", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                                        Text("${"%,.0f".format(totalCommissionEtb)} ETB", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f))
                                    }
                                }
                            }
                        }

                        item {
                            // Total Disbursements
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(Color(0xFF10B981).copy(alpha = 0.1f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Payment, contentDescription = "Payouts", tint = Color(0xFF10B981))
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("Total Disbursed Freelancer Payouts", fontSize = 12.sp, color = Color.Gray)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("$${"%,.0f".format(totalPayoutsUsd)} USD (~${"%,.0f".format(totalPayoutsEtb)} ETB)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                        }
                                        Text("Calculated using standard local rail CBE/Telebirr disbursements.", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }

                        // Scraper Control Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CloudQueue, contentDescription = "Scrape", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("AI Global Job Scraper (Requirement C)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text("Fetches real-time remote specifications suitable for local talents.", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF3B82F6).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("CRON ACTIVE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B82F6))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = { viewModel.scrapeGlobalJobs() },
                                        enabled = !isScraping,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        if (isScraping) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Scraping Global Platforms...")
                                        } else {
                                            Icon(Icons.Default.Cached, contentDescription = "Fetch", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Trigger Simulated Scraper Cron Work")
                                        }
                                    }
                                    Text(
                                        text = "Upon execution, this parses Upwork and global sources via Gemini, updates our SQLite listings feed, and prepares contract escrows.",
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    "escrow" -> {
                        item {
                            Text(
                                text = "Milestone Escrows & Disbursed Payouts",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        if (milestonesList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No active contract milestones found.", fontSize = 13.sp, color = Color.Gray)
                                }
                            }
                        } else {
                            items(milestonesList) { milestone ->
                                val linkedJob = jobsList.find { it.id == milestone.jobId }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 2.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = milestone.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (linkedJob != null) {
                                                    Text(
                                                        text = "Contract: ${linkedJob.title} (${linkedJob.companyName})",
                                                        fontSize = 11.sp,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "$${"%,.0f".format(milestone.budget)} USD",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Financial Payout Analytics (Requirement D)
                                        val exchangeRate = 120.50
                                        val grossEtb = milestone.budget * exchangeRate
                                        val feeEtb = grossEtb * 0.10
                                        val netDisbursed = grossEtb - feeEtb

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Forex Conversion Rate:", fontSize = 10.sp, color = Color.Gray)
                                                    Text("1 USD = $exchangeRate ETB", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Gross Conversion Amount:", fontSize = 10.sp, color = Color.Gray)
                                                    Text("${"%,.2f".format(grossEtb)} Birr", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Admin Commission Fee (10% deduction):", fontSize = 10.sp, color = Color.Gray)
                                                    Text("-${"%,.2f".format(feeEtb)} Birr", fontSize = 10.sp, color = Color.Red)
                                                }
                                                Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Net Payout Transfer Amount:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                                    Text("${"%,.2f".format(netDisbursed)} Birr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                // Escrow badge status
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            color = if (milestone.escrowStatus == "APPROVED") Color(0xFF10B981).copy(alpha = 0.15f)
                                                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                                            shape = RoundedCornerShape(4.dp)
                                                        )
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "ESCROW: ${milestone.escrowStatus}",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (milestone.escrowStatus == "APPROVED") Color(0xFF10B981)
                                                        else MaterialTheme.colorScheme.secondary
                                                    )
                                                }

                                                // Progress Status
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            color = when (milestone.status) {
                                                                "Completed" -> Color(0xFF10B981).copy(alpha = 0.15f)
                                                                "Under Review" -> Color(0xFF3B82F6).copy(alpha = 0.15f)
                                                                else -> Color.Gray.copy(alpha = 0.15f)
                                                            },
                                                            shape = RoundedCornerShape(4.dp)
                                                        )
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = milestone.status.uppercase(),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when (milestone.status) {
                                                            "Completed" -> Color(0xFF10B981)
                                                            "Under Review" -> Color(0xFF3B82F6)
                                                            else -> Color.Gray
                                                        }
                                                    )
                                                }
                                            }

                                            // Super Admin actions - force approval of escrows (Requirement D/E)
                                            if (milestone.escrowStatus == "PENDING") {
                                                Button(
                                                    onClick = { viewModel.approveMilestoneEscrow(milestone) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Icon(Icons.Default.LockOpen, contentDescription = "Force Release", modifier = Modifier.size(10.dp), tint = Color.White)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Disburse Payouts", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                // Transfer status receipt indicator
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Verified, contentDescription = "Completed", tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("DISBURSED via CBE/Telebirr", fontSize = 10.sp, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "freelancers" -> {
                        item {
                            Text(
                                text = "Verified Talents & AI Authenticities",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        if (freelancersList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No registered freelancers recorded in the system.", fontSize = 13.sp, color = Color.Gray)
                                }
                            }
                        } else {
                            items(freelancersList) { freelancer ->
                                val initials = freelancer.fullName.split(" ").map { it.take(1) }.joinToString("").take(2)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 2.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Avatar
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = initials,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = freelancer.fullName,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    if (freelancer.isVetted) {
                                                        Icon(
                                                            imageVector = Icons.Default.Verified,
                                                            contentDescription = "Vetted",
                                                            tint = MaterialTheme.colorScheme.secondary,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                                Text(text = freelancer.email, fontSize = 11.sp, color = Color.Gray)
                                            }

                                            // Score indicator
                                            if (freelancer.isVetted) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "Score: ${freelancer.vettingScore}/10",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color.Gray.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "NOT VETTED",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                        }

                                        if (freelancer.isVetted) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Plagiarism & Authentic details (Module B)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Communication English Grade:", fontSize = 11.sp, color = Color.Gray)
                                                Box(
                                                    modifier = Modifier
                                                        .background(Color(0xFF3B82F6).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "Grade: ${freelancer.communicationGrade}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF3B82F6)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Portfolio Plagiarism Match:", fontSize = 11.sp, color = Color.Gray)
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            if (freelancer.portfolioPlagiarismScore < 15) Color(0xFF10B981).copy(alpha = 0.15f)
                                                            else Color(0xFFF59E0B).copy(alpha = 0.15f),
                                                            RoundedCornerShape(4.dp)
                                                        )
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "${freelancer.portfolioPlagiarismScore}% Match (Authentic)",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (freelancer.portfolioPlagiarismScore < 15) Color(0xFF10B981) else Color(0xFFF59E0B)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Text(
                                                text = freelancer.portfolioPlagiarismExpl,
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                style = TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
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
