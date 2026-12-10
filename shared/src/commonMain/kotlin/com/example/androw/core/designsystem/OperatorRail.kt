package com.example.androw.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.androw.core.designsystem.PhotoboothSpacing.m

/** One destination in the operator navigation rail. */
data class RailDestination(
    val id: String,
    val label: String,
    val icon: BoothIcon,
)

/**
 * Operator navigation rail (skill §7.3).
 *
 * Six destinations maximum, icon plus label always, and the active one marked with
 * an accent bar rather than colour alone. A badge appears when a destination has
 * something waiting for the operator (queue items, problems), so an operator can
 * triage without opening every screen.
 */
@Composable
fun OperatorRail(
    destinations: List<RailDestination>,
    activeId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    badges: Map<String, Int> = emptyMap(),
) {
    val colors = LocalPhotoboothColors.current
    val typography = LocalPhotoboothTypography.current

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(240.dp)
            .background(colors.surface)
            .padding(vertical = PhotoboothSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(PhotoboothSpacing.xs),
    ) {
        destinations.forEach { destination ->
            val active = destination.id == activeId
            val badge = badges[destination.id] ?: 0
            Row(
                modifier = Modifier
                    .padding(horizontal = PhotoboothSpacing.s)
                    .background(
                        color = if (active) colors.surfaceRaised else colors.surface,
                        shape = PhotoboothShapes.medium,
                    )
                    .clickableKiosk(
                        enabled = true,
                        interactionSource = androidx.compose.runtime.remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        },
                        onClick = { onSelect(destination.id) },
                    )
                    .padding(horizontal = PhotoboothSpacing.m, vertical = PhotoboothSpacing.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Active marker: a solid accent bar, so the state is not colour-only.
                Spacer(
                    Modifier
                        .size(width = if (active) 3.dp else 0.dp, height = 28.dp)
                        .background(colors.accent, CircleShape),
                )
                Spacer(Modifier.width(PhotoboothSpacing.s))
                BoothIconView(
                    icon = destination.icon,
                    size = PhotoboothSizes.iconSmall,
                    tint = if (active) colors.accent else colors.textSecondary,
                )
                Spacer(Modifier.width(PhotoboothSpacing.m))
                Text(
                    text = destination.label,
                    style = typography.label,
                    color = if (active) colors.textPrimary else colors.textSecondary,
                )
                if (badge > 0) {
                    Spacer(Modifier.width(PhotoboothSpacing.s))
                    Spacer(
                        Modifier
                            .size(size = PhotoboothSizes.iconSmall.let { it / 2 })
                            .background(colors.warning, CircleShape),
                    )
                }
            }
        }
    }
}
