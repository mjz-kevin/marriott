package com.marriott.mrt.core.network.services.inputs.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.List;

/**
 * Created by jmcbride on 8/11/16.
 */
public class Query extends GsonObject implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("values")
    private List<String> values;

    public Query(String id, List<String> values) {
        this.id = id;
        this.values = values;
    }

    protected Query(Parcel in) {
        this.id = in.readString();
        in.readList(values, String.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeList(values);
    }

    public static final Creator<Query> CREATOR = new Creator<Query>() {
        @Override
        public Query createFromParcel(Parcel in) {
            return new Query(in);
        }

        @Override
        public Query[] newArray(int size) {
            return new Query[size];
        }
    };

    public String getId() {
        return id;
    }

    public List<String> getValues() {
        return values;
    }
}
