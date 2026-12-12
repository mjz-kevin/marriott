package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles

/**
 * Creates a Marriott-themed ListToggle that takes two header strings and hides or shows the
 * second header whenever the visibility icon is clicked.
 *
 * @param modifier optional [Modifier]
 * @param header1 first part of the text displayed. Will always display
 * @param header2 second part of the text, will either display or be replaced by bullet characters
 * @param header2Hidden whether [header2] should be hidden or shown. Defaults to false (shown)
 * @param headerTextStyle optional [TextStyle] to apply to the displayed text
 * @param iconTint: optional [Color] to apply over the visibility icon
 * @param displayType: optional [ListToggleType] to determine background styling
 * @param onToggleChanged: optional lambda called when the visibility icon is clicked. Note that
 * the icon will toggle between showing/hiding [header2] regardless of whether [onToggleChanged]
 * is supplied.
 * @param headerContentDescription optional accessibility string for the full header text (used whether
 * [header2] is shown or hidden. By default, the header1 and header2 (state-dependent) values will be used.
 * @param hideActionDescription optional accessibility string for describing the action of the
 * visibility icon when [header2] is shown. Defaults to a static string resource
 * @param showActionDescription optional accessibility string for describing the action of the
 * visibility icon when [header2] is hidden. Defaults to a static string resource
 * @param hidePerformedDescription optional accessibility string to confirm when the visibility icon
 * was clicked while in the 'shown' state. Defaults to a static string resource
 * @param showPerformedDescription optional accessibility string to confirm when the visibility icon
 * was clicked while in the 'hidden' state. Defaults to a static string resource
 *
 */
@Composable
fun ListToggle(
        modifier: Modifier = Modifier,
        header1: String,
        header2: String,
        header2Hidden: Boolean = false,
        headerTextStyle: TextStyle = textStyles.textSubTitleMedium,
        iconTint: Color = colors.iconAlt,
        displayType: ListToggleType = ListToggleType.DEFAULT,
        onToggleChanged: ((Boolean) -> Unit)? = null,
        headerContentDescription: String? = null,
        hideActionDescription: String? = null,
        showActionDescription: String? = null,
        hidePerformedDescription: String? = null,
        showPerformedDescription: String? = null
) {
    var hidden by remember { mutableStateOf(header2Hidden) }
    val view = LocalView.current
    val context = LocalContext.current

    ConstraintLayout(
            modifier
                    .fillMaxWidth()
                    .applyIf(displayType == ListToggleType.CELL) {
                        background(colors.baseBackground, RoundedCornerShape(6.dp)).padding(
                                generalDimens.space_large
                        )
                    }) {
        val (headerRef, iconRef) = createRefs()
        val headerText = "$header1 ${if (hidden) "•".repeat(header2.length) else header2}"
        val headerDescription = headerContentDescription ?: headerText
        val iconDescription = if (hidden) {showActionDescription ?: context.getString(R.string.SHOW_ROOM_ADA)} else { hideActionDescription ?: context.getString(R.string.HIDE_ROOM_ADA) }
        val hiddenDescription = hidePerformedDescription ?: context.getString(R.string.ROOM_HIDDEN_ADA)
        val shownDescription = showPerformedDescription ?: context.getString(R.string.ROOM_SHOWN_ADA)

        androidx.compose.material3.Text(text = headerText, style = headerTextStyle,
                                        modifier = Modifier.constrainAs(headerRef) {
                                            start.linkTo(parent.start)
                                            top.linkTo(parent.top)
                                            bottom.linkTo(parent.bottom)
                                        }.semantics { contentDescription = headerDescription })

        Icon(painter = painterResource(
                if (hidden) R.drawable.ic_visibility_on else R.drawable.ic_visibility_off
        ), contentDescription = iconDescription, modifier = Modifier
                .padding(4.dp)
                .size(24.dp)
                .clickable {
                    onToggleChanged?.invoke(!hidden)
                    hidden = !hidden
                    view.announceForAccessibility(if (hidden) hiddenDescription else shownDescription)

                }
                .constrainAs(iconRef) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                    linkTo(
                            start = headerRef.end, end = parent.end, startMargin = 4.dp, bias = 1f
                    )
                }, tint = iconTint
        )
    }
}

enum class ListToggleType {
    DEFAULT, CELL
}

@Preview
@Composable
fun ListTogglePreviewLight() {
    BonvoyTheme {
        ListTogglePreview()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ListTogglePreviewDark() {
    ListTogglePreviewLight()
}

@Composable
fun ListTogglePreview() {
    Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.background(color = colors.contentBackground)
                    .padding(vertical = 20.dp, horizontal = 10.dp)
    ) {
        ListToggle(header1 = "Room", header2 = "36125")
        ListToggle(header1 = "Room", header2 = "36125", header2Hidden = true)
        ListToggle(header1 = "Room", header2 = "36125", displayType = ListToggleType.CELL)
        ListToggle(
                header1 = "Room", header2 = "36125", displayType = ListToggleType.CELL,
                header2Hidden = true
        )
    }
}