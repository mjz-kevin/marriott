package com.marriott.mrt.core.network.services.products.response;

import android.os.Parcel;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.Type;
import com.marriott.mrt.core.network.response.IncludeResponse;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 1/13/17.
 */

public class ProductsAcceptedPaymentMethods extends IncludeResponse {

    @SerializedName("creditcards")
    private List<Type> creditCardList = new ArrayList<>();

    @SerializedName("acceptedPaymentMethods")
    private List<AcceptedPaymentMethods> acceptedPaymentMethodsList = new ArrayList<>();

    public ProductsAcceptedPaymentMethods() {
    }

    private ProductsAcceptedPaymentMethods(Parcel in) {
        super(in);
        in.readList(creditCardList, Type.class.getClassLoader());
        in.readList(acceptedPaymentMethodsList, AcceptedPaymentMethods.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeList(creditCardList);
        dest.writeList(acceptedPaymentMethodsList);
    }

    public static final Creator<ProductsAcceptedPaymentMethods> CREATOR = new Creator<ProductsAcceptedPaymentMethods>() {
        @Override
        public ProductsAcceptedPaymentMethods createFromParcel(Parcel in) {
            return new ProductsAcceptedPaymentMethods(in);
        }

        @Override
        public ProductsAcceptedPaymentMethods[] newArray(int size) {
            return new ProductsAcceptedPaymentMethods[size];
        }
    };

    public List<Type> getCreditCardList() {
        return creditCardList;
    }

    public List<AcceptedPaymentMethods> getAcceptedPaymentMethodsList() {
        return acceptedPaymentMethodsList;
    }

    public void setCreditCardList(List<Type> creditCardList) {
        this.creditCardList = creditCardList;
    }

    public void setAcceptedPaymentMethodsList(List<AcceptedPaymentMethods> acceptedPaymentMethodsList) {
        this.acceptedPaymentMethodsList = acceptedPaymentMethodsList;
    }
}