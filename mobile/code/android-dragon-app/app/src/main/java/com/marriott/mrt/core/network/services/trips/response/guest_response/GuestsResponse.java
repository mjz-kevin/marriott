package com.marriott.mrt.core.network.services.trips.response.guest_response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Email;
import com.marriott.mrt.core.network.services.common.models.Name;
import com.marriott.mrt.core.network.services.common.models.Phone;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class GuestsResponse extends GsonObject implements Parcelable {

    @SerializedName("primary")
    private Boolean primary;

    @SerializedName("rewardsNumber")
    private String rewardsNumber;

    @SerializedName("numberInParty")
    private Integer numberInParty;

    // TODO: Find out what this is actually a list of. When building, it was an empty list
    @SerializedName("childAges")
    private List<Integer> childAgesList = new ArrayList<>();

    @SerializedName("name")
    private Name name;

    @SerializedName("phones")
    private List<Phone> phoneResponseList = new ArrayList<>();

    @SerializedName("emails")
    private List<Email> emailsList = new ArrayList<>();

    @SerializedName("addresses")
    private List<GuestsAddress> addressList = new ArrayList<>();

    @SerializedName("estimatedTimeOfDeparture")
    private String estimatedTimeOfDeparture;

    @SerializedName("hasUserSetCheckOutTime")
    private Boolean hasUserSetCheckOutTime;

    public GuestsResponse() {

    }

    protected GuestsResponse(Parcel in) {
        this.primary = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.rewardsNumber = in.readString();
        this.numberInParty = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(childAgesList, Integer.class.getClassLoader());
        this.name = in.readParcelable(Name.class.getClassLoader());
        in.readList(phoneResponseList, Phone.class.getClassLoader());
        in.readList(emailsList, Email.class.getClassLoader());
        in.readList(addressList, GuestsAddress.class.getClassLoader());
        this.estimatedTimeOfDeparture = in.readString();
        this.hasUserSetCheckOutTime = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(primary);
        dest.writeString(rewardsNumber);
        dest.writeValue(numberInParty);
        dest.writeList(childAgesList);
        dest.writeParcelable(name, flags);
        dest.writeList(phoneResponseList);
        dest.writeList(emailsList);
        dest.writeList(addressList);
        dest.writeString(estimatedTimeOfDeparture);
        dest.writeValue(hasUserSetCheckOutTime);
    }

    public static final Creator<GuestsResponse> CREATOR = new Creator<GuestsResponse>() {
        @Override
        public GuestsResponse createFromParcel(Parcel in) {
            return new GuestsResponse(in);
        }

        @Override
        public GuestsResponse[] newArray(int size) {
            return new GuestsResponse[size];
        }
    };

    public void setEmailsList(List<Email> emailsList) {
        this.emailsList = emailsList;
    }

    public Boolean getPrimary() {
        return primary;
    }

    public String getRewardsNumber() {
        return rewardsNumber;
    }

    public Integer getNumberInParty() {
        return numberInParty;
    }

    public List<Integer> getChildAgesList() {
        return childAgesList;
    }

    public Name getName() {
        return name;
    }

    public List<Phone> getPhoneResponseList() {
        return phoneResponseList;
    }

    public List<Email> getEmailsList() {
        return emailsList;
    }

    public List<GuestsAddress> getAddressList() {
        return addressList;
    }

    public String getEstimatedTimeOfDeparture() {
        return estimatedTimeOfDeparture;
    }

    public Boolean getHasUserSetCheckOutTime() {
        return hasUserSetCheckOutTime;
    }

    public void setName(Name name) {
        this.name = name;
    }

    public void setRewardsNumber(String rewardsNumber) {
        this.rewardsNumber = rewardsNumber;
    }

    public void setEstimatedTimeOfDeparture(String estimatedTimeOfDeparture) {
        this.estimatedTimeOfDeparture = estimatedTimeOfDeparture;
    }
}
