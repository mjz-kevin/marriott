package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base

import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.repositories.gpc_lookups.GPCLookupsLabelTypes

const val USER_FEATURE_HOBBIES_CODE = "interests-and-hobbies-lov"
const val USER_FEATURE_FOOD_CODE = "food-lov"
const val USER_FEATURE_BEVERAGE_ALCOHOLIC_CODE = "beverage-alcoholic-lov"
const val USER_FEATURE_BEVERAGE_NON_ALCOHOLIC_CODE = "beverage-non-alcoholic-lov"
const val USER_FEATURE_GOLF_CODE = "golf-lov"
const val USER_FEATURE_FITNESS_CODE = "fitness-lov"
const val USER_FEATURE_SPA_CODE = "spa-lov"
const val USER_FEATURE_DIETARY_CODE = "alerts"
const val FEATURE_BILLING_PREFERENCE_CODE = "billing-preference"

/**
 * Returns the GPC activities. If [isGPC8FFEnabled] is true, returns the
 * GPC activities related to GPC8. Else, returns the classic GPC activities.
 * Throws [NoSuchElementException] if no activities are found.
 *
 * @param isGPC8FFEnabled if true, returns activities under GPC8. Else, returns classic activities.
 * @return the GPC activities
 */
fun List<GPCLookupsModel>.loadActivitiesOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.ACTIVITIES_OPTIONS_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.ACTIVITIES_OPTIONS_TYPES
        }
    }
}

/**
 * Returns the GPC hobbies.
 * Throws [NoSuchElementException] if no hobbies are found.
 *
 * @return the GPC hobbies
 */
fun List<GPCLookupsModel>.loadHobbiesOptions(): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == GPCLookupsLabelTypes.HOBBIES_OPTIONS_TYPES
    }
}

/**
 * Returns the GPC fitness options. If [isGPC8FFEnabled] is true, returns the
 * GPC fitness options related to GPC8. Else, returns the classic GPC fitness options.
 * Throws [NoSuchElementException] if no fitness options are found.
 *
 * @param isGPC8FFEnabled if true, returns fitness options under GPC8.
 * Else, returns classic fitness options.
 *
 * @return the GPC fitness options
 */
fun List<GPCLookupsModel>.loadFitnessOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.FITNESS_OPTIONS_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.FITNESS_OPTIONS_TYPES
        }
    }
}

/**
 * Returns the GPC spa options. If [isGPC8FFEnabled] is true, returns the
 * GPC spa options related to GPC8. Else, returns the classic GPC spa options.
 * Throws [NoSuchElementException] if no spa options are found.
 *
 * @param isGPC8FFEnabled if true, returns spa options under GPC8.
 * Else, returns classic spa options.
 *
 * @return the GPC spa options
 */
fun List<GPCLookupsModel>.loadSpaOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.SPA_INTEREST_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.SPA_INTEREST_TYPES
        }
    }
}

/**
 * Returns the GPC golf options. If [isGPC8FFEnabled] is true, returns the
 * GPC golf options related to GPC8. Else, returns the classic GPC golf options.
 * Throws [NoSuchElementException] if no golf options are found.
 *
 * @param isGPC8FFEnabled if true, returns golf options under GPC8.
 * Else, returns classic golf options.
 *
 * @return the GPC golf options
 */
fun List<GPCLookupsModel>.loadGolfOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.GOLF_INTEREST_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.GOLF_INTEREST_TYPES
        }
    }
}

/**
 * Returns the GPC food options. If [isGPC8FFEnabled] is true, returns the
 * GPC food options related to GPC8. Else, returns the classic GPC food options.
 * Throws [NoSuchElementException] if no food options are found.
 *
 * @param isGPC8FFEnabled if true, returns food options under GPC8.
 * Else, returns classic food options.
 *
 * @return the GPC food options
 */
fun List<GPCLookupsModel>.loadFoodOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.FOOD_OPTIONS_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.FOOD_OPTIONS_TYPES
        }
    }
}

/**
 * Returns the GPC dietary options. If [isGPC8FFEnabled] is true, returns the
 * GPC dietary options related to GPC8. Else, returns the classic GPC dietary options.
 * Throws [NoSuchElementException] if no dietary options are found.
 *
 * @param isGPC8FFEnabled if true, returns dietary options under GPC8.
 * Else, returns classic dietary options.
 *
 * @return the GPC dietary options
 */
fun List<GPCLookupsModel>.loadDietaryOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.DIETARY_ALERT_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.DIETARY_ALERT_TYPES
        }
    }
}

/**
 * Returns the GPC alcohol options. If [isGPC8FFEnabled] is true, returns the
 * GPC alcohol options related to GPC8. Else, returns the classic GPC alcohol options.
 * Throws [NoSuchElementException] if no alcohol options are found.
 *
 * @param isGPC8FFEnabled if true, returns alcohol options under GPC8.
 * Else, returns classic alcohol options
 *
 * @return the GPC alcohol options
 */
fun List<GPCLookupsModel>.loadAlcoholOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.BEVERAGE_ALCOHOL_OPTIONS_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.BEVERAGE_ALCOHOL_OPTIONS_TYPES
        }
    }
}

/**
 * Returns the GPC non-alcohol options. If [isGPC8FFEnabled] is true, returns the
 * GPC non-alcohol options related to GPC8. Else, returns the classic GPC non-alcohol options.
 * Throws [NoSuchElementException] if no non-alcohol options are found.
 *
 * @param isGPC8FFEnabled if true, returns non-alcohol options under GPC8.
 * Else, returns classic non-alcohol options.
 *
 * @return the GPC non-alcohol options
 */
fun List<GPCLookupsModel>.loadNonAlcoholOptions(isGPC8FFEnabled: Boolean): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == if (isGPC8FFEnabled) {
            GPCLookupsLabelTypes.BEVERAGE_NON_ALCOHOL_TYPES_GPC8
        } else {
            GPCLookupsLabelTypes.BEVERAGE_NON_ALCOHOL_TYPES
        }
    }
}

/**
 * Returns the GPC folio options.
 * Throws [NoSuchElementException] if no folio options are found.
 *
 * @return the GPC folio options
 */
fun List<GPCLookupsModel>.loadFolioOptions(): GPCLookupsModel? {
    return this.firstOrNull {
        it.label == GPCLookupsLabelTypes.FOLIO_GPC_TYPES
    }
}
