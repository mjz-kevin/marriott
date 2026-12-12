package com.marriott.mrt.core.network.services.rate_types.response;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by amykich on 9/16/16.
 */
public class RateTypeResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("name")
    private String name;

    @SerializedName("descriptions")
    private List<String> descriptions = new ArrayList<>();

    @SerializedName("signInToBook")
    private Boolean signInToBook;

    @SerializedName("signInToShop")
    private Boolean signInToShop;

    @SerializedName("supportsBypassCC")
    private Boolean supportsBypassCC;

    public RateTypeResponse() {
    }

    private RateTypeResponse(Parcel in) {
        super(in);
        id = in.readString();
        href = in.readString();
        name = in.readString();
        in.readList(descriptions, String.class.getClassLoader());
        signInToBook = (Boolean) in.readValue(Boolean.class.getClassLoader());
        signInToShop = (Boolean) in.readValue(Boolean.class.getClassLoader());
        supportsBypassCC = (Boolean) in.readValue(Boolean.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        super.writeToParcel(parcel, flags);
        parcel.writeString(id);
        parcel.writeString(href);
        parcel.writeString(name);
        parcel.writeList(descriptions);
        parcel.writeValue(signInToBook);
        parcel.writeValue(signInToShop);
        parcel.writeValue(supportsBypassCC);

    }

    public static final Creator<RateTypeResponse> CREATOR = new Creator<RateTypeResponse>() {
        @Override
        public RateTypeResponse createFromParcel(Parcel in) {
            return new RateTypeResponse(in);
        }

        @Override
        public RateTypeResponse[] newArray(int size) {
            return new RateTypeResponse[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getName() {
        return name;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }

    public Boolean getSignInToBook() {
        return signInToBook;
    }

    public Boolean getSignInToShop() {
        return signInToShop;
    }

    public Boolean getSupportsBypassCC() {
        return supportsBypassCC;
    }
}
