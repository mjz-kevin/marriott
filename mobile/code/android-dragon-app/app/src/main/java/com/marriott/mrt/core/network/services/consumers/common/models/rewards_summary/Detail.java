package com.marriott.mrt.core.network.services.consumers.common.models.rewards_summary;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/25/16.
 */
public class Detail extends GsonObject implements Parcelable {

    @SerializedName("subtotal")
    private Integer subtotal;

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    @SerializedName("years")
    private Integer years;

    protected Detail(Parcel in) {
        this.subtotal = (Integer) in.readValue(Integer.class.getClassLoader());
        this.code = in.readString();
        this.description = in.readString();
        this.lookup = in.readString();
        this.years = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(subtotal);
        dest.writeString(code);
        dest.writeString(description);
        dest.writeString(lookup);
        dest.writeValue(years);
    }

    public static final Creator<Detail> CREATOR = new Creator<Detail>() {
        @Override
        public Detail createFromParcel(Parcel in) {
            return new Detail(in);
        }

        @Override
        public Detail[] newArray(int size) {
            return new Detail[size];
        }
    };

    public Integer getSubtotal(){
        return subtotal;
    }

    public String getCode(){
        return code;
    }

    public String getDescription(){
        return description;
    }

    public String getLookup(){
        return lookup;
    }

    public Integer getYears(){
        return years;
    }
}
