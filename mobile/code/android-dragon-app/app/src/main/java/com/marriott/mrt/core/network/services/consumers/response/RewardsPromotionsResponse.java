package com.marriott.mrt.core.network.services.consumers.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.consumers.common.models.promotions.Promotion;
import com.marriott.mrt.core.network.services.consumers.common.models.promotions.PromotionsDescriptions;
import com.marriott.mrt.core.network.services.consumers.common.models.promotions.PromotionsMedia;
import com.marriott.mrt.core.network.services.consumers.common.models.promotions.PromotionsOffersDescriptions;
import com.marriott.mrt.core.network.services.consumers.request.RewardsPromotionsRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jidic421 on 10/3/2018.
 */

public class RewardsPromotionsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("promotions")
    private List<Promotion> mPromotionsList = new ArrayList<>();

    @SerializedName("total")
    private Integer total;

    @SerializedName(RewardsPromotionsRequest.INCLUDE_PROMOTIONS_DESCRIPTION)
    private List<PromotionsDescriptions> mPromotionsDescriptionsList = new ArrayList<>();

    @SerializedName(RewardsPromotionsRequest.INCLUDE_PROMOTIONS_MEDIA)
    private List<PromotionsMedia> mPromotionsMediaList = new ArrayList<>();

    @SerializedName(RewardsPromotionsRequest.INCLUDE_PROMOTIONS_OFFERS_DESCRIPTION)
    private List<PromotionsOffersDescriptions> mPromotionsOffersDescriptionsList = new ArrayList<>();

    public RewardsPromotionsResponse() {
    }

    private RewardsPromotionsResponse(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(mPromotionsList, Promotion.class.getClassLoader());
        total = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(mPromotionsDescriptionsList, PromotionsDescriptions.class.getClassLoader());
        in.readList(mPromotionsMediaList, PromotionsMedia.class.getClassLoader());
        in.readList(mPromotionsOffersDescriptionsList, PromotionsOffersDescriptions.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(mPromotionsList);
        dest.writeValue(total);
        dest.writeList(mPromotionsDescriptionsList);
        dest.writeList(mPromotionsMediaList);
        dest.writeList(mPromotionsOffersDescriptionsList);
    }

    public static final Creator<RewardsPromotionsResponse> CREATOR = new Creator<RewardsPromotionsResponse>() {
        @Override
        public RewardsPromotionsResponse createFromParcel(Parcel in) {
            return new RewardsPromotionsResponse(in);
        }

        @Override
        public RewardsPromotionsResponse[] newArray(int size) {
            return new RewardsPromotionsResponse[size];
        }
    };

    @Override
    public IncludeResponse[] getIncludeResponses() {
        List<IncludeResponse> includeResponses = new ArrayList<>();
        if (mPromotionsDescriptionsList != null) {
            includeResponses.addAll(mPromotionsDescriptionsList);
        }
        if (mPromotionsMediaList != null) {
            includeResponses.addAll(mPromotionsMediaList);
        }
        if (mPromotionsOffersDescriptionsList != null) {
            includeResponses.addAll(mPromotionsOffersDescriptionsList);
        }
        return includeResponses.toArray(new IncludeResponse[includeResponses.size()]);
    }

    public List<Promotion> getPromotionsList() {
        return mPromotionsList;
    }

    public List<PromotionsDescriptions> getPromotionsDescriptionsList() {
        return mPromotionsDescriptionsList;
    }

    public List<PromotionsMedia> getPromotionsMediaList() {
        return mPromotionsMediaList;
    }

    public List<PromotionsOffersDescriptions> getPromotionsOffersDescriptionsList() {
        return mPromotionsOffersDescriptionsList;
    }
}
