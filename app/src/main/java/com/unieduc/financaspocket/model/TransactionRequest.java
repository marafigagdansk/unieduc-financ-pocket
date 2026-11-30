package com.unieduc.financaspocket.model;

import com.google.gson.annotations.SerializedName;

public class TransactionRequest {
    @SerializedName("type")
    private final String type;

    @SerializedName("amount")
    private final double amount;

    @SerializedName("description")
    private final String description;

    @SerializedName("category")
    private final String category;

    @SerializedName("date")
    private final String date;

    public TransactionRequest(String type, double amount, String description, String category, String date) {
        this.type = type;
        this.amount = Math.round(amount * 100.0) / 100.0;
        this.description = description;
        this.category = category;
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }
}
