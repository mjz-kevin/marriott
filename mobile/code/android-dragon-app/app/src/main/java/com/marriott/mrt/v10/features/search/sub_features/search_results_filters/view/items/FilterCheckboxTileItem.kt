package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

data class FilterCheckboxTileState(
    val isChecked: Boolean,
    val isEnabled: Boolean,
)

/**
 * An icon, label, and checkbox for a selectable filter the user can choose on the
 * [SearchResultsFiltersFragment] screen.
 */
open class FilterCheckboxTileItem(
    val label: String?,
    @DrawableRes val iconResId: Int? = null,
    private val initialIsChecked: Boolean = false,
    private val initialIsEnabled: Boolean = true,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterCheckboxTileState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    var onFilterChangedListener: (() -> Unit)? = null

    val isChecked: Boolean
        get() = currentState.isChecked

    val isEnabled: Boolean
        get() = currentState.isEnabled

    override fun buildInitialState() = FilterCheckboxTileState(
        isChecked = initialIsChecked,
        isEnabled = initialIsEnabled,
    )

    fun onFilterClicked() {
        updateState { copy(isChecked = !isChecked) }
        notifyFilterChanged()
    }

    fun setEnabled(enabled: Boolean) {
        updateState { copy(isEnabled = enabled) }
    }

    fun clearFilter(filtersToRetain: List<String>) {
        if (!filtersToRetain.contains(label.orEmpty(), true)) {
            updateState { copy(isChecked = false) }
            notifyFilterChanged()
        }
    }

    fun selectFilter() {
        updateState { copy(isChecked = true) }
        notifyFilterChanged()
    }

    private fun notifyFilterChanged() {
        onFilterChangedListener?.invoke()
        processContentIntent(SearchResultsFiltersIntent.OnFilterChanged)
    }

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterCheckboxTileContent(
            label = label,
            iconResId = iconResId,
            isChecked = currentState.isChecked,
            isEnabled = currentState.isEnabled,
            textColorResId = if (currentState.isEnabled) R.color.icon_action else R.color.checkbox,
            onClick = ::onFilterClicked,
        )
    }
}

@Composable
internal fun FilterCheckboxTileContent(
    label: String?,
    @DrawableRes iconResId: Int?,
    isChecked: Boolean,
    isEnabled: Boolean,
    @ColorRes textColorResId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = colorResource(textColorResId)
    val checkboxColors = CheckboxDefaults.colors(
        checkedColor = colors.actionBackground,
        uncheckedColor = colors.checkboxUnchecked,
        disabledCheckedColor = colors.actionDisabled,
        disabledUncheckedColor = colors.actionDisabled,
        disabledIndeterminateColor = colors.actionDisabled,
        checkmarkColor = colors.baseBackground,
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isEnabled) {
                    Modifier.clickable(role = Role.Checkbox, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(
                top = generalDimens.space_demi_large,
                bottom = generalDimens.space_demi_large,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isValidDrawableRes(iconResId)) {
            Image(
                painter = painterResource(iconResId!!),
                contentDescription = null,
                modifier = Modifier
                    .height(generalDimens.space_demi_xlarge)
                    .padding(end = generalDimens.space_large),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(textColor),
            )
        }

        Text(
            text = label.orEmpty(),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            colorType = Text.ColorType.CUSTOM(textColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = generalDimens.space_small),
        )

        Checkbox(
            checked = isChecked,
            onCheckedChange = null,
            enabled = isEnabled,
            colors = checkboxColors,
        )
    }
}

private fun isValidDrawableRes(@DrawableRes iconResId: Int?): Boolean {
    return iconResId != null && iconResId != 0 && iconResId != Int.MIN_VALUE
}

@Preview(name = "未选中", showBackground = true, locale = "zh")
@Composable
private fun FilterCheckboxTileContentDefaultPreview() {
    BonvoyTheme {
        FilterCheckboxTileContent(
            label = "游泳池",
            iconResId = R.drawable.ic_pool_10,
            isChecked = false,
            isEnabled = true,
            textColorResId = R.color.icon_action,
            onClick = {},
        )
    }
}

@Preview(name = "已选中", showBackground = true, locale = "zh")
@Composable
private fun FilterCheckboxTileContentCheckedPreview() {
    BonvoyTheme {
        FilterCheckboxTileContent(
            label = "健身中心",
            iconResId = R.drawable.ic_fitness_10,
            isChecked = true,
            isEnabled = true,
            textColorResId = R.color.icon_action,
            onClick = {},
        )
    }
}

@Preview(name = "已禁用", showBackground = true, locale = "zh")
@Composable
private fun FilterCheckboxTileContentDisabledPreview() {
    BonvoyTheme {
        FilterCheckboxTileContent(
            label = "全包",
            iconResId = R.drawable.ic_all_inclusive_10,
            isChecked = false,
            isEnabled = false,
            textColorResId = R.color.checkbox,
            onClick = {},
        )
    }
}

@Preview(name = "无图标", showBackground = true, locale = "zh")
@Composable
private fun FilterCheckboxTileContentInvalidIconPreview() {
    BonvoyTheme {
        FilterCheckboxTileContent(
            label = "长住酒店",
            iconResId = Int.MIN_VALUE,
            isChecked = false,
            isEnabled = true,
            textColorResId = R.color.icon_action,
            onClick = {},
        )
    }
}
