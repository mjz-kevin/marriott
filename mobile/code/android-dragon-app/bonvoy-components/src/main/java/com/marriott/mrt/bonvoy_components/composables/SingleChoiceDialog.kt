package com.marriott.mrt.bonvoy_components.composables

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleChoiceDialog(
        @StringRes title: Int?,
        singleChoiceList: List<String>,
        defaultChoice: Int,
        positiveAction: String,
        negativeAction: String? = null,
        onClosed: (selection: Int?) -> Unit
) {
    val listState = rememberLazyListState()
    val offset by remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }
    var selection by remember { mutableIntStateOf(defaultChoice) }

    LaunchedEffect(defaultChoice) {
        if (defaultChoice != -1) {
            listState.scrollToItem(defaultChoice)
        }
    }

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
                    Modifier
                            .weight(1f)
                            .padding(
                                    horizontal = BonvoyTheme.generalDimens.border_radius_demi_xlarge
                            ),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
            ) {
                itemsIndexed(singleChoiceList) { index, item ->
                    RadioButton(
                            checked = index == selection,
                            label = item,
                            onClick = {
                                selection = index
                            }
                    )
                }
            }
            Row(
                    Modifier
                            .fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                negativeAction?.let {
                    Text(
                            text = it,
                            type = Text.Type.BODY,
                            textSize = Text.Size.MEDIUM,
                            modifier = Modifier
                                    .clickable {
                                        onClosed(null)
                                    }
                                    .padding(BonvoyTheme.generalDimens.border_radius_demi_xlarge)
                    )
                }
                Text(
                        text = positiveAction,
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier
                                .clickable {
                                    onClosed(if (selection == -1) null else selection)
                                }
                                .padding(BonvoyTheme.generalDimens.border_radius_demi_xlarge)
                )
            }
        }
    }
}

@Preview
@Composable
private fun SingleChoiceDialogPreview() {
    BonvoyTheme {
        SingleChoiceDialog(
                title = R.string.ROOM_SHOWN_ADA,
                singleChoiceList = listOf("Selection 1", "Selection 2", "Selection 3"),
                2,
                "Save",
                "Cancel"
        ) {}
    }
}