package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Created by jmcbride on 7/20/16.
 */
public class Type extends GsonObject implements Parcelable {

    @SerializedName("preferred")
    private Boolean preferred;

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    @SerializedName("country")
    private String country;

    public Type() {

    }

    protected Type(Parcel in) {
        // readValue and writeValue are used for a Boolean wrapper to handle null values
        this.preferred = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.code = in.readString();
        this.description = in.readString();
        this.lookup = in.readString();
        this.country = in.readString();
    }

    public Type(Boolean preferred, String code, String description, String lookup, String country) {
        this.preferred = preferred;
        this.code = code;
        this.description = description;
        this.lookup = lookup;
        this.country = country;
    }

    public Type(String code) {
        this.code = code;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        // readValue and writeValue are used for a Boolean wrapper to handle null values
        dest.writeValue(preferred);
        dest.writeString(code);
        dest.writeString(description);
        dest.writeString(lookup);
        dest.writeString(country);
    }

    public static final Creator<Type> CREATOR = new Creator<Type>() {
        @Override
        public Type createFromParcel(Parcel in) {
            return new Type(in);
        }

        @Override
        public Type[] newArray(int size) {
            return new Type[size];
        }
    };

    public Boolean getPreferred() {
        return preferred;
    }
    @Nullable
    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLookup() {
        return lookup;
    }

    public String getCountry() {
        return country;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLookup(String lookup) {
        this.lookup = lookup;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Type type = (Type) o;

        return new EqualsBuilder()
                .append(preferred, type.preferred)
                .append(code, type.code)
                .append(description, type.description)
                .append(lookup, type.lookup)
                .append(country, type.country)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(preferred)
                .append(code)
                .append(description)
                .append(lookup)
                .append(country)
                .toHashCode();
    }
}
