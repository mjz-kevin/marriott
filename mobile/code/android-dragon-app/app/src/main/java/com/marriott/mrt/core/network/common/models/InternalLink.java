package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/20/16.
 */
public class InternalLink extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("rel")
    private String rel;

    @SerializedName("href")
    private String href;

    public InternalLink() {

    }

    protected InternalLink(Parcel in) {
        id = in.readString();
        rel = in.readString();
        href = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(rel);
        dest.writeString(href);
    }

    public static final Creator<InternalLink> CREATOR = new Creator<InternalLink>() {
        @Override
        public InternalLink createFromParcel(Parcel in) {
            return new InternalLink(in);
        }

        @Override
        public InternalLink[] newArray(int size) {
            return new InternalLink[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getRel() {
        return rel;
    }

    public String getHref() {
        return href;
    }

    public String getMarshaCode() {
        return id;
    }

    public String getProductId() {
        if (href == null) {
            return null;
        }
        else {
            return href.substring(href.lastIndexOf('/') + 1);
        }
    }

    public String getTripId() {
        if (href == null) {
            return null;
        }
        else {
            return href.substring(href.lastIndexOf('/') + 1);
        }
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setRel(String rel) {
        this.rel = rel;
    }

    public void setHref(String href) {
        this.href = href;
    }
}
