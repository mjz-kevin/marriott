package com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by vjoy121 on 08/28/19.
 */
public class CoBrand extends GsonObject implements Parcelable {

    @SerializedName("issuer")
    private Type issuer;

    @SerializedName("issuerProduct")
    private Type issuerProduct;

    protected CoBrand(Parcel in) {
        this.issuer = in.readParcelable(Type.class.getClassLoader());
        this.issuerProduct = in.readParcelable(Type.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(issuer, flags);
        dest.writeParcelable(issuerProduct, flags);
    }

    public static final Creator<CoBrand> CREATOR = new Creator<CoBrand>() {
        @Override
        public CoBrand createFromParcel(Parcel in) {
            return new CoBrand(in);
        }

        @Override
        public CoBrand[] newArray(int size) {
            return new CoBrand[size];
        }
    };

    public Type getIssuerProduct() {
        return issuerProduct;
    }

    public Type getIssuer() {
        return issuer;
    }
}
