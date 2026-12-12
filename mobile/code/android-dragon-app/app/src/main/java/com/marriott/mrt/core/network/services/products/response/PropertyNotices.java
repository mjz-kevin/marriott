package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 1/23/17.
 */

public class PropertyNotices extends IncludeResponse {

    @SerializedName("messages")
    private List<HotelMessage> messages = new ArrayList<>();;

    public PropertyNotices() {
    }

    protected PropertyNotices(Parcel in) {
        super(in);
        in.readList(messages, HotelMessage.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(messages);
    }

    public static final Creator<PropertyNotices> CREATOR = new Creator<PropertyNotices>() {
        @Override
        public PropertyNotices createFromParcel(Parcel in) {
            return new PropertyNotices(in);
        }

        @Override
        public PropertyNotices[] newArray(int size) {
            return new PropertyNotices[size];
        }
    };

    public List<HotelMessage> getHotelMessages() {
        return messages;
    }

    public void setMessages(List<HotelMessage> messages) {
        this.messages = messages;
    }
}
