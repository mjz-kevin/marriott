package com.marriott.mrt.core.network.services.common.models;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

public class Conversion extends GsonObject {

    @SerializedName("inputCurrency")
    private String inputCurrency;

    @SerializedName("inputValue")
    private Integer inputValue;

    @SerializedName("inputValueDecimalPoint")
    private Integer inputValueDecimalPoint;

    @SerializedName("outputCurrency")
    private String outputCurrency;

    public Conversion(){
    }

    public Conversion(String inputCurrency, Integer inputValue, Integer inputValueDecimalPoint, String outputCurrency) {
        this.inputCurrency = inputCurrency;
        this.inputValue = inputValue;
        this.inputValueDecimalPoint = inputValueDecimalPoint;
        this.outputCurrency = outputCurrency;
    }

    public String getInputCurrency() {
        return inputCurrency;
    }

    public Integer getInputValue() {
        return inputValue;
    }

    public Integer getInputValueDecimalPoint() {
        return inputValueDecimalPoint;
    }

    public String getOutputCurrency() {
        return outputCurrency;
    }

    public void setInputCurrency(String inputCurrency) {
        this.inputCurrency = inputCurrency;
    }

    public void setInputValue(Integer inputValue) {
        this.inputValue = inputValue;
    }

    public void setInputValueDecimalPoint(Integer inputValueDecimalPoint) {
        this.inputValueDecimalPoint = inputValueDecimalPoint;
    }

    public void setOutputCurrency(String outputCurrency) {
        this.outputCurrency = outputCurrency;
    }
}
