package com.example.subtrack.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.subtrack.core.designsystem.theme.SubTrackTheme
import com.example.subtrack.domain.model.SubscriptionStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")

fun LocalDate.formatShort(): String = format(shortDateFormatter)

fun categoryIcon(iconKey: String?): ImageVector = when (iconKey) {
    "movie" -> Icons.Rounded.Movie
    "music" -> Icons.Rounded.MusicNote
    "work" -> Icons.Rounded.Work
    "cloud" -> Icons.Rounded.Cloud
    "shopping" -> Icons.Rounded.ShoppingBag
    "school" -> Icons.Rounded.School
    "fitness" -> Icons.Rounded.FitnessCenter
    "games" -> Icons.Rounded.SportsEsports
    "bolt" -> Icons.Rounded.Bolt
    else -> Icons.Rounded.Category
}

@Composable
fun categoryTileColor(iconKey: String?): Color {
    val colors = SubTrackTheme.colors
    return when (iconKey) {
        "movie", "games" -> colors.iconTileOceanBlue
        "music", "fitness" -> colors.iconTileBlue
        "cloud", "work", "school" -> colors.iconTileLightBlue
        else -> colors.primary
    }
}

@Composable
fun statusBadgeColor(status: SubscriptionStatus): Color {
    val colors = SubTrackTheme.colors
    return when (status) {
        SubscriptionStatus.ACTIVE -> colors.statusActive
        SubscriptionStatus.TRIAL -> colors.statusTrial
        SubscriptionStatus.PAUSED -> colors.statusPaused
        SubscriptionStatus.CANCELLED -> colors.statusCancelled
        SubscriptionStatus.ARCHIVED -> colors.statusArchived
        SubscriptionStatus.NEEDS_REVIEW -> colors.statusNeedsReview
    }
}
