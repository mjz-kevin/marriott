package com.marriott.mrt.core.network.services.mobile_key.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.KeyValue;

import java.util.List;

/**
 * @deprecated
 * Use ReportMobileKeyDownloadBuilder to report digital key download with DTT
 * Use ReportMobileKeyUsedBuilder to report digital key used with DTT
 */
@Deprecated
public class MPGMobileKeyReportingBodyParams extends GsonObject {

    @SerializedName("deviceId")
    private String deviceId;

    @SerializedName("hotelCode")
    private String hotelCode;

    @SerializedName("confirmationNumber")
    private String confirmationNumber;

    @SerializedName("altCustID")
    private String altCustID;

    @SerializedName("lockVendor")
    private String lockVendor;

    @SerializedName("arrivalDate")
    private String arrivalDate;

    @SerializedName("departureDate")
    private String departureDate;

    @SerializedName("transactionType")
    private String transactionType;

    @SerializedName("transactionStatus")
    private String transactionStatus;

    @SerializedName("transactionDateTime")
    private String transactionDateTime;

    @SerializedName("transactionDuration")
    private String transactionDuration;

    @SerializedName("additionalAttributes")
    private List<KeyValue> additionalAttributes;

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public void setHotelCode(String hotelCode) {
        this.hotelCode = hotelCode;
    }

    public void setConfirmationNumber(String confirmationNumber) {
        this.confirmationNumber = confirmationNumber;
    }

    public void setAltCustID(String altCustID) {
        this.altCustID = altCustID;
    }

    public void setLockVendor(String lockVendor) {
        this.lockVendor = lockVendor;
    }

    public void setArrivalDate(String arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    public void setDepartureDate(String departureDate) {
        this.departureDate = departureDate;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public void setTransactionDateTime(String transactionDateTime) {
        this.transactionDateTime = transactionDateTime;
    }

    public void setTransactionDuration(String transactionDuration) {
        this.transactionDuration = transactionDuration;
    }

    public void setAdditionalAttributes(List<KeyValue> additionalAttributes) {
        this.additionalAttributes = additionalAttributes;
    }
}