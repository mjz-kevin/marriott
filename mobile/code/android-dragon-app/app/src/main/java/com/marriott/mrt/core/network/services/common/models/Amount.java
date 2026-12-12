package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.util.IntegerConstants;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import androidx.annotation.NonNull;

import javax.annotation.Nullable;

/**
 * Created by abarb345 on 4/11/16.
 */
public class Amount extends GsonObject implements Parcelable {
    @SerializedName("originCurrency")
    private String originCurrency;

    @SerializedName("originValue")
    private Double originValue;

    @SerializedName("originValueDecimalPoint")
    private Integer originValueDecimalPoint;

    @SerializedName("localeCurrency")
    private String localeCurrency;

    @SerializedName("localeValue")
    private Double localeValue;

    @SerializedName("localeValueDecimalPoint")
    private Integer localeValueDecimalPoint;

    public Amount() {
    }

    protected Amount(Parcel in) {
        this.originCurrency = in.readString();
        this.originValue = (Double) in.readValue(Double.class.getClassLoader());
        this.originValueDecimalPoint = (Integer) in.readValue(Integer.class.getClassLoader());
        this.localeCurrency = in.readString();
        this.localeValue = (Double) in.readValue(Double.class.getClassLoader());
        this.localeValueDecimalPoint = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(originCurrency);
        dest.writeValue(originValue);
        dest.writeValue(originValueDecimalPoint);
        dest.writeString(localeCurrency);
        dest.writeValue(localeValue);
        dest.writeValue(localeValueDecimalPoint);
    }

    public static final Creator<Amount> CREATOR = new Creator<Amount>() {
        @Override
        public Amount createFromParcel(Parcel in) {
            return new Amount(in);
        }

        @Override
        public Amount[] newArray(int size) {
            return new Amount[size];
        }
    };

    @Nullable
    public String getOriginCurrency() {
        return originCurrency;
    }

    public Double getOriginValue() {
        return originValue;
    }

    public Integer getOriginValueDecimalPoint() {
        return originValueDecimalPoint;
    }

    @Nullable
    public String getLocaleCurrency() {
        return localeCurrency;
    }

    public Double getLocaleValue() {
        return localeValue;
    }

    public Integer getLocaleValueDecimalPoint() {
        return localeValueDecimalPoint;
    }

    public String getCurrencyUnitsPerNight(String night) {
        String currencyUnits = StringConstants.EMPTY_STRING;

        if (!StringUtils.isEmpty(originCurrency)) {
            currencyUnits = originCurrency + StringConstants.BACK_SLASH_STRING + night;
        }
        return currencyUnits;
    }

    public void setOriginCurrency(String originCurrency) {
        this.originCurrency = originCurrency;
    }

    public void setOriginValue(Double originValue) {
        this.originValue = originValue;
    }

    public void setOriginValueDecimalPoint(Integer originValueDecimalPoint) {
        this.originValueDecimalPoint = originValueDecimalPoint;
    }

    public void setLocaleCurrency(String localeCurrency) {
        this.localeCurrency = localeCurrency;
    }

    public void setLocaleValue(Double localeValue) {
        this.localeValue = localeValue;
    }

    public void setLocaleValueDecimalPoint(Integer localeValueDecimalPoint) {
        this.localeValueDecimalPoint = localeValueDecimalPoint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Amount)) {
            return false;
        }

        Amount amount = (Amount) o;

        return new EqualsBuilder()
                .append(originCurrency, amount.originCurrency)
                .append(originValue, amount.originValue)
                .append(originValueDecimalPoint, amount.originValueDecimalPoint)
                .append(localeCurrency, amount.localeCurrency)
                .append(localeValue, amount.localeValue)
                .append(localeValueDecimalPoint, amount.localeValueDecimalPoint)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(originCurrency)
                .append(originValue)
                .append(originValueDecimalPoint)
                .append(localeCurrency)
                .append(localeValue)
                .append(localeValueDecimalPoint)
                .toHashCode();
    }
}


