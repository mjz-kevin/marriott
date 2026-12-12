package com.marriott.mrt.core.network.services.autosuggestions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by abarb345 on 10/31/16.
 */

public class Suggestion extends GsonObject implements Parcelable {

    @SerializedName("name")
    private String name;

    @SerializedName("airportCode")
    private String airportCode;

    protected Suggestion(Parcel in) {
        name = in.readString();
        airportCode = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(name);
        dest.writeString(airportCode);
    }

    public static final Creator<Suggestion> CREATOR = new Creator<Suggestion>() {
        @Override
        public Suggestion createFromParcel(Parcel in) {
            return new Suggestion(in);
        }

        @Override
        public Suggestion[] newArray(int size) {
            return new Suggestion[size];
        }
    };

    public String getName() {
        return name;
    }

    public String getAirportCode() {
        return airportCode;
    }
}
