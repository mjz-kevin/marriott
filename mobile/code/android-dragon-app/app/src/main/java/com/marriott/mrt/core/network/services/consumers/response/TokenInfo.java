package com.marriott.mrt.core.network.services.consumers.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

import org.apache.commons.lang3.StringUtils;

public class TokenInfo extends GsonObject implements Parcelable {

    @SerializedName("type")
    private Type tokenType;

    @SerializedName("access_token")
    private String accessToken;

    @SerializedName("expires_in")
    private String expiresIn;

    protected TokenInfo(Parcel in) {
        tokenType = in.readParcelable(Type.class.getClassLoader());
        accessToken = in.readString();
        expiresIn = in.readString();
    }

    public static final Creator<TokenInfo> CREATOR = new Creator<TokenInfo>() {
        @Override
        public TokenInfo createFromParcel(Parcel in) {
            return new TokenInfo(in);
        }

        @Override
        public TokenInfo[] newArray(int size) {
            return new TokenInfo[size];
        }
    };

    public Type getTokenType() {
        return tokenType;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public long getExpiresIn() {
        return !StringUtils.isEmpty(expiresIn) ? Long.parseLong(expiresIn) : 0l;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(tokenType, flags);
        dest.writeString(accessToken);
        dest.writeString(expiresIn);
    }
}