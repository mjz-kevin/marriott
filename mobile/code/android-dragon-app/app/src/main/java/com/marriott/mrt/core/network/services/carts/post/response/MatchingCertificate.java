package com.marriott.mrt.core.network.services.carts.post.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Link;

import java.util.ArrayList;
import java.util.List;

public class MatchingCertificate extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("certificates")
    private List<Certificate> certificates = new ArrayList<>();

    // API will return any eligible FNA for top off as long as the
    // top off amount doesn't exceed 25,000 points
    // ex. FNA is 20K and night cost is 35K so FNA is eligible for Top Off
    @SerializedName("topOffCertificates")
    private List<Certificate> topOffCertificates = new ArrayList<>();

    @SerializedName("links")
    private List<Link> links = new ArrayList<>();

    public MatchingCertificate() {
    }

    protected MatchingCertificate(Parcel in) {
        id = in.readString();
        href = in.readString();
        certificates = in.createTypedArrayList(Certificate.CREATOR);
        topOffCertificates = in.createTypedArrayList(Certificate.CREATOR);
        links = in.createTypedArrayList(Link.CREATOR);
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(href);
        dest.writeTypedList(certificates);
        dest.writeTypedList(topOffCertificates);
        dest.writeTypedList(links);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<MatchingCertificate> CREATOR = new Creator<MatchingCertificate>() {
        @Override
        public MatchingCertificate createFromParcel(Parcel in) {
            return new MatchingCertificate(in);
        }

        @Override
        public MatchingCertificate[] newArray(int size) {
            return new MatchingCertificate[size];
        }
    };

    public List<Certificate> getCertificates() {
        return certificates;
    }

    public List<Certificate> getTopOffCertificates() {
        return topOffCertificates;
    }
}
