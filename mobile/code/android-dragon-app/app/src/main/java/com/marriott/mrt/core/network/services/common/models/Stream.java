package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.products.response.CategoryTypes;

import androidx.annotation.NonNull;

public class Stream extends GsonObject implements Parcelable {

    @SerializedName("currency")
    private CategoryTypes currency;

    @SerializedName("value")
    private Double value;

    @SerializedName("valueDecimalPoint")
    private Integer valueDecimalPoint;

    public Stream() {
    }

    protected Stream(Parcel in) {
        this.currency = in.readParcelable(CategoryTypes.class.getClassLoader());
        this.value = (Double) in.readValue(Double.class.getClassLoader());
        this.valueDecimalPoint = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(currency, flags);
        dest.writeValue(value);
        dest.writeValue(valueDecimalPoint);
    }

    public static final Creator<Stream> CREATOR = new Creator<Stream>() {
        @Override
        public Stream createFromParcel(Parcel in) {
            return new Stream(in);
        }

        @Override
        public Stream[] newArray(int size) {
            return new Stream[size];
        }
    };

    public CategoryTypes getCurrency() {
        return currency;
    }

    public Double getValue() {
        return value;
    }

    public Integer getValueDecimalPoint() {
        return valueDecimalPoint;
    }
}
