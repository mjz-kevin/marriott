package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

private val BRAND_ICON_HEIGHT = 80.dp

/**
 * An image tile for the selectable brands the user can filter by on the
 * [SearchResultsFiltersFragment] screen.
 */
open class FilterBrandTileItem(
    open val brand: FilterBrand,
    initialIsChecked: Boolean = false,
    initialIsEnabled: Boolean = false,
    dependencies: SearchResultsFiltersDependencyProvider,
) : FilterCheckboxTileItem(
    label = brand.brandName,
    iconResId = brand.logoResId,
    initialIsChecked = initialIsChecked,
    initialIsEnabled = initialIsEnabled,
    dependencies = dependencies,
) {

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        val logoResId = brand.logoResId ?: return

        FilterBrandTileContent(
            logoResId = logoResId,
            contentDescription = resolveContentDescription(),
            isEnabled = currentState.isEnabled,
            iconColorResId = resolveIconColorResId(),
            backgroundColorResId = resolveBackgroundColorResId(),
            borderColorResId = resolveBorderColorResId(),
            onClick = ::onFilterClicked,
        )
    }

    private fun resolveIconColorResId(): Int = if (!currentState.isEnabled) {
        R.color.icon_alt
    } else {
        R.color.brand_action
    }

    private fun resolveBackgroundColorResId(): Int = if (!currentState.isEnabled) {
        R.color.base_background
    } else {
        R.color.content_background
    }

    private fun resolveBorderColorResId(): Int = if (currentState.isChecked) {
        R.color.action_border_10
    } else {
        R.color.card_border_default
    }

    private fun resolveContentDescription(): String {
        val checkedState = contentResolver.getString(
            if (currentState.isChecked) R.string.CHECKED_STATE_ADA else R.string.UNCHECKED_STATE_ADA,
        )
        return listOf(checkedState, brand.brandName).joinToString()
    }
}

@Composable
internal fun FilterBrandTileContent(
    @DrawableRes logoResId: Int,
    contentDescription: String,
    isEnabled: Boolean,
    @ColorRes iconColorResId: Int,
    @ColorRes backgroundColorResId: Int,
    @ColorRes borderColorResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isEnabled) {
                    Modifier.clickable(
                        role = Role.Button,
                        onClick = onClick,
                        onClickLabel = contentDescription,
                    )
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(generalDimens.border_radius_m),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colorResource(backgroundColorResId),
        ),
        border = BorderStroke(
            generalDimens.border_width_thin,
            colorResource(borderColorResId),
        ),
    ) {
        Image(
            painter = painterResource(logoResId),
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxWidth()
                .height(BRAND_ICON_HEIGHT)
                .padding(generalDimens.space_large),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(colorResource(iconColorResId)),
        )
    }
}
