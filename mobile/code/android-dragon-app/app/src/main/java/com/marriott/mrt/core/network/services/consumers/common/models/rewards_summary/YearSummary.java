package com.marriott.mrt.core.network.services.consumers.common.models.rewards_summary;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/25/16.
 */
public class YearSummary extends GsonObject implements Parcelable {

    @SerializedName("year")
    private Integer mYear;

    @SerializedName("totalNights")
    private Integer mTotalNights;

    @SerializedName("stayNights")
    private Integer mStayNights;

    @SerializedName("paidNights")
    private Integer mPaidNights;

    @SerializedName("redemptionNights")
    private Integer mRedemptionNights;

    @SerializedName("nonStayNights")
    private NonStayNights mNonStayNights;

    protected YearSummary(Parcel in) {
        this.mYear = (Integer) in.readValue(Integer.class.getClassLoader());
        this.mTotalNights = (Integer) in.readValue(Integer.class.getClassLoader());
        this.mStayNights = (Integer) in.readValue(Integer.class.getClassLoader());
        this.mPaidNights = (Integer) in.readValue(Integer.class.getClassLoader());
        this.mRedemptionNights = (Integer) in.readValue(Integer.class.getClassLoader());
        this.mNonStayNights = in.readParcelable(NonStayNights.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(mYear);
        dest.writeValue(mTotalNights);
        dest.writeValue(mStayNights);
        dest.writeValue(mPaidNights);
        dest.writeValue(mRedemptionNights);
        dest.writeParcelable(mNonStayNights, flags);
    }

    public static final Creator<YearSummary> CREATOR = new Creator<YearSummary>() {
        @Override
        public YearSummary createFromParcel(Parcel in) {
            return new YearSummary(in);
        }

        @Override
        public YearSummary[] newArray(int size) {
            return new YearSummary[size];
        }
    };

    public Integer getYear() {
        return mYear;
    }

    public Integer getTotalNights() {
        return mTotalNights;
    }

    public Integer getStayNights() {
        return mStayNights;
    }

    public NonStayNights getNonStayNights() {
        return mNonStayNights;
    }

    public Integer getPaidNights() {
        return mPaidNights;
    }

    public Integer getRedemptionNights() {
        return mRedemptionNights;
    }
}
