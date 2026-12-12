package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.services.common.models.RateAmount;

import java.util.ArrayList;
import java.util.List;

public class RateDetails extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("ratePlanType")
    private Type ratePlanType;

    @SerializedName("startDate")
    private String startDate;

    @SerializedName("certificateNumber")
    private String certificateNumber;

    @SerializedName("isFreeNight")
    private boolean isFreeNight;

    @SerializedName("marketCode")
    private String marketCode;

    @SerializedName("fnaTopOffPoints")
    private Integer fnaTopOffPoints;

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmountsList = new ArrayList<>();

    public RateDetails() {
    }

    private RateDetails(Parcel in) {
        id = in.readString();
        ratePlanType = in.readParcelable(Type.class.getClassLoader());
        startDate = in.readString();
        certificateNumber = in.readString();
        isFreeNight = in.readInt() == 1;
        marketCode = in.readString();
        if (in.readByte() == 0) {
            fnaTopOffPoints = null;
        } else {
            fnaTopOffPoints = in.readInt();
        }
        in.readList(rateAmountsList, RateAmount.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeParcelable(ratePlanType, flags);
        dest.writeString(startDate);
        dest.writeString(certificateNumber);
        dest.writeInt(isFreeNight ? 1 : 0);
        dest.writeString(marketCode);
        dest.writeInt(fnaTopOffPoints);
        dest.writeList(rateAmountsList);
    }

    public static final Creator<RateDetails> CREATOR = new Creator<RateDetails>() {
        @Override
        public RateDetails createFromParcel(Parcel in) {
            return new RateDetails(in);
        }

        @Override
        public RateDetails[] newArray(int size) {
            return new RateDetails[size];
        }
    };

    public String getId() {
        return id;
    }

    public Type getRatePlanType() {
        return ratePlanType;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public String getMarketCode() {
        return marketCode;
    }

    public boolean getFreeNight() {
        return isFreeNight;
    }

    public List<RateAmount> getRateAmountsList() {
        return rateAmountsList;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setRatePlanType(Type ratePlanType) {
        this.ratePlanType = ratePlanType;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setCertificateNumber(String certificateNumber) {
        this.certificateNumber = certificateNumber;
    }

    public void setFreeNight(boolean freeNight) {
        isFreeNight = freeNight;
    }

    public boolean isFreeNight() {
        return isFreeNight;
    }

    public void setMarketCode(String marketCode) {
        this.marketCode = marketCode;
    }

    public Integer getFnaTopOffPoints() {
        return fnaTopOffPoints;
    }

    public void setFnaTopOffPoints(Integer fnaTopOffPoints) {
        this.fnaTopOffPoints = fnaTopOffPoints;
    }

    public void setRateAmountsList(List<RateAmount> rateAmountsList) {
        this.rateAmountsList = rateAmountsList;
    }
}
