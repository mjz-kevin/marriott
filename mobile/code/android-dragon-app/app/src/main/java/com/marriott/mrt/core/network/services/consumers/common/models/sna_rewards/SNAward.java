package com.marriott.mrt.core.network.services.consumers.common.models.sna_rewards;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

/**
 * Created by pchau561 on 1/25/18.
 */

public class SNAward implements Parcelable {

    @SerializedName("issueDate")
    private Date issueDate = new Date();

    @SerializedName("expirationDate")
    private Date expirationDate = new Date();

    @SerializedName("count")
    private Integer count = 0;

    protected SNAward(Parcel in) {
        issueDate = (Date) in.readSerializable();
        expirationDate = (Date) in.readSerializable();
        count = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeSerializable(issueDate);
        dest.writeSerializable(expirationDate);
        dest.writeValue(count);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SNAward> CREATOR = new Creator<SNAward>() {
        @Override
        public SNAward createFromParcel(Parcel in) {
            return new SNAward(in);
        }

        @Override
        public SNAward[] newArray(int size) {
            return new SNAward[size];
        }
    };

    public Date getIssueDate() {
        return issueDate;
    }

    public Date getExpirationDate() {
        return expirationDate;
    }

    public Integer getCount() {
        return count;
    }
}
