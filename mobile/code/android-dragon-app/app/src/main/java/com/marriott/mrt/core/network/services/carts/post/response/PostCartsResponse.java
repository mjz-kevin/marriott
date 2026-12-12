package com.marriott.mrt.core.network.services.carts.post.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.Link;
import com.marriott.mrt.core.network.services.common.models.RateAmount;

import java.util.ArrayList;
import java.util.List;

public class PostCartsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("links")
    private List<Link> links = new ArrayList<>();

    @SerializedName("rateAmounts")
    private List<RateAmount> rateAmountsList = new ArrayList<>();

    @SerializedName("items")
    private List<Items> itemsList = new ArrayList<>();

    @SerializedName("carts.matching-certificates")
    private List<MatchingCertificate> matchingCertificates = new ArrayList<>();

    @SerializedName("warnings")
    private List<Warning> warnings = new ArrayList<>();

    public PostCartsResponse() {
    }

    protected PostCartsResponse(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        in.readList(links, Link.class.getClassLoader());
        in.readList(rateAmountsList, RateAmount.class.getClassLoader());
        in.readList(itemsList, Items.class.getClassLoader());
        in.readList(warnings, Warning.class.getClassLoader());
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
        dest.writeList(links);
        dest.writeList(rateAmountsList);
        dest.writeList(itemsList);
        dest.writeList(warnings);
    }

    public static final Creator<PostCartsResponse> CREATOR = new Creator<PostCartsResponse>() {
        @Override
        public PostCartsResponse createFromParcel(Parcel in) {
            return new PostCartsResponse(in);
        }

        @Override
        public PostCartsResponse[] newArray(int size) {
            return new PostCartsResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<Link> getLinks() {
        return links;
    }

    public List<RateAmount> getRateAmountsList() {
        return rateAmountsList;
    }

    public List<Items> getItemsList() {
        return itemsList;
    }

    public List<MatchingCertificate> getMatchingCertificates() {
        return matchingCertificates;
    }

    public List<Warning> getWarnings() {
        return warnings;
    }

    public void setId(String id) {
        this.id = id;
    }
}
