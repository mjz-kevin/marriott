package com.marriott.mrt.core.network.services.consumers.common.models.contact_information;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.Address;
import com.marriott.mrt.core.network.common.models.Email;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Phone;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/20/16.
 */
public class ContactInformation extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("phones")
    private List<Phone> phones = new ArrayList<>();

    @SerializedName("emails")
    private List<Email> emails = new ArrayList<>();

    @SerializedName("addresses")
    private List<Address> addresses = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected ContactInformation(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(phones, Phone.class.getClassLoader());
        in.readList(emails, Email.class.getClassLoader());
        in.readList(addresses, Address.class.getClassLoader());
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
        dest.writeList(phones);
        dest.writeList(emails);
        dest.writeList(addresses);
        dest.writeList(links);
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

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<Phone> getPhones() {
        return phones;
    }

    public List<Email> getEmails() {
        return emails;
    }

    public List<Address> getAddresses() {
        return addresses;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
