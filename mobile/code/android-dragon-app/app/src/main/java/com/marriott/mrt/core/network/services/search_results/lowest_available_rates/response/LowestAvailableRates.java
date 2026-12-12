package com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Link;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 10/31/16.
 */

public class LowestAvailableRates extends GsonObject implements Parcelable {

    public static final Creator<LowestAvailableRates> CREATOR = new Creator<LowestAvailableRates>() {
        @Override
        public LowestAvailableRates createFromParcel(Parcel in) {
            return new LowestAvailableRates(in);
        }

        @Override
        public LowestAvailableRates[] newArray(int size) {
            return new LowestAvailableRates[size];
        }
    };
    private static final String TAG = LowestAvailableRates.class.getSimpleName();
    @SerializedName("links")
    private List<Link> links = new ArrayList<>();
    @SerializedName("distance")
    private Double distance;
    @SerializedName("matchesSavedProperties")
    private Boolean matchesSavedProperties;
    @SerializedName("rates")
    private List<Rates> rates;

    public LowestAvailableRates() {
    }

    protected LowestAvailableRates(Parcel in) {
        in.readList(links, Link.class.getClassLoader());
        distance = (Double) in.readValue(Double.class.getClassLoader());
        matchesSavedProperties = (Boolean) in.readValue(Boolean.class.getClassLoader());
        rates = new ArrayList<>();
        in.readList(rates, Rates.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeList(links);
        dest.writeValue(distance);
        dest.writeValue(matchesSavedProperties);
        dest.writeList(rates);
    }

    public List<Link> getLinks() {
        return links;
    }

    public void setLinks(List<Link> links) {
        this.links = links;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Boolean getMatchesSavedProperties() {
        return matchesSavedProperties;
    }

    public void setMatchesSavedProperties(Boolean matchesSavedProperties) {
        this.matchesSavedProperties = matchesSavedProperties;
    }

    @Nullable
    public List<Rates> getRates() {
        return rates;
    }

    public void setRates(List<Rates> rates) {
        this.rates = rates;
    }

    public String getMarshaCode() {
        if (links != null && !links.isEmpty() && links.get(0) != null) {
            return links.get(0).getId();
        }
        return null;
    }
}
