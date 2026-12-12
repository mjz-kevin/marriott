package com.marriott.mrt.features.join.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.marriott.mrt.core.network.services.consumers.common.models.rewards.Rewards;

import java.util.ArrayList;

/**
 * Created by anall271 on 7/6/17.
 */

public class JoinInformation implements Parcelable{

    private Name mName;
    private LocalName mLocalName;
    private String mPassword;
    private ContactInformation mContactInformation;
    private ArrayList<CommunicationPreference> mCommunicationPreferences;
    private Rewards mRewards;

    protected JoinInformation(Parcel in) {
        mName = in.readParcelable(Name.class.getClassLoader());
        mLocalName = in.readParcelable(LocalName.class.getClassLoader());
        mPassword = in.readString();
        mContactInformation = in.readParcelable(ContactInformation.class.getClassLoader());
        mCommunicationPreferences = in.createTypedArrayList(CommunicationPreference.CREATOR);
    }

    public static final Creator<JoinInformation> CREATOR = new Creator<JoinInformation>() {
        @Override
        public JoinInformation createFromParcel(Parcel in) {
            return new JoinInformation(in);
        }

        @Override
        public JoinInformation[] newArray(int size) {
            return new JoinInformation[size];
        }
    };

    public Name getName() {
        return mName;
    }

    public void setName(Name name) {
        mName = name;
    }

    public LocalName getLocalName() {
        return mLocalName;
    }

    public void setLocalName(LocalName localName) {
        mLocalName = localName;
    }

    public String getPassword() {
        return mPassword;
    }

    public void setPassword(String password) {
        mPassword = password;
    }

    public ContactInformation getContactInformation() {
        return mContactInformation;
    }

    public void setContactInformation(ContactInformation contactInformation) {
        mContactInformation = contactInformation;
    }

    public ArrayList<CommunicationPreference> getCommunicationPreferences() {
        return mCommunicationPreferences;
    }

    public void setCommunicationPreferences(ArrayList<CommunicationPreference> communicationPreferences) {
        mCommunicationPreferences = communicationPreferences;
    }

    public Rewards getRewards() {
        return mRewards;
    }

    public void setRewards(Rewards rewards) {
        mRewards = rewards;
    }

    public JoinInformation(Name name, LocalName localName, String password,
            ContactInformation contactInformation, ArrayList<CommunicationPreference> communicationPreferences) {
        mName = name;
        mLocalName = localName;
        mPassword = password;
        mContactInformation = contactInformation;
        mCommunicationPreferences = communicationPreferences;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mName, flags);
        dest.writeParcelable(mLocalName, flags);
        dest.writeString(mPassword);
        dest.writeParcelable(mContactInformation, flags);
        dest.writeTypedList(mCommunicationPreferences);
    }
}
