package com.marriott.mrt.core.network.services.payment_methods.post.response;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

public class PostPaymentMethodsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    public PostPaymentMethodsResponse() {
    }

    private PostPaymentMethodsResponse(Parcel in) {
        super(in);
        id = in.readString();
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
    }

    public static final Creator<PostPaymentMethodsResponse> CREATOR = new Creator<PostPaymentMethodsResponse>() {
        @Override
        public PostPaymentMethodsResponse createFromParcel(Parcel in) {
            return new PostPaymentMethodsResponse(in);
        }

        @Override
        public PostPaymentMethodsResponse[] newArray(int size) {
            return new PostPaymentMethodsResponse[size];
        }
    };

    public String getId() {
        return id;
    }
}
