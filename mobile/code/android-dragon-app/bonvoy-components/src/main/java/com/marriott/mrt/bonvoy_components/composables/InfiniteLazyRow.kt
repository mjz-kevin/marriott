package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private const val INFINITE_LIST_COUNT = Int.MAX_VALUE

/**
 * A simple wrap method for LazyRow to implement the infinite mode.
 * Just set actualSize, the index value in content always between 0 ~ ${actualSize - 1}
 */
@Composable
fun InfiniteLazyRow(
        modifier: Modifier = Modifier,
        actualSize: Int,
        userScrollEnabled: Boolean = true,
        horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(0.dp),
        verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
        contentPadding: PaddingValues = PaddingValues(0.dp),
        content: @Composable LazyItemScope.(index: Int) -> Unit
) {
    if (actualSize <= 0) return

    var targetIndex by remember {
        mutableIntStateOf(
                INFINITE_LIST_COUNT / 2 - (INFINITE_LIST_COUNT / 2 % actualSize)
        )
    }
    val listState = rememberLazyListState(targetIndex)

    LazyRow(
            modifier = modifier,
            state = listState,
            userScrollEnabled = userScrollEnabled,
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = verticalAlignment,
            contentPadding = contentPadding
    ) {
        items(INFINITE_LIST_COUNT) {
            content(it % actualSize)
        }
    }
}

@Preview(widthDp = 375)
@Composable
fun InfiniteLazyRowPreview() {
    InfiniteLazyRow(
            actualSize = 4,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(8.dp)
    ) {
        Box(
                modifier = Modifier
                        .width(72.dp)
                        .height(48.dp)
                        .background(Color.Black),
        ) {
            Text(
                    text = "$it",
                    color = Color.White
            )
        }
    }
}