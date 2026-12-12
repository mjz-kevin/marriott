package com.marriott.mrt.v10.ui.common.views

import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.StringRes
import androidx.core.view.doOnPreDraw
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformMListExpandableViewLayout10Binding

/**
 * A CardView with a title, subtitle, and a description that can collapse or expand
 *
 * NOTE: as bindVariables only works within a RecyclerView, if this component is used outside of
 *          an RV, it will not hide more/less when a description is not long enough to be ellipsized
 * Invision Design: https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/clrqqosgp47t301b43ag6dfo8/play
 * @param title = Title for the view
 * @param subtitle = subtitle for the view
 * @param description = description for the view
 * @param expandedText = String resource for text view
 * @param collapsedText = String resource for text view
 * @param maxLines = max line to be displayed
 * @param paddingTop = Dimen resource to set paddingTop. Default to R.dimen.space_none no padding set
 * @param paddingLeft = Dimen resource to set paddingLeft. Default to R.dimen.space_none no padding set
 * @param paddingRight = Dimen resource to set paddingRight. Default to R.dimen.space_none no padding set
 * @param paddingBottom = Dimen resource to set paddingBottom. Default to R.dimen.space_none no padding set
 * @param colorBackground = change color of background with resource id. Default R.color.base_background
 */

data class MListExpandableView(
        val title: String,
        val subtitle: String? = null,
        val description: String,
        val maxLines: Int = 2,
        @StringRes val expandedText: Int = R.string.MENU_OPTION_LESS,
        @StringRes val collapsedText: Int = R.string.MENU_OPTION_MORE,
        @DimenRes val paddingTop: Int = R.dimen.space_none,
        @DimenRes val paddingLeft: Int = R.dimen.space_none,
        @DimenRes val paddingRight: Int = R.dimen.space_none,
        @DimenRes val paddingBottom: Int = R.dimen.space_none,
        @ColorRes val colorBackground: Int = R.color.base_background
) : GenericItem() {

    private val _showMore = MutableLiveData(collapsedText)
    val showMore: LiveData<Int> = _showMore

    private val _expanded = MutableLiveData(false)
    val expanded: LiveData<Boolean> = _expanded

    private val _moreLessVisibility = MutableLiveData(description.isNotEmpty())
    val moreLessVisibility: LiveData<Boolean> = _moreLessVisibility

    //used to determine if the calculation has been ran already. If so, do not run it again. This prevents the calculation from also running if the user chose to expand it and then the onBind is called again later.
    private var hasDeterminedMoreVisibility: Boolean = false

    override fun getLayoutId() = R.layout.platform_m_list_expandable_view_layout_10

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        if (description.isNotEmpty() && !hasDeterminedMoreVisibility) {
            (binding as? PlatformMListExpandableViewLayout10Binding)?.let { expandableBinding ->
                expandableBinding.listExpandableViewDescription.doOnPreDraw {
                    if (expandableBinding.listExpandableViewDescription.layout != null) {
                        _moreLessVisibility.value = expandableBinding.listExpandableViewDescription.isLargeEnoughToBeEllipsized()
                        hasDeterminedMoreVisibility = true
                    }
                }
            }
        }
    }

    fun changeShowMoreLess() {
        _showMore.value = if (_expanded.value == false) {
            _expanded.value = true
            expandedText
        } else {
            _expanded.value = false
            collapsedText
        }
    }

    private fun TextView.isLargeEnoughToBeEllipsized() = layout.text.toString() != text.toString()
}
