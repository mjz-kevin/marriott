package com.marriott.mrt.core.network.services.contents.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 2/10/17.
 */

public class Rules extends GsonObject implements Parcelable {

    @SerializedName("character.requirement.form.text")
    private String characterRequirement;

    @SerializedName("upper.case.required.form.text")
    private String upperCaseRequirement;

    @SerializedName("lower.case.required.form.text")
    private String lowerCaseRequirement;

    @SerializedName("number.special.character.required.form.text")
    private String specialCharacterRequirement;

    @SerializedName("password.matches.number.special.character.required.form.textwith.history")
    private String numberOrAcceptableCharsRequirement;

    @SerializedName("password.matches.with.history")
    private String passwordMatchesWithHistoryRequirement;

    protected Rules(Parcel in) {
        characterRequirement = in.readString();
        upperCaseRequirement = in.readString();
        lowerCaseRequirement = in.readString();
        specialCharacterRequirement = in.readString();
        numberOrAcceptableCharsRequirement = in.readString();
        passwordMatchesWithHistoryRequirement = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(characterRequirement);
        dest.writeString(characterRequirement);
        dest.writeString(characterRequirement);
        dest.writeString(characterRequirement);
        dest.writeString(characterRequirement);
        dest.writeString(characterRequirement);
    }

    public static final Creator<Rules> CREATOR = new Creator<Rules>() {
        @Override
        public Rules createFromParcel(Parcel in) {
            return new Rules(in);
        }

        @Override
        public Rules[] newArray(int size) {
            return new Rules[size];
        }
    };

    public String getCharacterRequirement() {
        return characterRequirement;
    }

    public String getUpperCaseRequirement() {
        return upperCaseRequirement;
    }

    public String getLowerCaseRequirement() {
        return lowerCaseRequirement;
    }

    public String getSpecialCharacterRequirement() {
        return specialCharacterRequirement;
    }

    public String getNumberOrAcceptableCharsRequirement() {
        return numberOrAcceptableCharsRequirement;
    }

    public String getPasswordMatchesWithHistoryRequirement() {
        return passwordMatchesWithHistoryRequirement;
    }
}
