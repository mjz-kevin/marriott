package com.marriott.mrt.core.network.services.consumers.common.models.promotions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by jmcbride on 8/1/16.
 */
public class Offer extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("startDate")
    private String startDate;

    @SerializedName("endDate")
    private String endDate;

    @SerializedName("hurdleType")
    private Type hurdleType;

    @SerializedName("maximumHurdle")
    private int maximumHurdle;

    protected Offer(Parcel in) {
        this.id = in.readString();
        this.name = in.readString();
        this.startDate = in.readString();
        this.endDate = in.readString();
        this.hurdleType = in.readParcelable(Type.class.getClassLoader());
        this.maximumHurdle = in.readInt();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeParcelable(hurdleType, flags);
        dest.writeInt(maximumHurdle);
    }

    public static final Creator<Offer> CREATOR = new Creator<Offer>() {
        @Override
        public Offer createFromParcel(Parcel in) {
            return new Offer(in);
        }

        @Override
        public Offer[] newArray(int size) {
            return new Offer[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public Type getHurdleType() {
        return hurdleType;
    }

    public int getMaximumHurdle() {
        return maximumHurdle;
    }
}
