package com.marriott.mrt.core.network.services.trips.response.basic_information;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/26/16.
 */
public class TripsBasicInformation extends IncludeResponse implements Parcelable {

    private static final String TAG = TripsBasicInformation.class.getSimpleName();

    public static final String STATUS_RESERVATION_RESERVED = "Reserved";
    public static final String STATUS_RESERVATION_WAITLISTED = "Waitlisted";

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("status")
    private Type status;

    @SerializedName("confirmationNumber")
    private String confirmationNumber;

    @SerializedName("cancellationNumber")
    private String cancellationNumber;

    @SerializedName("startDate")
    private String startDate;

    @SerializedName("endDate")
    private String endDate;

    @SerializedName("lengthOfStay")
    private Integer lengthOfStay;

    @SerializedName("rewardsNumber")
    private String rewardsNumber;

    @SerializedName("isRedemption")
    private boolean isRedemption;

    @SerializedName("certificatesAttached")
    private boolean certificatesAttached;

    @SerializedName("isCancellable")
    private boolean isCancellable;

    @SerializedName("isModifiable")
    private boolean isModifiable;

    @SerializedName("emailAddress")
    private String emailAddress;

    @SerializedName("creationDate")
    private String creationDate;

    @SerializedName("cms")
    private String cms;

    @SerializedName("pms")
    private String pms;

    @SerializedName("SVOOwner")
    private boolean sVOOwner;

    @SerializedName("CreatorId")
    private String creatorId;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    @SerializedName("groupNumber")
    private String groupNumber;

    public TripsBasicInformation() {
    }

    private TripsBasicInformation(Parcel in) {
        super(in);

        this.id = in.readString();
        this.href = in.readString();
        this.status = in.readParcelable(Type.class.getClassLoader());
        this.confirmationNumber = in.readString();
        this.cancellationNumber = in.readString();
        this.startDate = in.readString();
        this.endDate = in.readString();
        this.lengthOfStay = (Integer) in.readValue(Integer.class.getClassLoader());
        this.rewardsNumber = in.readString();
        this.isRedemption = (in.readInt() == 1);
        this.certificatesAttached = (in.readInt() == 1);
        this.isCancellable = (in.readInt() == 1);
        this.isModifiable = (in.readInt() == 1);
        this.emailAddress = in.readString();
        this.creationDate = in.readString();
        this.cms = in.readString();
        this.pms = in.readString();
        in.readList(links, InternalLink.class.getClassLoader());
        this.sVOOwner = in.readByte() != 0;
        this.creatorId = in.readString();
        this.groupNumber = in.readString();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeParcelable(status, flags);
        dest.writeString(confirmationNumber);
        dest.writeString(cancellationNumber);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeValue(lengthOfStay);
        dest.writeString(rewardsNumber);
        dest.writeInt(isRedemption ? 1 : 0);
        dest.writeInt(certificatesAttached ? 1 : 0);
        dest.writeInt(isCancellable ? 1 : 0);
        dest.writeInt(isModifiable ? 1 : 0);
        dest.writeString(emailAddress);
        dest.writeString(creationDate);
        dest.writeString(cms);
        dest.writeString(pms);
        dest.writeList(links);
        dest.writeByte((byte) (sVOOwner ? 1 : 0));
        dest.writeString(creatorId);
        dest.writeString(groupNumber);
    }

    public static final Creator<TripsBasicInformation> CREATOR = new Creator<TripsBasicInformation>() {
        @Override
        public TripsBasicInformation createFromParcel(Parcel in) {
            return new TripsBasicInformation(in);
        }

        @Override
        public TripsBasicInformation[] newArray(int size) {
            return new TripsBasicInformation[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Type getStatus() {
        return status;
    }

    public String getConfirmationNumber() {
        return confirmationNumber;
    }

    public String getRewardsNumber() {
        return rewardsNumber;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public String getCancellationNumber() {
        return cancellationNumber;
    }

    public String setCancellationNumber(String cancelNumber) {
        return cancellationNumber = cancelNumber;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public Integer getLengthOfStay() {
        return lengthOfStay;
    }

    public boolean isRedemption() {
        return isRedemption;
    }

    public boolean isCertificatesAttached() {
        return certificatesAttached;
    }

    public boolean isCancellable() {
        return isCancellable;
    }

    public boolean isModifiable() {
        return isModifiable;
    }

    public boolean isVistanaOwner() {
        return sVOOwner;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public String getCms() {
        return cms;
    }

    public String getPms() {
        return pms;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public String getGroupNumber() {
        return groupNumber;
    }

    public void setConfirmationNumber(String confirmationNumber) {
        this.confirmationNumber = confirmationNumber;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public void setCancellable(boolean isCancellable) {
        this.isCancellable = isCancellable;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public void setsVOOwner(boolean sVOOwner) {
        this.sVOOwner = sVOOwner;
    }

    public void setLengthOfStay(Integer lengthOfStay) {
        this.lengthOfStay = lengthOfStay;
    }

    public void setRedemption(boolean redemption) {
        isRedemption = redemption;
    }

    public void setModifiable(boolean modifiable) {
        isModifiable = modifiable;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public void setLinks(List<InternalLink> links) {
        this.links = links;
    }

    public void setGroupNumber(String groupNumber) {
        this.groupNumber = groupNumber;
    }
}
