package com.marriott.mrt.v10.core.util

import com.marriott.components.generic_adapter.GenericItem

/**
 * Extension method on [List] to sort the receiver according to the order of ids in another list.
 *
 * This method is useful when you have a sorted list of ids, and you need to sort another list,
 * which contains items which have an id, to be in the same order.
 *
 * @param ids Array to use as the sorting target.
 * @param getId Function for getting the id of each item [T] in the receiver.
 * @return The receiver sorted in the same order as [ids]. Items where id doesn't exist in [ids] are dropped.
 */
fun <T> List<T>.sortedById(ids: List<String>, getId: (T) -> String): List<T> {
    val byId = this.associateBy(getId)
    return ids.mapNotNull { byId[it] }
}

/**
 * DiffUtil function for the ViewModel to help ensure that the if a state object is outputting a
 * list of generic items for a RecyclerView to pick up, that the lists remain consistent. Without
 * this, the diffutil on the recyclerview may determine the items are the same and not update them.
 * This is fine, however, then your ViewModel state has different instances of the items in the list.
 *
 * Should be called on currentState.list passing in the new list as an argument:
 *
 * currentState.listItems diffUtil newItems
 *
 */
infix fun <T : GenericItem> List<T>.diffUtil(newItems: List<T>): MutableList<T> {
    val output = mutableListOf<T>()

    // find items that have the same id and have the same content.
    newItems.forEach { newItem ->
        val matches = filter { it.getItemId() == newItem.getItemId() && it == newItem }

        if (matches.isNullOrEmpty() || matches.size > 1) {
            output.add(newItem)
        } else {
            output.add(matches.getOrElse(0) { newItem })
        }
    }

    return output
}
