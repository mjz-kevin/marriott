package com.marriott.mrt.core.network.services.rate_types.common.models.rate_collections.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

/**
 * Created by sms574 on 29/05/18.
 */

public class RateCollectionsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("clusterCode")
    private String clusterCode;

    @SerializedName("setNumber")
    private String setNumber;

    @SerializedName("iidCode")
    private String iidCode;

    @SerializedName("promoCode")
    private String promoCode;

    @SerializedName("clusterCodeDescription")
    private String clusterCodeDescription;

    @SerializedName("setNumberDescription")
    private String setNumberDescription;

    @SerializedName("iidDescription")
    private String iidDescription;

    @SerializedName("promoCodeDescription")
    private String promoCodeDescription;

    @SerializedName("primary")
    private String primary;

    public RateCollectionsResponse() {
    }

    private RateCollectionsResponse(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        clusterCode = in.readString();
        setNumber = in.readString();
        iidCode = in.readString();
        promoCode = in.readString();
        clusterCodeDescription = in.readString();
        setNumberDescription = in.readString();
        iidDescription = in.readString();
        promoCodeDescription = in.readString();
        primary = in.readString();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeString(clusterCode);
        dest.writeString(setNumber);
        dest.writeString(iidCode);
        dest.writeString(promoCode);
        dest.writeString(clusterCodeDescription);
        dest.writeString(setNumberDescription);
        dest.writeString(iidDescription);
        dest.writeString(promoCodeDescription);
        dest.writeString(primary);
    }

    public static final Creator<RateCollectionsResponse> CREATOR = new Creator<RateCollectionsResponse>() {
        @Override
        public RateCollectionsResponse createFromParcel(Parcel in) {
            return new RateCollectionsResponse(in);
        }

        @Override
        public RateCollectionsResponse[] newArray(int size) {
            return new RateCollectionsResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getClusterCode() {
        return clusterCode;
    }

    public String getSetNumber() {
        return setNumber;
    }

    public String getIidCode() {
        return iidCode;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public String getClusterCodeDescription() {
        return clusterCodeDescription;
    }

    public String getSetNumberDescription() {
        return setNumberDescription;
    }

    public String getIidDescription() {
        return iidDescription;
    }

    public String getPromoCodeDescription() {
        return promoCodeDescription;
    }

    public String getPrimary() {
        return primary;
    }

}
