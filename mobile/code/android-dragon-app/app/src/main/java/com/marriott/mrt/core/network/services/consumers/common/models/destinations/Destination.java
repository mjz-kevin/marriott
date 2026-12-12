package com.marriott.mrt.core.network.services.consumers.common.models.destinations;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by jmcbride on 7/27/16.
 */
public class Destination extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("text")
    private String text;

    @SerializedName("location")
    private Location location;

    protected Destination(Parcel in) {
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.text = in.readString();
        this.location = in.readParcelable(Location.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeString(text);
        dest.writeParcelable(location, flags);
    }

    public static final Creator<Destination> CREATOR = new Creator<Destination>() {
        @Override
        public Destination createFromParcel(Parcel in) {
            return new Destination(in);
        }

        @Override
        public Destination[] newArray(int size) {
            return new Destination[size];
        }
    };

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public Location getLocation() {
        return location;
    }
}
