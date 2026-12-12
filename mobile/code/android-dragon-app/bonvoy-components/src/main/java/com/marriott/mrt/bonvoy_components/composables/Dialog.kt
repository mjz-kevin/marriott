package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.brandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.DialogCallback
import com.marriott.mrt.core.extensions.DialogSelection

/**
 * Displays a simple Marriott-themed Dialog using [BasicAlertDialog]. Due to how [BasicAlertDialog]
 * works, the logic for removing the dialog from the composition hierarchy must be provided in the
 * [DialogCallback]
 *
 * @param modifier optional [Modifier]
 * @param title optional title to display
 * @param message optional message to display
 * @param maxHeight whether to extend the dialog to fillMaxHeight. Due to how compose renders the
 * dialog, this can not inherit its parent constraints so this maxHeight is generally the full
 * screen. Alternatively, the dimensions can be specified in the [modifier]
 * @param positiveAction required text to display for the positive action
 * @param negativeAction text to display for the optional negative action
 * @param cancelable whether the dialog can be dismissed via clicking outside the dialog or via the
 * back button. Actually removing the dialog from the composition hierarchy must be handled in the
 * [DialogCallback]
 * @param dialogCallback [DialogCallback] handler for all dialog actions as well as
 * cancelling/dismissing the dialog if applicable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dialog(
        modifier: Modifier = Modifier,
        title: String? = null,
        message: String? = null,
        maxHeight: Boolean = false,
        positiveAction: String,
        negativeAction: String? = null,
        cancelable: Boolean = true,
        dialogCallback: DialogCallback
) {
    BasicAlertDialog(onDismissRequest = { if (cancelable) dialogCallback.invoke(DialogSelection.Cancel) }, modifier = modifier) {
        ConstraintLayout(modifier
                       .background(color =brandColorOverrides.background ?: colors.cardBackground, shape = RoundedCornerShape(4.dp))
                       .applyIf(maxHeight) { fillMaxHeight() }
                       .padding(generalDimens.space_demi_xlarge)) {
            val (titleRef, messageRef, actionsRef) = createRefs()
            title?.let {
                // The text style doesn't match what is in Figma where SUBTITLE/LARGE has
                // font weight 700 (BOLD) while existing app has it as font weight 500 (Medium)
                Text(
                        text = it,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier.constrainAs(titleRef) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                        }
                )
            }
            message?.let {
                Text(
                        text = it,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier
                                .constrainAs(messageRef) {
                                    start.linkTo(parent.start)
                                    top.linkTo(titleRef.bottom, 8.dp)
                                }
                )
            }
            Row(modifier = Modifier.constrainAs(actionsRef) {
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom)
                top.linkTo(messageRef.bottom)
                linkTo(top = messageRef.bottom, topMargin = 16.dp, bottom = parent.bottom, bias = 1f)
                height = Dimension.wrapContent
            }) {
                negativeAction?.let {
                    Text(
                            text = it,
                            type = Text.Type.BODY,
                            textSize = Text.Size.MEDIUM,
                            modifier = Modifier.clickable {
                                dialogCallback.invoke(DialogSelection.Negative)
                            }.padding(end = 24.dp)
                    )
                }
                Text(
                        text = positiveAction,
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.clickable {
                            dialogCallback.invoke(DialogSelection.Positive)
                        }
                )
            }
        }
    }
}

@Preview
@Composable
internal fun DialogPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
        ) {
            DialogPreview()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun DialogPreviewDark() {
    DialogPreviewLight()
}

@Composable
internal fun DialogPreview() {
    var show2ActionDialog by remember { mutableStateOf(false) }
    var show1ActionDialog by remember { mutableStateOf(false) }
    var showUncancellableDialog by remember { mutableStateOf(false) }
    var showMaxHeightDialog by remember { mutableStateOf(false) }
    PrimaryButton(label = "2 Action Dialog", type = PrimaryButton.Type.SMALL) { show2ActionDialog = !show2ActionDialog }
    PrimaryButton(label = "1 Action Dialog", type = PrimaryButton.Type.SMALL) { show1ActionDialog = !show1ActionDialog }
    PrimaryButton(label = "Uncancellable Dialog", type = PrimaryButton.Type.SMALL) { showUncancellableDialog = !showUncancellableDialog }
    PrimaryButton(label = "Max Height Dialog", type = PrimaryButton.Type.SMALL) { showMaxHeightDialog = !showMaxHeightDialog }
    if (show2ActionDialog) {
        Dialog(title = "Simple Dialog Title",
               message = "Simple Dialog Message. Positive and Negative actions and cancellation all dismiss the dialog",
               positiveAction = "Confirm",
               negativeAction = "Dismiss",
               maxHeight = false,
               dialogCallback = { show2ActionDialog = !show2ActionDialog }
        )
    }
    if (show1ActionDialog) {
        Dialog(title = "Simple Dialog Title",
               message = "Simple Dialog Message. Single action and cancellation dismiss the dialog",
               positiveAction = "Dismiss",
               dialogCallback = { show1ActionDialog = !show1ActionDialog }
        )
    }
    if (showUncancellableDialog) {
        Dialog(title = "Uncancellable Dialog Title",
               message = "Uncancellable Dialog Message. Positive and Negative actions dismiss the dialog but clicking outside or clicking back do not",
               positiveAction = "Confirm",
               negativeAction = "Dismiss",
               cancelable = false,
               dialogCallback = { showUncancellableDialog = !showUncancellableDialog }
        )
    }
    if (showMaxHeightDialog) {
        Dialog(title = "Max Height Dialog",
               message = "Simple Dialog Message. Positive and Negative actions and cancellation all dismiss the dialog. Max height set to true.",
               positiveAction = "Confirm",
               negativeAction = "Dismiss",
               maxHeight = true,
               dialogCallback = { showMaxHeightDialog = !showMaxHeightDialog }
        )
    }
}