package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

/**
 * Designation data come from 3 data source:
 * 1. lifetime from user rewards query
 * 2. program partner from program partners query
 * 3. 2 cases:
 *     if QRV enabled, get from user relationship information query
 *     else get from user info query's userRelationships
 */
class DesignationDataWrapper {

    private var lifetime: DesignationData? = null
    private var programPartner: DesignationData? = null
    private var designations: MutableList<DesignationData> = mutableListOf()

    fun updateLifetime(lifetime: DesignationData) {
        this.lifetime = lifetime
    }

    fun updateProgramPartner(programPartner: DesignationData) {
        this.programPartner = programPartner
    }

    fun addDesignationToList(designation: DesignationData) {
        designations.add(designation)
    }

    fun clear() {
        designations.clear()
    }

    fun getList(): List<DesignationData> {
        return buildList {
            lifetime?.let { add(it) }
            programPartner?.let { add(it) }
            addAll(designations)
        }.sortedBy { it.designationPriority.priority }
    }

}
