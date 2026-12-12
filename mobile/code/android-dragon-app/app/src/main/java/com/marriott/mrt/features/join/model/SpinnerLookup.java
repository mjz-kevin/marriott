package com.marriott.mrt.features.join.model;

import com.google.gson.annotations.SerializedName;

import java.util.Objects;

/**
 * Created by jmcbride on 1/31/17.
 *
 *  NOTE: This file is now being used outside of ..features.join and should be moved to a more general model location
 */

public class SpinnerLookup {

    // members
    @SerializedName("code")
    private String mCode;

    @SerializedName("description")
    private String mDescription;

    @SerializedName("label")
    private String mlabel;

    // constructor
    public SpinnerLookup(String code, String description, String label) {
        this.mCode = code;
        this.mDescription = description;
        this.mlabel = label;
    }

    public SpinnerLookup(String code, String description) {
        this.mCode = code;
        this.mDescription = description;
    }

    public SpinnerLookup(String code) {
        this.mCode = code;
    }

    // accessors
    public String getCode() {
        return mCode;
    }

    public void setCode(String code) {
        mCode = code;
    }

    public String getDescription() {
        return mDescription;
    }

    public void setDescription(String description) {
        mDescription = description;
    }

    @Override
    public String toString() {
        return mDescription;
    }

    public String getLabel() {
        return mlabel;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mCode, mDescription, mlabel);
    }

    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof SpinnerLookup) {
            final SpinnerLookup other = (SpinnerLookup) obj;
            return Objects.equals(mCode, other.mCode);
        }
        else {
            return false;
        }
    }
}
