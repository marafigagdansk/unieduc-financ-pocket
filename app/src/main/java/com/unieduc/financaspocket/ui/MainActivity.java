package com.unieduc.financaspocket.ui;

import android.app.DatePickerDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.unieduc.financaspocket.R;
import com.unieduc.financaspocket.model.CategorySummary;
import com.unieduc.financaspocket.model.Transaction;
import com.unieduc.financaspocket.model.TransactionRequest;
import com.unieduc.financaspocket.network.ApiClient;
import com.unieduc.financaspocket.util.FinanceUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private View rootCoordinator;
    private SwipeRefreshLayout swipeRefresh;
    private NestedScrollView nestedScroll;

    // Banner de erro da API
    private MaterialCardView cardApiError;
    private TextView tvApiErrorMessage;

    // Resumo
    private TextView tvCurrentMonth;
    private TextView tvBalanceValue;
    private ImageButton btnToggleBalance;
    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvIncomeCount;
    private TextView tvExpenseCount;

    // Lançamento Rápido
    private View cardQuickEntry;
    private TextView btnTabExpense;
    private TextView btnTabIncome;
    private EditText etAmount;
    private EditText etDescription;
    private Spinner spCategory;
    private TextView tvDatePicker;
    private MaterialButton btnAddTransaction;

    // Gráfico
    private View cardCategoryChart;
    private DonutChartView donutChartView;
    private GridLayout gridCategoryBadges;
    private TextView tvChartTotalLabel;

    // Histórico
    private View sectionHistory;
    private TextView tvHistoryCount;
    private EditText etSearch;
    private TextView pillAll;
    private TextView pillIncome;
    private TextView pillExpense;
    private RecyclerView rvTransactions;
    private MaterialCardView cardEmptyState;

    private TransactionAdapter adapter;
    private final List<Transaction> allTransactions = new ArrayList<>();

    private boolean balanceHidden = false;
    private double lastBalance = 0.0;
    private String quickEntryType = "expense";
    private String selectedIsoDate = FinanceUtils.todayIsoDate();
    private String activeFilter = "all"; // all, income, expense

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupCategorySpinner();
        setupRecyclerView();
        setupListeners();

        tvCurrentMonth.setText(FinanceUtils.currentMonthYearLabel());
        tvDatePicker.setText(FinanceUtils.formatIsoToBrDate(selectedIsoDate));

        loadTransactions();
    }

    private void bindViews() {
        rootCoordinator = findViewById(R.id.rootCoordinator);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        nestedScroll = findViewById(R.id.nestedScroll);

        cardApiError = findViewById(R.id.cardApiError);
        tvApiErrorMessage = findViewById(R.id.tvApiErrorMessage);

        tvCurrentMonth = findViewById(R.id.tvCurrentMonth);
        tvBalanceValue = findViewById(R.id.tvBalanceValue);
        btnToggleBalance = findViewById(R.id.btnToggleBalance);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvIncomeCount = findViewById(R.id.tvIncomeCount);
        tvExpenseCount = findViewById(R.id.tvExpenseCount);

        cardQuickEntry = findViewById(R.id.cardQuickEntry);
        btnTabExpense = findViewById(R.id.btnTabExpense);
        btnTabIncome = findViewById(R.id.btnTabIncome);
        etAmount = findViewById(R.id.etAmount);
        etDescription = findViewById(R.id.etDescription);
        spCategory = findViewById(R.id.spCategory);
        tvDatePicker = findViewById(R.id.tvDatePicker);
        btnAddTransaction = findViewById(R.id.btnAddTransaction);

        cardCategoryChart = findViewById(R.id.cardCategoryChart);
        donutChartView = findViewById(R.id.donutChartView);
        gridCategoryBadges = findViewById(R.id.gridCategoryBadges);
        tvChartTotalLabel = findViewById(R.id.tvChartTotalLabel);

        sectionHistory = findViewById(R.id.sectionHistory);
        tvHistoryCount = findViewById(R.id.tvHistoryCount);
        etSearch = findViewById(R.id.etSearch);
        pillAll = findViewById(R.id.pillAll);
        pillIncome = findViewById(R.id.pillIncome);
        pillExpense = findViewById(R.id.pillExpense);
        rvTransactions = findViewById(R.id.rvTransactions);
        cardEmptyState = findViewById(R.id.cardEmptyState);
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                FinanceUtils.AVAILABLE_CATEGORIES
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(new TransactionAdapter.OnTransactionActionListener() {
            @Override
            public void onItemClick(Transaction transaction) {
                fetchAndShowTransactionDetail(transaction.getId());
            }

            @Override
            public void onDeleteClick(Transaction transaction) {
                confirmDeleteTransaction(transaction);
            }
        });
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);
    }

    private void setupListeners() {
        swipeRefresh.setColorSchemeColors(ContextCompat.getColor(this, R.color.primary));
        swipeRefresh.setOnRefreshListener(this::loadTransactions);

        findViewById(R.id.btnRefreshTop).setOnClickListener(v -> loadTransactions());
        findViewById(R.id.btnSettingsTop).setOnClickListener(v -> showSettingsDialog());
        findViewById(R.id.btnRetryApi).setOnClickListener(v -> loadTransactions());

        btnToggleBalance.setOnClickListener(v -> {
            balanceHidden = !balanceHidden;
            updateBalanceDisplay();
        });

        btnTabExpense.setOnClickListener(v -> setQuickEntryType("expense"));
        btnTabIncome.setOnClickListener(v -> setQuickEntryType("income"));

        tvDatePicker.setOnClickListener(v -> openDatePicker(selectedIsoDate, isoDate -> {
            selectedIsoDate = isoDate;
            tvDatePicker.setText(FinanceUtils.formatIsoToBrDate(isoDate));
        }));

        btnAddTransaction.setOnClickListener(v -> submitQuickEntry());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFiltersAndRenderList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        pillAll.setOnClickListener(v -> setActiveFilter("all"));
        pillIncome.setOnClickListener(v -> setActiveFilter("income"));
        pillExpense.setOnClickListener(v -> setActiveFilter("expense"));

        // Bottom Navigation
        findViewById(R.id.navHome).setOnClickListener(v -> nestedScroll.smoothScrollTo(0, 0));
        findViewById(R.id.navTransactions).setOnClickListener(v -> scrollToView(sectionHistory));
        findViewById(R.id.navAdd).setOnClickListener(v -> {
            scrollToView(cardQuickEntry);
            etAmount.requestFocus();
        });
        findViewById(R.id.navSettings).setOnClickListener(v -> showSettingsDialog());
    }

    private void scrollToView(View target) {
        nestedScroll.post(() -> nestedScroll.smoothScrollTo(0, target.getTop()));
    }

    private void setQuickEntryType(String type) {
        quickEntryType = type;
        if ("expense".equals(type)) {
            btnTabExpense.setBackgroundResource(R.drawable.bg_card_white);
            btnTabExpense.setTextColor(ContextCompat.getColor(this, R.color.tertiary));
            btnTabIncome.setBackground(null);
            btnTabIncome.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
            selectSpinnerCategory(spCategory, "Alimentação");
        } else {
            btnTabIncome.setBackgroundResource(R.drawable.bg_card_white);
            btnTabIncome.setTextColor(ContextCompat.getColor(this, R.color.primary));
            btnTabExpense.setBackground(null);
            btnTabExpense.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
            selectSpinnerCategory(spCategory, "Salário");
        }
    }

    private void selectSpinnerCategory(Spinner spinner, String category) {
        int index = Arrays.asList(FinanceUtils.AVAILABLE_CATEGORIES).indexOf(category);
        if (index >= 0) {
            spinner.setSelection(index);
        }
    }

    private void setActiveFilter(String filter) {
        activeFilter = filter;
        styleFilterPill(pillAll, "all".equals(filter));
        styleFilterPill(pillIncome, "income".equals(filter));
        styleFilterPill(pillExpense, "expense".equals(filter));
        applyFiltersAndRenderList();
    }

    private void styleFilterPill(TextView pill, boolean active) {
        if (active) {
            pill.setBackgroundResource(R.drawable.bg_primary_rounded);
            pill.setTextColor(ContextCompat.getColor(this, R.color.on_primary));
        } else {
            pill.setBackgroundResource(R.drawable.bg_card_white);
            pill.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
        }
    }

    // ==================== CONSUMO DA API REST SPRING BOOT ====================

    private void loadTransactions() {
        swipeRefresh.setRefreshing(true);
        ApiClient.getService(this).fetchAll().enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Transaction>> call,
                                   @NonNull Response<List<Transaction>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    cardApiError.setVisibility(View.GONE);
                    allTransactions.clear();
                    allTransactions.addAll(FinanceUtils.sortTransactionsDesc(response.body()));
                    renderDashboard();
                } else {
                    showApiError("Erro HTTP " + response.code() + " ao carregar transações.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Transaction>> call, @NonNull Throwable t) {
                swipeRefresh.setRefreshing(false);
                showApiError("Sem conexão com a API em " + ApiClient.getTransactionsEndpointDisplay(MainActivity.this));
            }
        });
    }

    private void submitQuickEntry() {
        String amountStr = etAmount.getText().toString().trim().replace(",", ".");
        String description = etDescription.getText().toString().trim();
        String category = spCategory.getSelectedItem() != null
                ? spCategory.getSelectedItem().toString()
                : "Outros";

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            showFeedback("Por favor, insira um valor válido maior que zero.");
            return;
        }

        if (amount <= 0) {
            showFeedback("O valor deve ser maior que zero.");
            return;
        }
        if (description.isEmpty()) {
            showFeedback("A descrição do lançamento é obrigatória.");
            return;
        }

        btnAddTransaction.setEnabled(false);
        TransactionRequest request = new TransactionRequest(
                quickEntryType, amount, description, category, selectedIsoDate
        );

        ApiClient.getService(this).create(request).enqueue(new Callback<Transaction>() {
            @Override
            public void onResponse(@NonNull Call<Transaction> call,
                                   @NonNull Response<Transaction> response) {
                btnAddTransaction.setEnabled(true);
                if (response.isSuccessful()) {
                    etAmount.setText("");
                    etDescription.setText("");
                    showFeedback("Lançamento adicionado com sucesso!");
                    loadTransactions();
                } else {
                    showFeedback("Erro ao cadastrar (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Transaction> call, @NonNull Throwable t) {
                btnAddTransaction.setEnabled(true);
                showFeedback("Falha de rede ao salvar lançamento.");
            }
        });
    }

    private void fetchAndShowTransactionDetail(String id) {
        ApiClient.getService(this).fetchById(id).enqueue(new Callback<Transaction>() {
            @Override
            public void onResponse(@NonNull Call<Transaction> call,
                                   @NonNull Response<Transaction> response) {
                if (response.isSuccessful() && response.body() != null) {
                    showDetailDialog(response.body());
                } else {
                    showFeedback("Não foi possível carregar os detalhes (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Transaction> call, @NonNull Throwable t) {
                showFeedback("Erro de conexão ao buscar detalhes.");
            }
        });
    }

    private void showDetailDialog(Transaction tx) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_transaction_detail, null);

        TextView tvType = view.findViewById(R.id.tvDetailType);
        TextView tvAmount = view.findViewById(R.id.tvDetailAmount);
        TextView tvDesc = view.findViewById(R.id.tvDetailDescription);
        TextView tvCat = view.findViewById(R.id.tvDetailCategory);
        TextView tvDate = view.findViewById(R.id.tvDetailDate);
        TextView tvId = view.findViewById(R.id.tvDetailId);

        if (tx.isIncome()) {
            tvType.setText("Entrada");
            tvAmount.setText("+ " + FinanceUtils.formatCurrency(tx.getAmount()));
            tvAmount.setTextColor(ContextCompat.getColor(this, R.color.primary));
        } else {
            tvType.setText("Despesa");
            tvAmount.setText("- " + FinanceUtils.formatCurrency(tx.getAmount()));
            tvAmount.setTextColor(ContextCompat.getColor(this, R.color.tertiary));
        }

        tvDesc.setText(tx.getDescription());
        tvCat.setText("Categoria: " + (tx.getCategory() != null ? tx.getCategory() : "Outros"));
        tvDate.setText("Data: " + FinanceUtils.formatIsoToBrDate(tx.getDate()));
        tvId.setText("ID: " + tx.getId());

        new AlertDialog.Builder(this)
                .setTitle("Detalhes do Lançamento")
                .setView(view)
                .setPositiveButton("Editar", (d, w) -> showEditDialog(tx))
                .setNegativeButton("Excluir", (d, w) -> confirmDeleteTransaction(tx))
                .setNeutralButton("Fechar", null)
                .show();
    }

    private void showEditDialog(Transaction tx) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_transaction_edit, null);

        TextView btnExp = view.findViewById(R.id.btnEditExpense);
        TextView btnInc = view.findViewById(R.id.btnEditIncome);
        EditText etEditAmount = view.findViewById(R.id.etEditAmount);
        EditText etEditDesc = view.findViewById(R.id.etEditDescription);
        Spinner spEditCat = view.findViewById(R.id.spEditCategory);
        TextView tvEditDate = view.findViewById(R.id.tvEditDate);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                FinanceUtils.AVAILABLE_CATEGORIES
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEditCat.setAdapter(catAdapter);

        final String[] editType = {tx.isIncome() ? "income" : "expense"};
        final String[] editIsoDate = {tx.getDate() != null ? tx.getDate() : FinanceUtils.todayIsoDate()};

        Runnable updateToggle = () -> {
            if ("expense".equals(editType[0])) {
                btnExp.setBackgroundResource(R.drawable.bg_card_white);
                btnExp.setTextColor(ContextCompat.getColor(this, R.color.tertiary));
                btnInc.setBackground(null);
                btnInc.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
            } else {
                btnInc.setBackgroundResource(R.drawable.bg_card_white);
                btnInc.setTextColor(ContextCompat.getColor(this, R.color.primary));
                btnExp.setBackground(null);
                btnExp.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
            }
        };
        updateToggle.run();

        btnExp.setOnClickListener(v -> {
            editType[0] = "expense";
            updateToggle.run();
        });
        btnInc.setOnClickListener(v -> {
            editType[0] = "income";
            updateToggle.run();
        });

        etEditAmount.setText(String.format(Locale.US, "%.2f", tx.getAmount()));
        etEditDesc.setText(tx.getDescription());
        selectSpinnerCategory(spEditCat, tx.getCategory());
        tvEditDate.setText(FinanceUtils.formatIsoToBrDate(editIsoDate[0]));
        tvEditDate.setOnClickListener(v -> openDatePicker(editIsoDate[0], newIso -> {
            editIsoDate[0] = newIso;
            tvEditDate.setText(FinanceUtils.formatIsoToBrDate(newIso));
        }));

        new AlertDialog.Builder(this)
                .setTitle("Editar Lançamento")
                .setView(view)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String amtStr = etEditAmount.getText().toString().trim().replace(",", ".");
                    String desc = etEditDesc.getText().toString().trim();
                    String cat = spEditCat.getSelectedItem().toString();
                    double amt;
                    try {
                        amt = Double.parseDouble(amtStr);
                    } catch (NumberFormatException e) {
                        showFeedback("Valor inválido.");
                        return;
                    }
                    if (amt <= 0 || desc.isEmpty()) {
                        showFeedback("Preencha valor e descrição corretamente.");
                        return;
                    }
                    updateTransaction(tx.getId(), new TransactionRequest(editType[0], amt, desc, cat, editIsoDate[0]));
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void updateTransaction(String id, TransactionRequest request) {
        ApiClient.getService(this).update(id, request).enqueue(new Callback<Transaction>() {
            @Override
            public void onResponse(@NonNull Call<Transaction> call,
                                   @NonNull Response<Transaction> response) {
                if (response.isSuccessful()) {
                    showFeedback("Lançamento atualizado com sucesso!");
                    loadTransactions();
                } else {
                    showFeedback("Erro ao atualizar (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Transaction> call, @NonNull Throwable t) {
                showFeedback("Falha de rede ao atualizar lançamento.");
            }
        });
    }

    private void confirmDeleteTransaction(Transaction tx) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir lançamento")
                .setMessage("Deseja realmente remover \"" + tx.getDescription() + "\"?")
                .setPositiveButton("Excluir", (d, w) -> deleteTransaction(tx.getId()))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void deleteTransaction(String id) {
        ApiClient.getService(this).remove(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    showFeedback("Lançamento removido com sucesso!");
                    loadTransactions();
                } else {
                    showFeedback("Erro ao excluir (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                showFeedback("Falha de rede ao excluir lançamento.");
            }
        });
    }

    private void showSettingsDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null);
        EditText etApiUrl = view.findViewById(R.id.etApiUrl);
        MaterialButton btnReset = view.findViewById(R.id.btnResetSeedData);

        etApiUrl.setText(ApiClient.getBaseUrl(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Ajustes da API")
                .setView(view)
                .setPositiveButton("Salvar e Conectar", (d, w) -> {
                    ApiClient.saveBaseUrl(this, etApiUrl.getText().toString());
                    loadTransactions();
                })
                .setNegativeButton("Cancelar", null)
                .create();

        btnReset.setOnClickListener(v -> {
            dialog.dismiss();
            resetSeedData();
        });

        dialog.show();
    }

    private void resetSeedData() {
        ApiClient.getService(this).resetToSeed().enqueue(new Callback<List<Transaction>>() {
            @Override
            public void onResponse(@NonNull Call<List<Transaction>> call,
                                   @NonNull Response<List<Transaction>> response) {
                if (response.isSuccessful()) {
                    showFeedback("Dados de exemplo restaurados na API!");
                    loadTransactions();
                } else {
                    showFeedback("Erro ao restaurar dados (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Transaction>> call, @NonNull Throwable t) {
                showFeedback("Falha de rede ao restaurar dados.");
            }
        });
    }

    // ==================== RENDERIZAÇÃO DA INTERFACE ====================

    private void renderDashboard() {
        FinanceUtils.Totals totals = FinanceUtils.calculateTotals(allTransactions);
        lastBalance = totals.balance;

        updateBalanceDisplay();
        tvTotalIncome.setText("+ " + FinanceUtils.formatCurrency(totals.income));
        tvTotalExpense.setText("- " + FinanceUtils.formatCurrency(totals.expense));
        tvIncomeCount.setText(totals.incomeCount + (totals.incomeCount == 1 ? " entrada" : " entradas"));
        tvExpenseCount.setText(totals.expenseCount + (totals.expenseCount == 1 ? " despesa" : " despesas"));

        pillAll.setText("Todas (" + allTransactions.size() + ")");
        pillIncome.setText("Entradas (" + totals.incomeCount + ")");
        pillExpense.setText("Gastos (" + totals.expenseCount + ")");

        // Gráfico Donut e badges
        List<CategorySummary> categories = FinanceUtils.getExpensesByCategory(allTransactions);
        donutChartView.setData(categories, totals.expense);
        tvChartTotalLabel.setText(categories.size() + " categorias");
        renderCategoryBadges(categories);

        applyFiltersAndRenderList();
    }

    private void updateBalanceDisplay() {
        if (balanceHidden) {
            tvBalanceValue.setText("••••••");
            btnToggleBalance.setImageResource(R.drawable.ic_visibility_off);
        } else {
            tvBalanceValue.setText(FinanceUtils.formatCurrencyNumber(lastBalance));
            btnToggleBalance.setImageResource(R.drawable.ic_visibility);
        }
    }

    private void renderCategoryBadges(List<CategorySummary> categories) {
        gridCategoryBadges.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int limit = Math.min(categories.size(), 6);

        for (int i = 0; i < limit; i++) {
            CategorySummary item = categories.get(i);
            View badge = inflater.inflate(R.layout.item_category_badge, gridCategoryBadges, false);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            badge.setLayoutParams(params);

            View dot = badge.findViewById(R.id.viewColorDot);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(item.getColor());
            dot.setBackground(circle);

            ((TextView) badge.findViewById(R.id.tvCatName)).setText(item.getCategory());
            ((TextView) badge.findViewById(R.id.tvCatTotal)).setText(FinanceUtils.formatCurrency(item.getTotal()));
            ((TextView) badge.findViewById(R.id.tvCatPercent)).setText(item.getPercentage() + "%");

            gridCategoryBadges.addView(badge);
        }
    }

    private void applyFiltersAndRenderList() {
        String term = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Transaction> filtered = new ArrayList<>();

        for (Transaction tx : allTransactions) {
            boolean matchesType = "all".equals(activeFilter)
                    || ("income".equals(activeFilter) && tx.isIncome())
                    || ("expense".equals(activeFilter) && tx.isExpense());

            String desc = tx.getDescription() != null ? tx.getDescription().toLowerCase(Locale.ROOT) : "";
            String cat = tx.getCategory() != null ? tx.getCategory().toLowerCase(Locale.ROOT) : "";
            boolean matchesTerm = term.isEmpty() || desc.contains(term) || cat.contains(term);

            if (matchesType && matchesTerm) {
                filtered.add(tx);
            }
        }

        adapter.submitList(filtered);
        tvHistoryCount.setText(filtered.size() + (filtered.size() == 1 ? " lançamento" : " lançamentos"));
        cardEmptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showApiError(String message) {
        tvApiErrorMessage.setText(message);
        cardApiError.setVisibility(View.VISIBLE);
    }

    private void showFeedback(String message) {
        Snackbar.make(rootCoordinator, message, Snackbar.LENGTH_SHORT).show();
    }

    private interface OnDateSelectedListener {
        void onDateSelected(String isoDate);
    }

    private void openDatePicker(String currentIso, OnDateSelectedListener listener) {
        Calendar cal = Calendar.getInstance();
        try {
            String[] parts = currentIso.split("-");
            cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        } catch (Exception ignored) {
        }

        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String iso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    listener.onDateSelected(iso);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }
}
