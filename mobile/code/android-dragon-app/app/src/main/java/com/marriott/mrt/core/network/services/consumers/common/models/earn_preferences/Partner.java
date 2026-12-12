package com.marriott.mrt.core.network.services.consumers.common.models.earn_preferences;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import org.apache.commons.lang3.StringUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Object understood by backend to represent a Miles partner.
 */
public class Partner extends GsonObject implements Parcelable {
    @SerializedName("account")
    private String account;

    @SerializedName("preferred")
    private boolean preferred;

    @SerializedName("code")
    private String code;

    public transient String label;

    @Deprecated
    public Partner() {
    }

    public Partner(@NonNull String code, @Nullable String accountNumber, boolean isPreferred) {
        this.code = code;
        // if account number is empty, set to null.  If empty string is passed, API is
        // returning generic error message and not one specific to frequent flyer number.
        this.account = StringUtils.isNotEmpty(accountNumber) ? accountNumber : null;
        this.preferred = isPreferred;

    }

    public Partner(String code, String label) {
        this.code = code;
        this.label = label;
    }

    protected Partner(Parcel in) {
        this.account = in.readString();
        this.preferred = (in.readInt() == 1);
        this.code = in.readString();
        this.label = in.readString();
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(account);
        dest.writeInt(preferred ? 1 : 0);
        dest.writeString(code);
        dest.writeString(label);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Partner> CREATOR = new Creator<Partner>() {
        @Override
        public Partner createFromParcel(Parcel in) {
            return new Partner(in);
        }

        @Override
        public Partner[] newArray(int size) {
            return new Partner[size];
        }
    };

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public boolean getPreferred() {
        return preferred;
    }

    public void setPreferred(boolean preferred) {
        this.preferred = preferred;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
