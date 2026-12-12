package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by anall271 on 4/11/17.
 */
public class HotelMessage extends GsonObject implements Parcelable {

    @SerializedName("categoryTypes")
    private List<CategoryTypes> categoryTypes = new ArrayList<>();

    @SerializedName("text")
    private String text;

    public HotelMessage() {
    }

    private HotelMessage(Parcel in) {
        in.readList(categoryTypes, CategoryTypes.class.getClassLoader());
        this.text = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeList(categoryTypes);
        dest.writeString(text);
    }

    public static final Creator<HotelMessage> CREATOR = new Creator<HotelMessage>() {
        @Override
        public HotelMessage createFromParcel(Parcel in) {
            return new HotelMessage(in);
        }

        @Override
        public HotelMessage[] newArray(int size) {
            return new HotelMessage[size];
        }
    };

    public List<CategoryTypes> getCategoryTypes() {
        return categoryTypes;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}