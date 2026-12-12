package com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.Objects;

public class MemberInformation extends GsonObject implements Parcelable {

    @SerializedName("memberId")
    private String memberId;

    @SerializedName("memberLevel")
    private String memberLevel;

    @SerializedName("memberEmailAddress")
    private String memberEmailAddress;

    @SerializedName("memberCity")
    private String memberCity;

    @SerializedName("memberCountry")
    private String memberCountry;

    @SerializedName("memberPostalCode")
    private String memberPostalCode;

    public MemberInformation(String memberId, String memberLevel, String memberEmailAddress, String memberCity, String memberCountry, String memberPostalCode) {
        this.memberId = memberId;
        this.memberLevel = memberLevel;
        this.memberEmailAddress = memberEmailAddress;
        this.memberCity = memberCity;
        this.memberCountry = memberCountry;
        this.memberPostalCode = memberPostalCode;
    }

    protected MemberInformation(Parcel in) {
        memberId = in.readString();
        memberLevel = in.readString();
        memberEmailAddress = in.readString();
        memberCity = in.readString();
        memberCountry = in.readString();
        memberPostalCode = in.readString();
    }

    public static final Creator<MemberInformation> CREATOR = new Creator<MemberInformation>() {
        @Override
        public MemberInformation createFromParcel(Parcel in) {
            return new MemberInformation(in);
        }

        @Override
        public MemberInformation[] newArray(int size) {
            return new MemberInformation[size];
        }
    };

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MemberInformation that = (MemberInformation) o;
        return Objects.equals(memberId, that.memberId) && Objects.equals(memberLevel, that.memberLevel) && Objects.equals(memberEmailAddress, that.memberEmailAddress) && Objects.equals(memberCity, that.memberCity) && Objects.equals(memberCountry, that.memberCountry) && Objects.equals(memberPostalCode, that.memberPostalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, memberLevel, memberEmailAddress, memberCity, memberCountry, memberPostalCode);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(memberId);
        dest.writeString(memberLevel);
        dest.writeString(memberEmailAddress);
        dest.writeString(memberCity);
        dest.writeString(memberCountry);
        dest.writeString(memberPostalCode);
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getMemberLevel() {
        return memberLevel;
    }

    public void setMemberLevel(String memberLevel) {
        this.memberLevel = memberLevel;
    }

    public String getMemberEmailAddress() {
        return memberEmailAddress;
    }

    public void setMemberEmailAddress(String memberEmailAddress) {
        this.memberEmailAddress = memberEmailAddress;
    }

    public String getMemberCity() {
        return memberCity;
    }

    public void setMemberCity(String memberCity) {
        this.memberCity = memberCity;
    }

    public String getMemberCountry() {
        return memberCountry;
    }

    public void setMemberCountry(String memberCountry) {
        this.memberCountry = memberCountry;
    }

    public String getMemberPostalCode() {
        return memberPostalCode;
    }

    public void setMemberPostalCode(String memberPostalCode) {
        this.memberPostalCode = memberPostalCode;
    }

}
