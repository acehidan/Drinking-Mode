package dev.tnt.drinkingmood.features.home.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import dev.tnt.drinkingmood.R
import dev.tnt.drinkingmood.core.navigation.Screen
import dev.tnt.drinkingmood.core.utils.appLockRepository
import dev.tnt.drinkingmood.core.utils.isAccessibilityServiceEnabled
import dev.tnt.drinkingmood.core.utils.openAccessibilitySettings
import dev.tnt.drinkingmood.data.model.LockType
import dev.tnt.drinkingmood.data.repository.BackendImplementation
import dev.tnt.drinkingmood.ui.components.AccessibilityServiceGuideDialog
import dev.tnt.drinkingmood.ui.components.MenuBottomSheetContent
import dev.tnt.drinkingmood.ui.theme.GothamFontFamily
import dev.tnt.drinkingmood.ui.theme.PoppinsFontFamily
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val appLockRepository = context.appLockRepository()
    var isAppLockEnabled by remember { mutableStateOf(appLockRepository.isProtectEnabled()) }
    var currentLockType by remember { mutableStateOf(appLockRepository.getLockType()) }
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAccessibilityDialog by remember { mutableStateOf(false) }
    var isActivatingCasual by remember { mutableStateOf(false) }
    var isActivatingSerious by remember { mutableStateOf(false) }

    // This BackHandler will exit the app when the back button is pressed on the HomeScreen
    BackHandler {
        activity?.finish()
    }

    LaunchedEffect(Unit) {
        if (appLockRepository.getBackendImplementation() == BackendImplementation.ACCESSIBILITY && !context.isAccessibilityServiceEnabled()) {
            showAccessibilityDialog = true
        }
    }

    val onTabSelected: (String) -> Unit = { tab ->
        when (tab) {
            "Casual" -> {
                if (currentLockType != LockType.PIN) {
                    if (isAppLockEnabled) {
                        Toast.makeText(context, context.getString(R.string.cannot_switch_mode_active), Toast.LENGTH_SHORT).show()
                    } else {
                        appLockRepository.setLockType(LockType.PIN)
                        currentLockType = LockType.PIN
                        Toast.makeText(context, "Switched to Casual Mode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "Serious" -> {
                if (currentLockType != LockType.TYPING_GAME) {
                    if (isAppLockEnabled) {
                        Toast.makeText(context, context.getString(R.string.cannot_switch_mode_active), Toast.LENGTH_SHORT).show()
                    } else {
                        appLockRepository.setLockType(LockType.TYPING_GAME)
                        currentLockType = LockType.TYPING_GAME
                        Toast.makeText(context, "Switched to Serious Mode", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "App List" -> {
                navController.navigate(Screen.Main.route)
            }
            "Setting" -> {
                navController.navigate(Screen.Settings.route)
            }
        }
    }

    if (isActivatingCasual) {
        LaunchedEffect(Unit) {
            delay(2000)
            isActivatingCasual = false
            isAppLockEnabled = true
            appLockRepository.setProtectEnabled(true)
        }

        ActivationLoadingDialog(
            activeColor = Color(0xFF00B386),
            onDismiss = {
                isActivatingCasual = false
            }
        )
    }

    if (isActivatingSerious) {
        LaunchedEffect(Unit) {
            delay(2000)
            isActivatingSerious = false
            isAppLockEnabled = true
            appLockRepository.setProtectEnabled(true)
        }

        ActivationLoadingDialog(
            activeColor = Color(0xFFFF1F00),
            onDismiss = {
                isActivatingSerious = false
            }
        )
    }

    if (isAppLockEnabled) {
        when (currentLockType) {
            LockType.PIN -> {
                ActivatedScreen(
                    onDeactivate = {
                        isAppLockEnabled = false
                        appLockRepository.setProtectEnabled(false)
                    },
                    onConsultClick = {
                        navController.navigate(Screen.ContactSupport.route)
                    },
                    currentLockType = currentLockType,
                    onTabSelected = onTabSelected
                )
            }
            LockType.TYPING_GAME -> {
                SeriousModeActivatedScreen(
                    onDeactivate = {
                        isAppLockEnabled = false
                        appLockRepository.setProtectEnabled(false)
                    },
                    onConsultClick = {
                        navController.navigate(Screen.ContactSupport.route)
                    },
                    currentLockType = currentLockType,
                    onTabSelected = onTabSelected
                )
            }
        }
    } else {
        when (currentLockType) {
            LockType.PIN -> {
                CasualScreen(
                    onActivate = {
                        isActivatingCasual = true
                    },
                    onConsultClick = {
                        navController.navigate(Screen.ContactSupport.route)
                    },
                    currentLockType = currentLockType,
                    onTabSelected = onTabSelected
                )
            }
            LockType.TYPING_GAME -> {
                SeriousModeScreen(
                    onActivate = {
                        isActivatingSerious = true
                    },
                    onConsultClick = {
                        navController.navigate(Screen.ContactSupport.route)
                    },
                    currentLockType = currentLockType,
                    onTabSelected = onTabSelected
                )
            }
        }
    }

    if (showAccessibilityDialog) {
        AccessibilityServiceGuideDialog(
            onOpenSettings = {
                openAccessibilitySettings(context)
                showAccessibilityDialog = false
            },
            onDismiss = {
                showAccessibilityDialog = false
            }
        )
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = Color.Black,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            MenuBottomSheetContent(navController = navController) {
                showBottomSheet = false
            }
        }
    }
}

@Composable
fun ActivationLoadingDialog(activeColor: Color, onDismiss: () -> Unit) {
    val quotes = stringArrayResource(id = R.array.motivational_quotes)
    val highlights = stringArrayResource(id = R.array.motivational_quotes_highlights)
    
    val randomIndex = remember { (quotes.indices).random() }
    val randomQuote = quotes[randomIndex]
    val randomHighlight = highlights.getOrNull(randomIndex) ?: ""

    val annotatedString = buildAnnotatedString {
        val startIndex = randomQuote.indexOf(randomHighlight)
        if (startIndex != -1) {
            append(randomQuote.substring(0, startIndex))
            withStyle(style = SpanStyle(color = activeColor, fontWeight = FontWeight.Bold)) {
                append(randomHighlight)
            }
            append(randomQuote.substring(startIndex + randomHighlight.length))
        } else {
            append(randomQuote)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .background(Color(0xFF1C1C1E), shape = RoundedCornerShape(24.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = annotatedString,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp,
                    fontFamily = GothamFontFamily
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = stringResource(id = R.string.drinking_knowledge_label),
                    color = Color(0xFF8E8E93),
                    fontSize = 14.sp,
                    fontFamily = GothamFontFamily
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = {},
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = activeColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "ခဏစောင့်ပေးပါ",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = GothamFontFamily
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CasualScreen(
    onActivate: () -> Unit,
    onConsultClick: () -> Unit,
    currentLockType: LockType,
    onTabSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBE8)) // Beautiful light cream background
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo_light),
                    contentDescription = "Sober Shield Logo",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sober Shield",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF00B386),
                    fontFamily = PoppinsFontFamily
                )
            }
            Button(
                onClick = onConsultClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B386)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.get_consult),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = GothamFontFamily
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.casualicon),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Casual Mode",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Color(0xFF212121),
                fontFamily = GothamFontFamily
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Illustration
        Image(
            painter = painterResource(id = R.drawable.casual_mode),
            contentDescription = "Casual Mode Illustration",
            modifier = Modifier.size(280.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = stringResource(id = R.string.casual_mode_description),
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            color = Color(0xFF757575),
            modifier = Modifier.padding(horizontal = 24.dp),
            textAlign = TextAlign.Center,
            fontFamily = GothamFontFamily,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.weight(1f))
        
        // Activate Button
        Button(
            onClick = onActivate,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B386))
        ) {
            Text(
                text = "Casual Mode ဖွင့်မယ်",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = GothamFontFamily
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom Navigation Bar
        BottomNavigationBar(
            activeTab = "Casual",
            onTabSelected = onTabSelected
        )
    }
}

@Composable
private fun SeriousModeScreen(
    onActivate: () -> Unit,
    onConsultClick: () -> Unit,
    currentLockType: LockType,
    onTabSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBE8)) // Beautiful light cream background
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo_light),
                    contentDescription = "Sober Shield Logo",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sober Shield",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF00B386),
                    fontFamily = PoppinsFontFamily
                )
            }
            Button(
                onClick = onConsultClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1F00)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.get_consult),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = GothamFontFamily
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFFF1F00), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.sports_bar),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Serious Mode",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = Color(0xFF212121),
                fontFamily = GothamFontFamily
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Illustration
        Image(
            painter = painterResource(id = R.drawable.serious_mode),
            contentDescription = "Serious Mode Illustration",
            modifier = Modifier.size(280.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = stringResource(id = R.string.casual_mode_description), // Use casual description to match user screenshot text
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            color = Color(0xFF757575),
            modifier = Modifier.padding(horizontal = 24.dp),
            textAlign = TextAlign.Center,
            fontFamily = GothamFontFamily,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.weight(1f))
        
        // Activate Button
        Button(
            onClick = onActivate,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1F00))
        ) {
            Text(
                text = "Serious Mode ဖွင့်မယ်",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = GothamFontFamily
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom Navigation Bar
        BottomNavigationBar(
            activeTab = "Serious",
            onTabSelected = onTabSelected
        )
    }
}

