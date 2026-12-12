package com.marriott.mrt.core.network.services.consumers.common.models.promotions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by jmcbride on 8/1/16.
 */
public class Earning extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type type;

    @SerializedName("description")
    private String description;

    @SerializedName("quantity")
    private int quantity;

    protected Earning(Parcel in) {
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.description = in.readString();
        this.quantity = in.readInt();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeString(description);
        dest.writeInt(quantity);
    }

    public static final Creator<Earning> CREATOR = new Creator<Earning>() {
        @Override
        public Earning createFromParcel(Parcel in) {
            return new Earning(in);
        }

        @Override
        public Earning[] newArray(int size) {
            return new Earning[size];
        }
    };

    public Type getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }
}
