package com.marriott.mrt.core.network.services.consumers.common.models.rewards_summary;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/25/16.
 */
public class NonStayNights extends GsonObject implements Parcelable{

    @SerializedName("total")
    private Integer total;

    @SerializedName("details")
    private List<Detail> details = new ArrayList<>();

    protected NonStayNights(Parcel in) {
        this.total = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(details, Detail.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeValue(total);
        dest.writeList(details);
    }

    public static final Creator<NonStayNights> CREATOR = new Creator<NonStayNights>() {
        @Override
        public NonStayNights createFromParcel(Parcel in) {
            return new NonStayNights(in);
        }

        @Override
        public NonStayNights[] newArray(int size) {
            return new NonStayNights[size];
        }
    };

    public Integer getTotal() {
        return total;
    }

    public List<Detail> getDetails() {
        return details;
    }
}
