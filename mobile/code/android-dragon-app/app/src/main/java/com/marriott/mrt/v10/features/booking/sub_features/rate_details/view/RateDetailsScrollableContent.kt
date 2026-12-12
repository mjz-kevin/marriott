package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsHeader
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsInfoSection
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsState

@Composable
fun RateDetailsScrollableContent(
    state: RateDetailsState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .nestedScroll(rememberNestedScrollInteropConnection())
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        if (state.header == null && state.infoSections.isEmpty()) {
            item {
                RateDetailsContentSkeleton()
            }
        } else {
            state.header?.let { header ->
                item {
                    RateDetailsHeaderSection(header = header)
                }
            }

            itemsIndexed(state.infoSections) { index, section ->
                if (index == 0 && state.header != null) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = generalDimens.border_width_thin,
                        color = colors.divider,
                    )
                }
                RateDetailsInfoSectionItem(section = section)
                if (index < state.infoSections.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = generalDimens.border_width_thin,
                        color = colors.divider,
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun RateDetailsScrollableContentPreview() {
    BonvoyTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
        ) {
            RateDetailsScrollableContent(
                state = RateDetailsState(
                    header = RateDetailsHeader(
                        hotelName = "北京 JW 万豪酒店",
                        rateName = "会员价",
                        rateDescription = "全额预付，不可退款，不可修改",
                    ),
                    infoSections = listOf(
                        RateDetailsInfoSection(
                            title = "额外房价信息",
                            description = "提前预付价不可退款，不可修改。",
                        ),
                        RateDetailsInfoSection(
                            title = "取消政策",
                            description = "此房价不可取消。",
                        ),
                    ),
                ),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateDetailsScrollableContentLoadingPreview() {
    BonvoyTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
        ) {
            RateDetailsScrollableContent(
                state = RateDetailsState(),
            )
        }
    }
}
