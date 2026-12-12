package com.marriott.components.generic_adapter

import android.view.View
import androidx.annotation.CallSuper
import androidx.annotation.LayoutRes
import androidx.annotation.VisibleForTesting
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.MutableLiveData
import com.marriott.components.BR
import com.marriott.components.R
import com.marriott.components.view_extensions.setSectionContentDescription
import com.marriott.mrt.core.logging.TLogger

/**
 * Item to be implemented by any class that wishes to show data on the [GenericAdapter].
 *
 * This provides a lifecycle owner so that LiveData and DataBinding can be used. The Lifecycle
 * is managed by the adapter based on the status of the view being attached to the recyclerview or
 * not
 *
 * Lifecycle Info:
 * On_Created -> Item has been added to the adapter AND RecyclerView on the fragment/activity is also in created state. May or may not be visible to the user.
 * On_Started -> On Bind has been called on the ViewHolder. Should be getting closer to being on the screen
 * On_Resume -> Visible in some respect to the user on the screen
 * On_Pause -> No Longer visible to the user on the screen
 * On_Stop -> ViewHolder has been recycled and is being used by another item now
 * On_Destroyed -> Item was removed from the list or the RecyclerView on the fragment/activity has been destroyed.
 */
abstract class GenericItem(
        val itemPosition: Int = 0
) : LifecycleOwner {

    private var lifecycleRegistry: LifecycleRegistry? = null

    /**
     * Called when the item is added to the RecyclerView Adapter. The inverse, onDestroy, will
     * be called when the item is removed from the adapter or the view it is attached to is destroyed.
     */
    open fun onItemCreated() {
        //Called when the item is added to the RecyclerView Adapter. Implement when needed.
    }

    /**
     * Called when the item is being destroyed. This could happen if the Fragment/View its attached
     * to is being destroyed or it is being removed from the Adapter completely.
     */
    @CallSuper
    open fun onItemDestroyed() {
        lifecycleRegistry = null
    }

    /**
     * Called during the onBind of a ViewHolder. The Super will take care of binding the
     * LifecycleOwner and variables defined with the generic naming patterns. Override this function
     * if you need to perform custom actions within the bind, or if you have variable names
     * that are not listed below:
     *
     * <variable
     * name="item"
     * type="com.marriott.mrt.v10.ui.common.generic_adapter.GenericItem" />
     *
     * <variable
     * name="adapterAction"
     * type="com.marriott.mrt.v10.ui.common.generic_adapter.GenericItemActionCallback" />
     *
     * @param binding - the ViewBinding being bound to this item.
     * @param holder - the VieHolder for the item.
     */
    @CallSuper
    open fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        bindVariables(binding)
    }

    /**
     * Called during the onBind of a ViewHolder. The Super will take care of binding the
     * LifecycleOwner and variables defined with the generic naming patterns. Override this function
     * if you need to perform custom actions within the bind, or if you have variable names
     * that are not listed below:
     *
     * <variable
     * name="item"
     * type="com.marriott.mrt.v10.ui.common.generic_adapter.GenericItem" />
     *
     * <variable
     * name="adapterAction"
     * type="com.marriott.mrt.v10.ui.common.generic_adapter.GenericItemActionCallback" />
     *
     * @param binding - the ViewBinding being bound to this item.
     */
    @CallSuper
    open fun bindVariables(binding: ViewDataBinding) {
        binding.lifecycleOwner = this
        //this allows for the findViewTreeLifeCycleOwner() function to pick up the
        //GenericItem LifeCycle instead of the fragment/activity one when its being called from the View Hierarchy
        binding.root.setTag(R.id.view_tree_lifecycle_owner, this)
        binding.setVariable(BR.item, this)
        binding.setVariable(BR.adapterAction, getItemActionCallback())

        // ADA support for Section Headers if provided.
        _sectionContentDescription.removeObservers(this)
        _sectionContentDescription.observe(this) {
            binding.root.setSectionContentDescription(it)
        }
    }

    /**
     * Item identifier for use in the DiffUtil to better determine if items are the same.
     * Defaults to layout ID and section matcher, which may not be unique, but may be
     * more unique than layout ID alone.
     *
     * @return item identifier
     */
    open fun getItemId(): Int = getLayoutId() + sectionMatcher()

    /**
     * Layout Resource ID for the layout this item will inflate.
     *
     * @return Layout Resource ID
     */
    @LayoutRes
    abstract fun getLayoutId(): Int

    /**
     * Used internally to return the lifecycle registry to the adapter so that
     * the item's lifecycle can be updated based on whether it is currently showing or not.
     *
     * @return LifecycleRegistry
     */
    @VisibleForTesting(otherwise = VisibleForTesting.PACKAGE_PRIVATE)
    fun getLifecycleRegistry(): LifecycleRegistry {
        if (lifecycleRegistry == null) {
            lifecycleRegistry = LifecycleRegistry(this)
        }
        return lifecycleRegistry!!
    }

    /**
     * Get the Lifecycle for the Item.
     *
     * @return Lifecycle
     */
    override val lifecycle: Lifecycle
        get() = getLifecycleRegistry()

    /**
     * GenericItemActionCallback - optional callback for actions that need to be passed up
     * to a fragment or activity
     */
    open fun getItemActionCallback(): GenericItemActionCallback? {
        return null
    }

    /**
     * Optional Resource ID that can be used for section headers and sticky headers.
     * This will be ignored unless you set the GenericSectionHeader to your RecyclerView as an Item Decorator.
     * Note that any margins on the rootView will be ignored since the decorators are drawing on a canvas.
     */
    @LayoutRes
    open fun getHeaderLayoutId(): Int? = null

    /**
     * Override this function if you want to set a specific matcher to be used for indicating
     * if this is part of a specific section or not. If you want to do something with text,
     * simply make each section implement, grab the text and add .hashCode()
     *
     *  override fun sectionMatcher(): Int {
     *      return body.substring(0, 1).hashCode()
     *  }
     */
    open fun sectionMatcher(): Int {
        return getLayoutId()
    }

    /**
     * This function gets called right before the header is drawn on the screen.
     * Find views, set titles, images, colors, etc here.
     *
     * This function expects that you provide a content description back for your header. If your
     * header does not include text, return null. However, if your text does include text
     * return what you would like to be read out for the section.
     *
     * For example, in a list of hotels that are separated by headers with the city name,
     * the following content description is returned: "New York, Header, 3 Items"
     *
     * @param view - the view that was inflated and shown on the screen for the header
     * @param sectionCount - the number of items in this section
     *
     * @return the Nullable String that you would like to be read for the section content description.
     */
    open fun bindHeaderLayout(view: View, sectionCount: Int): String? {
        return null
    }

    /**
     * Optionally provide a logging message for this item. When logging is enabled for a
     * RecyclerView by providing a logTag to it's GenericAdapter through its
     * BindingAdapter/extension function, providing this log message for an item will output logs
     * for this specific item when it is attached, detached, and recycled. If this returns null,
     * no logs will be output for the item. This gives us fine control over which items we track
     * in the logs to make it easier to debug potential issues.
     */
    open fun getLogMessage(): String? = null

    /**
     * Section Description managed by the GenericSectionDecorator. When not empty, this is the
     * first in a section and should be announced as a section with this value.
     *
     * To control what should be read, return your header as part of the bindHeaderView function.
     *
     * Example, "Section Recently Viewed" This then leads to an announcement like,
     * "Selection Recently Viewed, The Weston Alexandria Old Town"
     */
    internal fun setSectionContentDescription(description: String?) {
        _sectionContentDescription.value = description
    }

    /**
     * Call from init to add lifecycle logs for this item if [getLogMessage] returns a non-null tag.
     * This can be enabled while debugging potential item lifecycle issues.
     */
    protected fun addLifecycleLogs(tag: String) {
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
            getLogMessage()?.let { message ->
                when (event) {
                    Lifecycle.Event.ON_CREATE -> TLogger.d(tag, "Item onCreate() - $message")
                    Lifecycle.Event.ON_START -> TLogger.d(tag, "Item onStart() - $message")
                    Lifecycle.Event.ON_RESUME -> TLogger.d(tag, "Item onResume() - $message")
                    Lifecycle.Event.ON_PAUSE -> TLogger.d(tag, "Item onPause() - $message")
                    Lifecycle.Event.ON_STOP -> TLogger.d(tag, "Item onStop() - $message")
                    Lifecycle.Event.ON_DESTROY -> TLogger.d(tag, "Item onDestroy() - $message")
                    else -> {
                        //others not used.
                    }
                }
            }
        }
        )
    }

    private val _sectionContentDescription = MutableLiveData<String?>()
}
