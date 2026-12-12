package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import org.junit.Test

class GPCUtilsTest : MarriottBaseTest() {

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Activities returning correctly`() {
        //given
        val activitiesLookupModel = getMockedGPCLookupList.loadActivitiesOptions(true)

        //then
        activitiesLookupModel isNotEqualTo null
        activitiesLookupModel?.label isEqualTo "Activities_options_list_gpc8"
        activitiesLookupModel?.dataItem?.get(0)?.code isEqualTo "BCH_GPC8"
        activitiesLookupModel?.dataItem?.get(0)?.label isEqualTo "Beach/Water Sports_GPC8"
        activitiesLookupModel?.dataItem?.get(1)?.code isEqualTo "COOK_GPC8"
        activitiesLookupModel?.dataItem?.get(1)?.label isEqualTo "Cooking_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Activities returning correctly`() {
        //given
        val activitiesLookupModel = getMockedGPCLookupList.loadActivitiesOptions(false)

        //then
        activitiesLookupModel isNotEqualTo null
        activitiesLookupModel?.label isEqualTo "Activities_options_list"
        activitiesLookupModel?.dataItem?.get(0)?.code isEqualTo "BCH"
        activitiesLookupModel?.dataItem?.get(0)?.label isEqualTo "Beach/Water Sports"
        activitiesLookupModel?.dataItem?.get(1)?.code isEqualTo "COOK"
        activitiesLookupModel?.dataItem?.get(1)?.label isEqualTo "Cooking"
    }

