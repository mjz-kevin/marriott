package com.marriott.mrt.core.network.services.consumers.common.models.rewards;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.consumers.common.models.rewards_summary.Detail;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by nnnegi715 on 4/25/18.
 */

public class EliteTenure extends GsonObject implements Parcelable {

    @SerializedName("details")
    private List<Detail> details = new ArrayList<>();

    protected EliteTenure(Parcel in) {
        in.readList(details, Detail.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeList(details);
    }

    public static final Creator<EliteTenure> CREATOR = new Creator<EliteTenure>() {
        @Override
        public EliteTenure createFromParcel(Parcel in) {
            return new EliteTenure(in);
        }

        @Override
        public EliteTenure[] newArray(int size) {
            return new EliteTenure[size];
        }
    };

    public List<Detail> getDetails() {
        return details;
    }

    public void setDetails(List<Detail> details) {
        this.details = details;
    }

}
