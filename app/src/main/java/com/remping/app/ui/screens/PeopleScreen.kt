package com.remping.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.PersonCard
import com.remping.app.ui.components.RemPingEmptyState
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun PeopleScreen(
    state: RemPingUiState,
    onAddPersonClick: () -> Unit,
    onPersonReminderClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            Column {
                Text("People", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Birthdays & anniversaries",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            RemPingFilterChip(
                selected = true,
                onClick = onAddPersonClick
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        tint = colors.champagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add Person",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }
        }

        if (state.peopleReminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                RemPingEmptyState(
                    icon = Icons.Outlined.Cake,
                    title = "No celebrations yet",
                    subtitle = "Tap Add Person to save a birthday or anniversary with yearly alerts."
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.peopleReminders, key = { "person_${it.id}" }) { item ->
                    PersonCard(
                        reminder = item,
                        onClick = { onPersonReminderClick(item.id) }
                    )
                }
            }
        }
    }
}
