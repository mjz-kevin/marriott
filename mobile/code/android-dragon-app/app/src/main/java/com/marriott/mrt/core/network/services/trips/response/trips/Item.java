package com.marriott.mrt.core.network.services.trips.response.trips;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Type;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 * <p/>
 * TODO switch Wrapper class types values for primitives where the network call is required to ->
 * TODO return a value. Wrappers should only be used where the value can be allowed null.
 */
public class Item extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("itemCategory")
    private Type itemCategory;

    @SerializedName("rel")
    private String rel;

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    public Item() {

    }

    protected Item(Parcel in) {
        this.id = in.readString();
        this.href = in.readString();
        this.itemCategory = in.readParcelable(Type.class.getClassLoader());
        this.quantity = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(href);
        dest.writeParcelable(itemCategory, flags);
        dest.writeValue(quantity);
        dest.writeList(links);
    }

    public static final Creator<Item> CREATOR = new Creator<Item>() {
        @Override
        public Item createFromParcel(Parcel in) {
            return new Item(in);
        }

        @Override
        public Item[] newArray(int size) {
            return new Item[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getItemCategory() {
        return itemCategory;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getRel() {
        return rel;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public void setLinks(List<InternalLink> links) {
        this.links = links;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setHref(String href) {
        this.href = href;
    }
}
