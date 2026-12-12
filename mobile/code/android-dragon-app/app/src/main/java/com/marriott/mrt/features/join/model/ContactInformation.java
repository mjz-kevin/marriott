package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 2/7/17.
 */

public class ContactInformation implements Parcelable {

    @SerializedName("emails")
    private List<Email> emails = new ArrayList<>();

    @SerializedName("addresses")
    private List<Address> addresses = new ArrayList<>();

    @SerializedName("phones")
    private List<Phone> phones = new ArrayList<>();

    public ContactInformation(List<Email> emails, List<Address> addresses, List<Phone> phones) {
        this.emails = emails;
        this.addresses = addresses;
        this.phones = phones;
    }

    protected ContactInformation(Parcel in) {
        in.readList(emails, Email.class.getClassLoader());
        in.readList(addresses, Address.class.getClassLoader());
        in.readList(phones, Phone.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(emails);
        dest.writeList(addresses);
        dest.writeList(phones);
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

    public List<Email> getEmails() {
        return emails;
    }

    public void setEmails(List<Email> emails) {
        this.emails = emails;
    }

    public List<Address> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
    }

    public List<Phone> getPhones() {
        return phones;
    }

    public void setPhones(List<Phone> phones) {
        this.phones = phones;
    }
}
