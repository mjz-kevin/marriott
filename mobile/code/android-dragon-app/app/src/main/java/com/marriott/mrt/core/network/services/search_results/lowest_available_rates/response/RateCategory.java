package com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class RateCategory extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("value")
    private String value;

    public RateCategory() {
    }

    private RateCategory(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        value = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeString(value);
    }

    public static final Creator<RateCategory> CREATOR = new Creator<RateCategory>() {
        @Override
        public RateCategory createFromParcel(Parcel in) {
            return new RateCategory(in);
        }

        @Override
        public RateCategory[] newArray(int size) {
            return new RateCategory[size];
        }
    };

    public Type getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RateCategory)) {
            return false;
        }

        RateCategory that = (RateCategory) o;

        return new EqualsBuilder()
                .append(type, that.type)
                .append(value, that.value)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(type)
                .append(value)
                .toHashCode();
    }
}