@Composable
private fun ActivatedScreen(
    onDeactivate: () -> Unit,
    onConsultClick: () -> Unit,
    currentLockType: LockType,
    onTabSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBE8)) // Beige top background
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo_light),
                    contentDescription = "Sober Shield Logo",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sober Shield",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF00B386),
                    fontFamily = PoppinsFontFamily
                )
            }
            Button(
                onClick = onConsultClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B386)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.get_consult),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = GothamFontFamily
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Solid Green Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF00A86B))
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title Section (inside Green area)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.casualicon),
                        contentDescription = "casualicon",
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Casual Mode",
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = Color.White,
                    fontFamily = GothamFontFamily
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Illustration
            Image(
                painter = painterResource(id = R.drawable.casual_mode),
                contentDescription = "Casual Mode Active Illustration",
                modifier = Modifier.size(280.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                text = stringResource(id = R.string.casual_mode_description),
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp),
                textAlign = TextAlign.Center,
                fontFamily = GothamFontFamily,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Deactivate Button
            Button(
                onClick = onDeactivate,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFBE8))
            ) {
                Text(
                    text = stringResource(id = R.string.deactivate_casual_button),
                    color = Color(0xFF00B386),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = GothamFontFamily
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Navigation Bar
            BottomNavigationBar(
                activeTab = "Casual",
                onTabSelected = onTabSelected
            )
        }
    }
}

