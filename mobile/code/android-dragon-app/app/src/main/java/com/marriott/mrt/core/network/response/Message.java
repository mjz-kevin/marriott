package com.marriott.mrt.core.network.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by amykich on 9/15/16.
 */
public class Message extends GsonObject implements Parcelable {

    @SerializedName("type")
    private String type;

    @SerializedName("field")
    private String field;

    @SerializedName("message")
    private String message;

    @SerializedName("code")
    private String code;

    @SerializedName("codedetails")
    private String codedetails;

    @SerializedName("id")
    private String id;

    public Message() {

    }

    protected Message(Parcel in) {
        type = in.readString();
        field = in.readString();
        message = in.readString();
        code = in.readString();
        codedetails = in.readString();
        id = in.readString();
    }

    public static final Creator<Message> CREATOR = new Creator<Message>() {
        @Override
        public Message createFromParcel(Parcel in) {
            return new Message(in);
        }

        @Override
        public Message[] newArray(int size) {
            return new Message[size];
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

    public String getCode() {
        return code;
    }

    public String getId() {
        return id;
    }

    public String getCodedetails() {
        return codedetails;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(type);
        dest.writeString(field);
        dest.writeString(message);
        dest.writeString(code);
        dest.writeString(codedetails);
        dest.writeString(id);
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
