package com.marriott.mrt.core.network.services.consumers.common.models.communications;

import android.os.Parcel;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Jeremy on 6/14/18.
 */

public class GetConsumerCommunicationResponse extends NetworkResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("communicationOptions")
    private List<CommunicationOption> communicationOptions;

    public GetConsumerCommunicationResponse() {
    }

    protected GetConsumerCommunicationResponse(Parcel in) {
        super(in);
        communicationOptions = new ArrayList<>();
        this.id = in.readString();
        this.href = in.readString();
        in.readList(communicationOptions, CommunicationOption.class.getClassLoader());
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
        dest.writeList(communicationOptions);
    }

    public static final Creator<Communications> CREATOR = new Creator<Communications>() {
        @Override
        public Communications createFromParcel(Parcel in) {
            return new Communications(in);
        }

        @Override
        public Communications[] newArray(int size) {
            return new Communications[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<CommunicationOption> getCommunicationOptions() {
        return communicationOptions;
    }
}
