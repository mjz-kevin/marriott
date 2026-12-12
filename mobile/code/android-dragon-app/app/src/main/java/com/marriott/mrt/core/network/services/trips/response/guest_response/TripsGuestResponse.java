package com.marriott.mrt.core.network.services.trips.response.guest_response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class TripsGuestResponse extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("guests")
    private List<GuestsResponse> guestsResponseList = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    public TripsGuestResponse() {
    }

    protected TripsGuestResponse(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(guestsResponseList, GuestsResponse.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(guestsResponseList);
        dest.writeList(links);
    }

    public static final Creator<TripsGuestResponse> CREATOR = new Creator<TripsGuestResponse>() {
        @Override
        public TripsGuestResponse createFromParcel(Parcel in) {
            return new TripsGuestResponse(in);
        }

        @Override
        public TripsGuestResponse[] newArray(int size) {
            return new TripsGuestResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<GuestsResponse> getGuestsResponseList() {
        return guestsResponseList;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public void setGuestsResponseList(List<GuestsResponse> guestsResponseList) {
        this.guestsResponseList = guestsResponseList;
    }
}
