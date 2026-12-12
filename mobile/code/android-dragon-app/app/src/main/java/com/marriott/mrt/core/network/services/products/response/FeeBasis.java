package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by jmcbride on 8/9/17.
 */

public class FeeBasis extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("value")
    private String value;

    protected FeeBasis(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        value = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        // readValue and writeValue are used for a Boolean wrapper to handle null values
        dest.writeParcelable(type, flags);
        dest.writeString(value);
    }

    public static final Creator<FeeBasis> CREATOR = new Creator<FeeBasis>() {
        @Override
        public FeeBasis createFromParcel(Parcel in) {
            return new FeeBasis(in);
        }

        @Override
        public FeeBasis[] newArray(int size) {
            return new FeeBasis[size];
        }
    };

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
