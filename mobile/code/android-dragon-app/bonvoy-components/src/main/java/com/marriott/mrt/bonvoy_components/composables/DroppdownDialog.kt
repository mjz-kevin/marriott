package com.marriott.mrt.bonvoy_components.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownDialog(
        @StringRes title: Int?,
        dropDownList: List<String>,
        onClosed: (selection: Int?) -> Unit
) {
    val listState = rememberLazyListState()
    val offset by remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }

    BasicAlertDialog(onDismissRequest = { onClosed(null) }) {
        Column(
                Modifier
                        .fillMaxSize()
                        .padding(vertical = BonvoyTheme.generalDimens.space_xlarge)
                        .background(
                                BonvoyTheme.colors.contentBackground,
                                RoundedCornerShape(
                                        BonvoyTheme.generalDimens.border_radius_demi_xlarge
                                )
                        )

        ) {
            title?.let {
                Text(
                        stringResource(it), Text.Type.BODY, Text.Size.SMALL,
                        modifier = Modifier.padding(
                                vertical = BonvoyTheme.generalDimens.space_large,
                                horizontal = BonvoyTheme.generalDimens.border_radius_demi_xlarge
                        ),
                        colorType = Text.ColorType.ALTERNATE
                )
            }
            if (offset != 0) {
                Divider()
            }
            LazyColumn(
                    Modifier.padding(
                            horizontal = BonvoyTheme.generalDimens.border_radius_demi_xlarge
                    ),
                    state = listState
            ) {
                itemsIndexed(dropDownList) { index, item ->
                    Text(item, Text.Type.BODY, Text.Size.LARGE,
                         Modifier
                                 .clickable { onClosed(index) }
                                 .padding(vertical = BonvoyTheme.generalDimens.space_demi_large)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DropdownDialogPreview() {
    BonvoyTheme {
        DropdownDialog(
                title = R.string.ROOM_SHOWN_ADA,
                dropDownList = listOf("Selection 1", "Selection 2", "Selection 3")
        ) {}
    }
}