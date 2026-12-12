package com.marriott.mrt.features.book_stay.reservation.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.services.consumers.response.ConsumersResponse;
import com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model.GuestAddress;
import com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model.GuestEmail;
import com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model.GuestPhone;
import com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model.Name;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by M1039916 on 4/12/2017.
 */
public class Guest implements Comparable<Guest>, Parcelable {

    public static final Creator<Guest> CREATOR = new Creator<Guest>() {
        @Override
        public Guest createFromParcel(Parcel in) {
            return new Guest(in);
        }

        @Override
        public Guest[] newArray(int size) {
            return new Guest[size];
        }
    };
    private static final transient int GUEST_OBJECT_DIFFERENT = -1;
    private static final transient int GUEST_OBJECT_SAME = 0;
    @SerializedName("rewardsNumber")
    private String mRewardsNumber;
    @SerializedName("name")
    private Name mName;
    @SerializedName("phones")
    private List<GuestPhone> mGuestPhones = new ArrayList<>();
    @SerializedName("primary")
    private boolean mPrimary = true;
    @SerializedName("numberInParty")
    private int mNumberInParty;
    @SerializedName("emails")
    private List<GuestEmail> mGuestEmails = new ArrayList<>();
    @SerializedName("addresses")
    private List<GuestAddress> mGuestAddresses = new ArrayList<>();
    private transient ConsumersResponse mConsumersResponse;
    private transient boolean mUseAlternateEmail;
    private transient boolean mSaveToProfileFlag;
    private transient int FIRST_INDEX = 0;
    private transient int SECOND_INDEX = 1;

    public Guest(String rewardsNumber, Name name, List<GuestEmail> guestEmails,
                 List<GuestAddress> guestAddresses, List<GuestPhone> guestPhones, boolean useAlternateEmail,
                 boolean saveToProfileFlag) {
        mGuestPhones = guestPhones;
        mName = name;
        mGuestEmails = guestEmails;
        mRewardsNumber = rewardsNumber;
        mGuestAddresses = guestAddresses;
        mUseAlternateEmail = useAlternateEmail;
        mSaveToProfileFlag = saveToProfileFlag;
    }

    public Guest() {
        super();
    }

    protected Guest(Parcel in) {
        mRewardsNumber = in.readString();
    }

    public List<GuestAddress> getAddress() {
        return mGuestAddresses;
    }

    public void setAddress(List<GuestAddress> guestAddresses) {
        mGuestAddresses = guestAddresses;
    }

    public List<GuestPhone> getPhone() {
        return mGuestPhones;
    }

    public void setPhone(List<GuestPhone> guestPhones) {
        mGuestPhones = guestPhones;
    }

    public Name getName() {
        return mName;
    }

    public void setName(Name name) {
        mName = name;
    }

    public List<GuestEmail> getEmailList() {
        return mGuestEmails;
    }

    public void setEmailList(List<GuestEmail> guestEmails) {
        mGuestEmails = guestEmails;
    }

    public String getRewardsNumber() {
        return mRewardsNumber != null ? mRewardsNumber : StringUtils.EMPTY;
    }

    public void setRewardsNumber(String rewardsNumber) {
        mRewardsNumber = rewardsNumber;
    }

    public ConsumersResponse getConsumersResponse() {
        return mConsumersResponse;
    }

    public void setConsumersResponse(ConsumersResponse consumersResponse) {
        mConsumersResponse = consumersResponse;
    }

    public int getNumberInParty() {
        return mNumberInParty;
    }

    public void setNumberInParty(int numberInParty) {
        this.mNumberInParty = numberInParty;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mRewardsNumber);
    }

    public boolean useAlternateEmail() {
        return mUseAlternateEmail;
    }

    public void setUseAlternateEmail(boolean useAlternateEmail) {
        mUseAlternateEmail = useAlternateEmail;
    }

    public boolean isSaveToProfileFlag() {
        return mSaveToProfileFlag;
    }

    public void setSaveToProfileFlag(boolean saveToProfileFlag) {
        mSaveToProfileFlag = saveToProfileFlag;
    }

    @Override
    public int compareTo(Guest inputGuest) {

        if (inputGuest == null) {
            return GUEST_OBJECT_DIFFERENT;
        }
        /*if the user has not entered a phone number in the join in screen but
        enters a phone number in the edit guest info screen
        then the phone number list sizes would be different*/
        if (mGuestPhones.size() != inputGuest.getPhone().size()) {
            return GUEST_OBJECT_DIFFERENT;
        }
        /*phone number needs to be validated only if phone numbers have been entered
         ie. the phone number list size > 0 */
        if (mGuestPhones.size() > 0 && inputGuest.getPhone().size() > 0
                && !(StringUtils.equalsIgnoreCase(mGuestPhones.get(FIRST_INDEX).getPhoneNumber(),
                inputGuest.getPhone().get(FIRST_INDEX).getPhoneNumber()))) {
            return GUEST_OBJECT_DIFFERENT;
        }
        if (mGuestEmails.size() != inputGuest.getEmailList().size()) {
            return GUEST_OBJECT_DIFFERENT;
        }
        if (mGuestEmails.size() > 0 && inputGuest.getEmailList().size() > 0) {
            for (int i = 0; i < mGuestEmails.size(); i++) {
                if (!StringUtils.equalsIgnoreCase(mGuestEmails.get(i).getEmailAddress(),
                        inputGuest.getEmailList().get(i).getEmailAddress())) {
                    return GUEST_OBJECT_DIFFERENT;
                }
            }
        }
        if (mSaveToProfileFlag != inputGuest.isSaveToProfileFlag()) {
            return GUEST_OBJECT_DIFFERENT;
        }
        if (StringUtils.equalsIgnoreCase(mName.getGivenName(), inputGuest.getName().getGivenName())
                && StringUtils.equalsIgnoreCase(mName.getSurname(), inputGuest.getName().getSurname())
                && mGuestAddresses != null && !mGuestAddresses.isEmpty()
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getLine1(),
                inputGuest.getAddress().get(FIRST_INDEX).getLine1())
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getLine2(),
                inputGuest.getAddress().get(FIRST_INDEX).getLine2())
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getCity(),
                inputGuest.getAddress().get(FIRST_INDEX).getCity())
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getStateProvince(),
                inputGuest.getAddress().get(FIRST_INDEX).getStateProvince())
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getCountry().getCode(),
                inputGuest.getAddress().get(FIRST_INDEX).getCountry().getCode())
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getPostalCode(),
                inputGuest.getAddress().get(FIRST_INDEX).getPostalCode())
                && StringUtils.equalsIgnoreCase(mGuestAddresses.get(FIRST_INDEX).getType().getCode(),
                inputGuest.getAddress().get(FIRST_INDEX).getType().getCode())) {
            return GUEST_OBJECT_SAME;
        } else {
            return GUEST_OBJECT_DIFFERENT;
        }

    }
}
