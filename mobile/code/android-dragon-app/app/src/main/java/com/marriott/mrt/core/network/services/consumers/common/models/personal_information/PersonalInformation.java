package com.marriott.mrt.core.network.services.consumers.common.models.personal_information;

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
public class PersonalInformation extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("birthDay")
    private String birthDay;

    @SerializedName("preferredLanguage")
    private Type preferredLanguage;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected PersonalInformation(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.birthDay = in.readString();
        in.readList(links, InternalLink.class.getClassLoader());
        this.preferredLanguage = in.readParcelable(Type.class.getClassLoader());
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
        dest.writeString(birthDay);
        dest.writeList(links);
        dest.writeParcelable(preferredLanguage, flags);
    }

    public static final Creator<PersonalInformation> CREATOR = new Creator<PersonalInformation>() {
        @Override
        public PersonalInformation createFromParcel(Parcel in) {
            return new PersonalInformation(in);
        }

        @Override
        public PersonalInformation[] newArray(int size) {
            return new PersonalInformation[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public Type getPreferredLanguage() {
        return preferredLanguage;
    }

    public String getBirthDay() {
        return this.birthDay;
    }
}
