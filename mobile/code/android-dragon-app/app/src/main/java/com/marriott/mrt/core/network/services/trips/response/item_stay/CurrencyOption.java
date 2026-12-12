package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by vjoy121 (Vimal Joy) on 4/28/2017.
 */

public class CurrencyOption extends GsonObject implements Parcelable {

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    public CurrencyOption(String code, String description, String lookup) {
        this.code = code;
        this.description = description;
        this.lookup = lookup;
    }

    protected CurrencyOption(Parcel in) {
        code = in.readString();
        description = in.readString();
        lookup = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(code);
        dest.writeString(description);
        dest.writeString(lookup);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<CurrencyOption> CREATOR = new Creator<CurrencyOption>() {
        @Override
        public CurrencyOption createFromParcel(Parcel in) {
            return new CurrencyOption(in);
        }

        @Override
        public CurrencyOption[] newArray(int size) {
            return new CurrencyOption[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLookup() {
        return lookup;
    }
}
