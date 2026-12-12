package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BottomSheet(
    modifier: Modifier = Modifier.height(IntrinsicSize.Min),
    title: String? = null,
    titleRowLeftView: @Composable (() -> Unit)? = null,
    showTitleDivider: Boolean = true,
    background: (@Composable Modifier.() -> Modifier)? = null,
    backgroundLayer: (@Composable () -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetShape = RoundedCornerShape(
        topStart = generalDimens.border_radius_demi_xlarge,
        topEnd = generalDimens.border_radius_demi_xlarge,
    )
    Box(
        modifier
            .nestedScroll(rememberNestedScrollInteropConnection())
            .fillMaxWidth()
            .semantics { testTagsAsResourceId = true },
    ) {
        if (backgroundLayer != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(sheetShape),
            ) {
                backgroundLayer()
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .run {
                    if (backgroundLayer != null) {
                        this
                    } else {
                        background?.invoke(this) ?: defaultBackground()
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                    Modifier
                            .padding(top = generalDimens.space_medium)
                            .size(47.dp, 4.dp)
                            .align(Alignment.TopCenter)
                            .background(BonvoyTheme.colors.iconAlt, RoundedCornerShape(50))
            )
            Box(
                    Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(
                                    top = generalDimens.space_demi_xlarge,
                                    bottom = generalDimens.space_large
                            )
            ) {
                titleRowLeftView?.let {
                    Box(
                            modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = generalDimens.space_xlarge),
                            contentAlignment = Alignment.Center
                    ) {
                        titleRowLeftView()
                    }
                }
                title?.let {
                    Text(
                            text = title,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.MEDIUM,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                    .align(Alignment.Center)
                                    .testTag("bottomSheetTitle")
                    )
                }
                onDismiss?.let {
                    Icon(
                            painterResource(R.drawable.ic_close_10),
                            stringResource(R.string.CLOSE_ADA),
                            tint = BonvoyTheme.colors.iconDefault,
                            modifier = Modifier
                                    .padding(
                                            end = BonvoyTheme.generalDimens.space_xlarge,
                                    )
                                    .clickable { onDismiss() }
                                    .align(Alignment.CenterEnd)
                                    .testTag("close")
                    )
                }
            }
        }
        title?.let {
            if (showTitleDivider) {
                Divider()
            }
        }
        content()
        }
    }
}

@Composable
private fun Modifier.defaultBackground() =
    background(
        color = BonvoyTheme.colors.contentBackground,
        shape = RoundedCornerShape(
            topStart = generalDimens.border_radius_demi_xlarge,
            topEnd = generalDimens.border_radius_demi_xlarge
        )
    )

@Preview
@Composable
fun BottomSheetPreview() {
    BonvoyTheme {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.baseBackground),
                verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BottomSheet(onDismiss = {}, title = "Customize Your Stay") {
                Text("All Options", Text.Type.BODY, Text.Size.SMALL)
            }
            BottomSheet(title = "Customize Your Stay") {
                Text("No Close Icon", Text.Type.BODY, Text.Size.SMALL)
            }
            BottomSheet(onDismiss = {}) {
                Text("No Title", Text.Type.BODY, Text.Size.SMALL)
            }
            BottomSheet {
                Text("Nothing", Text.Type.BODY, Text.Size.SMALL)
            }
        }
    }
}