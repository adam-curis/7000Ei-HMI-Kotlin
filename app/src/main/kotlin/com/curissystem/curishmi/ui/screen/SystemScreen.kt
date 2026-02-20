package com.curissystem.curishmi.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.curissystem.curishmi.model.CurisMenuItem
import com.curissystem.curishmi.ui.common.SectionHeader
import com.curissystem.curishmi.ui.navigation.Routes
import com.curissystem.curishmi.ui.viewmodel.SystemViewModel

/** Mirrors SystemContentView — a menu of system-level sub-screens. */
@Composable
fun SystemScreen(
    navController: NavHostController,
    viewModel: SystemViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Row(modifier = Modifier.fillMaxSize()) {
        // Left: sub-menu
        LazyColumn(
            modifier = Modifier.width(200.dp).fillMaxHeight().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item { SectionHeader("System") }
            items(uiState.menuItems) { item ->
                SystemMenuRow(
                    item = item,
                    isSelected = uiState.selectedRoute == item.route,
                    onClick = { viewModel.selectMenu(item.route) }
                )
            }
        }

        VerticalDivider(modifier = Modifier.fillMaxHeight())

        // Right: content
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            when (uiState.selectedRoute) {
                Routes.DISPLAY_FORMATS -> DisplayFormatsScreen(navController = navController)
                Routes.SECRET -> SecretScreen(navController = navController)
                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Select an option from the menu", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemMenuRow(item: CurisMenuItem, isSelected: Boolean, onClick: () -> Unit) {
    val bg = if (isSelected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
    Surface(color = bg, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Text(
            text = item.displayName,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
