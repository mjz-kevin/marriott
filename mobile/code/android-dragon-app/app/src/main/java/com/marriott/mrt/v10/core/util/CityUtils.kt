package com.marriott.mrt.v10.core.util

import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.adapter_model.SearchLocationChip
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel
import java.util.UUID

class CityUtils {

    companion object {
        private const val SUFFIX_CITY_CN = "city_zh"
        private const val CHINA = "中国"
        private const val PROVINCE = "省"
        private const val CITY = "市"
        private const val TAIWAN = "台湾"
        private const val TianJin = "天津"
        private const val XuanCheng = "宣城"
        private const val YanTai = "烟台"
        private const val XinZhu = "新竹"
        private const val ZhuBei = "竹北"
        private const val MA_GONG = "马公"
        private const val PENG_HU = "澎湖"
        private const val FENG_XIAN = "奉贤"
        private const val SHANG_HAI = "上海"
        private const val XIANG_GANG = "香港"
        private const val AO_MEN = "澳门"
        private const val GAO_XIONG = "高雄"
        private const val WU_LU_MU_QI = "乌鲁木齐"
        private const val YANTAI_PILOT_FREE_TRADE_ZONE = "烟台自由贸易试验区"
        private const val YAN_TAI_PINYIN = "Yantai"
        private const val PENG_HU_PINYIN = "PengHu"
        private const val SHANG_HAI_PINYIN = "ShangHai"
        private const val XIN_ZHU_PINYIN = "XinZhu"
        private const val XUAN_CHENG_PINYIN = "XuanCheng"
        private const val XIANG_GANG_PINYIN = "XiangGang"
        private const val AO_MEN_PINYIN = "AoMen"
        private const val GAO_XIONG_PINYIN = "GaoXiong"
        private const val WU_LU_MU_QI_PINYIN = "WuLuMuQi"

        const val CHINA_COUNTRY_CODE = "CN"
        const val HONG_KONG_COUNTRY_CODE = "HK"
        const val MACAO_COUNTRY_CODE = "MO"
        const val TAIWAN_COUNTRY_CODE = "TW"

        /**
         * Get the Chinese city name according to the localNames field.
         * for example:
         * 安吉市, 白银, 中国香港，中国澳门，台湾台北, 江苏省南京市, 天津泰达, 天津 change to
         * 安吉,   白银,    香港，   澳门，    台北,      南京,   天津
         * In above Chinese cities, the city character('市'),
         * the string before province characters includes itself("江苏省" or "other province"),
         * the TaiWan string("台湾") and the China string("中国") all need to be replaced with an empty string
         * when the city name is "天津泰达" or "天津"， it needs to be replaced with "天津"
         */
        fun getChinaCityName(localNames: Map<String, String>?) =
                localNames?.getOrDefault(SUFFIX_CITY_CN, "")
                        ?.run {
                            if (contains(TianJin)) return@run TianJin
                            if (contains(ZhuBei)) return@run XinZhu
                            if (contains(XuanCheng)) return@run XuanCheng
                            if (contains(YANTAI_PILOT_FREE_TRADE_ZONE)) return@run YanTai
                            this.replace(CHINA, "")
                                    .replace(TAIWAN, "")
                                    .replace(CITY, "")
                                    .replace(split(PROVINCE).firstOrNull() + PROVINCE, "")
                        }.orEmpty()

        /**
         * Correct Some of the wrong name of city for Chinese.
         */
        fun PreLoadPropertyModel.transformChinaCityProperty(): PreLoadPropertyModel {
            var city = this.city
            val localName = this.localNames
            var nameZh = localName?.getOrDefault(SUFFIX_CITY_CN, city)
            nameZh?.run {
                when {
                    contains(MA_GONG) -> {
                        nameZh = PENG_HU
                        city = PENG_HU_PINYIN
                    }

                    contains(FENG_XIAN) -> {
                        nameZh = SHANG_HAI
                        city = SHANG_HAI_PINYIN
                    }

                    contains(ZhuBei) -> {
                        nameZh = XinZhu
                        city = XIN_ZHU_PINYIN
                    }

                    contains(XuanCheng) -> {
                        nameZh = XuanCheng
                        city = XUAN_CHENG_PINYIN
                    }

                    contains(YanTai) -> {
                        nameZh = YanTai
                        city = YAN_TAI_PINYIN
                    }

                    contains(XinZhu) -> city = XIN_ZHU_PINYIN
                    contains(XIANG_GANG) -> city = XIANG_GANG_PINYIN
                    contains(AO_MEN) -> city = AO_MEN_PINYIN
                    contains(GAO_XIONG) -> city = GAO_XIONG_PINYIN
                    contains(WU_LU_MU_QI) -> city = WU_LU_MU_QI_PINYIN
                }

                nameZh
            }
            (localName as MutableMap).replace(SUFFIX_CITY_CN, nameZh ?: city.orEmpty())
            return this.copy(city = city, localNames = localName)
        }

        /**
         * Returns the Primary Key to be used in the [LocationModel] for the [BookingModel].
         * Used to determine whether or not the [LocationModel] is a China destination.
         */
        fun getChinaDestinationPrimaryKey(cityName: String): String {
            val uuid = UUID.randomUUID() //need to add unique identifier in case user selects same city in a row
            return "${SearchLocationChip.CHINA_CITY_PICK_LIST.name} $cityName $uuid"
        }

        /**
         * Returns true if this [LocationModel] is a China destination.
         */
        fun LocationModel.isChinaDestinationLocationModel(): Boolean =
                this.locationPrimaryKey.contains(SearchLocationChip.CHINA_CITY_PICK_LIST.name)
    }
}
