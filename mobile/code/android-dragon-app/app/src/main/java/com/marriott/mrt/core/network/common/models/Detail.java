package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.List;

/**
 * Created by smish250(Sunil Mishra) on 3/14/2017.
 */

public class Detail extends GsonObject implements Parcelable {

    @SerializedName("descriptions")
    private List<String> descriptions;

    @SerializedName("type")
    private Type type;

    public Detail() {
    }

    private Detail(Parcel in) {
        in.readList(descriptions, (String.class.getClassLoader()));
        type = in.readParcelable((Type.class.getClassLoader()));
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeList(descriptions);
        dest.writeValue(type);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public final static Creator<Detail> CREATOR = new Creator<Detail>() {
        public Detail createFromParcel(Parcel in) {
            return new Detail(in);
        }

        public Detail[] newArray(int size) {
            return (new Detail[size]);
        }
    };

    public List<String> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<String> descriptions) {
        this.descriptions = descriptions;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }
}
