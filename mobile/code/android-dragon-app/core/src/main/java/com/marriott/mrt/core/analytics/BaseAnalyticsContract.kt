package com.marriott.mrt.core.analytics

interface BaseAnalyticsContract {

    /**
     * This method is called automatically during onViewCreated() lifecycle events by
     * MarriottBaseViewModelFragment. When [pageName] returns a non-null value, this will call
     * [trackPageView] to track page views.
     */
    fun onViewCreated()

    /**
     * Call to track impressions for tiles added using [addDEMTileForImpressions]. This is called
     * automatically whenever the viewState is updated. This also updates the timestamp so if the
     * viewState is updated more than once, we won't duplicate impression events for previously
     * tracked tiles.
     *
     * @param trackAll true will track all tiles added regardless of timestamp. This is used when
     * the UI lifecycle is resumed.
     */
    fun trackDEMTileImpressions(trackAll: Boolean = false)

    /**
     * Method to track the signIn success from the source like Home, Trips, Accounts, Book
     * @param sourceDestinationId - Source Destination Id
     */
    fun trackSignInSuccessWithSourcePageName(sourceDestinationId: Int)
}
