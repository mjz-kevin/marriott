package com.marriott.mrt.core.network.services.inputs.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Created by jmcbride on 8/11/16.
 */
public class Restaurant extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("sittingServed")
    private String sittingServed;

    @SerializedName("distance")
    private String distance;

    @SerializedName("breakfast")
    private Boolean breakfast;

    @SerializedName("lunch")
    private Boolean lunch;

    @SerializedName("dinner")
    private Boolean dinner;

    @SerializedName("attire")
    private String attire;

    @SerializedName("cuisine")
    private String cuisine;

    @SerializedName("onProperty")
    private Boolean onProperty;

    @SerializedName("reservationRequired")
    private Boolean reservationRequired;

    @SerializedName("reservationURL")
    private String reservationURL;

    @SerializedName("url")
    private String url;

    @SerializedName("hours")
    private HashMap<String, List<HoursOfOperation>> hours = new HashMap<>();

    @SerializedName("contactInformation")
    private ContactInformation contactInformation;

    private int mHoursMapSize;

    protected Restaurant(Parcel in) {
        String dayOfTheWeek;
        List<HoursOfOperation> hoursOfOperations = new ArrayList<>();
        this.id = in.readString();
        this.name = in.readString();
        this.description = in.readString();
        this.sittingServed = in.readString();
        this.distance = in.readString();
        this.breakfast = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.lunch = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.dinner = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.attire = in.readString();
        this.cuisine = in.readString();
        this.onProperty = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.reservationRequired = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.url = in.readString();
        this.reservationURL = in.readString();
        this.mHoursMapSize = in.readInt();
        for (int i = 0; i < mHoursMapSize; i++) {
            dayOfTheWeek = in.readString();
            in.readList(hoursOfOperations, HoursOfOperation.class.getClassLoader());
            hours.put(dayOfTheWeek, hoursOfOperations);
        }
        this.contactInformation = in.readParcelable(ContactInformation.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        mHoursMapSize = hours.size();
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeString(sittingServed);
        dest.writeString(distance);
        dest.writeValue(breakfast);
        dest.writeValue(lunch);
        dest.writeValue(dinner);
        dest.writeString(attire);
        dest.writeString(cuisine);
        dest.writeValue(onProperty);
        dest.writeValue(reservationRequired);
        dest.writeString(url);
        dest.writeString(reservationURL);
        dest.writeInt(mHoursMapSize);
        for (String dayOfTheWeek : hours.keySet()) {
            dest.writeString(dayOfTheWeek);
            dest.writeList(hours.get(dayOfTheWeek));
        }
        dest.writeParcelable(contactInformation, flags);
    }

    public static final Creator<Restaurant> CREATOR = new Creator<Restaurant>() {
        @Override
        public Restaurant createFromParcel(Parcel in) {
            return new Restaurant(in);
        }

        @Override
        public Restaurant[] newArray(int size) {
            return new Restaurant[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSittingServed() {
        return sittingServed;
    }

    public String getDistance() {
        return distance;
    }

    public Boolean getBreakfast() {
        return breakfast;
    }

    public Boolean getLunch() {
        return lunch;
    }

    public Boolean getDinner() {
        return dinner;
    }

    public String getAttire() {
        return attire;
    }

    public String getCuisine() {
        return cuisine;
    }

    public Boolean getOnProperty() {
        return onProperty;
    }

    public Boolean getReservationRequired() {
        return reservationRequired;
    }

    public String getUrl() {
        return url;
    }

    public HashMap<String, List<HoursOfOperation>> getHours() {
        return hours;
    }

    public ContactInformation getContactInformation() {
        return contactInformation;
    }

    public String getReservationURL() {
        return reservationURL;
    }
}
