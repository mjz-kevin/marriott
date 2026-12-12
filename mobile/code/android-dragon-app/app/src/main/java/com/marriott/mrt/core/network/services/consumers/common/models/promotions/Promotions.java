package com.marriott.mrt.core.network.services.consumers.common.models.promotions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 8/1/16.
 */
public class Promotions extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("promotions")
    private List<Promotion> promotions = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    @SerializedName("total")
    private int total;

    protected Promotions(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(promotions, Promotion.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
        this.total = in.readInt();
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
        dest.writeList(promotions);
        dest.writeList(links);
        dest.writeInt(total);
    }

    public static final Creator<Promotions> CREATOR = new Creator<Promotions>() {
        @Override
        public Promotions createFromParcel(Parcel in) {
            return new Promotions(in);
        }

        @Override
        public Promotions[] newArray(int size) {
            return new Promotions[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<Promotion> getPromotions() {
        return promotions;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public int getTotal() {
        return total;
    }
}
