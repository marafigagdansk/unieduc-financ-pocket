package com.unieduc.financaspocket.util;

import android.graphics.Color;

import com.unieduc.financaspocket.model.CategorySummary;
import com.unieduc.financaspocket.model.Transaction;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class FinanceUtils {

    public static final String[] AVAILABLE_CATEGORIES = {
            "Alimentação",
            "Moradia",
            "Transporte",
            "Saúde",
            "Lazer",
            "Contas",
            "Educação",
            "Salário",
            "Investimentos",
            "Serviços",
            "Outros"
    };

    private static final int[] CHART_COLORS = {
            Color.parseColor("#DC2C4F"),
            Color.parseColor("#00855D"),
            Color.parseColor("#68DBA9"),
            Color.parseColor("#B90538"),
            Color.parseColor("#F97316"),
            Color.parseColor("#06B6D4"),
            Color.parseColor("#8B5CF6"),
            Color.parseColor("#64748B")
    };

    private static final Locale PT_BR = new Locale("pt", "BR");

    private FinanceUtils() {
    }

    public static String formatCurrencyNumber(double value) {
        NumberFormat nf = NumberFormat.getNumberInstance(PT_BR);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(value);
    }

    public static String formatCurrency(double value) {
        return "R$ " + formatCurrencyNumber(value);
    }

    public static String todayIsoDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String currentMonthYearLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM 'de' yyyy", PT_BR);
        String text = sdf.format(new Date());
        if (text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1) + " • Visão Geral";
    }

    public static String formatIsoToBrDate(String isoDate) {
        if (isoDate == null || isoDate.length() < 10) {
            return "";
        }
        String[] parts = isoDate.substring(0, 10).split("-");
        if (parts.length != 3) {
            return isoDate;
        }
        return parts[2] + "/" + parts[1] + "/" + parts[0];
    }

    public static Totals calculateTotals(List<Transaction> transactions) {
        double income = 0.0;
        double expense = 0.0;
        int incomeCount = 0;
        int expenseCount = 0;

        if (transactions != null) {
            for (Transaction tx : transactions) {
                if (tx.isIncome()) {
                    income += tx.getAmount();
                    incomeCount++;
                } else if (tx.isExpense()) {
                    expense += tx.getAmount();
                    expenseCount++;
                }
            }
        }

        double balance = income - expense;
        return new Totals(
                Math.round(income * 100.0) / 100.0,
                Math.round(expense * 100.0) / 100.0,
                Math.round(balance * 100.0) / 100.0,
                incomeCount,
                expenseCount
        );
    }

    public static List<CategorySummary> getExpensesByCategory(List<Transaction> transactions) {
        Map<String, Double> totalsByCategory = new HashMap<>();
        double totalExpense = 0.0;

        if (transactions != null) {
            for (Transaction tx : transactions) {
                if (!tx.isExpense()) continue;
                String cat = (tx.getCategory() == null || tx.getCategory().trim().isEmpty())
                        ? "Outros" : tx.getCategory().trim();
                double current = totalsByCategory.containsKey(cat) ? totalsByCategory.get(cat) : 0.0;
                totalsByCategory.put(cat, current + tx.getAmount());
                totalExpense += tx.getAmount();
            }
        }

        List<Map.Entry<String, Double>> entries = new ArrayList<>(totalsByCategory.entrySet());
        Collections.sort(entries, (a, b) -> Double.compare(b.getValue(), a.getValue()));

        List<CategorySummary> summaries = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Double> entry = entries.get(i);
            double total = Math.round(entry.getValue() * 100.0) / 100.0;
            int percentage = totalExpense > 0 ? (int) Math.round((total / totalExpense) * 100.0) : 0;
            int color = CHART_COLORS[i % CHART_COLORS.length];
            summaries.add(new CategorySummary(entry.getKey(), total, percentage, color));
        }
        return summaries;
    }

    public static List<Transaction> sortTransactionsDesc(List<Transaction> transactions) {
        List<Transaction> sorted = new ArrayList<>();
        if (transactions != null) {
            sorted.addAll(transactions);
        }
        Collections.sort(sorted, (a, b) -> {
            String dateA = a.getDate() != null ? a.getDate() : "";
            String dateB = b.getDate() != null ? b.getDate() : "";
            int cmp = dateB.compareTo(dateA);
            if (cmp != 0) return cmp;

            String createdA = a.getCreatedAt() != null ? a.getCreatedAt() : "";
            String createdB = b.getCreatedAt() != null ? b.getCreatedAt() : "";
            cmp = createdB.compareTo(createdA);
            if (cmp != 0) return cmp;

            String idA = a.getId() != null ? a.getId() : "";
            String idB = b.getId() != null ? b.getId() : "";
            return idB.compareTo(idA);
        });
        return sorted;
    }

    public static class Totals {
        public final double income;
        public final double expense;
        public final double balance;
        public final int incomeCount;
        public final int expenseCount;

        public Totals(double income, double expense, double balance, int incomeCount, int expenseCount) {
            this.income = income;
            this.expense = expense;
            this.balance = balance;
            this.incomeCount = incomeCount;
            this.expenseCount = expenseCount;
        }
    }
}
