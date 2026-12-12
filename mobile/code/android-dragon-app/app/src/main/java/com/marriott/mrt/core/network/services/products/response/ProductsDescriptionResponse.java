package com.marriott.mrt.core.network.services.products.response;

/**
 * Created by smish250(Sunil Mishra) on 3/14/2017.
 */

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.Detail;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.util.StringConstants;

import java.util.ArrayList;
import java.util.List;

public class ProductsDescriptionResponse extends NetworkResponse implements Parcelable {

    @SerializedName("description")
    private String description;

    @SerializedName("longDescription")
    private String longDescription;

    @SerializedName("details")
    private List<Detail> details = new ArrayList<>();

    @SerializedName("href")
    private String href;

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    public ProductsDescriptionResponse() {
    }

    private ProductsDescriptionResponse(Parcel in) {
        super(in);
        description = in.readString();
        in.readList(details, (Detail.class.getClassLoader()));
        href = in.readString();
        id = in.readString();
        name = in.readString();
        longDescription = in.readString();
    }

    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(description);
        dest.writeList(details);
        dest.writeString(href);
        dest.writeString(id);
        dest.writeString(name);
        dest.writeString(longDescription);
    }

    public int describeContents() {
        super.describeContents();
        return 0;
    }

    public final static Creator<ProductsDescriptionResponse> CREATOR = new Creator<ProductsDescriptionResponse>() {
        public ProductsDescriptionResponse createFromParcel(Parcel in) {
            return new ProductsDescriptionResponse(in);
        }

        public ProductsDescriptionResponse[] newArray(int size) {
            return (new ProductsDescriptionResponse[size]);
        }
    };

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Detail> getDetails() {
        return details;
    }

    public void setDetails(List<Detail> details) {
        this.details = details;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRoomId() {
        if (id != null) {
            return id.substring(id.lastIndexOf(StringConstants.DOT) + 1, id.length());
        }
        return null;
    }

    public String getLongDescription() {
        return longDescription;
    }
}
