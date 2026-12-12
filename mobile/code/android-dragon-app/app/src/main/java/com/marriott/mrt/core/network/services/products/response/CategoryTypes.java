package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import androidx.annotation.NonNull;

/**
 * Created by anall271 on 4/11/17.
 */
public class CategoryTypes extends IncludeResponse implements Parcelable {

    @SerializedName("code")
    private String code;

    @SerializedName("description")
    private String description;

    @SerializedName("lookup")
    private String lookup;

    public CategoryTypes() {

    }

    protected CategoryTypes(Parcel in) {
        super(in);
        this.code = in.readString();
        this.description = in.readString();
        this.lookup = in.readString();
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(code);
        dest.writeString(description);
        dest.writeString(lookup);
    }

    public static final Creator<CategoryTypes> CREATOR = new Creator<CategoryTypes>() {
        @Override
        public CategoryTypes createFromParcel(Parcel in) {
            return new CategoryTypes(in);
        }

        @Override
        public CategoryTypes[] newArray(int size) {
            return new CategoryTypes[size];
        }
    };

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public String getLookup() {
        return lookup;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof CategoryTypes)) {
            return false;
        }

        CategoryTypes that = (CategoryTypes) o;

        return new EqualsBuilder()
                .append(code, that.code)
                .append(description, that.description)
                .append(lookup, that.lookup)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(code)
                .append(description)
                .append(lookup)
                .toHashCode();
    }
}