package com.marriott.mrt.core.network.services.trips.response.item_stay;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by vjoy121 (Vimal Joy) on 4/28/2017.
 */

public class ItemsStay extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("status")
    private Status status;

    @SerializedName("stayStatus")
    private Status stayStatus;

    @SerializedName("cms")
    private String cms;

    @SerializedName("pms")
    private String pms;

    @SerializedName("estimatedTimeOfArrival")
    private String estimatedTimeOfArrival;

    @SerializedName("estimatedTimeOfDeparture")
    private String estimatedTimeOfDeparture;

    @SerializedName("hasUserSetCheckOutTime")
    private boolean hasUserSetCheckOutTime;

    @SerializedName("mobileDiningEnabled")
    private boolean mobileDiningEnabled;

    @SerializedName("isLateCheckoutConfirmed")
    private boolean isLateCheckoutConfirmed;

    @SerializedName("currencyOption")
    private CurrencyOption currencyOption;

    @SerializedName("altPropertyCurrencyOption")
    private CurrencyOption altPropertyCurrencyOption;

    @SerializedName("digitalKeyEnabled")
    private boolean digitalKeyEnabled;

    @SerializedName("deviceLinked")
    private boolean deviceLinked;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    @SerializedName("parkingOptions")
    private List<ParkingOption> parkingOptions = new ArrayList<>();

    @SerializedName("roomInformation")
    private List<RoomInformationBlock> roomInformationList = new ArrayList<>();

    private transient RoomInformation roomInformation;

    public ItemsStay() {
    }

    protected ItemsStay(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        status = in.readParcelable(Status.class.getClassLoader());
        stayStatus = in.readParcelable(Status.class.getClassLoader());
        cms = in.readString();
        pms = in.readString();
        estimatedTimeOfArrival = in.readString();
        estimatedTimeOfDeparture = in.readString();
        hasUserSetCheckOutTime = in.readByte() != 0;
        mobileDiningEnabled = in.readByte() != 0;
        currencyOption = in.readParcelable(CurrencyOption.class.getClassLoader());
        altPropertyCurrencyOption = in.readParcelable(CurrencyOption.class.getClassLoader());
        digitalKeyEnabled = in.readByte() != 0;
        deviceLinked = in.readByte() != 0;
        in.readList(links, InternalLink.class.getClassLoader());
        in.readList(parkingOptions, ParkingOption.class.getClassLoader());
        in.readList(roomInformationList, RoomInformationBlock.class.getClassLoader());
        isLateCheckoutConfirmed = in.readByte() != 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeParcelable(status, flags);
        dest.writeParcelable(stayStatus, flags);
        dest.writeString(cms);
        dest.writeString(pms);
        dest.writeString(estimatedTimeOfArrival);
        dest.writeString(estimatedTimeOfDeparture);
        dest.writeByte((byte) (hasUserSetCheckOutTime ? 1 : 0));
        dest.writeByte((byte) (mobileDiningEnabled ? 1 : 0));
        dest.writeParcelable(currencyOption, flags);
        dest.writeParcelable(altPropertyCurrencyOption, flags);
        dest.writeByte((byte) (digitalKeyEnabled ? 1 : 0));
        dest.writeByte((byte) (deviceLinked ? 1 : 0));
        dest.writeList(links);
        dest.writeList(parkingOptions);
        dest.writeList(roomInformationList);
        dest.writeByte((byte) (isLateCheckoutConfirmed ? 1 : 0));
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    public static final Creator<ItemsStay> CREATOR = new Creator<ItemsStay>() {
        @Override
        public ItemsStay createFromParcel(Parcel in) {
            return new ItemsStay(in);
        }

        @Override
        public ItemsStay[] newArray(int size) {
            return new ItemsStay[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public Status getStatus() {
        return status;
    }

    public Status getStayStatus() {
        return stayStatus;
    }

    public String getCms() {
        return cms;
    }

    public String getPms() {
        return pms;
    }

    public String getEstimatedTimeOfArrival() {
        return estimatedTimeOfArrival;
    }

    public String getEstimatedTimeOfDeparture() {
        return estimatedTimeOfDeparture;
    }

    public boolean hasUserSetCheckOutTime() {
        return hasUserSetCheckOutTime;
    }

    public boolean isMobileDiningEnabled() {
        return mobileDiningEnabled;
    }

    public CurrencyOption getCurrencyOption() {
        return currencyOption;
    }

    public CurrencyOption getAltPropertyCurrencyOption() {
        return altPropertyCurrencyOption;
    }

    public boolean isDigitalKeyEnabled() {
        return digitalKeyEnabled;
    }

    public boolean isDeviceLinked() {
        return deviceLinked;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public List<ParkingOption> getParkingOptions() {
        return parkingOptions;
    }

    public void setCms(String cms) {
        this.cms = cms;
    }

    public boolean isLateCheckoutConfirmed() {
        return isLateCheckoutConfirmed;
    }

    public List<RoomInformationBlock> getRoomInformationList() {
        return roomInformationList;
    }

    public RoomInformation getRoomInformation() {
        if (roomInformation == null) {
            roomInformation = new RoomInformation(roomInformationList);
        }
        return roomInformation;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setStayStatus(Status stayStatus) {
        this.stayStatus = stayStatus;
    }

    public void setPms(String pms) {
        this.pms = pms;
    }

    public void setEstimatedTimeOfArrival(String estimatedTimeOfArrival) {
        this.estimatedTimeOfArrival = estimatedTimeOfArrival;
    }

    public void setEstimatedTimeOfDeparture(String estimatedTimeOfDeparture) {
        this.estimatedTimeOfDeparture = estimatedTimeOfDeparture;
    }

    public void setHasUserSetCheckOutTime(boolean hasUserSetCheckOutTime) {
        this.hasUserSetCheckOutTime = hasUserSetCheckOutTime;
    }

    public void setMobileDiningEnabled(boolean mobileDiningEnabled) {
        this.mobileDiningEnabled = mobileDiningEnabled;
    }

    public void setLateCheckoutConfirmed(boolean lateCheckoutConfirmed) {
        isLateCheckoutConfirmed = lateCheckoutConfirmed;
    }

    public void setCurrencyOption(CurrencyOption currencyOption) {
        this.currencyOption = currencyOption;
    }

    public void setAltPropertyCurrencyOption(CurrencyOption altPropertyCurrencyOption) {
        this.altPropertyCurrencyOption = altPropertyCurrencyOption;
    }

    public void setDigitalKeyEnabled(boolean digitalKeyEnabled) {
        this.digitalKeyEnabled = digitalKeyEnabled;
    }

    public void setDeviceLinked(boolean deviceLinked) {
        this.deviceLinked = deviceLinked;
    }

    public void setLinks(List<InternalLink> links) {
        this.links = links;
    }

    public void setParkingOptions(List<ParkingOption> parkingOptions) {
        this.parkingOptions = parkingOptions;
    }

    public void setRoomInformationList(List<RoomInformationBlock> roomInformationList) {
        this.roomInformationList = roomInformationList;
    }
}
