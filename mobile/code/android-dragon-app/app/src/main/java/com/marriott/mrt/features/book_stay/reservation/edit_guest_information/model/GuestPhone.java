package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.util.StringConstants;

/**
 * Created by M1039916 on 4/12/2017.
 */

public class GuestPhone {

    @SerializedName("number")
    private String mPhoneNumber;

    @SerializedName("type")
    private BaseType mType;

    @SerializedName("country")
    private BaseType mCountry;

    public GuestPhone(String phoneNumber, String code) {
        this.mPhoneNumber = phoneNumber;
        this.mType = new BaseType(code);
    }

    public GuestPhone(String phoneNumber, String code, String countryCode) {
        this.mPhoneNumber = phoneNumber;
        this.mType = new BaseType(code);
        this.mCountry = new BaseType(countryCode);
    }

    public String getPhoneNumber() {
        return mPhoneNumber != null ? mPhoneNumber : StringConstants.EMPTY_STRING;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.mPhoneNumber = phoneNumber;
    }

    public BaseType getType() {
        return mType;
    }

    public void setType(BaseType type) {
        mType = type;
    }

    public BaseType getCountry() {
        return mCountry;
    }

    public void setCountry(BaseType country) {
        mCountry = country;
    }
}
