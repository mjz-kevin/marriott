package com.marriott.mrt.core.network.services.consumers.common.models.communications;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Jeremy on 6/14/18.
 */

public class Communications extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("communicationOptions")
    private List<CommunicationOption> communicationOptions = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Communications(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(communicationOptions, CommunicationOption.class.getClassLoader());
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
        dest.writeList(communicationOptions);
        dest.writeList(links);
    }

    public static final Creator<Communications> CREATOR = new Creator<Communications>() {
        @Override
        public Communications createFromParcel(Parcel in) {
            return new Communications(in);
        }

        @Override
        public Communications[] newArray(int size) {
            return new Communications[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<CommunicationOption> getCommunicationOptions() {
        return communicationOptions;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
