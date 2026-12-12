package com.marriott.mrt.features.book_stay.reservation.edit_guest_information.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by jmcbride on 2/7/17.
 */

public class Type extends BaseType implements Parcelable {

    private transient String mDescription;

    private transient String mLabel;

    public Type(String code) {
        super(code);
    }

    public Type(String code, String description) {
        super(code);
        mDescription = description;
    }

    protected Type(Parcel in) {
        super(in);
    }

    public static final Creator<Type> CREATOR = new Creator<Type>() {
        @Override
        public Type createFromParcel(Parcel in) {
            return new Type(in);
        }

        @Override
        public Type[] newArray(int size) {
            return new Type[size];
        }
    };

    public String getDescription() {
        return mDescription;
    }

    public void setDescription(String description) {
        mDescription = description;
    }

    public String getLabel() {
        return mLabel;
    }

    public void setLabel(String label) {
        mLabel = label;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
    }
}
