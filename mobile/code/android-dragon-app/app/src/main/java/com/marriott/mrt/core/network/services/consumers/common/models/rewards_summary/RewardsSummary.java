package com.marriott.mrt.core.network.services.consumers.common.models.rewards_summary;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/25/16.
 */
public class RewardsSummary extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("yearSummaries")
    private List<YearSummary> yearSummaries = new ArrayList<>();

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    protected RewardsSummary(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(yearSummaries, YearSummary.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(yearSummaries);
        dest.writeList(links);
    }

    public static final Creator<RewardsSummary> CREATOR = new Creator<RewardsSummary>() {
        @Override
        public RewardsSummary createFromParcel(Parcel in) {
            return new RewardsSummary(in);
        }

        @Override
        public RewardsSummary[] newArray(int size) {
            return new RewardsSummary[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<YearSummary> getYearSummaries() {
        return yearSummaries;
    }

    public List<InternalLink> getLinks() {
        return links;
    }
}
