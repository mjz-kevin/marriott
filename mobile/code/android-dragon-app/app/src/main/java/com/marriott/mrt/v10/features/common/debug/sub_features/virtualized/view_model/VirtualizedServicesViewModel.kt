package com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.adapter_items.VirtualServiceActions
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.adapter_items.VirtualServiceCheckboxTileItem
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.adapter_items.VirtualServiceHeaderItem
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model.Services.virtualizableServices
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class VirtualizedServicesViewModel @Inject constructor(
        private val debugRepository: DebugRepository
) : MarriottBaseViewModel<VirtualizedServicesState, VirtualizedServicesEvents>(),
        VirtualServiceActions {

    val onUrlChanged = fun(url: String?) {
        updateState {
            copy(url = url.orEmpty())
        }

        if ((url?.length ?: 0) >= 8) {
            debugRepository.setVirtualizedServicesURL(url)
        }
    }

    val onPortChanged = fun(port: String?) {
        updateState {
            copy(port = port ?: "9010")
        }
        if ((port?.length ?: 0) >= 4) {
            debugRepository.setVirtualizedServicesPort(port!!.toInt())
        }
    }

    init {
        if (debugRepository.isVirtualizedServicesEnabled()) {
            updateState {
                copy(
                        enabled = true,
                        url = debugRepository.getVirtualizedServiceURL().orEmpty(),
                        port = debugRepository.getVirtualizedServicePort()?.toString() ?: "9010"
                )
            }
        } else {
            updateState {
                copy(enabled = false)
            }
        }

        initServiceList()
    }

    override fun buildInitialState() = VirtualizedServicesState()

    /**
     * When Virtual Service Item Clicked add or remove it from the list to be virtualized
     */
    override fun onItemClicked(serviceName: String, isEnabled: Boolean) {
        val services = debugRepository.getPartialVirtualizedServices().orEmpty().toMutableSet()

        if (isEnabled) {
            services.add(serviceName)
        } else {
            services.remove(serviceName)
        }

        debugRepository.setPartialVirtualizedServices(services)
    }

    fun navigateBack() {
        sendEvent(VirtualizedServicesEvents.NavigateBack)
    }

    fun onToggleEnabledChanged(isChecked: Boolean) {
        if (!isChecked) {
            debugRepository.setVirtualizedServicesPort(null)
            debugRepository.setVirtualizedServicesURL(null)
            updateState { copy(enabled = false, url = "", port = "") }
            debugRepository.setVirtualizedServicesPort(null)
            debugRepository.setVirtualizedServicesURL(null)
        } else {
            //defaults
            updateState { copy(enabled = true) }
            //default remove IP addresses
            if (!debugRepository.isVirtualizedServicesEnabled()) {
                onPortChanged("9010")
                onUrlChanged("172.25.15.21")
            }

        }
    }

    /**
     * Toggles partial service virtualization
     *
     * @param isChecked true to turn on virtualization false to turn it off
     */
    fun onToggleSpecificServiceEnabledChanged(isChecked: Boolean) {
        currentState.services.forEach {
            if (it is VirtualServiceCheckboxTileItem) {
                it.setEnabled(isChecked)
            }
        }

        debugRepository.setPartialVirtualizedServicesEnabled(isChecked)

        updateState {
            copy(
                    specificServiceEnabled = isChecked
            )
        }
    }

    private fun initServiceList() {
        val enabledServices = debugRepository.getPartialVirtualizedServices().orEmpty()

        val virtualServiceList = mutableListOf<GenericItem>().apply {
            virtualizableServices.forEach { entry ->
                // add header
                add(VirtualServiceHeaderItem(entry.key))

                // add checkbox for each virtualizable endpoint within the service
                addAll(
                        entry.value.map {
                            VirtualServiceCheckboxTileItem(
                                    isChecked = enabledServices.contains(it),
                                    serviceName = it,
                                    actions = this@VirtualizedServicesViewModel
                            )
                        }
                )
            }
        }

        updateState {
            copy(
                    services = virtualServiceList,
                    specificServiceEnabled = debugRepository.isPartialVirtualizedServicesEnabled()
            )
        }
    }
}
