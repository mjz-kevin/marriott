package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

private val PREVIEW_CELL_HEIGHT = 80.dp

@Composable
internal fun <T> FixedColumnGridContent(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = generalDimens.space_large,
    verticalSpacing: Dp = generalDimens.space_large,
    itemContent: @Composable (T) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
    ) {
        for (rowItems in items.chunked(columns)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            ) {
                for (item in rowItems) {
                    Box(modifier = Modifier.weight(1f)) {
                        itemContent(item)
                    }
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private data class FixedColumnGridPreviewCell(val label: String)

private fun previewFixedColumnGridCells(): List<FixedColumnGridPreviewCell> =
    listOf("A", "B", "C", "D", "E", "F").map { FixedColumnGridPreviewCell(it) }

private fun previewFixedColumnGridPartialRowCells(): List<FixedColumnGridPreviewCell> =
    listOf("A", "B").map { FixedColumnGridPreviewCell(it) }

@Composable
private fun FixedColumnGridPreviewCellContent(cell: FixedColumnGridPreviewCell) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(generalDimens.border_radius_m),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.contentBackground,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(PREVIEW_CELL_HEIGHT)
                .padding(generalDimens.space_large),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = cell.label,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
            )
        }
    }
}

@Preview(name = "固定列网格 - 满行", showBackground = true, locale = "zh")
@Composable
private fun FixedColumnGridContentFullRowPreview() {
    BonvoyTheme {
        FixedColumnGridContent(
            items = previewFixedColumnGridCells(),
            columns = 3,
            modifier = Modifier.padding(generalDimens.space_large),
        ) { cell ->
            FixedColumnGridPreviewCellContent(cell)
        }
    }
}

@Preview(name = "固定列网格 - 末行不满", showBackground = true, locale = "zh")
@Composable
private fun FixedColumnGridContentPartialRowPreview() {
    BonvoyTheme {
        FixedColumnGridContent(
            items = previewFixedColumnGridPartialRowCells(),
            columns = 3,
            modifier = Modifier.padding(generalDimens.space_large),
        ) { cell ->
            FixedColumnGridPreviewCellContent(cell)
        }
    }
}
