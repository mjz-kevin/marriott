package com.marriott.mrt.core.network.services.consumers.common.models.promotions;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.properties.media.response.Image;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;

/**
 * Created by jidic421 on 10/3/2018.
 */

public class PromotionsMedia extends IncludeResponse implements Parcelable {

    public static final String PROMOTION_IMAGE_TYPE_HERO = "promotion-hero-image";

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("images")
    private List<Image> images = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    @SerializedName("total")
    private Integer total;

    protected PromotionsMedia(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(images, Image.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
        total = (Integer) in.readValue(Integer.class.getClassLoader());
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
        dest.writeList(images);
        dest.writeList(links);
        dest.writeValue(total);
    }

    public static final Creator<PromotionsMedia> CREATOR = new Creator<PromotionsMedia>() {
        @Override
        public PromotionsMedia createFromParcel(Parcel in) {
            return new PromotionsMedia(in);
        }

        @Override
        public PromotionsMedia[] newArray(int size) {
            return new PromotionsMedia[size];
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

    public Integer getTotal() {
        return total;
    }

    public List<Image> getImages() {
        return images;
    }
}