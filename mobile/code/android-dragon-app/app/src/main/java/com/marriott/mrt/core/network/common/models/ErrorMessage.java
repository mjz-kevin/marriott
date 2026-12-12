package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/18/16.
 */
public class ErrorMessage extends GsonObject implements Parcelable {

    @SerializedName("type")
    private String type;

    @SerializedName("field")
    private String field;

    @SerializedName("message")
    private String message;

    @SerializedName("details")
    private String details;

    protected ErrorMessage(Parcel in) {
        this.type = in.readString();
        this.field = in.readString();
        this.message = in.readString();
        this.details = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(type);
        dest.writeString(field);
        dest.writeString(message);
        dest.writeString(details);
    }

    public static final Creator<ErrorMessage> CREATOR = new Creator<ErrorMessage>() {
        @Override
        public ErrorMessage createFromParcel(Parcel in) {
            return new ErrorMessage(in);
        }

        @Override
        public ErrorMessage[] newArray(int size) {
            return new ErrorMessage[size];
        }
    };

    public String getType() {
        return type;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }

    public String getDetails() {
        return details;
    }
}
