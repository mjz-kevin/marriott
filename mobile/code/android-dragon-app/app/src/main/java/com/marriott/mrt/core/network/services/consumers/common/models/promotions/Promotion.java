package com.marriott.mrt.core.network.services.consumers.common.models.promotions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 8/1/16.
 */
public class Promotion extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("ranking")
    private int ranking;

    @SerializedName("hurdleBalance")
    private int hurdleBalance;

    @SerializedName("state")
    private Type state;

    @SerializedName("progressTracked")
    private Boolean progressTracked;

    @SerializedName("earningLimited")
    private Boolean earningLimited;

    @SerializedName("autoRegistered")
    private Boolean autoRegistered;

    @SerializedName("hurdleAchieved")
    private int hurdleAchieved;

    @SerializedName("offers")
    private List<Offer> offers = new ArrayList<>();

    @SerializedName("earnings")
    private List<Earning> earnings = new ArrayList<>();

    protected Promotion(Parcel in) {
        this.id = in.readString();
        this.name = in.readString();
        this.ranking = in.readInt();
        this.hurdleBalance = in.readInt();
        this.state = in.readParcelable(Type.class.getClassLoader());
        this.progressTracked = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.earningLimited = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.autoRegistered = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.hurdleAchieved = in.readInt();
        in.readList(offers, Offer.class.getClassLoader());
        in.readList(earnings, Earning.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeInt(ranking);
        dest.writeInt(hurdleBalance);
        dest.writeParcelable(state, flags);
        dest.writeValue(progressTracked);
        dest.writeValue(earningLimited);
        dest.writeValue(autoRegistered);
        dest.writeInt(hurdleAchieved);
        dest.writeList(offers);
        dest.writeList(earnings);
    }

    public static final Creator<Promotion> CREATOR = new Creator<Promotion>() {
        @Override
        public Promotion createFromParcel(Parcel in) {
            return new Promotion(in);
        }

        @Override
        public Promotion[] newArray(int size) {
            return new Promotion[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getRanking() {
        return ranking;
    }

    public int getHurdleBalance() {
        return hurdleBalance;
    }

    public Type getState() {
        return state;
    }

    public Boolean getProgressTracked() {
        return progressTracked;
    }

    public Boolean getEarningLimited() {
        return earningLimited;
    }

    public Boolean getAutoRegistered() {
        return autoRegistered;
    }

    public int getHurdleAchieved() {
        return hurdleAchieved;
    }

    public List<Offer> getOffers() {
        return offers;
    }

    public List<Earning> getEarnings() {
        return earnings;
    }
}
