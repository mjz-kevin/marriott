package com.marriott.mrt.core.network.services.trips.response.basic_information;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.services.common.models.TypeIdHref;
import com.marriott.mrt.core.network.services.products.response.QualifiedRateRestriction;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

/**
 * Created by jmcbride on 10/11/16.
 */

public class ProductsBasicInformation extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("type")
    private TypeIdHref type;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("oldRates")
    private Boolean oldRates;

    @SerializedName("representativeRoom")
    private Boolean representativeRoom;

    @SerializedName("membersOnly")
    private boolean membersOnly;

    @SerializedName("actualRoomsAvailable")
    private Integer actualRoomsAvailable;

    @SerializedName("freeCancellationUntil")
    private String freeCancellationUntil;

    @SerializedName("lengthOfStay")
    private Integer lengthOfStay;

    @Nullable
    @SerializedName("qualifiedRateRestrictions")
    private List<QualifiedRateRestriction> qualifiedRateRestrictions = new ArrayList<>();

    public ProductsBasicInformation() {
    }

    private ProductsBasicInformation(Parcel in) {
        super(in);
        this.type = in.readParcelable(TypeIdHref.class.getClassLoader());
        this.name = in.readString();
        this.description = in.readString();
        this.oldRates = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.representativeRoom = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.membersOnly = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.actualRoomsAvailable = (Integer) in.readValue(Integer.class.getClassLoader());
        this.freeCancellationUntil = in.readString();
        this.lengthOfStay = (Integer) in.readValue(Integer.class.getClassLoader());
        qualifiedRateRestrictions = new ArrayList<>();
        in.readList(qualifiedRateRestrictions, QualifiedRateRestriction.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeParcelable(type, flags);
        dest.writeString(name);
        dest.writeString(description);
        dest.writeValue(oldRates);
        dest.writeValue(representativeRoom);
        dest.writeValue(membersOnly);
        dest.writeValue(actualRoomsAvailable);
        dest.writeValue(freeCancellationUntil);
        dest.writeValue(lengthOfStay);
        dest.writeList(qualifiedRateRestrictions);
    }

    public static final Creator<ProductsBasicInformation> CREATOR =
            new Creator<ProductsBasicInformation>() {
                @Override
                public ProductsBasicInformation createFromParcel(Parcel in) {
                    return new ProductsBasicInformation(in);
                }

                @Override
                public ProductsBasicInformation[] newArray(int size) {
                    return new ProductsBasicInformation[size];
                }
            };

    public String getId() {
        return id;
    }

    public TypeIdHref getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Boolean isERSReservation() {
        if (oldRates != null) {
            return !oldRates;
        }
        return false;
    }

    public Integer getActualRoomsAvailable() {
        return actualRoomsAvailable;
    }

    public Integer getLengthOfStay() {
        return lengthOfStay;
    }

    @Nullable
    public List<QualifiedRateRestriction> getQualifiedRateRestrictions() { return qualifiedRateRestrictions; }

    public String getFreeCancellationUntil() {
        return freeCancellationUntil;
    }

    public Boolean isRepresentativeRoom() {
        return representativeRoom;
    }

    public boolean isMembersOnly() {
        return membersOnly;
    }

    public void setType(TypeIdHref type) {
        this.type = type;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setOldRates(Boolean oldRates) {
        this.oldRates = oldRates;
    }

    public void setRepresentativeRoom(Boolean representativeRoom) {
        this.representativeRoom = representativeRoom;
    }

    public void setMembersOnly(boolean membersOnly) {
        this.membersOnly = membersOnly;
    }

    public void setActualRoomsAvailable(Integer actualRoomsAvailable) {
        this.actualRoomsAvailable = actualRoomsAvailable;
    }

    public void setLengthOfStay(Integer lengthOfStay) {
        this.lengthOfStay = lengthOfStay;
    }

    public void setQualifiedRateRestrictions(@Nullable List<QualifiedRateRestriction> qualifiedRateRestrictions) { this.qualifiedRateRestrictions = qualifiedRateRestrictions; }
}
