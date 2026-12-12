package com.marriott.mrt.core.network.services.autosuggestions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 1/5/16.
 */
public class AutoSuggestionsResponse extends NetworkResponse implements Parcelable {

    @SerializedName("suggestions")
    private List<AutoSuggestionsResult> suggestions = new ArrayList<>();

    public List<AutoSuggestionsResult> getSuggestions() {
        return suggestions;
    }

    public AutoSuggestionsResponse() {
    }

    private AutoSuggestionsResponse(Parcel in) {
        super(in);
        in.readList(suggestions, AutoSuggestionsResult.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(suggestions);
    }

    public static final Creator<AutoSuggestionsResponse> CREATOR = new Creator<AutoSuggestionsResponse>() {
        @Override
        public AutoSuggestionsResponse createFromParcel(Parcel in) {
            return new AutoSuggestionsResponse(in);
        }

        @Override
        public AutoSuggestionsResponse[] newArray(int size) {
            return new AutoSuggestionsResponse[size];
        }
    };
}