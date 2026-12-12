package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Created by abarb345 on 1/23/17.
 */

public class AddOns extends GsonObject implements Parcelable {
    //Room Preferences
    public static final String STATUS_GUARANTEEABLE = "guaranteeable";
    public static final String STATUS_GUARANTEED = "Guaranteed";
    public static final String STATUS_OTHER = "other";
    public static final String ADDON_ID_SPLIT_RESERVATION = "S5";
    public static final String ADDON_CHARGEABLE = "R1";

    private static final String SAVABLE_PREFERENCES_IDS = "K1,Q3,D4";
    private static final String STRING_NA = "NA";

    @SerializedName("id")
    private String id;

    @SerializedName("description")
    private String description;

    @SerializedName("category")
    private Type category;

    @SerializedName("startDate")
    private String startDate;

    @SerializedName("endDate")
    private String endDate;

    @SerializedName("status")
    private Type status;

    @SerializedName("ordinal")
    private String ordinal;

    public AddOns(String id, String description, Type category, String startDate, String endDate, Type status, String numberOfRequestSlots, boolean matchesProfile) {
        this.id = id;
        this.description = description;
        this.category = category;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    protected AddOns(Parcel in) {
        id = in.readString();
        description = in.readString();
        category = in.readParcelable(Type.class.getClassLoader());
        startDate = in.readString();
        endDate = in.readString();
        status = in.readParcelable(Type.class.getClassLoader());
        ordinal = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(description);
        dest.writeParcelable(category, flags);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeParcelable(status, flags);
        dest.writeString(ordinal);
    }

    public static final Creator<AddOns> CREATOR = new Creator<AddOns>() {
        @Override
        public AddOns createFromParcel(Parcel in) {
            return new AddOns(in);
        }

        @Override
        public AddOns[] newArray(int size) {
            return new AddOns[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
    @Nullable
    public Type getCategory() {
        return category;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public Type getStatus() {
        return status;
    }

    public String getOrdinal() {
        return ordinal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        AddOns addOns = (AddOns) o;

        return new EqualsBuilder()
                .append(id, addOns.id)
                .append(description, addOns.description)
                .append(category, addOns.category)
                .append(startDate, addOns.startDate)
                .append(endDate, addOns.endDate)
                .append(status, addOns.status)
                .append(ordinal, addOns.ordinal)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(id)
                .append(description)
                .append(category)
                .append(startDate)
                .append(endDate)
                .append(status)
                .append(ordinal)
                .toHashCode();
    }

    public boolean isAddOnChargeable(){
        return  StringUtils.contains(ADDON_CHARGEABLE, getId());
    }
}
