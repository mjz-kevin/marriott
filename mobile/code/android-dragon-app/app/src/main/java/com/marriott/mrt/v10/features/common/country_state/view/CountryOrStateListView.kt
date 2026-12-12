package com.marriott.mrt.v10.features.common.country_state.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.common.country_state.adapter.CountryOrStateListItem
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryListState
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryOrStateListViewModel

@Composable
fun CountryOrStateListView(viewModel: CountryOrStateListViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    CountryOrStateListViewContent(
            state = state, onCancelClick = viewModel::onCancelClicked,
            onSearchStrChanged = { searchStr ->
                viewModel.searchTextWatcher(searchStr)
            }
    )
}

@Composable
fun CountryOrStateListViewContent(
        state: CountryListState, onCancelClick: () -> Unit, onSearchStrChanged: (String) -> Unit
) {
    var searchStr by remember { mutableStateOf("") }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
            Modifier
                    .nestedScroll(rememberNestedScrollInteropConnection())
                    .fillMaxSize()
                    .background(
                            colors.contentBackground,
                            RoundedCornerShape(
                                    generalDimens.border_radius_demi_xlarge,
                                    generalDimens.border_radius_demi_xlarge
                            )
                    ), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
                Modifier
                        .padding(top = generalDimens.space_medium)
                        .size(47.dp, generalDimens.space_small)
                        .align(Alignment.CenterHorizontally)
                        .background(colors.iconAlt, RoundedCornerShape(50))
        )
        Text(
                text = stringResource(state.titleId),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                        .padding(top = generalDimens.space_medium)
                        .align(Alignment.CenterHorizontally)
        )
        Row(
                Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp)
                        .padding(horizontal = generalDimens.space_large),
                verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                    type = TextField.Type.CLEAR,
                    text = searchStr,
                    modifier = Modifier.weight(1f),
                    onValueChange = { str ->
                        searchStr = str
                        onSearchStrChanged(str)
                    },
                    leadingIcon = {
                        Icon(
                                painter = painterResource(id = R.drawable.ic_search_10),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp).padding(end = generalDimens.space_medium),
                                tint = colors.iconDefault
                        )
                    }
            )
            Text(text = stringResource(id = R.string.CANCEL_BUTTON_TITLE),
                 type = Text.Type.BODY,
                 textSize = Text.Size.MEDIUM,
                 modifier = Modifier
                         .padding(
                                 start = generalDimens.space_medium
                         )
                         .clickable {
                             onCancelClick()
                         })
        }
        Divider(Modifier.padding(vertical = 9.dp))
        LazyColumn(
                Modifier
                        .padding(
                                top = generalDimens.space_medium,
                                bottom = generalDimens.space_xlarge
                        )
                        .padding(horizontal = generalDimens.space_large),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.Start

        ) {
            items(state.countryNameFilterResult) { item ->
                item.displayName?.let {
                    Row(
                            Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        item.onCountryOrStateListItemSelected?.invoke(item)
                                    }, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = it,
                                type = Text.Type.BODY,
                                textSize = Text.Size.MEDIUM,
                                modifier = Modifier
                                        .weight(1f)
                                        .padding(end = generalDimens.space_demi_xlarge)
                        )
                        if (item.selected) {
                            Icon(
                                    painter = painterResource(id = R.drawable.ic_check_small_10),
                                    contentDescription = null,
                                    tint = colors.iconDefault
                            )
                        }
                    }
                    Divider(Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}

@Preview
@Composable
fun CountryOrStateListViewPreview() {
    BonvoyTheme {
        Column {
            CountryOrStateListViewContent(
                    CountryListState(
                            R.string.FORM_ITEM_COUNTRY_TITLE, listOf(
                            CountryOrStateListItem(
                                    "", "", "Afghanistan", "", {}),
                            CountryOrStateListItem(
                                    "", "", "Albania", "", {}, true)
                    )
                    ), {}, {})
        }
    }
}


