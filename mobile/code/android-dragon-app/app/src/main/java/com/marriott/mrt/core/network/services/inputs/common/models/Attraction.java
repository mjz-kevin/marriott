package com.marriott.mrt.core.network.services.inputs.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by jmcbride on 8/11/16.
 */
public class Attraction extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("category")
    private Type category;

    @SerializedName("distance")
    private String distance;

    @SerializedName("url")
    private String url;

    @SerializedName("contactInformation")
    private ContactInformation contactInformation;

    protected Attraction(Parcel in) {
        this.id = in.readString();
        this.name = in.readString();
        this.category = in.readParcelable(Type.class.getClassLoader());
        this.distance = in.readString();
        this.url = in.readString();
        this.contactInformation = in.readParcelable(ContactInformation.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(name);
        dest.writeParcelable(category, flags);
        dest.writeString(distance);
        dest.writeString(url);
        dest.writeParcelable(contactInformation, flags);
    }

    public static final Creator<Attraction> CREATOR = new Creator<Attraction>() {
        @Override
        public Attraction createFromParcel(Parcel in) {
            return new Attraction(in);
        }

        @Override
        public Attraction[] newArray(int size) {
            return new Attraction[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Type getCategory() {
        return category;
    }

    public String getDistance() {
        return distance;
    }

    public String getUrl() {
        return url;
    }

    public ContactInformation getContactInformation() {
        return contactInformation;
    }
}
