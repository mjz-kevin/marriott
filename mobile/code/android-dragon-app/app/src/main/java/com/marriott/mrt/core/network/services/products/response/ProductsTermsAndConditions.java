package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.common.models.RewardBenefit;
import com.marriott.mrt.core.network.services.common.models.Rule;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 2/7/17.
 */

public class ProductsTermsAndConditions extends IncludeResponse {

    @SerializedName("mustAcceptTermsAndConditions")
    private boolean mustAcceptTermsAndConditions;

    @SerializedName("verificationRequired")
    private boolean verificationRequired;

    @SerializedName("rules")
    private List<Rule> rulesList = new ArrayList<>();

    @SerializedName("rewardBenefit")
    private RewardBenefit rewardBenefit;

    public ProductsTermsAndConditions() {
    }

    private ProductsTermsAndConditions(Parcel in) {
        super(in);
        mustAcceptTermsAndConditions = in.readInt() == 1;
        verificationRequired = in.readInt() == 1;
        in.readList(rulesList, Rules.class.getClassLoader());
        in.readParcelable(RewardBenefit.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeInt(mustAcceptTermsAndConditions ? 1 : 0);
        dest.writeInt(verificationRequired ? 1 : 0);
        dest.writeList(rulesList);
        dest.writeParcelable(rewardBenefit, flags);
    }

    public static final Creator<ProductsTermsAndConditions> CREATOR =
            new Creator<ProductsTermsAndConditions>() {
                @Override
                public ProductsTermsAndConditions createFromParcel(Parcel in) {
                    return new ProductsTermsAndConditions(in);
                }

                @Override
                public ProductsTermsAndConditions[] newArray(int size) {
                    return new ProductsTermsAndConditions[size];
                }
            };

    public boolean isMustAcceptTermsAndConditions() {
        return mustAcceptTermsAndConditions;
    }

    public boolean isVerificationRequired() {
        return verificationRequired;
    }

    public List<Rule> getRulesList() {
        return rulesList;
    }

    public RewardBenefit getRewardBenefit() {
        return rewardBenefit;
    }

    public void setMustAcceptTermsAndConditions(boolean mustAcceptTermsAndConditions) {
        this.mustAcceptTermsAndConditions = mustAcceptTermsAndConditions;
    }

    public void setRulesList(List<Rule> rulesList) {
        this.rulesList = rulesList;
    }

    public void setRewardBenefit(RewardBenefit rewardBenefit) {
        this.rewardBenefit = rewardBenefit;
    }
}
