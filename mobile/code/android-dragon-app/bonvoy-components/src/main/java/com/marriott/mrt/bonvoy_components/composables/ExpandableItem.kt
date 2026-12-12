package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun ExpandableItem(
    imageSource: ImageSource?,
    title: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    expanded: Boolean = false,
    expandedContent: @Composable (() -> Unit) = {}
) {
    var expanded by remember { mutableStateOf(expanded) }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            imageSource?.let {
                AImage(
                    modifier = Modifier.size(20.dp),
                    imageSource = imageSource,
                    tint = tint,
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                modifier = Modifier.weight(1f),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                text = title
            )
            Icon(
                modifier = Modifier.clickable {
                    expanded = !expanded
                },
                painter = painterResource(id = if (expanded) R.drawable.ic_minus_24 else R.drawable.ic_plus_24),
                contentDescription = null,
                tint = BonvoyTheme.colors.iconDefault,
            )
        }
        AnimatedVisibility(expanded) {
            expandedContent()
        }
    }
}

@MrtPreview
@Composable
fun ExpandableItemPreview() {
    BonvoyTheme {
        ExpandableItem(
            imageSource = ImageSource.ResId(R.drawable.ic_clock),
            title = "升级与奖励",
            expanded = false
        )
    }
}
