package com.marriott.components.view_extensions

import androidx.core.view.doOnLayout
import androidx.databinding.BindingAdapter
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.marriott.components.generic_adapter.GenericAdapter
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.core.logging.TLogger

/**
 * Creates a [TabLayoutMediator] to attach the TabLayout to the ViewPager2
 * with [titleList] as the list of tab titles.
 *
 * If you may need to detach the [TabLayoutMediator] (ex. [titleList] can change)
 * then you may reference the returned [TabLayoutMediator].
 *
 * @param tabLayout the [TabLayout] to attach to this [ViewPager2]
 * @param titleList the list of tab string resource titles to use
 *
 * @return the newly attached [TabLayoutMediator]
 */
@BindingAdapter("tabLayout", "tabTitle")
fun ViewPager2.attachTab(tabLayout: TabLayout, titleList: List<Int>?): TabLayoutMediator? =
        titleList?.let {
            val tabLayoutMediator = TabLayoutMediator(tabLayout, this) { tab, position ->
                try {
                    tab.setText(it[position])
                } catch (e: IndexOutOfBoundsException) {
                    TLogger.e("_ViewPager2", e.message)
                }
            }
            tabLayoutMediator.attach()
            tabLayoutMediator
        }

/**
 * Creates a [TabLayoutMediator] to attach the TabLayout to the ViewPager2
 * with [titleList] as the list of tab titles.
 *
 * If you may need to detach the [TabLayoutMediator] (ex. [titleList] can change)
 * then you may reference the returned [TabLayoutMediator].
 *
 * @param tabLayout the [TabLayout] to attach to this [ViewPager2]
 * @param titleList the list of string tab titles to use
 *
 * @return the newly attached [TabLayoutMediator]
 */
@BindingAdapter("tabLayout", "tabTitle")
fun ViewPager2.attachTabString(tabLayout: TabLayout, titleList: List<String>?) {
    if (!titleList.isNullOrEmpty()) {
        val tabLayoutMediator = TabLayoutMediator(tabLayout, this) { tab, position ->
            try {
                tab.text = titleList[position]
            } catch (e: IndexOutOfBoundsException) {
                TLogger.e("_ViewPager2", e.message)
            }
        }
        tabLayoutMediator.attach()
    }
}

/**
 * Initializes a [GenericAdapter] for the ViewPager2 if one doesn't already exist.
 * Updates ViewPager2 pages to [genericItemList].
 */
@BindingAdapter("setPages")
fun ViewPager2.setPages(genericItemList: List<GenericItem>?) {
    (adapter as? GenericAdapter)?.let {
        setAdapterObserver(it)
    } ?: run {
        setGenericAdapter(GenericAdapter())
    }

    (adapter as? GenericAdapter)?.submitList(genericItemList)
}

/**
 * Extension/Binding function to set a [GenericAdapter] on this [ViewPager2]. This works with
 * [GenericAdapter] by automatically registering it to observe the view's lifecycle.
 *
 * This should be used in places where the adapter is set manually from the UI instead of being set
 * by one of the other extension/binding functions so the lifecycle features of [GenericAdapter]
 * will work correctly.
 */
@BindingAdapter("setGenericAdapter")
fun ViewPager2.setGenericAdapter(adapter: GenericAdapter) {
    this.adapter = adapter
    setAdapterObserver(adapter)
}

/**
 * Takes the provided adapter and adds it as an observer to the RecyclerView's lifecycle
 */
fun ViewPager2.setAdapterObserver(adapter: GenericAdapter) {
    findViewTreeLifecycleOwner()?.lifecycle?.addObserver(adapter) ?: kotlin.run {
        doOnLayout {
            // ensure view is laid out first so view tree will be populated
            findViewTreeLifecycleOwner()?.lifecycle?.addObserver(adapter)
        }
    }
}
