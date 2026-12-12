package com.marriott.mrt.core.network.services.consumers.common.models.contact_information;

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
 * Created by jmcbride on 7/22/16.
 */
public class Name extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("title")
    private Type title;

    @SerializedName("surname")
    private String surname;

    @SerializedName("givenName")
    private String givenName;

    @SerializedName("suffix")
    private Type suffix;

    @SerializedName("gender")
    private Type gender;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Name(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.title = in.readParcelable(Type.class.getClassLoader());
        this.surname = in.readString();
        this.givenName = in.readString();
        this.suffix = in.readParcelable(Type.class.getClassLoader());
        this.gender = in.readParcelable(Type.class.getClassLoader());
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
        dest.writeParcelable(title, flags);
        dest.writeString(surname);
        dest.writeString(givenName);
        dest.writeParcelable(suffix, flags);
        dest.writeParcelable(gender, flags);
        dest.writeList(links);
    }

    public static final Creator<Name> CREATOR = new Creator<Name>() {
        @Override
        public Name createFromParcel(Parcel in) {
            return new Name(in);
        }

        @Override
        public Name[] newArray(int size) {
            return new Name[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getTitle() {
        return title;
    }

    public String getSurname() {
        return surname;
    }

    public String getGivenName() {
        return givenName;
    }

    public Type getSuffix() {
        return suffix;
    }

    public Type getGender() {
        return gender;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
