package com.marriott.mrt.core.network.services.consumers.common.models.combine_accounts;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by bkott174 on 6/6/2018.
 */

public class Accounts extends IncludeResponse implements Parcelable {
    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("linkedAccounts")
    private List<LinkedAccounts> mLinkedAccounts = new ArrayList<>();

    protected Accounts(Parcel in) {
        id = in.readString();
        href = in.readString();
        in.readList(mLinkedAccounts, LinkedAccounts.class.getClassLoader());
    }

    public static final Creator<Accounts> CREATOR = new Creator<Accounts>() {
        @Override
        public Accounts createFromParcel(Parcel in) {
            return new Accounts(in);
        }

        @Override
        public Accounts[] newArray(int size) {
            return new Accounts[size];
        }
    };

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(mLinkedAccounts);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public List<LinkedAccounts> getLinkedAccounts() {
        return mLinkedAccounts;
    }

    public void setLinkedAccounts(List<LinkedAccounts> linkedAccounts) {
        mLinkedAccounts = linkedAccounts;
    }

}
