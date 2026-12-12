package com.marriott.mrt.core.network.services.carts.post.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.LookupData;

import java.util.List;

public class RecommendedCertificate extends GsonObject implements Parcelable {

    @SerializedName("awardType")
    private LookupData awardType;

    @SerializedName("types")
    private List<LookupData> types;

    @SerializedName("points")
    private Integer points;

    @SerializedName("numberOfNights")
    private Integer numberOfNights;

    @SerializedName("count")
    private Integer count;

    @SerializedName("redemptionNights")
    private Integer redemptionNights;

    protected RecommendedCertificate(Parcel in) {
        awardType = in.readParcelable(LookupData.class.getClassLoader());
        types = in.createTypedArrayList(LookupData.CREATOR);
        if (in.readByte() == 0) {
            points = null;
        } else {
            points = in.readInt();
        }
        if (in.readByte() == 0) {
            numberOfNights = null;
        } else {
            numberOfNights = in.readInt();
        }
        if (in.readByte() == 0) {
            count = null;
        } else {
            count = in.readInt();
        }
        if (in.readByte() == 0) {
            redemptionNights = null;
        } else {
            redemptionNights = in.readInt();
        }
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(awardType, flags);
        dest.writeTypedList(types);
        if (points == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(points);
        }
        if (numberOfNights == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(numberOfNights);
        }
        if (count == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(count);
        }
        if (redemptionNights == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(redemptionNights);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<RecommendedCertificate> CREATOR = new Creator<RecommendedCertificate>() {
        @Override
        public RecommendedCertificate createFromParcel(Parcel in) {
            return new RecommendedCertificate(in);
        }

        @Override
        public RecommendedCertificate[] newArray(int size) {
            return new RecommendedCertificate[size];
        }
    };
}
