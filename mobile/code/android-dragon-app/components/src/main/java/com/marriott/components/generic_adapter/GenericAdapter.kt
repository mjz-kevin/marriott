package com.marriott.components.generic_adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.marriott.mrt.core.logging.TLogger

private val TAG = GenericAdapter::class.java.simpleName

/**
 * Generic Adapter that can be used as a one stop shop for all RecyclerViews leveraging DataBinding.
 * This adapter also manages the lifecycle provided within the [GenericItem]
 *
 * This adapter implements [LifecycleEventObserver] so that it can be optionally attached as an
 * observer to the Activity/Fragment Lifecycle. This is helpful for maintaining the status of the
 * recyclerview.
 *
 */
class GenericAdapter(private val logTag: String? = null) :
        ListAdapter<GenericItem, GenericItemViewHolder>(GenericItemDiffCallback),
        LifecycleEventObserver {

    private var attachedRecyclerView: RecyclerView? = null
    private var observerRegistered = false

    /**
     * Used to monitor for items being removed so that we can update their lifecycle
     */
    private val toDestroy = mutableSetOf<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = GenericItemViewHolder(
            DataBindingUtil.inflate<ViewDataBinding>(
                    LayoutInflater.from(parent.context),
                    viewType,
                    parent,
                    false
            ).root
    )

    override fun getItemViewType(position: Int): Int {
        return getItem(position).getLayoutId()
    }

    override fun getItemId(position: Int): Long {
        return getItem(position).getItemId().toLong()
    }

    override fun submitList(list: List<GenericItem>?) {
        super.submitList(list)
        log("submitList()")
        registerDataObserver()
        if (list.isNullOrEmpty()) {
            attachedRecyclerView?.layoutManager?.removeAllViews()
        }
    }

    override fun submitList(list: List<GenericItem>?, commitCallback: Runnable?) {
        super.submitList(list, commitCallback)
        log("submitList()")
        registerDataObserver()
        if (list.isNullOrEmpty()) {
            attachedRecyclerView?.layoutManager?.removeAllViews()
        }
    }

    override fun onBindViewHolder(
            holder: GenericItemViewHolder,
            position: Int,
            payloads: MutableList<Any>
    ) {
        if (payloads.isNotEmpty()) {
            return
        }

        DataBindingUtil.getBinding<ViewDataBinding>(holder.itemView)?.let {
            getItem(position).let { item ->
                item.getLogMessage()?.let { log("onBindViewHolder() - pos=$position | item=$it") }
                holder.item = item
                item.updateLifecycle(Lifecycle.Event.ON_START, Lifecycle.State.CREATED)
                item.bindVariables(it, holder)
            }
        }
    }

    override fun onBindViewHolder(holder: GenericItemViewHolder, position: Int) {
        getItem(position).let { item ->
            item.getLogMessage()?.let { log("onBindViewHolder() - pos=$position | item=$it") }
            holder.item = item
            item.updateLifecycle(Lifecycle.Event.ON_START, Lifecycle.State.INITIALIZED)
        }
    }

    override fun onViewAttachedToWindow(holder: GenericItemViewHolder) {
        super.onViewAttachedToWindow(holder)
        holder.item?.let { item ->
            item.getLogMessage()?.let {
                log(
                        "onViewAttachedToWindow() - pos=${holder.bindingAdapterPosition} | item=$it"
                )
            }
            item.updateLifecycle(Lifecycle.Event.ON_RESUME, Lifecycle.State.INITIALIZED)
        }
    }

    override fun onViewDetachedFromWindow(holder: GenericItemViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.item?.let { item ->
            item.getLogMessage()?.let {
                log(
                        "onViewDetachedFromWindow() - pos=${holder.bindingAdapterPosition} | item=$it"
                )
            }
            item.updateLifecycle(Lifecycle.Event.ON_PAUSE, Lifecycle.State.RESUMED)
        }
    }

    override fun onViewRecycled(holder: GenericItemViewHolder) {
        super.onViewRecycled(holder)
        holder.item?.let { item ->
            item.getLogMessage()?.let { log("onViewRecycled() - pos=${holder.bindingAdapterPosition} | item=$it") }
            item.updateLifecycle(Lifecycle.Event.ON_STOP, Lifecycle.State.STARTED)
        }
    }

    override fun onCurrentListChanged(previousList: MutableList<GenericItem>, currentList: MutableList<GenericItem>) {
        super.onCurrentListChanged(previousList, currentList)
        log("onCurrentListChanged()")
        updateAllLifecycle(event = Lifecycle.Event.ON_CREATE, items = currentList)
        previousList.destroyRemovedItems()
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        log("onAttachedToRecyclerView()")
        this.attachedRecyclerView = recyclerView
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        log("onDetachedFromRecyclerView()")
        this.attachedRecyclerView = null
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                //only resume those on the screen.
                (attachedRecyclerView?.layoutManager as? LinearLayoutManager)?.let { layoutManager ->
                    val first = layoutManager.findFirstVisibleItemPosition()
                    val last = layoutManager.findLastVisibleItemPosition()
                    val resumeList = mutableListOf<GenericItem>()
                    for (pos in first..last) {
                        (
                                attachedRecyclerView?.findViewHolderForLayoutPosition(
                                        pos
                                ) as? GenericItemViewHolder
                                )?.item?.let { item ->
                                    resumeList.add(item)
                                }
                    }
                    log(
                            "onStateChanged() - ON_RESUME | first=$first | last=$last " +
                                    "| resumeList=${resumeList.filter { it.getLogMessage() != null }.map { it.getLogMessage() }}"
                    )

                    updateAllLifecycle(event, Lifecycle.State.CREATED, resumeList)
                }
            }

            Lifecycle.Event.ON_PAUSE -> {
                log("onStateChanged() - ON_PAUSE")
                updateAllLifecycle(event, Lifecycle.State.RESUMED)
            }

            Lifecycle.Event.ON_CREATE -> {
                log("onStateChanged() - ON_CREATE")
                updateAllLifecycle(event)
            }

            Lifecycle.Event.ON_DESTROY -> {
                log("onStateChanged() - ON_DESTROY")
                updateAllLifecycle(event, Lifecycle.State.CREATED)
            }

            else -> {
                //ignore other lifecycle items
            }
        }
    }

    private val dataObserver = object : RecyclerView.AdapterDataObserver() {

        override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
            super.onItemRangeRemoved(positionStart, itemCount)
            for (i in positionStart until (positionStart + itemCount)) {
                toDestroy.add(i)
            }
        }
    }

    /**
     * Utility to register the data observer only after checking that one is not already registered.
     */
    private fun registerDataObserver() {
        if (!observerRegistered) {
            registerAdapterDataObserver(dataObserver)
            observerRegistered = true
        }
    }

    /**
     * Utility function that looks at the previously posted list and compares it with items
     * marked for clean up. Then it finds those items and requests they be destroyed.
     */
    private fun List<GenericItem>.destroyRemovedItems() {
        val destroyIterator = toDestroy.iterator()
        while (destroyIterator.hasNext()) {
            val position = destroyIterator.next()
            getOrNull(position)?.run {
                updateLifecycle(
                        Lifecycle.Event.ON_DESTROY,
                        Lifecycle.State.CREATED
                )
            }
            destroyIterator.remove()
        }
    }

    /**
     * Function to loop through all the items and update the lifecycle for each one to the provided state.
     */
    private fun updateAllLifecycle(
            event: Lifecycle.Event,
            minState: Lifecycle.State? = null,
            items: List<GenericItem> = currentList
    ) {
        val clonedList = mutableListOf<GenericItem>().apply {
            addAll(items)
        }

        clonedList.forEach {
            it.updateLifecycle(event, minState)
        }
    }

    /**
     * Log the provided message if a [logTag] was provided to this adapter. The [logTag] can be
     * set using the BindingAdapter/extension function to enable logs while debugging issues.
     */
    private fun log(message: String) {
        if (logTag != null) {
            TLogger.d(logTag, message)
        }
    }

    object GenericItemDiffCallback : DiffUtil.ItemCallback<GenericItem>() {
        override fun areItemsTheSame(oldItem: GenericItem, newItem: GenericItem): Boolean {
            return oldItem.getItemId() == newItem.getItemId()
        }

        @SuppressLint("DiffUtilEquals")
        override fun areContentsTheSame(oldItem: GenericItem, newItem: GenericItem): Boolean {
            return oldItem.hashCode() == newItem.hashCode()
        }
    }
}

