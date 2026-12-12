package com.marriott.mrt.core.network.services.consumers.common.models.combine_accounts;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by bkott174 on 6/6/2018.
 */

public class LinkedAccounts extends GsonObject implements Parcelable {
    @SerializedName("type")
    private Type mType;

    @SerializedName("destinationNumber")
    private String mDestinationNumber;

    @SerializedName("sourceNumber")
    private String mSourceNumber;

    @SerializedName("linkDate")
    private String mLinkDate;

    protected LinkedAccounts(Parcel in) {
        mType = in.readParcelable(Type.class.getClassLoader());
        mSourceNumber = in.readString();
        mDestinationNumber = in.readString();
        mLinkDate = in.readString();
    }

    public static final Creator<LinkedAccounts> CREATOR = new Creator<LinkedAccounts>() {
        @Override
        public LinkedAccounts createFromParcel(Parcel in) {
            return new LinkedAccounts(in);
        }

        @Override
        public LinkedAccounts[] newArray(int size) {
            return new LinkedAccounts[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mType, flags);
        dest.writeString(mSourceNumber);
        dest.writeString(mDestinationNumber);
        dest.writeString(mLinkDate);
    }

    public Type getType() {
        return mType;
    }

    public void setType(Type type) {
        mType = type;
    }

    public String getSourceNumber() {
        return mSourceNumber;
    }

    public void setSourceNumber(String sourceNumber) {
        mSourceNumber = sourceNumber;
    }

    public String getDestinationNumber() {
        return mDestinationNumber;
    }

    public void setDestinationNumber(String destinationNumber) {
        mDestinationNumber = destinationNumber;
    }

    public String getLinkDate() {
        return mLinkDate;
    }

    public void setLinkDate(String linkDate) {
        mLinkDate = linkDate;
    }

}
