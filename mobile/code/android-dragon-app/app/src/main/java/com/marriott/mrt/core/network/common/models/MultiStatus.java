package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/28/16.
 */
public class MultiStatus extends GsonObject implements Parcelable {

    // used by CacheUtils to find MultiStatus 'include' elements
    public static final String KEY_ID = "id";

    @SerializedName(KEY_ID)
    private String id;

    @SerializedName("status")
    private String status;

    @SerializedName("error")
    private String error;

    @SerializedName("messages")
    private List<ErrorMessage> messages = new ArrayList<>();

    public MultiStatus() {

    }

    protected MultiStatus(Parcel in) {
        this.id = in.readString();
        this.status = in.readString();
        this.error = in.readString();
        in.readList(messages, ErrorMessage.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(status);
        dest.writeString(error);
        dest.writeList(messages);
    }

    public static final Creator<MultiStatus> CREATOR = new Creator<MultiStatus>() {
        @Override
        public MultiStatus createFromParcel(Parcel in) {
            return new MultiStatus(in);
        }

        @Override
        public MultiStatus[] newArray(int size) {
            return new MultiStatus[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<ErrorMessage> getMessages() {
        return messages;
    }

    public void setId(String id) {
        this.id = id;
    }
}
