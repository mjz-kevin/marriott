package com.marriott.mrt.bonvoy_components.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marriott.mrt.bonvoy_components.composables.AutoSizeText
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.ButtonPreview
import com.marriott.mrt.bonvoy_components.composables.CardPreview
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicatorPreview
import com.marriott.mrt.bonvoy_components.composables.CheckboxPreview
import com.marriott.mrt.bonvoy_components.composables.ChipActionPreview
import com.marriott.mrt.bonvoy_components.composables.ChipFilterPreview
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderPreview
import com.marriott.mrt.bonvoy_components.composables.DialogPreview
import com.marriott.mrt.bonvoy_components.composables.ExpandableTextPreview
import com.marriott.mrt.bonvoy_components.composables.InlineMessagePreview
import com.marriott.mrt.bonvoy_components.composables.ListLinkPreview
import com.marriott.mrt.bonvoy_components.composables.ListTogglePreview
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.RadioButtonPreview
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderPreview
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.bonvoy_components.composables.SnackbarPreview
import com.marriott.mrt.bonvoy_components.composables.SwitchPreview
import com.marriott.mrt.bonvoy_components.composables.TabsPreview
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextFieldPreview
import com.marriott.mrt.bonvoy_components.composables.TextPreview
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImagePreview
import com.marriott.mrt.bonvoy_components.tag.PreviewTagOverlay
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.utils.HapticType
import kotlinx.coroutines.launch

@Composable
fun BuildUI(processIntent: (DemoIntent) -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarDelegate: SnackbarDelegate = remember { SnackbarDelegate() }
    snackbarDelegate.apply {
        this.snackbarHostState = snackbarHostState
        this.coroutineScope = scope
    }

    BonvoyTheme {
        Scaffold(
                snackbarHost = {
                    SnackbarHost(
                            hostState = snackbarHostState,
                            snackbar = { snackbarData -> snackbarDelegate.ShowSnackbar() })
                }) { contentPadding ->
            Column(
                    modifier = Modifier
                            .padding(contentPadding)
                            .fillMaxSize()
                            .background(color = colors.contentBackground)
                            .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val isDarkMode = darkTheme
                PrimaryButton(
                        label = "Toggle Light/Dark",
                        onClick = {
                            processIntent(DemoIntent.ToggleDarkMode(!isDarkMode))
                        }
                )
                ListLinkPreview()
                ListTogglePreview()
                BrandDemo()
                TextPreview()
                ButtonPreview()
                CheckboxPreview()
                RadioButtonPreview()
                SwitchPreview()
                TextFieldPreview()
                CardPreview()
                SkeletonLoaderPreview()
                ExpandableTextPreview()
                InlineMessagePreview()
                DialogPreview()
                SnackbarPreview()
                ChipActionPreview()
                Button(onClick = {
                    scope.launch {
                        snackbarDelegate.showErrorSnackbar(
                                message = "Showing Error Snackbar", dismissAction = SnackbarAction(
                                "Dismiss", action = {}), context = context
                        )
                    }
                }) {
                    Text("Error Snackbar", type = Text.Type.BUTTON, textSize = Text.Size.SMALL)
                }
                Button(onClick = {
                    scope.launch {
                        snackbarDelegate.showDefaultSnackbar(
                                message = "Showing Default Snackbar",
                                primaryAction = SnackbarAction(
                                        "Button 1", action = {}, hapticType = HapticType.HAPTIC_TYPE_ACTION
                                ), dismissAction = SnackbarAction(
                                "Dismiss", action = {}, hapticType = HapticType.HAPTIC_TYPE_DEFAULT
                        ), context = context
                        )
                    }
                }) {
                    Text("Default Snackbar", type = Text.Type.BUTTON, textSize = Text.Size.SMALL)
                }
                ChipFilterPreview()
                CarouselIndicatorPreview()
                Text("Auto Size Text", Text.Type.SUB_TITLE, Text.Size.LARGE)
                AutoSizeTextDemo()
                Box(
                        Modifier
                                .fillMaxWidth()
                                .height(200.dp)) {
                    CollapsibleHeaderPreview()
                }
                DynamicImagePreview()
                TabsPreview()
                PreviewTagOverlay()
            }
        }
    }
}

@Composable
fun BonvoyTheme.AutoSizeTextDemo() {
    Column(
            modifier = Modifier
                    .fillMaxSize()
                    .padding(generalDimens.space_medium)
    ) {
        /**
         * Single line, fill width of screen, shrink with no min size.
         */
        AutoSizeText(
                modifier = Modifier.fillMaxWidth(),
                text = "AutoSizeText: Single line max subtitle constrained to width in subtitle. ",
                style = textStyles.textSubTitleMedium,
                constraint = AutoSizeTextConstraint.Width() //no min size, shrink until it fits.
        )
        Text(
                modifier = Modifier.fillMaxWidth(),
                text = "Text: Single line max subtitle constrained to width in subtitle. ",
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                autoSizeTextConstraint = AutoSizeTextConstraint.Width() //no min size, shrink until it fits.
        )

        /**
         * Single line, fill width of screen, shrink until 10.sp and ellipsize end.
         */
        AutoSizeText(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = generalDimens.space_large),
                text = "AutoSizeText: Single line, 10 min, constrained to width in subtitle. something a bit longer to have here ",
                style = textStyles.textSubTitleMedium,
                overflow = TextOverflow.Ellipsis,
                constraint = AutoSizeTextConstraint.Width(
                        min = 10.sp
                ) //no min size, shrink until it fits.
        )
        Text(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = generalDimens.space_large),
                text = "Text: Single line, 10 min, constrained to width in subtitle. something a bit longer to have here ",
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                overflow = TextOverflow.Ellipsis,
                autoSizeTextConstraint = AutoSizeTextConstraint.Width(
                        min = 10.sp
                ) //no min size, shrink until it fits.
        )

        /**
         * Two line max, fill width of screen, shrink with no min size.
         */
        AutoSizeText(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = generalDimens.space_large),
                text = "Two line max, with no min, constrained to height of two lines and two lines in subtitle. some extra text to make this longer ",
                style = textStyles.textSubTitleMedium,
                maxLines = 2,
                constraint = AutoSizeTextConstraint.Height() //no min size, shrink until it fits.
        )
        Text(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = generalDimens.space_large),
                text = "Two line max, with no min, constrained to height of two lines and two lines in subtitle. some extra text to make this longer ",
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 2,
                autoSizeTextConstraint = AutoSizeTextConstraint.Height() //no min size, shrink until it fits.
        )

        /**
         * No max lines, but a max of 30dp height. Font will be scaled down until it fits within this size
         */
        AutoSizeText(
                modifier = Modifier
                        .padding(top = generalDimens.space_large)
                        .fillMaxWidth()
                        .height(30.dp),
                text = "30dp max height, with no min, constrained to height of 24dp full width in subtitle. some extra text to make this longer ",
                style = textStyles.textSubTitleMedium,
                constraint = AutoSizeTextConstraint.Height() //no min size, shrink until it fits.
        )
        Text(
                modifier = Modifier
                        .padding(top = generalDimens.space_large)
                        .fillMaxWidth()
                        .height(30.dp),
                text = "30dp max height, with no min, constrained to height of 24dp full width in subtitle. some extra text to make this longer ",
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                autoSizeTextConstraint = AutoSizeTextConstraint.Height() //no min size, shrink until it fits.
        )
    }
}
