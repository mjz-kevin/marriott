package com.marriott.mrt.core.network.services.common.models.trips;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by vjoy121 (Vimal Joy) on 4/26/2017.
 */

public class Code extends GsonObject implements Parcelable {

    @SerializedName("code")
    private String code;

    public static final Creator<Code> CREATOR = new Creator<Code>() {
        @Override
        public Code createFromParcel(Parcel in) {
            return new Code(in);
        }

        @Override
        public Code[] newArray(int size) {
            return new Code[size];
        }
    };

    public Code(Parcel in) {
        code = in.readString();
    }

    public Code(String value) {
        this.code = value;
    }

    public String getCode() {
        return code;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(code);
    }

}

