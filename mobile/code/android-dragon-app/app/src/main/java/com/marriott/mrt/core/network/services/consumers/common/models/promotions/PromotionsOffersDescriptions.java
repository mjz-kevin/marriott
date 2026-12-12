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

public class PromotionsOffersDescriptions extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("descriptions")
    private List<KeyValue> descriptions = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected PromotionsOffersDescriptions(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(descriptions, KeyValue.class.getClassLoader());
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
        dest.writeList(descriptions);
        dest.writeList(links);
    }

    public static final Creator<PromotionsOffersDescriptions> CREATOR = new Creator<PromotionsOffersDescriptions>() {
        @Override
        public PromotionsOffersDescriptions createFromParcel(Parcel in) {
            return new PromotionsOffersDescriptions(in);
        }

        @Override
        public PromotionsOffersDescriptions[] newArray(int size) {
            return new PromotionsOffersDescriptions[size];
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

    public List<KeyValue> getDescriptions() {
        return descriptions;
    }
}