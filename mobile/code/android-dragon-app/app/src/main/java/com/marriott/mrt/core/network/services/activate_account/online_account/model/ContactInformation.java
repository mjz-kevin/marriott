
package com.marriott.mrt.core.network.services.activate_account.online_account.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class ContactInformation implements Parcelable {

    @SerializedName("addresses")
    private List<Address> addresses = new ArrayList<>();

    @SerializedName("emails")
    private List<Email> emails = new ArrayList<>();

    /**
     * No args constructor for use in serialization
     */
    public ContactInformation() {
    }

    protected ContactInformation(Parcel in) {
        in.readList(emails, Email.class.getClassLoader());
        in.readList(addresses, Address.class.getClassLoader());

    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(emails);
        dest.writeList(addresses);
    }

    @Override
    public int describeContents() {
        return 0;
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

    public List<Address> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
    }

    public List<Email> getEmails() {
        return emails;
    }

    public void setEmails(List<Email> emails) {
        this.emails = emails;
    }

}