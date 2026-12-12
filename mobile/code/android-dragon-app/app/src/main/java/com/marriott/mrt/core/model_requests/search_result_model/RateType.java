package com.marriott.mrt.core.model_requests.search_result_model;

import android.os.Parcel;
import android.os.Parcelable;

import com.marriott.mrt.core.network.GsonObject;

public class RateType extends GsonObject implements Parcelable {

    private String mRateTypeName;
    private String mRateTypeCode;

    public RateType() {
    }

    public RateType(String rateTypeName, String rateTypeCode) {
        mRateTypeName = rateTypeName;
        mRateTypeCode = rateTypeCode;
    }

    protected RateType(Parcel in) {
        mRateTypeName = in.readString();
        mRateTypeCode = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mRateTypeName);
        dest.writeString(mRateTypeCode);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<RateType> CREATOR = new Creator<RateType>() {
        @Override
        public RateType createFromParcel(Parcel in) {
            return new RateType(in);
        }

        @Override
        public RateType[] newArray(int size) {
            return new RateType[size];
        }
    };

    public String getRateTypeName() {
        return mRateTypeName;
    }

    public void setRateTypeName(String rateTypeName) {
        mRateTypeName = rateTypeName;
    }

    public String getRateTypeCode() {
        return mRateTypeCode;
    }

    public void setRateTypeCode(String rateTypeCode) {
        mRateTypeCode = rateTypeCode;
    }
}
