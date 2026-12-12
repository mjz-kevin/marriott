package com.marriott.mrt.core.network.services.carts.post.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.LookupData;

import java.util.List;

public class Certificate extends GsonObject implements Parcelable {

    @SerializedName("matchType")
    private LookupData matchType;

    @SerializedName("certificateKey")
    private Integer certificateKey;

    @SerializedName("certificateNumber")
    private Integer certificateNumber;

    @SerializedName("associatedCertificate")
    private Integer associatedCertificateNumber;

    @SerializedName("benefitKey")
    private Integer benefitKey;

    @SerializedName("issueDate")
    private String issueDate;

    @SerializedName("expirationDate")
    private String expirationDate;

    @SerializedName("isCancellable")
    private Boolean isCancellable;

    @SerializedName("awardType")
    private LookupData awardType;

    @SerializedName("types")
    private List<LookupData> types;

    @SerializedName("points")
    private Integer points;

    @SerializedName("numberOfNights")
    private Integer numberOfNights;

    protected Certificate(Parcel in) {
        matchType = in.readParcelable(LookupData.class.getClassLoader());
        if (in.readByte() == 0) {
            certificateKey = null;
        } else {
            certificateKey = in.readInt();
        }
        if (in.readByte() == 0) {
            certificateNumber = null;
        } else {
            certificateNumber = in.readInt();
        }
        if (in.readByte() == 0) {
            associatedCertificateNumber = null;
        } else {
            associatedCertificateNumber = in.readInt();
        }
        if (in.readByte() == 0) {
            benefitKey = null;
        } else {
            benefitKey = in.readInt();
        }
        issueDate = in.readString();
        expirationDate = in.readString();
        byte tmpIsCancellable = in.readByte();
        isCancellable = tmpIsCancellable == 0 ? null : tmpIsCancellable == 1;
        awardType = in.readParcelable(LookupData.class.getClassLoader());
        types = in.createTypedArrayList(LookupData.CREATOR);
        if (in.readByte() == 0) {
            points = null;
        } else {
            points = in.readInt();
        }
        if (in.readByte() == 0) {
            numberOfNights = null;
        } else {
            numberOfNights = in.readInt();
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(matchType, flags);
        if (certificateKey == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(certificateKey);
        }
        if (certificateNumber == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(certificateNumber);
        }
        if (associatedCertificateNumber == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(associatedCertificateNumber);
        }
        if (benefitKey == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(benefitKey);
        }
        dest.writeString(issueDate);
        dest.writeString(expirationDate);
        dest.writeByte((byte) (isCancellable == null ? 0 : isCancellable ? 1 : 2));
        dest.writeParcelable(awardType, flags);
        dest.writeTypedList(types);
        if (points == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(points);
        }
        if (numberOfNights == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(numberOfNights);
        }
    }

    public static final Creator<Certificate> CREATOR = new Creator<Certificate>() {
        @Override
        public Certificate createFromParcel(Parcel in) {
            return new Certificate(in);
        }

        @Override
        public Certificate[] newArray(int size) {
            return new Certificate[size];
        }
    };

    public LookupData getMatchType() {
        return matchType;
    }

    public Integer getCertificateKey() {
        return certificateKey;
    }

    public Integer getCertificateNumber() {
        return certificateNumber;
    }

    public Integer getAssociatedCertificateNumber() {
        return associatedCertificateNumber;
    }

    public Integer getBenefitKey() {
        return benefitKey;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public Boolean getCancellable() {
        return isCancellable;
    }

    public LookupData getAwardType() {
        return awardType;
    }

    public List<LookupData> getTypes() {
        return types;
    }

    public Integer getPoints() {
        return points;
    }

    public Integer getNumberOfNights() {
        return numberOfNights;
    }
}
