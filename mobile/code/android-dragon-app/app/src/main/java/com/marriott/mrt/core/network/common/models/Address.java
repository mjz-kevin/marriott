package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.util.DeviceUtils;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/22/16.
 */
public class Address extends GsonObject implements Parcelable {

    private static final String MISSING_ITEM_API_MESSAGE = "please complete";

    @SerializedName("type")
    private Type type;

    @SerializedName("primary")
    private Boolean primary;

    @SerializedName("line1")
    private String line1;

    @SerializedName("line2")
    private String line2;

    @SerializedName("line3")
    private String line3;

    @SerializedName("city")
    private String city;

    @SerializedName("stateProvince")
    private String stateProvince;

    @SerializedName("postalCode")
    private String postalCode;

    @SerializedName("country")
    private Type country;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Address(Parcel in) {
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.primary = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.line1 = in.readString();
        this.line2 = in.readString();
        this.line3 = in.readString();
        this.city = in.readString();
        this.stateProvince = in.readString();
        this.postalCode = in.readString();
        this.country = in.readParcelable(Type.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeValue(primary);
        dest.writeString(line1);
        dest.writeString(line2);
        dest.writeString(line3);
        dest.writeString(city);
        dest.writeString(stateProvince);
        dest.writeString(postalCode);
        dest.writeParcelable(country, flags);
        dest.writeList(links);
    }

    public static final Creator<Address> CREATOR = new Creator<Address>() {
        @Override
        public Address createFromParcel(Parcel in) {
            return new Address(in);
        }

        @Override
        public Address[] newArray(int size) {
            return new Address[size];
        }
    };

    @Nullable
    public Type getType() {
        return type;
    }

    @Nullable
    public Boolean getPrimary() {
        return primary;
    }

    @Nullable
    public String getLine1() {
        // This fun hack is the result of API hard-coding and returning "please complete" in
        // instances where the rewards account does not have a value for address line 1.
        // Since "please complete" text is not localized from API, we are following what iOS
        // is doing by not displaying this text when it's returned from API.
        if (!StringUtils.equalsIgnoreCase(line1, MISSING_ITEM_API_MESSAGE)) {
            return line1;
        }
        return StringConstants.EMPTY_STRING;
    }

    @Nullable
    public String getLine2() {
        if (StringUtils.equalsIgnoreCase(line2, MISSING_ITEM_API_MESSAGE)) {
            return StringConstants.EMPTY_STRING;
        }
        return line2;
    }

    @Nullable
    public String getCity() {
        // This fun hack is the result of API hard-coding and returning "please complete" in
        // instances where the rewards account does not have a value for address line 1.
        // Since "please complete" text is not localized from API, we are following what iOS
        // is doing by not displaying this text when it's returned from API.
        if (!StringUtils.equalsIgnoreCase(city, MISSING_ITEM_API_MESSAGE)) {
            return city;
        }
        return StringConstants.EMPTY_STRING;
    }

    @Nullable
    public String getStateProvince() {
        return stateProvince;
    }

    @Nullable
    public String getPostalCode() {
        return postalCode;
    }

    @Nullable
    public Type getCountry() {
        return country;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        if (StringUtils.isNotEmpty(line1)) {
            stringBuilder.append(line1);
            stringBuilder.append(StringConstants.NEW_LINE_SINGLE);
        }

        if (StringUtils.isNotEmpty(line2)) {
            stringBuilder.append(line2);
            stringBuilder.append(StringConstants.NEW_LINE_SINGLE);
        }

        if (StringUtils.isNotEmpty(line3)) {
            stringBuilder.append(line3);
            stringBuilder.append(StringConstants.NEW_LINE_SINGLE);
        }
        if (StringUtils.isNotEmpty(city)) {
            stringBuilder.append(city);
        }
        if (StringUtils.isNotEmpty(stateProvince)) {
            stringBuilder.append(StringConstants.COMMA_SPACE_STRING);
            stringBuilder.append(stateProvince);
        }
        if (StringUtils.isNotEmpty(postalCode)) {
            stringBuilder.append(StringConstants.COMMA_SPACE_STRING);
            stringBuilder.append(postalCode);
        }
        if (country != null && StringUtils.isNotEmpty(country.getCode()) && (!DeviceUtils.isChineseLocale())) {
            stringBuilder.append(StringConstants.COMMA_SPACE_STRING);
            stringBuilder.append(country.getCode());
            stringBuilder.append(StringConstants.DOT);
        } else {
            stringBuilder.append(StringConstants.DOT);
        }
        return stringBuilder.toString();
    }
}
