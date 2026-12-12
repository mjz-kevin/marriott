package com.marriott.mrt.core.network.services.consumers.common.models.sna_rewards;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Created by pchau561 on 1/25/18.
 */

public class AvailableSNAs implements Parcelable {

    @SerializedName("count")
    private int count = 0;

    @SerializedName("details")
    private List<SNAward> snaDetail = new ArrayList<>();

    private AvailableSNAs(Parcel in) {
        count = (Integer) in.readValue(Integer.class.getClassLoader());
        in.readList(snaDetail, SNAward.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(count);
        dest.writeList(snaDetail);
    }

    public int getCount() {
        return count;
    }

    public List<SNAward> getSnaDetail() {
        if (snaDetail == null || snaDetail.isEmpty()) {
            return null;
        }
        // if size is only 1
        if (snaDetail.size() == 1) {
            return snaDetail;
        }
        Collections.sort(snaDetail, new Comparator<SNAward>() {
            @Override
            public int compare(SNAward snAward, SNAward snAwardNext) {

                if (snAward.getExpirationDate() != null && snAwardNext.getExpirationDate() != null) {
                    return snAward.getExpirationDate().compareTo(snAwardNext.getExpirationDate());
                }
                else {
                    // return as both object are same.
                    return 0;
                }

            }
        });
        return snaDetail;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<AvailableSNAs> CREATOR = new Creator<AvailableSNAs>() {
        @Override
        public AvailableSNAs createFromParcel(Parcel in) {
            return new AvailableSNAs(in);
        }

        @Override
        public AvailableSNAs[] newArray(int size) {
            return new AvailableSNAs[size];
        }
    };
}
