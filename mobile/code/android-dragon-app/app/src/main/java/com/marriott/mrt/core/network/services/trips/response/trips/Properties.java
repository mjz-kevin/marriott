package com.marriott.mrt.core.network.services.trips.response.trips;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vjoy121 (Vimal Joy) on 4/28/2017.
 */

public class Properties extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    public Properties(String id) {
        this.id = id;
    }

    protected Properties(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(links);
    }

    public static final Creator<Properties> CREATOR = new Creator<Properties>() {
        @Override
        public Properties createFromParcel(Parcel in) {
            return new Properties(in);
        }

        @Override
        public Properties[] newArray(int size) {
            return new Properties[size];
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
}
