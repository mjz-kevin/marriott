package com.marriott.mrt.core.network.services.common.models.trips;


import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by sms574 on 11/22/2017.
 */

public class DeliveryMethods extends GsonObject implements Parcelable {

    @SerializedName("contacts")
    private List<String> mContacts = new ArrayList<>();

    @SerializedName("deliveryMethod")
    private Code mEmail;

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeList(mContacts);
        parcel.writeParcelable(mEmail, flags);
    }

    public DeliveryMethods(Parcel in) {
        in.readList(mContacts, String.class.getClassLoader());
        mEmail = in.readParcelable(Code.class.getClassLoader());
    }

    public static final Creator<DeliveryMethods> CREATOR = new Creator<DeliveryMethods>() {
        @Override
        public DeliveryMethods createFromParcel(Parcel in) {
            return new DeliveryMethods(in);
        }

        @Override
        public DeliveryMethods[] newArray(int size) {
            return new DeliveryMethods[size];
        }
    };

    public DeliveryMethods(List<String> contact, Code email) {
        this.mContacts = contact;
        this.mEmail = email;
    }

    public List<String> getContacts() {
        return mContacts;
    }

    public Code getEmail() {
        return mEmail;
    }

    @Override
    public int describeContents() {
        return 0;
    }
}