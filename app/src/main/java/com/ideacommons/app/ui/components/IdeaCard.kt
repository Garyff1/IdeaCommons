package com.ideacommons.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ideacommons.app.data.model.CreativeCommonsLicense
import com.ideacommons.app.data.model.Idea
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Card displaying a summary of an idea for the list screen.
 *
 * Shows: title, tags, summary preview, license badge, author, and date.
 *
 * @param idea The idea data to display.
 * @param onClick Callback when the card is tapped.
 * @param modifier Modifier for the card.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdeaCard(
    idea: Idea,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title
            Text(
                text = idea.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tags
            if (idea.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    idea.tags.forEach { tag ->
                        IdeaTagChip(tagName = tag)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Summary preview
            Text(
                text = idea.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer: license badge + author + date
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LicenseBadge(license = idea.licenseEnum)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = idea.authorName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (idea.createdAt != null) {
                        Text(
                            text = " · ${formatTimestamp(idea.createdAt.toDate())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact badge showing the license type with a colored indicator.
 */
@Composable
fun LicenseBadge(
    license: CreativeCommonsLicense,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (license) {
        CreativeCommonsLicense.CC0 -> Pair(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        CreativeCommonsLicense.CC_BY_SA_40 -> Pair(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        CreativeCommonsLicense.CC_BY_NC_SA_40 -> Pair(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        CreativeCommonsLicense.CC_BY_ND_40 -> Pair(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
    }

    Text(
        text = license.displayName,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

/** Formats a Date as "yyyy-MM-dd". */
private fun formatTimestamp(date: Date): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(date)
}
