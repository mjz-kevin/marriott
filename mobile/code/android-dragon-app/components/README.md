## Introduction to Generic Adapter

#### Overview 
Generic Adapter replaces the need define and write a custom Adapter for each screen that you need to build a RecyclerView. Its purpose is to be the only adapter that you need within your application. 

Generic Adapter is strongly tied to the use of DataBinding. While you are not required to use DataBinding, you will get more use out of the tool if you leverage DataBinding features. 


#### Using Generic Adapter

After importing the Generic Adapter framework into your project, the only thing you need to do is set the Adapter to your RecyclerView

###### GenericAdapter

``` 
val adapter = GenericAdapter()
binding.sampleRecyclerView.adapter = adapter
// observe the activity lifecycle, this is used for the adapter lifecycle to supplement the view
lifecycle.addObserver(adapter)
```

Note that `GenericAdapter` has a base class of ListAdapter, so it has Diff Util and a default, empty list defined. 

###### GenericItem
`GenericItem` is the abstract base class that must be used to set your Item to the GenericAdapter. 

```
package com.marriott.components.generic_adapter

import android.view.View
import androidx.annotation.CallSuper
import androidx.annotation.LayoutRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.MutableLiveData
import com.marriott.components.BR
import com.marriott.components.view_extensions.setSectionContentDescription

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
abstract class GenericItem() : LifecycleOwner {

    private var lifecycleRegistry: LifecycleRegistry? = null

    /**
     * Called when the item is added to the RecyclerView Adapter. The inverse, onDestroy, will
     * be called when the item is removed from the adapter or the view it is attached to is destroyed.
     */
    open fun onItemCreated() {}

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
    internal fun getLifecycleRegistry(): LifecycleRegistry {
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
    final override fun getLifecycle(): Lifecycle {
        return getLifecycleRegistry()
    }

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

    private val _sectionContentDescription = MutableLiveData<String?>()
}

}

```

###### Using The GenericItem
A Recycler Item that implements only the required functions for the Generic Item, would look like this: 

```
class ImageTextItem(val imageUrl: String, val body: String) : GenericItem() {
    override fun getLayoutId() = R.layout.image_text_layout
}

```

At times, you need to interact with the raw view of a RecyclerItem. To do so, simply override the bindVariables function like below. Note, you should be sure to implement the super, otherwise your view will not be bound for DataBinding. 

```
override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as YourLayoutBinding)?.let {
            // do something with the view. 
        }
    }
```

###### Action Listeners 
If you wish to pass an event up from your recycler item to your ViewModel, Activity, or Fragment, you can do so by passing in an interface callback to be triggered whenever an action happens in your item such as a button click. In the sample below, we also provide the interface in the `getItemActionCallback` function which supplies this action to your DataBound Layout file: 

```
class ImageTextWithButtonsItem(
    val imageUrl: String,
    val body: String,
    private val actions: ImageTextButtonActions
) : GenericItem() {

    override fun getLayoutId() = R.layout.image_text_with_buttons_layout
    override fun getItemActionCallback() = actions

  }

interface ImageTextButtonActions : GenericItemActionCallback {

    // some actions to perform on the ViewModel
}
```

Just be sure to provide the correct Data Variables in your XML: 

```
<data>
        <!-- To Automatically receive the item here, it must be named as below.
        A custom name can be provided but bindVariables() would need to be overridden
        in your item class-->
        <variable
            name="item"
            type="your.pacakge.adapter_items.ImageTextWithButtonsItem" />

        <!-- To Automatically receive the adapterAction here, it must be named as below.
        A custom name can be provided but bindVariables() would need to be overridden
        in your item class-->
        <variable
            name="adapterAction"
            type="your.package.Genericadapterexample.adapter_items.ImageTextButtonActions" />
    </data>
    
```

###### Generic Item LifeCycles 

The GenericItem carries with it a `LifeCycleOwner` exposing the lifecycle methods of `onCreate`, `onStarted`, `onResume`, `onPause`, `onStop` and `onDestroy`. You can use this for subscriptions to LiveData and for managing Coroutines from within your Item. These lifecycle methods work as you would expect, with `onResume` and `onPause` firing based on whether the user can see your item in the RecyclerView or not. 

- On_Created -> Item has been added to the adapter AND RecyclerView on the fragment/activity is also in created state. May or may not be visible to the user. 
- On_Started -> On Bind has been called on the ViewHolder. Should be getting closer to being on the screen 
- On_Resume -> Visible in some respect to the user on the screen 
- On_Pause -> No Longer visible to the user on the screen 
- On_Stop -> ViewHolder has been recycled and is being used by another item now 
- On_Destroyed -> Item was removed from the list or the RecyclerView on the fragment/activity has been destroyed.
  
Below is a sample of an item that leverages the lifecycle of the item to start and stop a coroutine based on whether the user can see the view in the RecyclerView or not. 

```
class TimerLabelItem : GenericItem() {

    val labelLD = MutableLiveData<String>().apply { value = "Shown for 0 seconds" }
    private var counter: Int = 0

    override fun getLayoutId() = R.layout.timer_label_layout

    override fun onItemCreated() {
        super.onItemCreated()
        //keeps time of how long the user has been looking at the view.
        // Only runs when the view is seen by the user
        lifecycleScope.launchWhenResumed {
            while (isActive) {
                delay(1000)
                counter += 1
                labelLD.value = "Shown for $counter seconds"
            }
        }
    }
}

```


##### Generic Section Decorator 

The Generic Adapter framework also comes with support for section headers that can scroll or be sticky. These headers are customizable on a per section basis - with each one having the ability to provide their own custom section header. To do this, simply add the GenericSectionDecorator as an item decorator to your RecyclerView: 

```
 // note that the boolean value indicates we want sticky or not
 binding.sampleRecyclerView.addItemDecoration(GenericSectionDecorator(true))
```

Next, in your item supply the layout id to use for the Header by overriding and providing this here: 

```
 override fun getHeaderLayoutId() = R.layout.sample_section_header_one
```
By default, the getHeaderLayoutId returns null, and this function is ignored if you do not set the GenericSectionDecorator as an ItemDecorator. 


Next you can interact with your header by overriding the bindHeaderLayout function: 

```
override fun bindHeaderLayout(view: View) {
     super.bindHeaderLayout(view)
     view.findViewById<TextView>(R.id.list_item_section_text).text = "Please Select One"
}
```

###### Defining a Section
Sections should be grouped together to ensure they are positioned and displayed correctly. If they are not, section headers will display for items that are different from the section prior to it in the list. 

Sections are defined using the Section Matcher function on the GenericItem. This allows you to implement your own custom section identifier for the GenericSectionDecorator to use as a matcher. 

```
override fun sectionMatcher(): Int {
   return title.substring(0, 1).hashCode()
}
```
Do note that sections that have the same matcher returned but different section header layouts, will be considered different sections. 
