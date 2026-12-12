package com.marriott.mrt.bonvoy_components.composables

import android.content.Context
import android.content.res.Configuration
import android.view.accessibility.AccessibilityManager
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.utils.HapticType
import com.marriott.mrt.bonvoy_components.utils.HapticUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Draws a standard Marriott themed Error Snackbar
 *
 * @param modifier - modifier applied to the Row
 * @param message - message shown in the error snackbar
 * @param primaryAction - a [SnackbarAction] encapsulating a primary action
 * @param dismissAction - a [SnackbarAction] encapsulating a dismiss action
 * @param dismissIconAction - a [SnackbarAction] encapsulating a dismiss action using an icon
 */
@Composable
fun ErrorSnackbar(
    modifier: Modifier = Modifier,
    message: String,
    primaryAction: SnackbarAction? = null,
    dismissAction: SnackbarAction? = null,
    dismissIconAction: SnackbarAction? = null
) {
    Snackbar(
        modifier = modifier,
        backgroundColor = colors.messageBackgroundError,
        message = message,
        messageColor = colors.defaultTextInverse,
        icon = R.drawable.ic_alert,
        iconColor = colors.iconActionInverse,
        primaryAction = primaryAction,
        dismissAction = dismissAction,
        dismissIconAction = dismissIconAction
    )
}

/**
 * Draws a standard Marriott themed generic Snackbar
 *
 * @param modifier - modifier applied to the Row
 * @param backgroundColor - background color of the snackbar
 * @param message - message shown in the error snackbar
 * @param messageColor - color of the message text
 * @param icon - icon as a drawable resource id
 * @param iconVector - icon as an ImageVector
 * @param iconColor - tint color applied to the icon
 * @param primaryAction - a [SnackbarAction] encapsulating a primary action
 * @param dismissAction - a [SnackbarAction] encapsulating a dismiss action
 * @param dismissIconAction - a [SnackbarAction] encapsulating a dismiss action using an icon
 */
@Composable
fun Snackbar(
    modifier: Modifier = Modifier,
    backgroundColor: Color = colors.messageBackground,
    message: String,
    messageColor: Color = colors.actionButtonGroup,
    @DrawableRes icon: Int? = null,
    iconVector: ImageVector? = null,
    iconColor: Color = colors.actionButtonGroup,
    primaryAction: SnackbarAction? = null,
    dismissAction: SnackbarAction? = null,
    dismissIconAction: SnackbarAction? = null
) {
    val context = LocalContext.current

    androidx.compose.material3.Snackbar(
        modifier = modifier.padding(generalDimens.space_large),
        containerColor = backgroundColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = generalDimens.space_large),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        iconVector?.let {
                            Icon(
                                imageVector = iconVector,
                                tint = iconColor,
                                contentDescription = null,
                                modifier = Modifier.padding(end = generalDimens.space_demi_large)
                            )
                        }
                        icon?.let {
                            Icon(
                                painter = painterResource(id = icon), tint = iconColor,
                                contentDescription = null,
                                modifier = Modifier.padding(end = generalDimens.space_demi_large)
                            )
                        }
                        androidx.compose.material3.Text(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = generalDimens.space_small),
                            text = message,
                            style = BonvoyStaticTextStyles.textBodySmall(
                                messageColor
                            )
                        )
                        // Only one text action or an iconAction allowed
                        if (!(primaryAction != null && dismissAction != null)) {
                            dismissAction?.TextAction(context = context)
                            primaryAction?.TextAction(context = context)
                        }
                    }
                    // No current design/support for mix of text and icon action
                    if (primaryAction != null && dismissAction != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = generalDimens.space_large),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            dismissAction.TextAction(
                                context = context, modifier = Modifier.padding(
                                    end = generalDimens.space_large
                                )
                            )
                            primaryAction.TextAction(context = context)
                        }
                    }
                }
                dismissIconAction?.IconAction(context = context, modifier = Modifier.padding(vertical = generalDimens.space_large).padding(start = generalDimens.space_large))
            }
        }
    }
}

/**
 * Data class encapsulating an Snackbar Action. If an icon is provided,
 * the text will be used as the icon contentDescription. Otherwise the
 * text will be shown.
 *
 * @param text Text displayed as the actionable item or serves as contentDescription if icon is provided
 * @param textColor An optional color for the displayed text, otherwise default will be used
 * @param action The action to be performed when this SnackbarAction is clicked
 * @param hapticType Optional haptic on click
 * @icon An optional icon to display instead of the text. Will use text as its contentDescription
 * @iconColor An optional color for the icon otherwise colors.actionButtonGroup will be used
 */
