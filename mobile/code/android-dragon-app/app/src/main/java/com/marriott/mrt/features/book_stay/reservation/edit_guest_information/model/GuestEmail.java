package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import com.google.gson.annotations.SerializedName;

import org.apache.commons.lang3.StringUtils;

/**
 * Created by M1039916 on 4/12/2017.
 */

public class GuestEmail {

    @SerializedName("address")
    private String mAddress;

    @SerializedName("primary")
    private boolean mPrimary;

    public GuestEmail(String emailAddress, boolean isPrimary) {
        mAddress = emailAddress;
        mPrimary = isPrimary;
    }

    public String getEmailAddress() {
        return mAddress != null ? mAddress : StringUtils.EMPTY;
    }

    public void setEmailAddress(String emailAddress) {
        mAddress = emailAddress;
    }

    public boolean isPrimary() {
        return mPrimary;
    }

}
