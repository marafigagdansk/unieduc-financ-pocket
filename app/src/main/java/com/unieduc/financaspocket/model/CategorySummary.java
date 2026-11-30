package com.unieduc.financaspocket.model;

public class CategorySummary {
    private final String category;
    private final double total;
    private final int percentage;
    private final int color;

    public CategorySummary(String category, double total, int percentage, int color) {
        this.category = category;
        this.total = total;
        this.percentage = percentage;
        this.color = color;
    }

    public String getCategory() {
        return category;
    }

    public double getTotal() {
        return total;
    }

    public int getPercentage() {
        return percentage;
    }

    public int getColor() {
        return color;
    }
}