data class SnackbarAction(
    val text: String,
    val textColor: Color? = null,
    val action: () -> Unit,
    val hapticType: HapticType? = null,
    @DrawableRes val icon: Int? = null,
    val iconColor: Color? = null
)

@Composable
fun SnackbarAction.TextAction(context: Context, modifier: Modifier = Modifier) {
    androidx.compose.material3.Text(
        text = text,
        style = BonvoyStaticTextStyles.textBodySmall(
            textColor ?: colors.toastButtonText
        ), modifier = Modifier
            .clickable(
                onClickLabel = text
            ) {
                hapticType?.let {
                    HapticUtils.performHapticFeedback(context, it)
                }
                action.invoke()
            }
            .then(modifier))
}

@Composable
fun SnackbarAction.IconAction(context: Context, modifier: Modifier = Modifier) {
    icon?.let {
        Icon(
            painter = painterResource(icon),
            contentDescription = text,
            tint = iconColor ?: colors.actionButtonGroup,
            modifier = Modifier
                .clickable {
                    hapticType?.let {
                        HapticUtils.performHapticFeedback(context, it)
                    }
                    action.invoke()
                }
                .then(modifier))
    }
}

/**
 * Delegate for handling Snackbar display within a Scaffold
 *
 * @param snackbarHostState - [SnackbarHostState] for the scaffold
 * @param coroutineScope - scope for launching the Snackbar display
 */
