package com.marriott.mrt.core.network.services.consumers.response;

import android.os.Parcel;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.List;

/**
 * @deprecated Use TripsService.fetchCRMToken() in order to retrieve the token from the CRM system
 */
@Deprecated
public class ConsumersTokenResponse extends NetworkResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("tokens")
    private List<TokenInfo> tokens;

    public ConsumersTokenResponse() {
    }

    protected ConsumersTokenResponse(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        tokens = in.createTypedArrayList(TokenInfo.CREATOR);
    }

    public static final Creator<ConsumersTokenResponse> CREATOR = new Creator<ConsumersTokenResponse>() {
        @Override
        public ConsumersTokenResponse createFromParcel(Parcel in) {
            return new ConsumersTokenResponse(in);
        }

        @Override
        public ConsumersTokenResponse[] newArray(int size) {
            return new ConsumersTokenResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<TokenInfo> getTokenInfoList() {
        return tokens;
    }

    @Override
    public int describeContents() {
        return super.describeContents();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeTypedList(tokens);
    }
}