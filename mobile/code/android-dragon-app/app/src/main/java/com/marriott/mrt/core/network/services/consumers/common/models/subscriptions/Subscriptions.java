package com.marriott.mrt.core.network.services.consumers.common.models.subscriptions;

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
public class Subscriptions extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("subscriptions")
    private List<Subscription> subscriptions = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected Subscriptions(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(subscriptions, Subscription.class.getClassLoader());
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
        dest.writeList(subscriptions);
        dest.writeList(links);
    }

    public static final Creator<Subscriptions> CREATOR = new Creator<Subscriptions>() {
        @Override
        public Subscriptions createFromParcel(Parcel in) {
            return new Subscriptions(in);
        }

        @Override
        public Subscriptions[] newArray(int size) {
            return new Subscriptions[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
