package com.marriott.mrt.core.persistence.offline_property_mgmt.model;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.util.CollectionUtils;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Created by anall271 on 6/7/17.
 */

public class PropertyInfo extends GsonObject implements Parcelable {

    public static final String KEY_IMAGE_SIZE_WIDTH = "w";
    public static final String KEY_IMAGE_SIZE_HEIGHT = "h";
    public static final String KEY_IMAGE_FP_X = "x";
    public static final String KEY_IMAGE_FP_Y = "y";
    private static final String SUFFIX_NAME_LOCALE = "name_";
    private static final String SUFFIX_CITY_LOCALE = "city_";

    @SerializedName("city")
    private String city;

    @SerializedName("timeZone")
    private String timeZone;

    @SerializedName("openDate")
    private String openDate;

    @SerializedName("lat")
    private String latitude;

    @SerializedName("long")
    private String longitude;

    @SerializedName("cat")
    private String category;

    @SerializedName("localNames")
    private Map<String, String> localNames = new HashMap<>();

    @SerializedName("brand")
    private String brand;

    @SerializedName("imageColor")
    private String imageColor;

    @SerializedName("imageFP")
    private Map<String, String> imageFP;

    @SerializedName("region")
    private String region;

    @SerializedName("countryCode")
    private String countryCode;

    @SerializedName("name")
    private String name;

    @SerializedName("phone")
    private List<String> phones = new ArrayList<>();

    @SerializedName("imageURL")
    private String imageURL;

    @SerializedName("imageSize")
    private Map<String, String> imageSize = new HashMap<>();

    @SerializedName("primaryImageURL")
    private String primaryImageURL;

    @SerializedName("flags")
    private Long amenitiesFlags;

    @SerializedName("maxInRooms")
    private Integer maxInRooms;

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeString(city);
        parcel.writeString(timeZone);
        parcel.writeString(openDate);
        parcel.writeString(latitude);
        parcel.writeString(longitude);
        parcel.writeString(category);
        parcel.writeString(brand);
        parcel.writeString(imageColor);
        parcel.writeString(region);
        parcel.writeString(countryCode);
        parcel.writeString(name);
        parcel.writeString(imageURL);
        parcel.writeList(phones);
        parcel.writeBundle(CollectionUtils.mapToBundleString(localNames));
        parcel.writeBundle(CollectionUtils.mapToBundleString(imageFP));
        parcel.writeBundle(CollectionUtils.mapToBundleString(imageSize));
        parcel.writeValue(amenitiesFlags);
    }

    public static final Creator<PropertyInfo> CREATOR = new Creator<PropertyInfo>() {
        @Override
        public PropertyInfo createFromParcel(Parcel in) {
            return new PropertyInfo(in);
        }

        @Override
        public PropertyInfo[] newArray(int size) {
            return new PropertyInfo[size];
        }
    };

    public PropertyInfo() {
    }

    private PropertyInfo(Parcel in) {
        city = in.readString();
        timeZone = in.readString();
        openDate = in.readString();
        latitude = in.readString();
        longitude = in.readString();
        category = in.readString();
        brand = in.readString();
        imageColor = in.readString();
        region = in.readString();
        countryCode = in.readString();
        name = in.readString();
        imageURL = in.readString();
        phones = in.readArrayList(String.class.getClassLoader());
        localNames = CollectionUtils
                .mapFromBundleString(in.readBundle(Bundle.class.getClassLoader()));
        imageFP = CollectionUtils
                .mapFromBundleString(in.readBundle(Bundle.class.getClassLoader()));
        imageSize = CollectionUtils
                .mapFromBundleString(in.readBundle(Bundle.class.getClassLoader()));
        amenitiesFlags = (Long) in.readValue(Long.class.getClassLoader());
    }

    public String getCity() {
        return city;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public String getOpenDate() {
        return openDate;
    }

    public String getLatitude() {
        return latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public String getCategory() {
        return category;
    }

    public Map<String, String> getLocalNames() {
        return localNames;
    }

    public String getBrand() {
        return brand;
    }

    public String getImageColor() {
        return imageColor;
    }

    public Map<String, String> getImageFP() {
        return imageFP;
    }

    public String getRegion() {
        return region;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getName() {
        return name;
    }

    public List<String> getPhones() {
        return phones;
    }

    public String getImageUrl() {
        return imageURL;
    }

    public Map<String, String> getImageSize() {
        return imageSize;
    }

    public String getPrimaryImageURL() {
        return primaryImageURL;
    }

    public Long getAmenitiesFlagsLong() {
        return amenitiesFlags;
    }

    public Integer getAmenitiesFlags() {
        try {
            return Math.toIntExact(amenitiesFlags);
        } catch (Exception e) {
            return 0;
        }
    }

    public Integer getMaxInRooms() {
        return maxInRooms;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public void setOpenDate(String openDate) {
        this.openDate = openDate;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setLocalNames(Map<String, String> localNames) {
        this.localNames = localNames;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setImageColor(String imageColor) {
        this.imageColor = imageColor;
    }

    public void setImageFP(Map<String, String> imageFP) {
        this.imageFP = imageFP;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public void setImageSize(Map<String, String> imageSize) {
        this.imageSize = imageSize;
    }

    public String getNameLocalized() {
        String propertyName = null;

        final String currentLocale = Locale.getDefault().getLanguage();
        if (localNames != null) {
            propertyName = localNames.get(SUFFIX_NAME_LOCALE + currentLocale);
        }

        if (StringUtils.isEmpty(propertyName)) {
            // no localized name found - use default
            propertyName = name;
        }

        return propertyName;
    }

    public String getCityLocalized() {
        String cityName = null;

        final String currentLocale = Locale.getDefault().getLanguage();
        if (localNames != null) {
            cityName = localNames.get(SUFFIX_CITY_LOCALE + currentLocale);
        }

        if (StringUtils.isEmpty(cityName)) {
            // no localized name found - use default
            cityName = name;
        }

        return cityName;
    }
}
