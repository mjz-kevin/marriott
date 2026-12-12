package com.marriott.mrt.core.persistence;

import android.content.ContentValues;
import android.os.Parcel;
import android.os.Parcelable;
import android.provider.BaseColumns;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

/**
 * Created by pchau561 on 6/8/17.
 */

public class DatabaseTableRow implements Parcelable {

    protected ContentValues mContentValues = null;

    public DatabaseTableRow() {
        mContentValues = new ContentValues();
    }

    protected DatabaseTableRow(Parcel in) {
        mContentValues = in.readParcelable(ContentValues.class.getClassLoader());
    }

    public static final Creator<DatabaseTableRow> CREATOR = new Creator<DatabaseTableRow>() {
        @Override
        public DatabaseTableRow createFromParcel(Parcel in) {
            return new DatabaseTableRow(in);
        }

        @Override
        public DatabaseTableRow[] newArray(int size) {
            return new DatabaseTableRow[size];
        }
    };

    public void setColId(int id) {
        mContentValues.put(BaseColumns._ID, id);
    }

    public int getColId() {
        return mContentValues.getAsInteger(BaseColumns._ID);
    }

    public ContentValues getContentValues() {
        return mContentValues;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        DatabaseTableRow row = (DatabaseTableRow) o;

        return new EqualsBuilder()
                .append(mContentValues, row.mContentValues)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(mContentValues)
                .toHashCode();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mContentValues, flags);
    }
}