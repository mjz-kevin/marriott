package com.marriott.mrt.core.network.services.consumers.common.models.room_preferences;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.products.response.AddOns;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/26/16.
 */
public class RoomPreferences extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("roomPreferencePriority")
    private Type preferencePriority;

    @SerializedName("preferences")
    private List<AddOns> roomPreferences = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected RoomPreferences(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.preferencePriority = in.readParcelable(Type.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
        in.readList(roomPreferences, AddOns.class.getClassLoader());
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
        dest.writeParcelable(preferencePriority, flags);
        dest.writeList(links);
        dest.writeList(roomPreferences);
    }

    public static final Creator<RoomPreferences> CREATOR = new Creator<RoomPreferences>() {
        @Override
        public RoomPreferences createFromParcel(Parcel in) {
            return new RoomPreferences(in);
        }

        @Override
        public RoomPreferences[] newArray(int size) {
            return new RoomPreferences[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getPreferencePriority() {
        return preferencePriority;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public List<AddOns> getRoomPreferences() {
        return roomPreferences;
    }
}
