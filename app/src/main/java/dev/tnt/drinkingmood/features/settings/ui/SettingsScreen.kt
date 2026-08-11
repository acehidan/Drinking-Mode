package dev.tnt.drinkingmood.features.settings.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import dev.tnt.drinkingmood.R
import dev.tnt.drinkingmood.core.navigation.Screen
import dev.tnt.drinkingmood.core.utils.appLockRepository
import dev.tnt.drinkingmood.data.model.LockType
import dev.tnt.drinkingmood.features.home.ui.BottomNavigationBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val appLockRepository = remember { context.appLockRepository() }
    val currentLockType = appLockRepository.getLockType()

    val onTabSelected: (String) -> Unit = { tab ->
        val isProtectEnabled = appLockRepository.isProtectEnabled()
        when (tab) {
            "Casual" -> {
                if (currentLockType != LockType.PIN) {
                    if (isProtectEnabled) {
                        Toast.makeText(context, context.getString(R.string.cannot_switch_mode_active), Toast.LENGTH_SHORT).show()
                    } else {
                        appLockRepository.setLockType(LockType.PIN)
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                } else {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            }
            "Serious" -> {
                if (currentLockType != LockType.TYPING_GAME) {
                    if (isProtectEnabled) {
                        Toast.makeText(context, context.getString(R.string.cannot_switch_mode_active), Toast.LENGTH_SHORT).show()
                    } else {
                        appLockRepository.setLockType(LockType.TYPING_GAME)
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                } else {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            }
            "App List" -> {
                navController.navigate(Screen.Main.route)
            }
            "Setting" -> {
                // Already here
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFFFFBE8),
        bottomBar = {
            BottomNavigationBar(
                activeTab = "Setting",
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            item {
                Text(
                    text = stringResource(id = R.string.settings_title),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            item {
                SettingsCard(title = stringResource(id = R.string.settings_section_safety)) {
                    SettingsRow(
                        icon = Icons.Default.Security,
                        text = stringResource(id = R.string.settings_item_change_pin),
                        onClick = { navController.navigate(Screen.ChangePassword.route) }
                    )
                    SettingsRow(
                        icon = Icons.Default.Vibration,
                        text = stringResource(id = R.string.settings_item_test_difficulty),
                        onClick = { navController.navigate(Screen.TestDifficulty.route) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingsCard(title = stringResource(id = R.string.settings_section_account)) {
                    SettingsRow(
                        icon = Icons.Default.Policy,
                        text = stringResource(id = R.string.settings_item_privacy_policy),
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://v0-drinking-mood-privacy-policy.vercel.app/"))
                            context.startActivity(intent)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingsCard(title = stringResource(id = R.string.settings_section_in_app)) {
                    SettingsRow(
                        icon = Icons.Default.Language,
                        text = stringResource(id = R.string.settings_item_languages),
                        onClick = { navController.navigate(Screen.Language.route) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.8f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = text, fontSize = 16.sp)
        }
    }
}
