package com.marriott.mrt.core.network.services.inputs.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Address;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 8/11/16.
 */
public class ContactInformation extends GsonObject implements Parcelable {

    @SerializedName("address")
    private Address address;

    @SerializedName("phones")
    private List<String> phones = new ArrayList<>();

    @SerializedName("emails")
    private List<String> emails = new ArrayList<>();

    protected ContactInformation(Parcel in) {
        this.address = in.readParcelable(Address.class.getClassLoader());
        in.readList(phones, String.class.getClassLoader());
        in.readList(emails, String.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(address, flags);
        dest.writeList(phones);
        dest.writeList(emails);
    }

    public static final Creator<ContactInformation> CREATOR = new Creator<ContactInformation>() {
        @Override
        public ContactInformation createFromParcel(Parcel in) {
            return new ContactInformation(in);
        }

        @Override
        public ContactInformation[] newArray(int size) {
            return new ContactInformation[size];
        }
    };

    public Address getAddress() {
        return address;
    }

    public List<String> getPhones() {
        return phones;
    }

    public List<String> getEmails() {
        return emails;
    }
}
