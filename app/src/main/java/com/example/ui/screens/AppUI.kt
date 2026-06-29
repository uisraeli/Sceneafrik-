package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.*
import com.example.ui.AppScreen
import com.example.ui.LoanViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppUI(viewModel: LoanViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val hasAnyUser by viewModel.hasAnyUser.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current

    // Observe toast state
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearToast()
        }
    }

    // Wrap the app in our custom theme based on database settings
    val isDark = settings.themeMode == "Dark"
    MyApplicationTheme(darkTheme = isDark) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when {
                !isLoggedIn -> {
                    when (currentScreen) {
                        AppScreen.Register -> RegisterScreen(viewModel)
                        AppScreen.ForgotPassword -> ForgotPasswordScreen(viewModel)
                        else -> LoginScreen(viewModel)
                    }
                }
                else -> {
                    // Authenticated Layout with Sidebar & Header
                    AuthenticatedLayout(viewModel)
                }
            }
        }
    }
}

// === Login Screen ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: LoanViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // High-end app icon wrapper
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Loan Manager Pro",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Secure Personal Lender Dashboard",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sign In",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.login(username, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Secure Access", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { viewModel.navigateTo(AppScreen.ForgotPassword) }) {
                        Text("Forgot Password / Use Recovery Key", color = MaterialTheme.colorScheme.primary)
                    }

                    TextButton(onClick = { viewModel.navigateTo(AppScreen.Register) }) {
                        Text("Create Admin Account", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

// === Register Screen ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: LoanViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var recoveryKey by remember { mutableStateOf("") }

    // Auto-generate recovery key initially
    LaunchedEffect(Unit) {
        if (recoveryKey.isBlank()) {
            val keys = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"
            recoveryKey = (1..8).map { keys.random() }.joinToString("")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Shield",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Setup Administrator",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Secure local master key generation",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Admin Username") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Admin Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = recoveryKey,
                        onValueChange = { recoveryKey = it },
                        label = { Text("Recovery Key (Store securely!)") },
                        leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.register(username, password, recoveryKey) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Create Secure Database", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = { viewModel.navigateTo(AppScreen.Login) }) {
                        Text("Back to Login", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// === Forgot Password Screen ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(viewModel: LoanViewModel) {
    var username by remember { mutableStateOf("") }
    var recoveryKey by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(60.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Recovery Portal",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = recoveryKey,
                        onValueChange = { recoveryKey = it },
                        label = { Text("Recovery Key") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.recoverPassword(username, recoveryKey, newPassword) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Reset & Verify", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = { viewModel.navigateTo(AppScreen.Login) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Return to Login", textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

// === MAIN AUTHENTICATED SYSTEM LAYOUT ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedLayout(viewModel: LoanViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val loggedInUser by viewModel.loggedInUser.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val loans by viewModel.loans.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val selectedCustomerId by viewModel.selectedCustomerId.collectAsState()
    val selectedLoanId by viewModel.selectedLoanId.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var showQuickLoanDialog by remember { mutableStateOf(false) }
    var showQuickPaymentDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth > 768.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Permanently show Sidebar Menu for wide/tablet displays
            if (isTablet) {
                SidebarContent(viewModel = viewModel, currentScreen = currentScreen)
                VerticalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            }

            // Main display area
            Scaffold(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                topBar = {
                    TopNavigationBar(
                        viewModel = viewModel,
                        isTablet = isTablet,
                        username = loggedInUser,
                        onQuickLoanClick = { showQuickLoanDialog = true },
                        onQuickPaymentClick = { showQuickPaymentDialog = true }
                    )
                },
                bottomBar = {
                    // Show standard bottom navigation only on Compact/Mobile screens
                    if (!isTablet) {
                        BottomNavigationBar(viewModel = viewModel, currentScreen = currentScreen)
                    }
                },
                floatingActionButton = {
                    // Quick add action float button as per design
                    FloatingActionButton(
                        onClick = { showQuickLoanDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .padding(bottom = if (isTablet) 16.dp else 72.dp)
                            .testTag("fab_add_loan")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Loan")
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.Dashboard -> DashboardView(
                                viewModel = viewModel,
                                onQuickLoan = { showQuickLoanDialog = true },
                                onQuickPayment = { showQuickPaymentDialog = true }
                            )
                            AppScreen.Customers -> CustomersView(viewModel)
                            AppScreen.CustomerDetail -> CustomerDetailView(viewModel, selectedCustomerId ?: 0)
                            AppScreen.Loans -> LoansView(viewModel)
                            AppScreen.LoanDetail -> LoanDetailView(viewModel, selectedLoanId ?: "")
                            AppScreen.Payments -> PaymentsView(viewModel)
                            AppScreen.Reports -> ReportsView(viewModel)
                            AppScreen.TransactionHistory -> TransactionHistoryView(viewModel)
                            AppScreen.Settings -> SettingsView(viewModel)
                            AppScreen.Calculator -> CalculatorView(viewModel)
                            else -> DashboardView(viewModel, {}, {})
                        }
                    }
                }
            }
        }
    }

    // Quick Dialogs
    if (showQuickLoanDialog) {
        QuickAddLoanDialog(viewModel = viewModel, onDismiss = { showQuickLoanDialog = false })
    }

    if (showQuickPaymentDialog) {
        QuickPaymentDialog(viewModel = viewModel, onDismiss = { showQuickPaymentDialog = false })
    }
}

// === Sidebar Component ===
@Composable
fun SidebarContent(viewModel: LoanViewModel, currentScreen: AppScreen) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp)
    ) {
        // App header / branding
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Loan Manager",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "LENDER PREMIUM",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Navigation Items
        val items = listOf(
            SidebarItem("Dashboard", Icons.Default.Home, AppScreen.Dashboard),
            SidebarItem("Customers", Icons.Default.Person, AppScreen.Customers),
            SidebarItem("Loans", Icons.Default.ShoppingCart, AppScreen.Loans),
            SidebarItem("Payments", Icons.Default.AddCircle, AppScreen.Payments),
            SidebarItem("Calculator", Icons.Default.Calculate, AppScreen.Calculator),
            SidebarItem("Reports", Icons.Default.List, AppScreen.Reports),
            SidebarItem("Activities", Icons.Default.Build, AppScreen.TransactionHistory),
            SidebarItem("Settings", Icons.Default.Settings, AppScreen.Settings)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items) { item ->
                val selected = currentScreen == item.screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable { viewModel.navigateTo(item.screen) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = item.title,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 16.dp))

        // Logout Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { viewModel.logout() }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Logout",
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Logout",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }
    }
}

