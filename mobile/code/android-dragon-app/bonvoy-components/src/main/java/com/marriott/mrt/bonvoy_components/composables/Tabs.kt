package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.brandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor

@Composable
fun Tabs(
        tabs: List<String>, selectedTab: Int, onTabSelected: (Int) -> Unit,
        modifier: Modifier = Modifier,
        horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(
                BonvoyTheme.generalDimens.space_demi_xlarge
        ), brandCode: String? = null, contentPadding: PaddingValues = PaddingValues(
                horizontal = BonvoyTheme.generalDimens.space_xlarge
        )
) {
    val rowState = rememberLazyListState()
    val density = LocalDensity.current

    LaunchedEffect(selectedTab) {
        if (rowState.layoutInfo.visibleItemsInfo.isNotEmpty() && selectedTab > rowState.layoutInfo.visibleItemsInfo.last().index - 1 || selectedTab < rowState.firstVisibleItemIndex) {
            rowState.animateScrollToItem(selectedTab)
        }
    }

    LazyRow(
            modifier = modifier.fillMaxWidth().testTag("rowScroll"), horizontalArrangement = horizontalArrangement,
            contentPadding = contentPadding, state = rowState
    ) {
        itemsIndexed(tabs) { index, tabName ->
            Column(
                    Modifier.clickable(index != selectedTab) { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                var textWidth by remember { mutableStateOf(0.dp) }
                if (selectedTab == index) {
                    Text(
                            tabName, Text.Type.SUB_TITLE, Text.Size.MEDIUM, maxLines = 1,
                            modifier = Modifier.onSizeChanged {
                                textWidth = with(density) { it.width.toDp() }
                            }.testTag("selectedTab"))
                    Box(
                            Modifier
                                    .width(textWidth)
                                    .padding(top = 22.dp)
                                    .height(3.dp)
                                    .background(
                                            brandCode?.let { BonvoyTheme.brandColor(it).icon }
                                                    ?: brandColorOverrides.icon
                                                    ?: BonvoyTheme.colors.iconDecorative,
                                            RoundedCornerShape(topStart = 100.dp, topEnd = 100.dp)))
                } else {
                    Text(
                            tabName, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier
                                    .padding(bottom = 25.dp)
                                    .onSizeChanged {
                                        textWidth = with(density) { it.width.toDp() }
                                    }.testTag("unSelectedTab"))
                }
            }

        }
    }
}

@Preview
@Composable
fun TabsPreview() {
    BonvoyTheme {
        var selectedTabIndex by remember { mutableIntStateOf(0) }
        Tabs(
//                listOf(
//                        "Tab 1", "Tab 2", "Tab 3", "Tab with long name 3", "Tab with long 4",
//                        "Tab 5", "Tab 6"
//                ),
                listOf(
                        "Tab 1", "Tab 2"
                ), selectedTabIndex, { selectedTabIndex = it })
    }
}