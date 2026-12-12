package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import com.google.gson.annotations.SerializedName;

/**
 * Created by M1039916 on 4/12/2017.
 */

public class GuestAddress {

    @SerializedName("type")
    private Type type;

    @SerializedName("line1")
    private String line1;

    @SerializedName("line2")
    private String line2;

    @SerializedName("city")
    private String city;

    @SerializedName("stateProvince")
    private String stateProvince;

    @SerializedName("postalCode")
    private String postalCode;

    @SerializedName("country")
    private Type country;

    @SerializedName("local")
    private LocalAddress local;

    public GuestAddress() {

    }

    public GuestAddress(Type type, String line1, String line2, String city, String stateProvince, String postalCode, Type country) {
        this.type = type;
        this.line1 = line1;
        this.line2 = line2;
        this.city = city;
        this.stateProvince = stateProvince;
        this.postalCode = postalCode;
        this.country = country;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public String getLine2() {
        return line2;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public BaseType getCountry() {
        return  country;
    }

    public Type getCountryType() {
        return  country;
    }

    public void setCountry(Type country) {
        this.country = country;
    }

    public LocalAddress getLocalAddress() {
        return local;
    }

    public void setLocalAddress(LocalAddress local) {
        this.local = local;
    }
}
