package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import android.content.Context
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.R
import com.marriott.mrt.core.util.toDefaultBaseUrlIfNeeded
import com.marriott.mrt.v10.core.util.ResourceUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopCitiesBuilder @Inject constructor(
        @ApplicationContext private val context: Context
) {
    private var cachedCities: List<TopCityItem>? = null
    fun getTopCities(): List<TopCityItem> {
        if (cachedCities == null) {
            cachedCities = ResourceUtils.readJsonResourceFile(
                    context,
                    R.raw.search_location_input_top_city_list,
                    TopCitiesConfigModel::class.java
            )?.topCities?.map { city ->
                val updatedImageUrl = city.imageUrl?.toDefaultBaseUrlIfNeeded()
                TopCityItem(
                        cityName = city.cityName,
                        imageUrl = updatedImageUrl
                )
            }
        }

        return cachedCities ?: emptyList()
    }
}


data class TopCitiesConfigModel(
        @SerializedName("topCities")
        val topCities: List<TopCityItem>
)

data class TopCityItem(
        @SerializedName("cityName")
        val cityName: String,
        @SerializedName("imageUrl")
        val imageUrl: String?
)