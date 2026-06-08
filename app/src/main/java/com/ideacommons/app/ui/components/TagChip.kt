package com.ideacommons.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ideacommons.app.ui.theme.tagColor

/**
 * A colored category tag chip for displaying idea labels.
 *
 * @param tagName The display name of the tag (e.g., "科技", "艺术").
 * @param modifier Modifier for the chip.
 */
@Composable
fun IdeaTagChip(
    tagName: String,
    modifier: Modifier = Modifier
) {
    val color = tagColor(tagName)
    FilterChip(
        selected = false,
        onClick = {},
        label = {
            Text(
                text = tagName,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = color.copy(alpha = 0.12f),
            labelColor = color
        ),
        border = FilterChipDefaults.filterChipBorder(
            borderColor = color.copy(alpha = 0.3f),
            selectedBorderColor = color,
            enabled = true,
            selected = false
        ),
        modifier = modifier
    )
}

/**
 * Selectable filter chip for filtering the idea list.
 *
 * @param tagName The display name of the tag.
 * @param isSelected Whether this filter is active.
 * @param onToggle Callback when the chip is tapped.
 * @param modifier Modifier for the chip.
 */
@Composable
fun FilterTagChip(
    tagName: String,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = tagColor(tagName)
    FilterChip(
        selected = isSelected,
        onClick = onToggle,
        label = {
            Text(
                text = tagName,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) Color.White else color
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = if (isSelected) color else color.copy(alpha = 0.12f),
            selectedContainerColor = color,
            labelColor = if (isSelected) Color.White else color,
            selectedLabelColor = Color.White
        ),
        modifier = modifier
    )
}
