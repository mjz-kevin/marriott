package com.marriott.mrt.v10.core.map

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.location.MapConfig
import com.marriott.mrt.v10.core.location.MapUtils
import com.marriott.mrt.v10.core.map.MapIntentBuilder.Companion.CHINA_COUNTRY_CODE

/**
 * This class creates the [Intent] objects for Chinese maps.
 *
 * We do support three map applications in China to correctly pin our properties on the map
 * when they are launched from our application. These three maps are
 *  - Baidu Map
 *  - Tencent Map
 *  - AMAP Map
 *
 * Baidu is our preferred mapping service and we are using Baidu map in the app to show property locations
 * in the search result. Chinese version of our Marriott website also using the Baidu as its preferred map
 * surface. Other two applications are popular map applications in China, therefore, we are supporting
 * them to correctly pin our properties if users launch them from our app for navigation purpose.
 *
 *  **BAIDU MAP**  Unlike other map applications,Baidu map uses its own coordinate system called
 *  BDO9LL which requires us to convert the Global standard coordinates (WSG84) ,which Marriott
 *  systems uses for their all properties,to Baidu's standard coordinates in order to correctly
 *  layout the properties on Baidu Map. Baidu SDK has methods to convert the coordinates for us.
 *  We have [BaiduMapIntentBuilder] handles all of the logic for Baidu.
 *
 *
 * **AMAP** AMAP is another most popular map application in China. AMAP is the default map application
 * for Huawei devices.Huawei phone users are the largest user base we have in China.Therefore, it is
 * important for us to correctly lay out our properties on AMAP map. AMAP app has the ability to convert the
 * coordinates by itself so we don't need to write any extra logic. The logic is driven by the query parameter
 * *dev* we need to pass it through URI. Value 0 for dev indicates that no conversion is need and 1 indicates
 * the conversion required. We have covered all of the AMAP logic in [AMAPIntentBuilder].
 *
 *
 * **TENCENT MAP**,  is the third most popular map application in China. We have the documentation
 * and the logic to correctly support Tencent map is written in [TencentMapIntentBuilder].
 *
 * **References:**
 * [Baidu](https://lbsyun.baidu.com/index.php?title=uri/api/android)
 * [AMAP](https://lbs.amap.com/api/amap-mobile/guide/android/navigation)
 * [Tencent](https://lbs.qq.com/webApi/uriV1/uriGuide/uriMobileMarker)
 *
 */
object MapUtilsImpl : MapUtils {

    /**
     * Get map intent for China Baidu maps. Method will return a Baidu
     * intent if app is installed on device otherwise will return a generic
     * map intent.
     *
     *@param mapConfig - an instance of [MapConfig]
     * @return Baidu Intent
     */
    override fun getMapIntent(mapConfig: MapConfig): Intent? {
        val baiduIntent = buildIntentForBaidu(mapConfig = mapConfig)
        val aMapIntent = buildMapIntentForAMAP(mapConfig)
        val tencentMapIntent = buildIntentForTencentMap(mapConfig)
        return when {
            baiduIntent.resolves(mapConfig.context) -> baiduIntent
            aMapIntent.resolves(mapConfig.context) -> aMapIntent
            tencentMapIntent.resolves(mapConfig.context) -> tencentMapIntent
            else -> buildDefaultIntentMap(mapConfig)

        }
    }

    /**
     * Method creates a default Map intent handled by OS
     *
     */
    private fun buildDefaultIntentMap(mapConfig: MapConfig): Intent? {
        val label = listOfNotNull(mapConfig.name.orNull(), mapConfig.address.orNull()).joinToString()
        val context = mapConfig.context
        val anyMapIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(context.getString(mapConfig.geoFormat, mapConfig.lat, mapConfig.long, Uri.encode(label)))
        )
        //Check if the intent can be resolved otherwise return null.
        return if (anyMapIntent.resolveActivity(context.packageManager) != null) {
            anyMapIntent
        } else {
            null
        }
    }

    /**
     * Method creates a intent for Baidu Map
     */
    private fun buildIntentForBaidu(mapConfig: MapConfig): Intent = BaiduMapIntentBuilder {
        latitude = mapConfig.lat
        longitude = mapConfig.long
        name = mapConfig.name
        address = mapConfig.address
        packageName = mapConfig.getPackageName()
        countryCode = mapConfig.countryCode
    }.buildIntent()

    /**
     * Method creates intent for Amap
     */
    private fun buildMapIntentForAMAP(mapConfig: MapConfig): Intent = AMAPIntentBuilder {
        latitude = mapConfig.lat
        longitude = mapConfig.long
        address = mapConfig.address
        name = mapConfig.name
        countryCode = mapConfig.countryCode
        packageName = mapConfig.getPackageName()
    }.buildIntent()

    /**
     * Method creates map intent for Tencent map
     */
    private fun buildIntentForTencentMap(mapConfig: MapConfig) =
            TencentMapIntentBuilder {
                latitude = mapConfig.lat
                longitude = mapConfig.long
                name = mapConfig.name
                packageName = mapConfig.simplePackageName ?: run {
                    mapConfig.context.packageName
                }
                address = mapConfig.address
                countryCode = mapConfig.countryCode
            }.buildIntent()

}

/**
 * Helper method to determine the if the given Intent is supported by the device
 */
fun Intent.resolves(context: Context) = this.resolveActivity(context.packageManager) != null

/**
 * Helper method to retrieve the application's package name in case if [MapConfig.simplePackageName] is null
 */
fun MapConfig.getPackageName(): String {
    return simplePackageName ?: run {
        context.packageName
    }
}

fun String.isCountryCN() = CHINA_COUNTRY_CODE.contentEquals(this, true)
