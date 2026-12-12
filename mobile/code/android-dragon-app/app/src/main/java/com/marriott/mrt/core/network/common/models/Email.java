package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 7/22/16.
 */
public class Email extends GsonObject implements Parcelable {

    @SerializedName("address")
    private String address;

    @SerializedName("primary")
    private Boolean primary;

    @SerializedName("format")
    private Type format;

    @SerializedName("valid")
    private Boolean valid;

    @SerializedName("suspendEmailCommunications")
    private Boolean suspendEmailCommunications;

    public Email(String emailAddress, boolean isPrimary, Type formatType, boolean isValid,
            boolean isSuspendEmailCommunications) {
        this.address = emailAddress;
        this.primary = isPrimary;
        this.format = formatType;
        this.valid = isValid;
        this.suspendEmailCommunications = isSuspendEmailCommunications;
    }

    protected Email(Parcel in) {
        this.address = in.readString();
        this.primary = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.format = in.readParcelable(Type.class.getClassLoader());
        this.valid = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.suspendEmailCommunications = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(address);
        dest.writeValue(primary);
        dest.writeParcelable(format, flags);
        dest.writeValue(valid);
        dest.writeValue(suspendEmailCommunications);
    }

    public static final Creator<Email> CREATOR = new Creator<Email>() {
        @Override
        public Email createFromParcel(Parcel in) {
            return new Email(in);
        }

        @Override
        public Email[] newArray(int size) {
            return new Email[size];
        }
    };

    public String getAddress() {
        return address;
    }

    public Boolean getPrimary() {
        return primary;
    }

    public Boolean getValid() {
        return valid;
    }

    @Nullable
    public Type getFormat() {
        return format;
    }

    public Boolean getSuspendEmailCommunications() {
        return suspendEmailCommunications;
    }
}
