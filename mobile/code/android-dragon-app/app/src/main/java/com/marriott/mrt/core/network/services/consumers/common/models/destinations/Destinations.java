package com.marriott.mrt.core.network.services.consumers.common.models.destinations;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/27/16.
 */
public class Destinations extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("destinations")
    private List<Destination> destinations = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Destinations(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(destinations, Destination.class.getClassLoader());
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
        dest.writeList(destinations);
        dest.writeList(links);
    }

    public static final Creator<Destinations> CREATOR = new Creator<Destinations>() {
        @Override
        public Destinations createFromParcel(Parcel in) {
            return new Destinations(in);
        }

        @Override
        public Destinations[] newArray(int size) {
            return new Destinations[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<Destination> getDestinations() {
        return destinations;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
