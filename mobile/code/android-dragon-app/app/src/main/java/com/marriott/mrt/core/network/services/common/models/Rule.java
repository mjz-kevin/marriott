package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.services.products.response.FeeBasis;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vvvsr705 on 3/8/2017.
 */

public class Rule extends GsonObject implements Parcelable {

    public static final String TERMS_AND_CONDITIONS_CODE_VZ = "VZ";
    public static final String TERMS_AND_CONDITIONS_CODE_DE = "DE";
    private static final String TERMS_AND_CONDITIONS_CODE_RF = "RF";
    public static final String TERMS_AND_CONDITIONS_CODE_CF = "CF";
    public static final String TERMS_AND_CONDITIONS_CODE_CP = "CP";

    @SerializedName("type")
    private Type type;

    @SerializedName("descriptions")
    private List<String> descriptions = new ArrayList<>();

    @SerializedName("nonRefundable")
    private boolean nonRefundable;

    @SerializedName("feeBasis")
    private FeeBasis feeBasis;

    @SerializedName("includesTax")
    private boolean includesTax;

    @SerializedName("mustAcceptTermsAndConditions")
    private boolean mMustAcceptTermsAndConditions;

    @SerializedName("dateTime")
    private String dateTime;

    public Rule() {
    }

    private Rule(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        in.readList(descriptions, String.class.getClassLoader());
        nonRefundable = in.readByte() == 1;
        feeBasis = in.readParcelable(FeeBasis.class.getClassLoader());
        includesTax = in.readByte() == 1;
        mMustAcceptTermsAndConditions = in.readByte() == 1;
        dateTime = in.readString();
    }

    public enum TypeCode {
        VZ, DE, RF, OTHER
    }

    public static final Creator<Rule> CREATOR = new Creator<Rule>() {
        @Override
        public Rule createFromParcel(Parcel in) {
            return new Rule(in);
        }

        @Override
        public Rule[] newArray(int size) {
            return new Rule[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeList(descriptions);
        dest.writeByte((byte) (nonRefundable ? 1 : 0));
        dest.writeParcelable(feeBasis, flags);
        dest.writeByte((byte) (includesTax ? 1 : 0));
        dest.writeByte((byte) (mMustAcceptTermsAndConditions ? 1 : 0));
        dest.writeValue(dateTime);
    }

    @Nullable
    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<String> descriptions) {
        this.descriptions = descriptions;
    }

    public boolean isNonRefundable() {
        return nonRefundable;
    }

    public void setNonRefundable(boolean nonRefundable) {
        this.nonRefundable = nonRefundable;
    }

    public boolean isIncludesTax() {
        return includesTax;
    }

    public void setIncludesTax(boolean includesTax) {
        this.includesTax = includesTax;
    }

    public FeeBasis getFeeBasis() {
        return feeBasis;
    }

    public void setFeeBasis(FeeBasis feeBasis) {
        this.feeBasis = feeBasis;
    }

    public Boolean getMustAcceptTermsAndConditions() {
        return mMustAcceptTermsAndConditions;
    }

    public void setMustAcceptTermsAndConditions(boolean mustAcceptTermsAndConditions) {
        mMustAcceptTermsAndConditions = mustAcceptTermsAndConditions;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }
}
