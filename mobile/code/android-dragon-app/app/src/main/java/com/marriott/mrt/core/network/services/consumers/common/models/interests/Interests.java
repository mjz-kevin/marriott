package com.marriott.mrt.core.network.services.consumers.common.models.interests;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/27/16.
 */
public class Interests extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("primaryTravelReason")
    private Type primaryTravelReason;

    @SerializedName("chosenBrandCountBusiness")
    private int chosenBrandCountBusiness;

    @SerializedName("chosenBrandCountPersonal")
    private int chosenBrandCountPersonal;

    @SerializedName("interests")
    private List<Type> interests = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Interests(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.primaryTravelReason = in.readParcelable(Type.class.getClassLoader());
        this.chosenBrandCountBusiness = in.readInt();
        this.chosenBrandCountPersonal = in.readInt();
        in.readList(interests, Type.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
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
        dest.writeParcelable(primaryTravelReason, flags);
        dest.writeInt(chosenBrandCountBusiness);
        dest.writeInt(chosenBrandCountPersonal);
        dest.writeList(interests);
        dest.writeList(links);
    }

    public static final Creator<Interests> CREATOR = new Creator<Interests>() {
        @Override
        public Interests createFromParcel(Parcel in) {
            return new Interests(in);
        }

        @Override
        public Interests[] newArray(int size) {
            return new Interests[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getPrimaryTravelReason() {
        return primaryTravelReason;
    }

    public int getChosenBrandCountBusiness() {
        return chosenBrandCountBusiness;
    }

    public int getChosenBrandCountPersonal() {
        return chosenBrandCountPersonal;
    }

    public List<Type> getInterests() {
        return interests;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
