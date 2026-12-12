package com.marriott.mrt.core.network.services.autosuggestions;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.List;

public class AutoSuggestionDetails extends GsonObject implements Parcelable {

    @SerializedName("location")
    private SmartLocation location;

    @SerializedName("distance")
    private Double distance;

    @Nullable
    @SerializedName("types")
    private List<String> types;

    @Nullable
    @SerializedName("destinationType")
    private String destinationType;

    protected AutoSuggestionDetails(Parcel in) {
        this.location = in.readParcelable(SmartLocation.class.getClassLoader());
        this.distance = (Double) in.readValue(Double.class.getClassLoader());
        this.destinationType = in.readString();
        in.readList(types, String.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(location, flags);
        dest.writeValue(distance);
        dest.writeString(destinationType);
        dest.writeList(types);
    }

    public static final Creator<AutoSuggestionDetails> CREATOR = new Creator<AutoSuggestionDetails>() {
        @Override
        public AutoSuggestionDetails createFromParcel(Parcel in) {
            return new AutoSuggestionDetails(in);
        }

        @Override
        public AutoSuggestionDetails[] newArray(int size) {
            return new AutoSuggestionDetails[size];
        }
    };

    public SmartLocation getLocation() {
        return location;
    }

    public Double getDistance() {
        return distance;
    }

    @Nullable
    public List<String> getTypes() {
        return types;
    }

    @Nullable
    public String getDestinationType() {
        return destinationType;
    }
}