class SnackbarDelegate(
    var snackbarHostState: SnackbarHostState? = null,
    var coroutineScope: CoroutineScope? = null
) {
    private var snackbarComposable: (@Composable () -> Unit)? = null

    /**
     * Prepares the [snackbarComposable] to draw a standard Marriott themed error snackbar
     *
     * @param modifier - modifier applied to the Row
     * @param message - message shown in the error snackbar
     * @param primaryAction - a [SnackbarAction] encapsulating a primary action
     * @param dismissAction - a [SnackbarAction] encapsulating a dismiss action
     * @param dismissIconAction - a [SnackbarAction] encapsulating a dismiss action using an icon
     * @param duration - the snackbar display duration
     * @param hapticLaunch - whether the display of the snackbar itself should
     * trigger haptic feedback
     * @param context - necessary to handle haptics and accessibility checks
     */
    fun showErrorSnackbar(
        modifier: Modifier = Modifier,
        message: String,
        primaryAction: SnackbarAction? = null,
        dismissAction: SnackbarAction? = null,
        dismissIconAction: SnackbarAction? = null,
        duration: SnackbarDuration = SnackbarDuration.Long,
        hapticLaunch: Boolean = false,
        context: Context
    ) {
        coroutineScope?.launch {
            snackbarComposable = {
                if (hapticLaunch) {
                    HapticUtils.performHapticFeedback(context, HapticType.HAPTIC_TYPE_DEFAULT)
                }
                ErrorSnackbar(
                    modifier = modifier,
                    message = message,
                    primaryAction = primaryAction?.copy(action = {
                        primaryAction.action.invoke()
                        snackbarHostState?.currentSnackbarData?.performAction()
                    }, textColor = primaryAction.textColor ?: colors.defaultTextInverse),
                    dismissAction = dismissAction?.copy(action = {
                        dismissAction.action.invoke()
                        snackbarHostState?.currentSnackbarData?.dismiss()
                    }, textColor = dismissAction.textColor ?: colors.defaultTextInverse),
                    dismissIconAction = dismissIconAction?.copy(action = {
                        dismissIconAction.action.invoke()
                        snackbarHostState?.currentSnackbarData?.dismiss()
                    }, iconColor = dismissIconAction.iconColor ?: colors.iconActionInverse)
                )
            }
            val accessibilityManager = context.getSystemService(
                Context.ACCESSIBILITY_SERVICE
            ) as? AccessibilityManager?
            val finalDuration =
                if (accessibilityManager?.isTouchExplorationEnabled == true && (primaryAction != null || dismissAction != null || dismissIconAction != null)) SnackbarDuration.Indefinite else duration

            snackbarHostState?.showSnackbar(
                message = message,
                duration = finalDuration
            )
        }
    }

    /**
     * Prepares the [snackbarComposable] to draw a default snackbar
     *
     * @param modifier - modifier applied to the snackbar
     * @param backgroundColor - background color of the snackbar
     * @param message - message shown in the error snackbar
     * @param messageColor - color of the message text
     * @param icon - icon as a drawable resource id
     * @param iconVector - icon as an ImageVector
     * @param iconColor - tint color applied to the icon
     * @param primaryAction - a [SnackbarAction] encapsulating a primary action
     * @param dismissAction - a [SnackbarAction] encapsulating a dismiss action
     * @param dismissIconAction - a [SnackbarAction] encapsulating a dismiss action using an icon
     * @param duration - the snackbar display duration
     * @param hapticLaunch - whether the display of the snackbar itself should
     * trigger haptic feedback
     * @param context - necessary to handle haptics and accessibility checks
     */
    fun showDefaultSnackbar(
        modifier: Modifier = Modifier,
        backgroundColor: Color? = null,
        message: String,
        messageColor: Color? = null,
        @DrawableRes icon: Int? = null,
        iconVector: ImageVector? = null,
        iconColor: Color? = null,
        primaryAction: SnackbarAction? = null,
        dismissAction: SnackbarAction? = null,
        dismissIconAction: SnackbarAction? = null,
        duration: SnackbarDuration = SnackbarDuration.Long,
        hapticLaunch: Boolean = false,
        context: Context
    ) {
        coroutineScope?.launch {
            snackbarComposable = {
                if (hapticLaunch) {
                    HapticUtils.performHapticFeedback(context, HapticType.HAPTIC_TYPE_DEFAULT)
                }
                Snackbar(
                    modifier = modifier,
                    backgroundColor = backgroundColor ?: colors.messageBackground,
                    message = message,
                    messageColor = messageColor ?: colors.actionButtonGroup,
                    icon = icon,
                    iconVector = iconVector,
                    iconColor = iconColor ?: colors.actionButtonGroup,
                    primaryAction = primaryAction?.copy(action = {
                        primaryAction.action.invoke()
                        snackbarHostState?.currentSnackbarData?.performAction()
                    }),
                    dismissAction = dismissAction?.copy(action = {
                        dismissAction.action.invoke()
                        snackbarHostState?.currentSnackbarData?.dismiss()
                    }),
                    dismissIconAction = dismissIconAction?.copy(action = {
                        dismissIconAction.action.invoke()
                        snackbarHostState?.currentSnackbarData?.dismiss()
                    })
                )
            }
            val accessibilityManager = context.getSystemService(
                Context.ACCESSIBILITY_SERVICE
            ) as? AccessibilityManager?
            val finalDuration =
                if (accessibilityManager?.isTouchExplorationEnabled == true && (primaryAction != null || dismissAction != null)) SnackbarDuration.Indefinite else duration
            snackbarHostState?.showSnackbar(
                message = message, duration = finalDuration
            )
        }
    }

    /**
     * Composable method called by the scaffold SnackbarHost to draw the Snackbar. This
     * method does not take in or use the SnackbarData from the SnackbarHost as the
     * function to draw the snackbar [snackbarComposable] must be set ahead of time
     * by [showErrorSnackbar] or [showDefaultSnackbar]
     */
    @Composable
    fun ShowSnackbar() {
        snackbarComposable?.invoke()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SnackbarPreviewDark() {
    SnackbarPreview()
}

@Preview
@Composable
internal fun SnackbarPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .background(colors.contentBackground)
                .fillMaxSize()
                .padding(10.dp)
        ) {
            Snackbar(message = "This is a snackbar message with no action or icon.")
            Snackbar(
                message = "This is a snackbar message with no action and a DrawableResource Icon.",
                icon = android.R.drawable.ic_input_add
            )
            Snackbar(
                message = "This is a snackbar message with no action and an ImageVector Icon.",
                iconVector = Icons.Default.Favorite
            )
            Snackbar(
                message = "This is a snackbar message with a single action.",
                icon = android.R.drawable.ic_input_add,
                primaryAction = SnackbarAction("Dismiss", textColor = colors.iconDecorative, {})
            )
            Snackbar(
                message = "This is a snackbar message with a single icon action.",
                dismissIconAction = SnackbarAction(
                    "Dismiss",
                    icon = R.drawable.ic_close_10,
                    action = {})
            )
            Snackbar(
                message = "This is a snackbar message with two actions.",
                icon = android.R.drawable.ic_input_add,
                primaryAction = SnackbarAction(
                    "Button 1", textColor = colors.iconDecorative, {}),
                dismissAction = SnackbarAction(
                    "Dismiss", textColor = colors.iconDecorative, {})
            )
            ErrorSnackbar(
                message = "This is an error message snackbar with a single action.",
                primaryAction = SnackbarAction(
                    "Dismiss", textColor = colors.defaultTextInverse, {})
            )
            ErrorSnackbar(
                message = "This is an error message snackbar with two actions.",
                primaryAction = SnackbarAction(
                    "Button 1", textColor = colors.defaultTextInverse, {}),
                dismissAction = SnackbarAction(
                    "Dismiss", textColor = colors.defaultTextInverse, {})
            )
        }
    }
}