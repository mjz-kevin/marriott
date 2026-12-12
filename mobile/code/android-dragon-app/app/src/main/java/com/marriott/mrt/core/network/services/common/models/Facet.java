package com.marriott.mrt.core.network.services.common.models;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by ssing635 (Sanjit Singh) on 3/3/17.
 */

public class Facet extends GsonObject implements Parcelable {

    @SerializedName("terms")
    private List<Term> terms;

    public void addTerms(String type, List<String> dimensions) {
        if (this.terms == null) {
            this.terms = new ArrayList<>();
        }
        this.terms.add(new Term(type, dimensions));
    }

    public Facet() {
    }

    protected Facet(Parcel in) {
        in.readList(terms, Term.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeList(terms);
    }

    public static final Creator<Facet> CREATOR = new Creator<Facet>() {
        @Override
        public Facet createFromParcel(Parcel in) {
            return new Facet(in);
        }

        @Override
        public Facet[] newArray(int size) {
            return new Facet[size];
        }
    };

    public void setTerms(List<Term> terms) {
        this.terms = terms;
    }

    public List<Term> getTerms() {
        return terms;
    }

}
