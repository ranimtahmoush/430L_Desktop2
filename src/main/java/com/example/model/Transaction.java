package com.example.model;

import com.google.gson.annotations.SerializedName;

public class Transaction {
    @SerializedName("id")
    private Integer id;

    @SerializedName("usd_amount")
    private Double usdAmount;

    @SerializedName("lbp_amount")
    private Double lbpAmount;

    @SerializedName("usd_to_lbp")
    private Boolean usdToLbp;

    @SerializedName("user_id")
    private Integer userId;

    @SerializedName("added_date")
    private String addedDate;

    public Transaction() {
    }

    public Transaction(Double usdAmount, Double lbpAmount, Boolean usdToLbp) {
        this.usdAmount = usdAmount;
        this.lbpAmount = lbpAmount;
        this.usdToLbp = usdToLbp;
    }

    public Integer getId() {
        return id;
    }

    public Double getUsdAmount() {
        return usdAmount;
    }

    public Double getLbpAmount() {
        return lbpAmount;
    }

    public Boolean getUsdToLbp() {
        return usdToLbp;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getAddedDate() {
        return addedDate;
    }
}
