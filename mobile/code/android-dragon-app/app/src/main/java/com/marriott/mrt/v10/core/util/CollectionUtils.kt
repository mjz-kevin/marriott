package com.marriott.mrt.v10.core.util

/**
 * Utility class for collections / lists.
 */
object CollectionUtils {

    /**
     * Utility helper method to return one merged list with all the items from a combination of
     * source lists.
     *
     * @param lists any number of source lists to merge
     * @return list with all items from the source lists
     */
    fun <T> concatenate(vararg lists: List<T>?): List<T> = listOfNotNull(*lists).flatten()
}
