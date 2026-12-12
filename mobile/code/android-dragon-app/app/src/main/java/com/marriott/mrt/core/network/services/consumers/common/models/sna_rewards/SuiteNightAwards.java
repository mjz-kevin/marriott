package com.marriott.mrt.core.network.services.consumers.common.models.sna_rewards;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.IncludeResponse;

/**
 * Created by pchau561 on 1/25/18.
 */

public class SuiteNightAwards extends IncludeResponse implements Parcelable {

    @SerializedName("total")
    private Integer total;

    @SerializedName("available")
    private AvailableSNAs available;

    @SerializedName("requested")
    private Integer requested;

    @SerializedName("guaranteed")
    private Integer guaranteed;

    @SerializedName("used")
    private Integer used;

    @SerializedName("forfeit")
    private Integer forfeit;

    @SerializedName("expired")
    private SNAExpired expired;

    protected SuiteNightAwards(Parcel in) {
        super(in);
        this.total = (Integer) in.readValue(Integer.class.getClassLoader());
        this.available = in.readParcelable(AvailableSNAs.class.getClassLoader());
        this.requested = (Integer) in.readValue(Integer.class.getClassLoader());
        this.guaranteed = (Integer) in.readValue(Integer.class.getClassLoader());
        this.used = (Integer) in.readValue(Integer.class.getClassLoader());
        this.forfeit = (Integer) in.readValue(Integer.class.getClassLoader());
        this.expired = in.readParcelable(SNAExpired.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeValue(total);
        dest.writeParcelable(available, flags);
        dest.writeValue(requested);
        dest.writeValue(guaranteed);
        dest.writeValue(used);
        dest.writeValue(forfeit);
        dest.writeParcelable(expired, flags);
    }

    @Override
    public int describeContents() {
        return super.describeContents();
    }

    public static final Creator<SuiteNightAwards> CREATOR = new Creator<SuiteNightAwards>() {
        @Override
        public SuiteNightAwards createFromParcel(Parcel in) {
            return new SuiteNightAwards(in);
        }

        @Override
        public SuiteNightAwards[] newArray(int size) {
            return new SuiteNightAwards[size];
        }
    };

    public Integer getTotal() {
        return total;
    }

    public AvailableSNAs getAvailable() {
        return available;
    }

    public Integer getRequested() {
        return requested;
    }

    public Integer getGuaranteed() {
        return guaranteed;
    }

    public Integer getUsed() {
        return used;
    }

    public Integer getForfeit() {
        return forfeit;
    }

    public SNAExpired getExpired() {
        return expired;
    }
}