@Composable
private fun SeriousModeActivatedScreen(
    onDeactivate: () -> Unit,
    onConsultClick: () -> Unit,
    currentLockType: LockType,
    onTabSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBE8)) // Beige top background
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo_light),
                    contentDescription = "Sober Shield Logo",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sober Shield",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color(0xFF00B386),
                    fontFamily = PoppinsFontFamily
                )
            }
            Button(
                onClick = onConsultClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1F00)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.get_consult),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = GothamFontFamily
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Solid Red Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFFF1F00))
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title Section (inside Red area)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.sports_bar),
                        contentDescription = null,
                        tint = Color(0xFFFF1F00),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Serious Mode",
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = Color.White,
                    fontFamily = GothamFontFamily
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Illustration
            Image(
                painter = painterResource(id = R.drawable.serious_mode),
                contentDescription = "Serious Mode Active Illustration",
                modifier = Modifier.size(280.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description
            Text(
                text = stringResource(id = R.string.casual_mode_description), // Use casual description to match user screenshot text
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp),
                textAlign = TextAlign.Center,
                fontFamily = GothamFontFamily,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Deactivate Button
            Button(
                onClick = onDeactivate,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFBE8))
            ) {
                Text(
                    text = stringResource(id = R.string.deactivate_serious_button),
                    color = Color(0xFFFF1F00),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = GothamFontFamily
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom Navigation Bar
            BottomNavigationBar(
                activeTab = "Serious",
                onTabSelected = onTabSelected
            )
        }
    }
}

@Composable
fun BottomNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = Color(0xFFE5E5E5),
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                    strokeWidth = strokeWidth
                )
            }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(
            iconRes = R.drawable.nightlife,
            label = "Casual",
            isSelected = activeTab == "Casual",
            activeColor = Color(0xFF00B386),
            onClick = { onTabSelected("Casual") }
        )

        BottomNavItem(
            iconRes = R.drawable.sports_bar,
            label = "Serious",
            isSelected = activeTab == "Serious",
            activeColor = Color(0xFFFF1F00),
            onClick = { onTabSelected("Serious") }
        )

        BottomNavItem(
            icon = Icons.Default.PhoneAndroid,
            label = "App List",
            isSelected = activeTab == "App List",
            activeColor = Color(0xFF00B386),
            onClick = { onTabSelected("App List") }
        )

        BottomNavItem(
            icon = Icons.Default.Settings,
            label = "Setting",
            isSelected = activeTab == "Setting",
            activeColor = Color(0xFF00B386),
            onClick = { onTabSelected("Setting") }
        )
    }
}

@Composable
private fun BottomNavItem(
    iconRes: Int? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    label: String,
    isSelected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val color = if (isSelected) activeColor else Color(0xFF9E9E9E)
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontFamily = GothamFontFamily
        )
    }
}