    @Test
    fun `given GPCLookup list then check GPCLookup object for Hobbies returning correctly`() {
        //given
        val hobbiesLookupModel = getMockedGPCLookupList.loadHobbiesOptions()

        //then
        hobbiesLookupModel isNotEqualTo null
        hobbiesLookupModel?.label isEqualTo "Hobbies_options_list"
        hobbiesLookupModel?.dataItem?.get(0)?.code isEqualTo "BCH"
        hobbiesLookupModel?.dataItem?.get(0)?.label isEqualTo "Beach/Water Sports"
        hobbiesLookupModel?.dataItem?.get(1)?.code isEqualTo "COOK"
        hobbiesLookupModel?.dataItem?.get(1)?.label isEqualTo "Cooking"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Fitness returning correctly`() {
        //given
        val fitnessLookupModel = getMockedGPCLookupList.loadFitnessOptions(true)

        //then
        fitnessLookupModel isNotEqualTo null
        fitnessLookupModel?.label isEqualTo "Fitness_options_list_gpc8"
        fitnessLookupModel?.dataItem?.get(0)?.code isEqualTo "AROBCS_GPC8"
        fitnessLookupModel?.dataItem?.get(0)?.label isEqualTo "Cardio_GPC8"
        fitnessLookupModel?.dataItem?.get(1)?.code isEqualTo "CYCL_GPC8"
        fitnessLookupModel?.dataItem?.get(1)?.label isEqualTo "Cycling_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Fitness returning correctly`() {
        //given
        val fitnessLookupModel = getMockedGPCLookupList.loadFitnessOptions(false)

        //then
        fitnessLookupModel isNotEqualTo null
        fitnessLookupModel?.label isEqualTo "Fitness_options_list"
        fitnessLookupModel?.dataItem?.get(0)?.code isEqualTo "AROBCS"
        fitnessLookupModel?.dataItem?.get(0)?.label isEqualTo "Cardio"
        fitnessLookupModel?.dataItem?.get(1)?.code isEqualTo "CYCL"
        fitnessLookupModel?.dataItem?.get(1)?.label isEqualTo "Cycling"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Spa returning correctly`() {
        //given
        val spaLookupModel = getMockedGPCLookupList.loadSpaOptions(true)

        //then
        spaLookupModel isNotEqualTo null
        spaLookupModel?.label isEqualTo "Spa_interest_options_list_gpc8"
        spaLookupModel?.dataItem?.get(0)?.code isEqualTo "SPA_ENTHU_GPC8"
        spaLookupModel?.dataItem?.get(0)?.label isEqualTo "SPA_Enthusiast_GPC8"
        spaLookupModel?.dataItem?.get(1)?.code isEqualTo "SPA_CASUAL_GPC8"
        spaLookupModel?.dataItem?.get(1)?.label isEqualTo "SPA_Casual_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Spa returning correctly`() {
        //given
        val spaLookupModel = getMockedGPCLookupList.loadSpaOptions(false)

        //then
        spaLookupModel isNotEqualTo null
        spaLookupModel?.label isEqualTo "Spa_interest_options_list"
        spaLookupModel?.dataItem?.get(0)?.code isEqualTo "SPA_ENTHU"
        spaLookupModel?.dataItem?.get(0)?.label isEqualTo "SPA_Enthusiast"
        spaLookupModel?.dataItem?.get(1)?.code isEqualTo "SPA_CASUAL"
        spaLookupModel?.dataItem?.get(1)?.label isEqualTo "SPA_Casual"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Golf returning correctly`() {
        //given
        val golfLookupModel = getMockedGPCLookupList.loadGolfOptions(true)

        //then
        golfLookupModel isNotEqualTo null
        golfLookupModel?.label isEqualTo "Golf_interest_options_list_gpc8"
        golfLookupModel?.dataItem?.get(0)?.code isEqualTo "GOLF_ENTHU_GPC8"
        golfLookupModel?.dataItem?.get(0)?.label isEqualTo "GOLF_Enthusiast_GPC8"
        golfLookupModel?.dataItem?.get(1)?.code isEqualTo "GOLF_CASUAL_GPC8"
        golfLookupModel?.dataItem?.get(1)?.label isEqualTo "GOLF_Casual_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Golf returning correctly`() {
        //given
        val golfLookupModel = getMockedGPCLookupList.loadGolfOptions(false)

        //then
        golfLookupModel isNotEqualTo null
        golfLookupModel?.label isEqualTo "Golf_interest_options_list"
        golfLookupModel?.dataItem?.get(0)?.code isEqualTo "GOLF_ENTHU"
        golfLookupModel?.dataItem?.get(0)?.label isEqualTo "GOLF_Enthusiast"
        golfLookupModel?.dataItem?.get(1)?.code isEqualTo "GOLF_CASUAL"
        golfLookupModel?.dataItem?.get(1)?.label isEqualTo "GOLF_Casual"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Food returning correctly`() {
        //given
        val foodLookupModel = getMockedGPCLookupList.loadFoodOptions(true)

        //then
        foodLookupModel isNotEqualTo null
        foodLookupModel?.label isEqualTo "Food_preferences_options_list_gpc8"
        foodLookupModel?.dataItem?.get(0)?.code isEqualTo "APPTZR_GPC8"
        foodLookupModel?.dataItem?.get(0)?.label isEqualTo "Appetizers_GPC8"
        foodLookupModel?.dataItem?.get(1)?.code isEqualTo "BRKFAST_GPC8"
        foodLookupModel?.dataItem?.get(1)?.label isEqualTo "Breakfast Foods_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Food returning correctly`() {
        //given
        val foodLookupModel = getMockedGPCLookupList.loadFoodOptions(false)

        //then
        foodLookupModel isNotEqualTo null
        foodLookupModel?.label isEqualTo "Food_preferences_options_list"
        foodLookupModel?.dataItem?.get(0)?.code isEqualTo "APPTZR"
        foodLookupModel?.dataItem?.get(0)?.label isEqualTo "Appetizers"
        foodLookupModel?.dataItem?.get(1)?.code isEqualTo "BRKFAST"
        foodLookupModel?.dataItem?.get(1)?.label isEqualTo "Breakfast Foods"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Dietary returning correctly`() {
        //given
        val dietaryLookupModel = getMockedGPCLookupList.loadDietaryOptions(true)

        //then
        dietaryLookupModel isNotEqualTo null
        dietaryLookupModel?.label isEqualTo "Dietary_alert_list_gpc8"
        dietaryLookupModel?.dataItem?.get(0)?.code isEqualTo "AGLUFRE_GPC8"
        dietaryLookupModel?.dataItem?.get(0)?.label isEqualTo "Gluten Free_GPC8"
        dietaryLookupModel?.dataItem?.get(1)?.code isEqualTo "KOSHAL_GPC8"
        dietaryLookupModel?.dataItem?.get(1)?.label isEqualTo "Kosher/Halal_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Dietary returning correctly`() {
        //given
        val dietaryLookupModel = getMockedGPCLookupList.loadDietaryOptions(false)

        //then
        dietaryLookupModel isNotEqualTo null
        dietaryLookupModel?.label isEqualTo "Dietary_alert_list"
        dietaryLookupModel?.dataItem?.get(0)?.code isEqualTo "AGLUFRE"
        dietaryLookupModel?.dataItem?.get(0)?.label isEqualTo "Gluten Free"
        dietaryLookupModel?.dataItem?.get(1)?.code isEqualTo "KOSHAL"
        dietaryLookupModel?.dataItem?.get(1)?.label isEqualTo "Kosher/Halal"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Alcohol returning correctly`() {
        //given
        val alcoholLookupModel = getMockedGPCLookupList.loadAlcoholOptions(true)

        //then
        alcoholLookupModel isNotEqualTo null
        alcoholLookupModel?.label isEqualTo "Bevarage_alcohol_options_list_gpc8"
        alcoholLookupModel?.dataItem?.get(0)?.code isEqualTo "BEER_GPC8"
        alcoholLookupModel?.dataItem?.get(0)?.label isEqualTo "Beer_GPC8"
        alcoholLookupModel?.dataItem?.get(1)?.code isEqualTo "BORBN_GPC8"
        alcoholLookupModel?.dataItem?.get(1)?.label isEqualTo "Bourbon_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Alcohol returning correctly`() {
        //given
        val alcoholLookupModel = getMockedGPCLookupList.loadAlcoholOptions(false)

        //then
        alcoholLookupModel isNotEqualTo null
        alcoholLookupModel?.label isEqualTo "Bevarage_alcohol_options_list"
        alcoholLookupModel?.dataItem?.get(0)?.code isEqualTo "BEER"
        alcoholLookupModel?.dataItem?.get(0)?.label isEqualTo "Beer"
        alcoholLookupModel?.dataItem?.get(1)?.code isEqualTo "BORBN"
        alcoholLookupModel?.dataItem?.get(1)?.label isEqualTo "Bourbon"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {true} then check GPCLookup object for Non-Alcohol returning correctly`() {
        //given
        val nonAlcoholLookupModel = getMockedGPCLookupList.loadNonAlcoholOptions(true)

        //then
        nonAlcoholLookupModel isNotEqualTo null
        nonAlcoholLookupModel?.label isEqualTo "Beverage_non_alcohol_list_gpc8"
        nonAlcoholLookupModel?.dataItem?.get(0)?.code isEqualTo "COFDECAF_GPC8"
        nonAlcoholLookupModel?.dataItem?.get(0)?.label isEqualTo "Coffee - Decaf_GPC8"
        nonAlcoholLookupModel?.dataItem?.get(1)?.code isEqualTo "COFFEE_GPC8"
        nonAlcoholLookupModel?.dataItem?.get(1)?.label isEqualTo "Coffee - Regular_GPC8"
    }

    @Test
    fun `given GPCLookup list when isGPC8FFEnabled = {false} then check GPCLookup object for Non-Alcohol returning correctly`() {
        //given
        val nonAlcoholLookupModel = getMockedGPCLookupList.loadNonAlcoholOptions(false)

        //then
        nonAlcoholLookupModel isNotEqualTo null
        nonAlcoholLookupModel?.label isEqualTo "Beverage_non_alcohol_list"
        nonAlcoholLookupModel?.dataItem?.get(0)?.code isEqualTo "COFDECAF"
        nonAlcoholLookupModel?.dataItem?.get(0)?.label isEqualTo "Coffee - Decaf"
        nonAlcoholLookupModel?.dataItem?.get(1)?.code isEqualTo "COFFEE"
        nonAlcoholLookupModel?.dataItem?.get(1)?.label isEqualTo "Coffee - Regular"
    }

    @Test
    fun `given GPCLookup list then check GPCLookup object for Folio returning correctly`() {
        //given
        val folioLookupModel = getMockedGPCLookupList.loadFolioOptions()

        //then
        folioLookupModel isNotEqualTo null
        folioLookupModel?.label isEqualTo "Folio_options_list"
        folioLookupModel?.dataItem?.get(0)?.code isEqualTo "FOLIO"
        folioLookupModel?.dataItem?.get(0)?.label isEqualTo "Folio"
    }

    private val getMockedGPCLookupList: List<GPCLookupsModel>
        get() = listOf(
                buildGPCLookupsModel(
                        label = "Spa_interest_options_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("SPA_ENTHU_GPC8", "SPA_Enthusiast_GPC8"),
                                buildGPCLookupDataItem("SPA_CASUAL_GPC8", "SPA_Casual_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Spa_interest_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("SPA_ENTHU", "SPA_Enthusiast"),
                                buildGPCLookupDataItem("SPA_CASUAL", "SPA_Casual"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Golf_interest_options_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("GOLF_ENTHU_GPC8", "GOLF_Enthusiast_GPC8"),
                                buildGPCLookupDataItem("GOLF_CASUAL_GPC8", "GOLF_Casual_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Golf_interest_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("GOLF_ENTHU", "GOLF_Enthusiast"),
                                buildGPCLookupDataItem("GOLF_CASUAL", "GOLF_Casual"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Activities_options_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("BCH_GPC8", "Beach/Water Sports_GPC8"),
                                buildGPCLookupDataItem("COOK_GPC8", "Cooking_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Activities_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("BCH", "Beach/Water Sports"),
                                buildGPCLookupDataItem("COOK", "Cooking"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Hobbies_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("BCH", "Beach/Water Sports"),
                                buildGPCLookupDataItem("COOK", "Cooking"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Fitness_options_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("AROBCS_GPC8", "Cardio_GPC8"),
                                buildGPCLookupDataItem("CYCL_GPC8", "Cycling_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Fitness_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("AROBCS", "Cardio"),
                                buildGPCLookupDataItem("CYCL", "Cycling"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Food_preferences_options_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("APPTZR_GPC8", "Appetizers_GPC8"),
                                buildGPCLookupDataItem("BRKFAST_GPC8", "Breakfast Foods_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Food_preferences_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("APPTZR", "Appetizers"),
                                buildGPCLookupDataItem("BRKFAST", "Breakfast Foods"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Dietary_alert_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("AGLUFRE_GPC8", "Gluten Free_GPC8"),
                                buildGPCLookupDataItem("KOSHAL_GPC8", "Kosher/Halal_GPC8"),
                                buildGPCLookupDataItem("LOWFAT_GPC8", "Low Fat_GPC8")
                        )
                ),
                buildGPCLookupsModel(
                        label = "Dietary_alert_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("AGLUFRE", "Gluten Free"),
                                buildGPCLookupDataItem("KOSHAL", "Kosher/Halal"),
                                buildGPCLookupDataItem("LOWFAT", "Low Fat")
                        )
                ),
                buildGPCLookupsModel(
                        label = "Beverage_non_alcohol_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("COFDECAF_GPC8", "Coffee - Decaf_GPC8"),
                                buildGPCLookupDataItem("COFFEE_GPC8", "Coffee - Regular_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Beverage_non_alcohol_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("COFDECAF", "Coffee - Decaf"),
                                buildGPCLookupDataItem("COFFEE", "Coffee - Regular"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Bevarage_alcohol_options_list_gpc8",
                        dataItem = listOf(
                                buildGPCLookupDataItem("BEER_GPC8", "Beer_GPC8"),
                                buildGPCLookupDataItem("BORBN_GPC8", "Bourbon_GPC8"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Bevarage_alcohol_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("BEER", "Beer"),
                                buildGPCLookupDataItem("BORBN", "Bourbon"),
                        )
                ),
                buildGPCLookupsModel(
                        label = "Folio_options_list",
                        dataItem = listOf(
                                buildGPCLookupDataItem("FOLIO", "Folio"),
                        )
                ),
        )

    private fun buildGPCLookupsModel(label: String, dataItem: List<DataItems>) =
            defaultData<GPCLookupsModel>().copy(
                    label = label,
                    dataItem = dataItem
            )

    private fun buildGPCLookupDataItem(code: String = "", label: String = "") =
            defaultData<DataItems>().copy(
                    code = code,
                    label = label
            )
}
