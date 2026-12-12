package com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response;

import com.marriott.mrt.v10.features.booking.common.RateTypeCode;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.services.common.models.RateAmount;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 10/31/16.
 */
public class Rates extends GsonObject implements Parcelable {

    public static final Creator<Rates> CREATOR = new Creator<Rates>() {
        @Override
        public Rates createFromParcel(Parcel in) {
            return new Rates(in);
        }

        @Override
        public Rates[] newArray(int size) {
            return new Rates[size];
        }
    };
    @SerializedName("rateCategory")
    private RateCategory rateCategory;
    @SerializedName("status")
    private Type status;
    @SerializedName("startDate")
    private String startDate;
    @SerializedName("endDate")
    private String endDate;
    @SerializedName("lengthOfStay")
    private String lengthOfStay;
    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmounts = new ArrayList<>();

    public Rates() {
    }

    protected Rates(Parcel in) {
        rateCategory = in.readParcelable(RateCategory.class.getClassLoader());
        status = in.readParcelable(Type.class.getClassLoader());
        startDate = in.readString();
        endDate = in.readString();
        lengthOfStay = in.readString();
        in.readList(rateAmounts, RateAmount.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(rateCategory, flags);
        dest.writeParcelable(status, flags);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeString(lengthOfStay);
        dest.writeList(rateAmounts);
    }

    public RateCategory getRateCategory() {
        return rateCategory;
    }

    public void setRateCategory(RateCategory rateCategory) {
        this.rateCategory = rateCategory;
    }

    public Type getStatus() {
        return status;
    }

    public void setStatus(Type status) {
        this.status = status;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getLengthOfStay() {
        return lengthOfStay;
    }

    public List<RateAmount> getRateAmounts() {
        return rateAmounts;
    }

    public void setRateAmounts(List<RateAmount> rateAmounts) {
        this.rateAmounts = rateAmounts;
    }

    public RateAmount getFirstNightPointsRateAmount() {
        if (getRateAmounts() != null) {
            for (RateAmount rateAmount : getRateAmounts()) {
                if (rateAmount != null && rateAmount.getRateMode() != null
                        && StringUtils.equalsIgnoreCase(rateAmount.getRateMode().getCode(),
                        RateAmount.CODE_FIRST_NIGHT_LOWEST_STAY)) {
                    if (rateAmount.getPoints() != null) {
                        return rateAmount;
                    }
                }
            }
        }
        return null;
    }

    public RateAmount getLowestAverageNightlyRateAmount() {
        if (getRateAmounts() != null) {
            for (RateAmount rateAmount : getRateAmounts()) {
                if (rateAmount != null && rateAmount.getRateMode() != null
                        && StringUtils.equalsIgnoreCase(rateAmount.getRateMode().getCode(),
                        RateAmount.CODE_LOWEST_AVERAGE_NIGHT_RATE)) {
                    return rateAmount;
                }
            }
        }
        return null;
    }

    public RateAmount getPointsPerUnit() {
        if (getRateAmounts() != null) {
            for (RateAmount rateAmount : getRateAmounts()) {
                if (rateAmount != null && rateAmount.getRateMode() != null) {
                    if (StringUtils.equalsIgnoreCase(rateAmount.getRateMode().getCode(),
                            RateAmount.CODE_POINTS_PER_UNIT)) {
                        if (rateAmount.getPoints() != null) {
                            return rateAmount;
                        }
                    }
                    // There is an API defect for ERS properties where the "points-per-unit"
                    // rate mdoe is not returned in the response. All consuming channels have
                    // been advised to use "points-plus-cash-upgrade-per-unit" rate mode to get
                    // total points for ERS properties.
                    if (StringUtils.endsWithIgnoreCase(rateAmount.getRateMode().getCode(),
                            RateAmount.CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT)) {
                        if (rateAmount.getPoints() != null) {
                            return rateAmount;
                        }
                    }
                }
            }
        }
        return null;
    }

    public boolean isPointsRate() {
        return StringUtils.equalsIgnoreCase(getRateCategory().getValue(), RateTypeCode.CODE_MRW)
                || StringUtils.equalsIgnoreCase(getRateCategory().getValue(), RateTypeCode.CODE_POINTS)
                || StringUtils.equalsIgnoreCase(getRateCategory().getValue(), RateTypeCode.CODE_POINTS_SAVERS);
    }
}