/**
 * function to update the lifecycle of a specific item, first checking if the min state is met.
 *
 * This function also takes care of calling onItemCreated in the Generic Item assuming it hasn't
 * already been called.
 */
fun GenericItem.updateLifecycle(
    event: Lifecycle.Event,
    minState: Lifecycle.State? = null
) {
    try {
        val registry = getLifecycleRegistry()
        val currentState = registry.currentState

        if (minState != null && currentState.isAtLeast(minState).not()) {
            //we have defined a minimum state and we are not meeting the requirement. Do nothing.
            return
        }

        val consumeEvent = when (event) {
            Lifecycle.Event.ON_CREATE,
            Lifecycle.Event.ON_START,
            Lifecycle.Event.ON_RESUME -> {
                //only consume if where we are going is greater than what we already are at.
                currentState < event.targetState
            }

            Lifecycle.Event.ON_PAUSE,
            Lifecycle.Event.ON_STOP,
            Lifecycle.Event.ON_DESTROY -> {
                //only consume if where we are going is less than what we are already at.
                currentState > event.targetState
            }

            else -> {
                false
            }
        }

        if (consumeEvent) {
            registry.handleLifecycleEvent(event)
            //moving to created state. Call the onItemCreated if onCreated hasn't been called.
            if (event == Lifecycle.Event.ON_CREATE) {
                onItemCreated()
            } else if (event == Lifecycle.Event.ON_DESTROY) {
                onItemDestroyed()
            }
        }

    } catch (e: Exception) {
        TLogger.e(TAG, "Lifecycle failed to post: ${e.message}", e)
    }
}
