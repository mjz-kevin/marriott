package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class RateAmount extends GsonObject implements Parcelable {

    public static final String CODE_TOTAL_TAXES_PER_QUANTITY = "total-taxes-per-quantity";
    public static final String CODE_GRAND_TOTAL = "grand-total";
    public static final String CODE_AVERAGE_NIGHTLY_RATE_PER_UNIT = "average-nightly-rate-per-unit";
    public static final String CODE_POINTS_PER_UNIT = "points-per-unit";
    public static final String CODE_POINTS_PER_QUANTITY = "points-per-quantity";
    public static final String CODE_FIRST_NIGHT_LOWEST_STAY = "first-night-lowest-stay";
    public static final String CODE_LOWEST_AVERAGE_NIGHT_RATE = "lowest-average-nightly-rate";
    public static final String CODE_DEFAULT_CHARGE = "default-charge";
    public static final String CODE_DEFAULT_SERVICE_CHARGE = "default-service-charge";
    public static final String CODE_POINTS_PLUS_CASH_UPGRADE_PER_UNIT = "points-plus-cash-upgrade-per-unit";
    public static final String CODE_POINTS_PLUS_CASH_UPGRADE_PER_QUANTITY = "points-plus-cash-upgrade-per-quantity";
    public static final String CODE_FIRST_NIGHT_PER_UNIT = "first-night-per-unit";
    public static final String CODE_CERTIFICATE_REDEMPTION_OPTION = "certificate-redemption-option";
    public static final String CODE_CASH_AND_POINTS_PER_UNIT = "cash-and-points-per-unit";
    public static final String CODE_SUBTOTAL_PLUS_MANDATORY_FEES_PER_QUANTITY = "sub-total-plus-mandatory-fees-per-quantity";
    public static final String CODE_TOTAL_MANDATORY_FEES_PER_QUANTITY = "total-mandatory-fees-per-quantity";
    public static final String CODE_SUB_TOTAL_PER_QUANTITY = "sub-total-per-quantity";

    @SerializedName("rateMode")
    private Type rateMode;

    @SerializedName("rateUnit")
    private Type rateUnit;

    @SerializedName("amount")
    private Amount amount;

    @SerializedName("amountPlusMandatoryFees")
    private Amount amountPlusMandatoryFees;

    @SerializedName("mandatoryFees")
    private Amount mandatoryFees;

    @SerializedName("points")
    private Integer points;

    @SerializedName("freeNightsPoints")
    private Integer freeNightsPoints;

    @SerializedName("totalAmount")
    private Amount totalAmount;

    public RateAmount() {
    }

    protected RateAmount(Parcel in) {
        rateMode = in.readParcelable(Type.class.getClassLoader());
        rateUnit = in.readParcelable(Type.class.getClassLoader());
        amount = in.readParcelable(Amount.class.getClassLoader());
        amountPlusMandatoryFees = in.readParcelable(Amount.class.getClassLoader());
        mandatoryFees = in.readParcelable(Amount.class.getClassLoader());
        points = (Integer) in.readValue(Integer.class.getClassLoader());
        freeNightsPoints = (Integer) in.readValue(Integer.class.getClassLoader());
        totalAmount = in.readParcelable(Amount.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(rateMode, flags);
        dest.writeParcelable(rateUnit, flags);
        dest.writeParcelable(amount, flags);
        dest.writeParcelable(amountPlusMandatoryFees, flags);
        dest.writeParcelable(mandatoryFees, flags);
        dest.writeValue(points);
        dest.writeValue(freeNightsPoints);
        dest.writeParcelable(totalAmount, flags);
    }

    public static final Creator<RateAmount> CREATOR = new Creator<RateAmount>() {
        @Override
        public RateAmount createFromParcel(Parcel in) {
            return new RateAmount(in);
        }

        @Override
        public RateAmount[] newArray(int size) {
            return new RateAmount[size];
        }
    };

    public Type getRateMode() {
        return rateMode;
    }

    public Amount getAmount() {
        return amount;
    }

    public Amount getAmountPlusMandatoryFees() {
        return amountPlusMandatoryFees;
    }

    public Amount getMandatoryFees() {
        return mandatoryFees;
    }

    public Integer getPoints() {
        return points;
    }

    public void setAmount(Amount amount) {
        this.amount = amount;
    }

    public Integer getFreeNightsPoints() {
        return freeNightsPoints;
    }

    public Amount getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Amount totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RateAmount)) {
            return false;
        }

        RateAmount that = (RateAmount) o;

        return new EqualsBuilder()
                .append(rateMode, that.rateMode)
                .append(rateUnit, that.rateUnit)
                .append(amount, that.amount)
                .append(amountPlusMandatoryFees, that.amountPlusMandatoryFees)
                .append(mandatoryFees, that.mandatoryFees)
                .append(points, that.points)
                .append(freeNightsPoints, that.freeNightsPoints)
                .append(totalAmount, that.totalAmount)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(rateMode)
                .append(rateUnit)
                .append(amount)
                .append(amountPlusMandatoryFees)
                .append(mandatoryFees)
                .append(points)
                .append(freeNightsPoints)
                .append(totalAmount)
                .toHashCode();
    }
}
