package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by ssing635 (Sanjit Singh) on 3/3/17.
 */

public class Term extends GsonObject implements Parcelable {

    @SerializedName("type")
    private String type;

    @SerializedName("dimensions")
    private List<String> dimensions = new ArrayList<>();

    public Term(String type, List<String> dimensions) {
        this.dimensions = new ArrayList<>();

        this.type = type;
        for (String dimension : dimensions) {
            this.dimensions.add(dimension);
        }
    }

    protected Term(Parcel in) {
        type = in.readString();
        in.readList(dimensions, String.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(type);
        dest.writeList(dimensions);
    }

    public static final Creator<Term> CREATOR = new Creator<Term>() {
        @Override
        public Term createFromParcel(Parcel in) {
            return new Term(in);
        }

        @Override
        public Term[] newArray(int size) {
            return new Term[size];
        }
    };

    public void setType(String type) {
        this.type = type;
    }

    public void setDimensions(List<String> dimensions) {
        this.dimensions = dimensions;
    }

    public List<String> getDimensions() {
        return dimensions;
    }

    public String getType() {
        return type;
    }
}
