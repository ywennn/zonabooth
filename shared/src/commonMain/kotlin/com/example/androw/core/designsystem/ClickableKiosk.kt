package com.example.androw.core.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.Role
import com.example.androw.domain.model.nowMillis

/**
 * Debounced clickable for kiosk actions (skill §5.1 rule 9).
 *
 * A visitor may tap twice in quick succession; without debounce that would start
 * two captures or two prints. A second tap inside [debounceMillis] is ignored.
 */
fun Modifier.clickableKiosk(
    enabled: Boolean,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
    debounceMillis: Long = 400L,
): Modifier = composed {
    val currentOnClick by rememberUpdatedState(onClick)
    val lastClick = remember { LongArray(1) }

    this.clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        onClick = {
            val now = nowMillis()
            if (now - lastClick[0] < debounceMillis) return@clickable
            lastClick[0] = now
            currentOnClick()
        },
    )
}