data class SidebarItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val screen: AppScreen)

// === Bottom Navigation for Mobile ===
@Composable
fun BottomNavigationBar(viewModel: LoanViewModel, currentScreen: AppScreen) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            SidebarItem("Home", Icons.Default.Home, AppScreen.Dashboard),
            SidebarItem("Clients", Icons.Default.Person, AppScreen.Customers),
            SidebarItem("Calculator", Icons.Default.Calculate, AppScreen.Calculator),
            SidebarItem("Loans", Icons.Default.ShoppingCart, AppScreen.Loans),
            SidebarItem("Settings", Icons.Default.Settings, AppScreen.Settings)
        )

        items.forEach { item ->
            val selected = currentScreen == item.screen
            NavigationBarItem(
                selected = selected,
                onClick = { viewModel.navigateTo(item.screen) },
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

// === Top Navigation Bar ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopNavigationBar(
    viewModel: LoanViewModel,
    isTablet: Boolean,
    username: String,
    onQuickLoanClick: () -> Unit,
    onQuickPaymentClick: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val loans by viewModel.loans.collectAsState()
    val currency = viewModel.settings.collectAsState().value.currency

    // Active overdue and alert indicators
    val overdueLoans = loans.filter { it.status == "Overdue" }
    var showNotificationPopup by remember { mutableStateOf(false) }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        title = {
            if (isTablet) {
                // Large Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search by customer, phone, status or ID...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .width(420.dp)
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = username.take(2).uppercase(),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Personal Lender",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Loan Pro",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        actions = {
            // Quick action buttons
            if (isTablet) {
                Button(
                    onClick = onQuickLoanClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Issue Loan", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onQuickPaymentClick,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Record Payment", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

            // Notification / Alert Bell with badge
            Box {
                IconButton(onClick = { showNotificationPopup = !showNotificationPopup }) {
                    BadgedBox(
                        badge = {
                            if (overdueLoans.isNotEmpty()) {
                                Badge { Text(overdueLoans.size.toString()) }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                    }
                }

                // Small alert dropdown dialog
                if (showNotificationPopup) {
                    Dialog(onDismissRequest = { showNotificationPopup = false }) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .width(300.dp)
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "System Alerts & Warnings",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                if (overdueLoans.isEmpty()) {
                                    Text(
                                        text = "All loans are healthy and up-to-date!",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                } else {
                                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                                        items(overdueLoans) { o ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Warning,
                                                    contentDescription = null,
                                                    tint = Color.Red,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        o.customerName,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Text(
                                                        "${o.id} overdue: $currency${o.totalAmount}",
                                                        fontSize = 11.sp,
                                                        color = Color.Red
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { showNotificationPopup = false },
                                    modifier = Modifier.align(Alignment.End),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Dismiss", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Profile initials
            Box(
                modifier = Modifier
                    .padding(end = 16.dp, start = 8.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = username.take(2).uppercase().ifEmpty { "JD" },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    )
}

// === DASHBOARD SCREEN VIEW ===
@Composable
fun DashboardView(
    viewModel: LoanViewModel,
    onQuickLoan: () -> Unit,
    onQuickPayment: () -> Unit
) {
    val customers by viewModel.customers.collectAsState()
    val loans by viewModel.loans.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    // Math calculations
    val totalMoneyGiven = loans.sumOf { it.principalAmount }
    val totalInterestEarned = loans.sumOf { it.interestAmount }
    val totalMoneyCollected = payments.sumOf { it.amountPaid }
    val outstandingBalance = (totalMoneyGiven + totalInterestEarned) - totalMoneyCollected

    val activeLoans = loans.count { it.status == "Active" || it.status == "Overdue" }
    val completedLoans = loans.count { it.status == "Paid" }
    val overdueLoans = loans.count { it.status == "Overdue" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_loan_banner),
                        contentDescription = "Background",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f
                    )
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "Personal Portfolio Overview",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Lending performance looking healthy today.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        ) {
                            Button(
                                onClick = onQuickLoan,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Add New Loan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onQuickPayment,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Record Repayment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.navigateTo(AppScreen.Calculator) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Calculator", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Summary Statistics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "LENDING METRICS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )

                // Grid layout responsive
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "Total Lent",
                        value = "$currency${String.format("%,.2f", totalMoneyGiven)}",
                        backgroundColor = LightCardMuted1,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Interest Earned",
                        value = "$currency${String.format("%,.2f", totalInterestEarned)}",
                        backgroundColor = LightCardMuted2,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "Total Collected",
                        value = "$currency${String.format("%,.2f", totalMoneyCollected)}",
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Outstanding Balance",
                        value = "$currency${String.format("%,.2f", outstandingBalance)}",
                        valueColor = if (overdueLoans > 0) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurface,
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStatCard(label = "Active Loans", value = activeLoans.toString(), modifier = Modifier.weight(1f))
                    MiniStatCard(label = "Completed", value = completedLoans.toString(), modifier = Modifier.weight(1f))
                    MiniStatCard(label = "Clients", value = customers.size.toString(), modifier = Modifier.weight(1f))
                }
            }
        }

        // Performance Chart Section (Custom Drawn)
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Companion.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Collection Performance Trends",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "MONTHLY",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Draw a custom financial bar chart
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Jan - Jun mock distribution relative heights
                        val heights = listOf(0.4f, 0.6f, 0.45f, 0.8f, 0.95f, 0.55f)
                        heights.forEachIndexed { idx, h ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight(h)
                                        .width(28.dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            if (idx == 4) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                                        )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val labels = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN")
                        labels.forEach { label ->
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Urgent Action Items & Recent Loans
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "UPCOMING LOAN DUE DATES",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )

                val activeOrOverdue = loans.filter { it.status == "Active" || it.status == "Overdue" }
                    .sortedBy { it.dueDate }
                    .take(3)

                if (activeOrOverdue.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No upcoming loan due dates",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    activeOrOverdue.forEach { loan ->
                        val isOverdue = System.currentTimeMillis() > loan.dueDate
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.navigateTo(AppScreen.LoanDetail, loanId = loan.id) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isOverdue) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = loan.customerName.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOverdue) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(loan.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "Due: ${formatDate(loan.dueDate)} • ${loan.id}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$currency${loan.totalAmount}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isOverdue) Color(0xFFFEE2E2) else Color(0xFFFEF3C7)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isOverdue) "Overdue" else "Pending",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOverdue) Color(0xFFDC2626) else Color(0xFFD97706)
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

// === CUSTOMER LIST MODULE ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersView(viewModel: LoanViewModel) {
    val customers by viewModel.customers.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = customers.filter {
        it.fullName.contains(searchQuery, ignoreCase = true) ||
                it.phone.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Customer Base", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${filtered.size} records found", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Customer")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // In-line Search bar for fast access
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            label = { Text("Quick filter by name/phone...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No customers found. Tap 'Add Customer' to get started!")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered) { customer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.navigateTo(AppScreen.CustomerDetail, customerId = customer.id)
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    customer.fullName.take(2).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(customer.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(customer.phone, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CustomerDialog(viewModel = viewModel, onDismiss = { showAddDialog = false })
    }
}

// === CUSTOMER DETAIL PROFILE VIEW ===
@Composable
fun CustomerDetailView(viewModel: LoanViewModel, customerId: Long) {
    val customers by viewModel.customers.collectAsState()
    val loans by viewModel.loans.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    val customer = customers.find { it.id == customerId }
    val customerLoans = loans.filter { it.customerId == customerId }

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (customer == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Customer details not found.")
        }
        return
    }

    val totalLent = customerLoans.sumOf { it.principalAmount }
    val totalPaid = payments.filter { p -> customerLoans.any { l -> l.id == p.loanId } }.sumOf { it.amountPaid }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Back Button Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Profile", tint = Color.Red)
                    }
                }
            }
        }

        // Customer Profile Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                customer.fullName.take(2).uppercase(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(customer.fullName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text(customer.occupation, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))

                    ContactRow(icon = Icons.Default.Call, label = "Phone", value = customer.phone)
                    ContactRow(icon = Icons.Default.Send, label = "WhatsApp", value = customer.whatsapp)
                    ContactRow(icon = Icons.Default.Email, label = "Email", value = customer.email)
                    ContactRow(icon = Icons.Default.LocationOn, label = "Address", value = customer.address)
                    ContactRow(icon = Icons.Default.Info, label = "National ID", value = customer.nationalId.ifEmpty { "N/A" })
                    ContactRow(icon = Icons.Default.Star, label = "Business", value = customer.businessName.ifEmpty { "N/A" })

                    if (customer.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Notes:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(customer.notes, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Financial Stats
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Total Borrowed", fontSize = 11.sp, color = Color.Gray)
                        Text("$currency$totalLent", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Total Repaid", fontSize = 11.sp, color = Color.Gray)
                        Text("$currency$totalPaid", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF16A34A))
                    }
                }
            }
        }

        // Active Loans list for this customer
        item {
            Text("Active & Past Loans", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        if (customerLoans.isEmpty()) {
            item {
                Text("No loan contracts issued for this client.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            items(customerLoans) { loan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.navigateTo(AppScreen.LoanDetail, loanId = loan.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(loan.id, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Issued: ${formatDate(loan.dateGiven)}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("$currency${loan.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            LoanStatusBadge(status = loan.status)
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        CustomerDialog(viewModel = viewModel, existingCustomer = customer, onDismiss = { showEditDialog = false })
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Customer?") },
            text = { Text("Are you sure you want to delete ${customer.fullName}? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomer(customer)
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, size = 16.dp, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(10.dp))
        Text("$label: ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(value, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// Icon helper workaround to allow setting size
@Composable
fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    size: androidx.compose.ui.unit.Dp,
    tint: Color
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        tint = tint
    )
}

// === LOANS CONTRACTS MODULE ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoansView(viewModel: LoanViewModel) {
    val loans by viewModel.loans.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val loansFilter by viewModel.loansFilter.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    var showAddLoanDialog by remember { mutableStateOf(false) }

    // Multi-criteria filter based on status, search string, and timeline
    val filtered = loans.filter { loan ->
        val matchQuery = loan.customerName.contains(searchQuery, ignoreCase = true) ||
                loan.id.contains(searchQuery, ignoreCase = true) ||
                loan.purpose.contains(searchQuery, ignoreCase = true)

        val matchFilter = when (loansFilter) {
            "All" -> true
            "Active" -> loan.status == "Active"
            "Paid" -> loan.status == "Paid"
            "Overdue" -> loan.status == "Overdue"
            "Cancelled" -> loan.status == "Cancelled"
            "This Week" -> {
                val weekAgo = System.currentTimeMillis() - (7 * 24 * 3600 * 1000L)
                loan.dateGiven >= weekAgo
            }
            "This Month" -> {
                val monthAgo = System.currentTimeMillis() - (30 * 24 * 3600 * 1000L)
                loan.dateGiven >= monthAgo
            }
            "This Year" -> {
                val yearAgo = System.currentTimeMillis() - (365 * 24 * 3600 * 1000L)
                loan.dateGiven >= yearAgo
            }
            else -> true
        }
        matchQuery && matchFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Loan Ledger", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${filtered.size} contracts active", fontSize = 12.sp, color = Color.Gray)
            }
            Button(
                onClick = { showAddLoanDialog = true },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Issue Loan")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Advanced filter horizontal chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf("All", "Active", "Paid", "Overdue", "Cancelled", "This Week", "This Month", "This Year")
            filters.forEach { f ->
                val selected = loansFilter == f
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setLoansFilter(f) },
                    label = { Text(f, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No loans matching criteria.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered) { loan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(AppScreen.LoanDetail, loanId = loan.id) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            loan.customerName.take(2).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(loan.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(loan.id, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                LoanStatusBadge(status = loan.status)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Principal", fontSize = 11.sp, color = Color.Gray)
                                    Text("$currency${loan.principalAmount}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Column {
                                    Text("Interest Rate", fontSize = 11.sp, color = Color.Gray)
                                    Text("${loan.interestRate}% (${loan.interestType})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Contract Due", fontSize = 11.sp, color = Color.Gray)
                                    Text("$currency${loan.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddLoanDialog) {
        QuickAddLoanDialog(viewModel = viewModel, onDismiss = { showAddLoanDialog = false })
    }
}

// === LOAN DETAILS contract page ===
@Composable
fun LoanDetailView(viewModel: LoanViewModel, loanId: String) {
    val context = LocalContext.current
    val loans by viewModel.loans.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    val loan = loans.find { it.id == loanId }
    val loanPayments = payments.filter { it.loanId == loanId }

    var showAddPaymentRecord by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (loan == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loan profile not found.")
        }
        return
    }

    val totalPaid = loanPayments.sumOf { it.amountPaid }
    val remainingBalance = loan.totalAmount - totalPaid
    val progress = if (loan.totalAmount > 0) (totalPaid / loan.totalAmount).toFloat() else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Navigation Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Update Status Quick toggles
                    Button(
                        onClick = { showAddPaymentRecord = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Record Payment", fontSize = 11.sp)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete contract", tint = Color.Red)
                    }
                }
            }
        }

        // Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(loan.id, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("Client: ${loan.customerName}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        LoanStatusBadge(status = loan.status)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))

                    DetailRow(label = "Date Issued", value = formatDate(loan.dateGiven))
                    DetailRow(label = "Due Date", value = formatDate(loan.dueDate))
                    DetailRow(label = "Payment Frequency", value = loan.paymentFrequency)
                    DetailRow(label = "Purpose of Loan", value = loan.purpose)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Financial Summary Breakdown", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    DetailRow(label = "Principal Sum", value = "$currency${loan.principalAmount}")
                    DetailRow(label = "Interest sum rate", value = "${loan.interestRate}% (${loan.interestType})")
                    DetailRow(label = "Calculated Interest Amount", value = "$currency${loan.interestAmount}")
                    DetailRow(label = "Total Contract Sum", value = "$currency${loan.totalAmount}")

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Repayment Progress", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("${(progress * 100).toInt()}% Paid", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    DetailRow(label = "Total Paid to Date", value = "$currency$totalPaid")
                    DetailRow(label = "Outstanding Balance", value = "$currency$remainingBalance", valueColor = if (remainingBalance > 0) Color(0xFFDC2626) else Color.Gray)

                    if (loan.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Lender Notes:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(loan.notes, fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Print Statement / Share Action Buttons
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Export & Printing", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Customer receipts & ledger statements", fontSize = 11.sp, color = Color.Gray)
                    }
                    IconButton(onClick = {
                        val csv = "PaymentDate,Amount,ReceivedBy,Method\n" +
                                loanPayments.joinToString("\n") { "${formatDate(it.paymentDate)},${it.amountPaid},${it.receivedBy},${it.paymentMethod}" }
                        viewModel.exportReportToCSV(context, "Statement_${loan.id}", csv)
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share CSV Statement")
                    }
                }
            }
        }

        // Repayments ledger history
        item {
            Text("Repayment History Logs", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        if (loanPayments.isEmpty()) {
            item {
                Text("No payments recorded on this contract ledger.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            items(loanPayments) { pay ->
                var showPaymentDeleteConfirm by remember { mutableStateOf(false) }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Received: $currency${pay.amountPaid}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF16A34A))
                            Text("Method: ${pay.paymentMethod} • Ref: ${pay.receivedBy}", fontSize = 11.sp, color = Color.Gray)
                            Text("Date: ${formatDate(pay.paymentDate)}", fontSize = 11.sp, color = Color.Gray)
                            if (pay.notes.isNotEmpty()) {
                                Text("Note: ${pay.notes}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        IconButton(onClick = { showPaymentDeleteConfirm = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Payment", tint = Color.Red)
                        }
                    }
                }

                if (showPaymentDeleteConfirm) {
                    AlertDialog(
                        onDismissRequest = { showPaymentDeleteConfirm = false },
                        title = { Text("Delete Payment Entry?") },
                        text = { Text("Remove payment of $currency${pay.amountPaid}? This resets the loan balance.") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.deletePayment(pay)
                                    showPaymentDeleteConfirm = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) {
                                Text("Remove")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showPaymentDeleteConfirm = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAddPaymentRecord) {
        Dialog(onDismissRequest = { showAddPaymentRecord = false }) {
            var payAmt by remember { mutableStateOf("") }
            var payMethod by remember { mutableStateOf("Cash") }
            var payNotes by remember { mutableStateOf("") }

            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Add Repayment Entry", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = payAmt,
                        onValueChange = { payAmt = it },
                        label = { Text("Repayment Amount ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val methods = listOf("Cash", "Mobile Money", "Bank Transfer")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        methods.forEach { m ->
                            FilterChip(
                                selected = payMethod == m,
                                onClick = { payMethod = m },
                                label = { Text(m, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = payNotes,
                        onValueChange = { payNotes = it },
                        label = { Text("Payment Notes/Receipt Reference") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val amt = payAmt.toDoubleOrNull() ?: 0.0
                            viewModel.addPayment(loan.id, amt, payMethod, payNotes, System.currentTimeMillis())
                            showAddPaymentRecord = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Post Payment", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Loan Contract?") },
            text = { Text("Are you absolutely sure you want to delete loan ${loan.id}? This will permanently wipe all payment records for this ledger.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteLoan(loan)
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete Forever")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun DetailRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

// === PAYMENTS GENERAL SCREEN ===
@Composable
fun PaymentsView(viewModel: LoanViewModel) {
    val payments by viewModel.payments.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Transaction Receipts General Ledger", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No payments posted yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(payments) { pay ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Payment Received", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF16A34A))
                                Text("Contract ID: ${pay.loanId}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Date: ${formatDate(pay.paymentDate)}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$currency${pay.amountPaid}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(pay.paymentMethod, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// === REPORTS SCREEN MODULE ===
@Composable
fun ReportsView(viewModel: LoanViewModel) {
    val context = LocalContext.current
    val loans by viewModel.loans.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    var activeTab by remember { mutableStateOf("Daily") } // "Daily", "Weekly", "Monthly", "Yearly"

    // Process reporting metrics based on periods
    val now = System.currentTimeMillis()
    val interval = when (activeTab) {
        "Daily" -> 24 * 3600 * 1000L
        "Weekly" -> 7 * 24 * 3600 * 1000L
        "Monthly" -> 30 * 24 * 3600 * 1000L
        "Yearly" -> 365 * 24 * 3600 * 1000L
        else -> 24 * 3600 * 1000L
    }

    val periodicLoans = loans.filter { it.dateGiven >= now - interval }
    val periodicPayments = payments.filter { it.paymentDate >= now - interval }

    val totalLentSum = periodicLoans.sumOf { it.principalAmount }
    val totalCollectedSum = periodicPayments.sumOf { it.amountPaid }
    val outstandingSum = loans.filter { it.status == "Active" || it.status == "Overdue" }.sumOf { it.totalAmount } - payments.sumOf { it.amountPaid }
    val totalInterestEarned = periodicLoans.sumOf { it.interestAmount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Financial Periodic Reports", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = {
                    val csv = "Metric,Value\n" +
                            "Total Loans Given,$currency$totalLentSum\n" +
                            "Total Money Collected,$currency$totalCollectedSum\n" +
                            "Outstanding Loans,$currency$outstandingSum\n" +
                            "Interest Earned,$currency$totalInterestEarned\n" +
                            "Number of Payments,${periodicPayments.size}\n" +
                            "Active Loans,${loans.count { it.status == "Active" }}"

                    viewModel.exportReportToCSV(context, "${activeTab}_Financial", csv)
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Export Report", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Horizontal Segmented Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Daily", "Weekly", "Monthly", "Yearly").forEach { tab ->
                    val selected = activeTab == tab
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        label = { Text(tab, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("$activeTab Audit Ledger Metrics", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    DetailRow(label = "Total Loans Principal Given", value = "$currency$totalLentSum")
                    DetailRow(label = "Total Cash Collected", value = "$currency$totalCollectedSum")
                    DetailRow(label = "Total Active Interest Accrued", value = "$currency$totalInterestEarned")
                    DetailRow(label = "General Outstanding Portfolio Balance", value = "$currency$outstandingSum")
                    DetailRow(label = "Number of Payments Posted", value = periodicPayments.size.toString())
                    DetailRow(label = "New Loan Contracts Signed", value = periodicLoans.size.toString())
                }
            }
        }

        item {
            Text("Audit Log details for this period", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (periodicLoans.isEmpty() && periodicPayments.isEmpty()) {
            item {
                Text("No contract transactions logged for this selected time window.", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            items(periodicLoans) { loan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Issued Contract: ${loan.id}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("$currency${loan.totalAmount}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// === TRANSACTION HISTORY TIMELINE ===
@Composable
fun TransactionHistoryView(viewModel: LoanViewModel) {
    val txs by viewModel.transactions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Secure System Audit Logs", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Every secure data state modification is recorded.", fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        if (txs.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No logs available.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(txs) { tx ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("User: ${tx.user.ifEmpty { "System" }}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(formatDateTime(tx.timestamp), fontSize = 11.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tx.description, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// === SETTINGS SCREEN MODULE ===
@Composable
fun SettingsView(viewModel: LoanViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()

    var currency by remember { mutableStateOf(settings.currency) }
    var defaultRate by remember { mutableStateOf(settings.defaultInterestRate.toString()) }
    var defaultType by remember { mutableStateOf(settings.defaultInterestType) }
    var themeMode by remember { mutableStateOf(settings.themeMode) }

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    // Sync state initially when loaded
    LaunchedEffect(settings) {
        currency = settings.currency
        defaultRate = settings.defaultInterestRate.toString()
        defaultType = settings.defaultInterestType
        themeMode = settings.themeMode
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Settings & Configuration", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // App Defaults Config Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Lender Default Configurations", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it },
                        label = { Text("Currency Indicator Symbol") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = defaultRate,
                        onValueChange = { defaultRate = it },
                        label = { Text("Default Interest Rate") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Default Interest Type", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Percentage", "Flat").forEach { type ->
                            FilterChip(
                                selected = defaultType == type,
                                onClick = { defaultType = type },
                                label = { Text(type) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Theme Selector Mode", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Dark", "Light").forEach { theme ->
                            FilterChip(
                                selected = themeMode == theme,
                                onClick = { themeMode = theme },
                                label = { Text("$theme Theme") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val rate = defaultRate.toDoubleOrNull() ?: 10.0
                            viewModel.updateAppSettings(currency, rate, defaultType, themeMode)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save System Configuration", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Backup & Restore Database
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Secure Database Storage Backup", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Generate manual JSON secure dumps of customers, loan history tables, and preferences. You can import this file anytime to restore complete client lists.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.backupDataShare(context) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Backup & Export JSON DB", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    var showRestoreInput by remember { mutableStateOf(false) }
                    var restoreJsonText by remember { mutableStateOf("") }

                    if (!showRestoreInput) {
                        OutlinedButton(
                            onClick = { showRestoreInput = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Restore DB from JSON String")
                        }
                    } else {
                        OutlinedTextField(
                            value = restoreJsonText,
                            onValueChange = { restoreJsonText = it },
                            label = { Text("Paste JSON Backup string here") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (viewModel.restoreData(restoreJsonText)) {
                                        showRestoreInput = false
                                        restoreJsonText = ""
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Import Dump")
                            }
                            TextButton(
                                onClick = { showRestoreInput = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }

        // Passwords Mod Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Change Secure Admin Password", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password Key") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (viewModel.changePassword(oldPassword, newPassword)) {
                                oldPassword = ""
                                newPassword = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Update Security Key", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// === DIALOGS & SHAPES FOR USER CLIENT MANAGEMENT ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDialog(viewModel: LoanViewModel, existingCustomer: Customer? = null, onDismiss: () -> Unit) {
    var fullName by remember { mutableStateOf(existingCustomer?.fullName ?: "") }
    var phone by remember { mutableStateOf(existingCustomer?.phone ?: "") }
    var whatsapp by remember { mutableStateOf(existingCustomer?.whatsapp ?: "") }
    var email by remember { mutableStateOf(existingCustomer?.email ?: "") }
    var nationalId by remember { mutableStateOf(existingCustomer?.nationalId ?: "") }
    var address by remember { mutableStateOf(existingCustomer?.address ?: "") }
    var occupation by remember { mutableStateOf(existingCustomer?.occupation ?: "") }
    var businessName by remember { mutableStateOf(existingCustomer?.businessName ?: "") }
    var notes by remember { mutableStateOf(existingCustomer?.notes ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (existingCustomer == null) "Add New Client" else "Edit Client Profile",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth().testTag("customer_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        if (whatsapp.isEmpty()) whatsapp = it // auto fallback
                    },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("customer_phone_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = nationalId,
                    onValueChange = { nationalId = it },
                    label = { Text("National ID (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Residential Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = occupation,
                    onValueChange = { occupation = it },
                    label = { Text("Occupation") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Business Name (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Client Private Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (existingCustomer == null) {
                            viewModel.addCustomer(fullName, phone, whatsapp, email, nationalId, address, occupation, businessName, notes)
                        } else {
                            val updated = existingCustomer.copy(
                                fullName = fullName, phone = phone, whatsapp = whatsapp, email = email,
                                nationalId = nationalId, address = address, occupation = occupation,
                                businessName = businessName, notes = notes
                            )
                            viewModel.updateCustomer(updated)
                        }
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (existingCustomer == null) "Create Profile" else "Save Changes")
                }
            }
        }
    }
}

// === QUICK ADD LOAN CONTRACT DIALOG ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddLoanDialog(viewModel: LoanViewModel, onDismiss: () -> Unit) {
    val customers by viewModel.customers.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    var selectedCustomerIndex by remember { mutableStateOf(-1) }
    var purpose by remember { mutableStateOf("") }
    var principalAmt by remember { mutableStateOf("") }
    var ratePercent by remember { mutableStateOf(settings.defaultInterestRate.toString()) }
    var interestType by remember { mutableStateOf(settings.defaultInterestType) }
    var paymentFrequency by remember { mutableStateOf("Monthly") }
    var notes by remember { mutableStateOf("") }

    var tenureMonths by remember { mutableStateOf("6") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Issue New Loan Contract", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))

                // Customer selection dropdown list alternative for simplicity
                Text("Select Borrower Customer Profile", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (customers.isEmpty()) {
                    Text("No customers created yet. Please register a customer profile first.", color = Color.Red, fontSize = 11.sp)
                } else {
                    var expanded by remember { mutableStateOf(false) }
                    val label = if (selectedCustomerIndex in customers.indices) customers[selectedCustomerIndex].fullName else "Choose Client"
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth().testTag("select_customer_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(label)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            customers.forEachIndexed { index, customer ->
                                DropdownMenuItem(
                                    text = { Text(customer.fullName) },
                                    onClick = {
                                        selectedCustomerIndex = index
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = { Text("Purpose of Loan") },
                    modifier = Modifier.fillMaxWidth().testTag("loan_purpose_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = principalAmt,
                    onValueChange = { principalAmt = it },
                    label = { Text("Principal Amount ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("loan_principal_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = ratePercent,
                    onValueChange = { ratePercent = it },
                    label = { Text("Interest Rate Value (e.g. 15)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("loan_rate_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Interest Calculation Mode", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Percentage", "Flat").forEach { type ->
                        FilterChip(
                            selected = interestType == type,
                            onClick = { interestType = type },
                            label = { Text(type) }
                        )
                    }
                }

                OutlinedTextField(
                    value = tenureMonths,
                    onValueChange = { tenureMonths = it },
                    label = { Text("Loan Contract Term (Months)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Repayment Interval Cycle", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                val frequencies = listOf("Daily", "Weekly", "Monthly", "Custom")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    frequencies.forEach { freq ->
                        FilterChip(
                            selected = paymentFrequency == freq,
                            onClick = { paymentFrequency = freq },
                            label = { Text(freq) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Loan Terms Memos & Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Live dynamic math calculations preview inside issue flow
                val principalVal = principalAmt.toDoubleOrNull() ?: 0.0
                val rateVal = ratePercent.toDoubleOrNull() ?: 0.0
                val calculatedInterest = if (interestType == "Percentage") {
                    principalVal * (rateVal / 100)
                } else {
                    rateVal
                }
                val computedTotal = principalVal + calculatedInterest

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Dynamic Contract Calculation Summary:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Calculated Interest: $currency$calculatedInterest", fontSize = 12.sp)
                        Text("Expected Repayment Total Sum: $currency$computedTotal", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (selectedCustomerIndex !in customers.indices) {
                            return@Button
                        }
                        val customer = customers[selectedCustomerIndex]
                        val principal = principalAmt.toDoubleOrNull() ?: 0.0
                        val rate = ratePercent.toDoubleOrNull() ?: 0.0
                        val months = tenureMonths.toLongOrNull() ?: 6

                        val dueTime = System.currentTimeMillis() + (months * 30 * 24 * 3600 * 1000L)

                        viewModel.addLoan(
                            customerId = customer.id,
                            purpose = purpose,
                            principal = principal,
                            rate = rate,
                            interestType = interestType,
                            paymentFrequency = paymentFrequency,
                            notes = notes,
                            dateGiven = System.currentTimeMillis(),
                            dueDate = dueTime
                        )
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_loan_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Issue Active Contract", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// === QUICK RECORD REPAYMENT DIALOG ===
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickPaymentDialog(viewModel: LoanViewModel, onDismiss: () -> Unit) {
    val loans by viewModel.loans.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currency = settings.currency

    var selectedLoanIndex by remember { mutableStateOf(-1) }
    var amountText by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("") }

    val activeLoans = loans.filter { it.status == "Active" || it.status == "Overdue" }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Record Repayment Entry", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))

                Text("Select Outstanding Active Contract", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (activeLoans.isEmpty()) {
                    Text("No outstanding active loan contracts in system.", color = Color.Red, fontSize = 11.sp)
                } else {
                    var expanded by remember { mutableStateOf(false) }
                    val label = if (selectedLoanIndex in activeLoans.indices) {
                        "${activeLoans[selectedLoanIndex].id} (${activeLoans[selectedLoanIndex].customerName})"
                    } else "Choose Active Contract"

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth().testTag("select_loan_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(label)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            activeLoans.forEachIndexed { index, loan ->
                                DropdownMenuItem(
                                    text = { Text("${loan.id} - ${loan.customerName} ($currency${loan.totalAmount})") },
                                    onClick = {
                                        selectedLoanIndex = index
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Cash", "Mobile Money", "Bank Transfer").forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Reference ID / Receipt note") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (selectedLoanIndex !in activeLoans.indices) {
                            return@Button
                        }
                        val loan = activeLoans[selectedLoanIndex]
                        val amount = amountText.toDoubleOrNull() ?: 0.0

                        viewModel.addPayment(
                            loanId = loan.id,
                            amount = amount,
                            method = method,
                            notes = notes,
                            paymentDate = System.currentTimeMillis()
                        )
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_payment_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Post & Print Mock Receipt", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// === UTILS ===
@Composable
fun MetricCard(
    title: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(105.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}

@Composable
fun MiniStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(75.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LoanStatusBadge(status: String) {
    val color = when (status) {
        "Active" -> Color(0xFFDDB03E) // Muted Amber Gold
        "Paid" -> Color(0xFF16A34A) // Green
        "Overdue" -> Color(0xFFDC2626) // Red
        "Cancelled" -> Color.Gray
        else -> Color.Gray
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
