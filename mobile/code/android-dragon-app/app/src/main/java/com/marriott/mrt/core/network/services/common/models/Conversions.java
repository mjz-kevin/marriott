package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import androidx.annotation.NonNull;

public class Conversions extends GsonObject implements Parcelable {

    @SerializedName("inputs")
    private Stream inputs;

    @SerializedName("outputs")
    private Stream outputs;

    @SerializedName("exchangeRate")
    private Integer exchangeRate;

    @SerializedName("exchangeRateDecimalPoint")
    private Integer exchangeRateDecimalPoint;

    @SerializedName("datestamp")
    private String datestamp;

    protected Conversions(Parcel in) {
        this.inputs = in.readParcelable(Stream.class.getClassLoader());
        this.outputs = in.readParcelable(Stream.class.getClassLoader());
        this.exchangeRate = (Integer) in.readValue(Integer.class.getClassLoader());
        this.exchangeRateDecimalPoint = (Integer) in.readValue(Integer.class.getClassLoader());
        this.datestamp = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(inputs, flags);
        dest.writeParcelable(outputs, flags);
        dest.writeValue(exchangeRate);
        dest.writeValue(exchangeRateDecimalPoint);
        dest.writeString(datestamp);
    }

    public static final Creator<Conversions> CREATOR = new Creator<Conversions>() {
        @Override
        public Conversions createFromParcel(Parcel in) {
            return new Conversions(in);
        }

        @Override
        public Conversions[] newArray(int size) {
            return new Conversions[size];
        }
    };

    public Stream getInputs() {
        return inputs;
    }

    public Stream getOutputs() {
        return outputs;
    }

    public Integer getExchangeRate() {
        return exchangeRate;
    }

    public Integer getExchangeRateDecimalPoint() {
        return exchangeRateDecimalPoint;
    }

    public String getDatestamp() {
        return datestamp;
    }
}
