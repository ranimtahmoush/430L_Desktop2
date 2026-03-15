package com.example.model;

import com.google.gson.annotations.SerializedName;

public class ExchangeRates {
    @SerializedName("usd_to_lbp")
    private Double usdToLbp;

    @SerializedName("lbp_to_usd")
    private Double lbpToUsd;

    public Double getUsdToLbp() {
        return usdToLbp;
    }

    public Double getLbpToUsd() {
        return lbpToUsd;
    }
}
