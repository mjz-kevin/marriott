package com.marriott.mrt.core.network.services.consumers.common.models.promotions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.KeyValue;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jidic421 on 10/3/2018.
 */

public class PromotionsDescriptions extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("name")
    private String name;

    @SerializedName("descriptions")
    private List<KeyValue> descriptions = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected PromotionsDescriptions(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.name = in.readString();
        in.readList(descriptions, String.class.getClassLoader());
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
        dest.writeString(name);
        dest.writeList(descriptions);
        dest.writeList(links);
    }

    public static final Creator<PromotionsDescriptions> CREATOR = new Creator<PromotionsDescriptions>() {
        @Override
        public PromotionsDescriptions createFromParcel(Parcel in) {
            return new PromotionsDescriptions(in);
        }

        @Override
        public PromotionsDescriptions[] newArray(int size) {
            return new PromotionsDescriptions[size];
        }
    };

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<KeyValue> getDescriptions() {
        return descriptions;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}