package com.example.icarservice.Fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Adapter.PromotionsAdminAdapter;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Promotion;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class PromotionsManagementFragment extends Fragment {

    private static final String TAG = "PromotionsManagementFragment";

    private RecyclerView recyclerView;
    private PromotionsAdminAdapter adapter;
    private List<Promotion> promotionsList;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;
    private Button btnBack;

    private AppDatabase database;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_promotions_management, container, false);

        database = AppDatabase.getDatabase(requireContext());
        sessionManager = new SessionManager(requireContext());

        if (!sessionManager.isAdmin()) {
            Toast.makeText(requireContext(), "Доступ запрещен", Toast.LENGTH_LONG).show();
            return view;
        }

        initViews(view);
        setupRecyclerView();
        setupListeners();
        loadPromotions();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        fabAdd = view.findViewById(R.id.fabAdd);
        btnBack = view.findViewById(R.id.btnBack);
    }

    private void setupRecyclerView() {
        promotionsList = new ArrayList<>();
        adapter = new PromotionsAdminAdapter(promotionsList, new PromotionsAdminAdapter.OnPromotionActionListener() {
            @Override
            public void onEditPromotion(Promotion promotion) {
                showEditPromotionDialog(promotion);
            }

            @Override
            public void onDeletePromotion(Promotion promotion) {
                showDeletePromotionDialog(promotion);
            }

            @Override
            public void onToggleActive(Promotion promotion, boolean isActive) {
                togglePromotionActive(promotion, isActive);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> showAddPromotionDialog());

        btnBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    private void loadPromotions() {
        showLoading(true);

        new Thread(() -> {
            try {
                // TODO: Заменить на реальный запрос из БД
                List<Promotion> promotions = getTestPromotions();

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    promotionsList.clear();
                    promotionsList.addAll(promotions);
                    adapter.updateData(promotionsList);

                    if (promotionsList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading promotions: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка загрузки акций", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private List<Promotion> getTestPromotions() {
        List<Promotion> list = new ArrayList<>();

        list.add(new Promotion(
                "Сезонное ТО со скидкой 20%",
                "Полное ТО со скидкой",
                "Комплексное техническое обслуживание включает замену масла, фильтров и диагностику",
                "Акция действует при предварительной записи",
                "🔧", 20, "до 30 ноября"
        ));

        list.add(new Promotion(
                "Бесплатная диагностика ходовой",
                "Диагностика ходовой бесплатно",
                "Полная диагностика подвески и ходовой части",
                "Бесплатно при любом ремонте",
                "🛞", 100, "постоянно"
        ));

        list.add(new Promotion(
                "Зимняя подготовка авто",
                "Комплекс услуг к зиме",
                "Подготовка автомобиля к зимнему сезону",
                "При комплексной подготовке скидка 15%",
                "❄️", 15, "до 15 декабря"
        ));

        return list;
    }

    private void showAddPromotionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_promotion_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etShortDesc = dialogView.findViewById(R.id.etShortDesc);
        EditText etFullDesc = dialogView.findViewById(R.id.etFullDesc);
        EditText etConditions = dialogView.findViewById(R.id.etConditions);
        EditText etEmoji = dialogView.findViewById(R.id.etEmoji);
        EditText etDiscount = dialogView.findViewById(R.id.etDiscount);
        EditText etValidUntil = dialogView.findViewById(R.id.etValidUntil);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Добавить акцию");

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String shortDesc = etShortDesc.getText().toString().trim();
            String fullDesc = etFullDesc.getText().toString().trim();
            String conditions = etConditions.getText().toString().trim();
            String emoji = etEmoji.getText().toString().trim();
            String discountStr = etDiscount.getText().toString().trim();
            String validUntil = etValidUntil.getText().toString().trim();

            if (validatePromotionInput(title, shortDesc, discountStr, validUntil)) {
                int discount = Integer.parseInt(discountStr);
                createPromotion(title, shortDesc, fullDesc, conditions, emoji, discount, validUntil);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showEditPromotionDialog(Promotion promotion) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_promotion_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etShortDesc = dialogView.findViewById(R.id.etShortDesc);
        EditText etFullDesc = dialogView.findViewById(R.id.etFullDesc);
        EditText etConditions = dialogView.findViewById(R.id.etConditions);
        EditText etEmoji = dialogView.findViewById(R.id.etEmoji);
        EditText etDiscount = dialogView.findViewById(R.id.etDiscount);
        EditText etValidUntil = dialogView.findViewById(R.id.etValidUntil);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Редактировать акцию");
        etTitle.setText(promotion.title);
        etShortDesc.setText(promotion.shortDescription);
        etFullDesc.setText(promotion.fullDescription);
        etConditions.setText(promotion.conditions);
        etEmoji.setText(promotion.emoji);
        etDiscount.setText(String.valueOf(promotion.discountPercent));
        etValidUntil.setText(promotion.validUntil);

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String shortDesc = etShortDesc.getText().toString().trim();
            String fullDesc = etFullDesc.getText().toString().trim();
            String conditions = etConditions.getText().toString().trim();
            String emoji = etEmoji.getText().toString().trim();
            String discountStr = etDiscount.getText().toString().trim();
            String validUntil = etValidUntil.getText().toString().trim();

            if (validatePromotionInput(title, shortDesc, discountStr, validUntil)) {
                int discount = Integer.parseInt(discountStr);
                updatePromotion(promotion, title, shortDesc, fullDesc, conditions, emoji, discount, validUntil);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeletePromotionDialog(Promotion promotion) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление акции")
                .setMessage("Вы уверены, что хотите удалить акцию \"" + promotion.title + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> deletePromotion(promotion))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private boolean validatePromotionInput(String title, String shortDesc, String discount, String validUntil) {
        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Введите название акции", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (shortDesc.isEmpty()) {
            Toast.makeText(getContext(), "Введите краткое описание", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (discount.isEmpty()) {
            Toast.makeText(getContext(), "Введите размер скидки", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (validUntil.isEmpty()) {
            Toast.makeText(getContext(), "Введите срок действия", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int d = Integer.parseInt(discount);
            if (d < 0 || d > 100) {
                Toast.makeText(getContext(), "Скидка должна быть от 0 до 100", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Скидка должна быть числом", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void createPromotion(String title, String shortDesc, String fullDesc,
                                 String conditions, String emoji, int discount, String validUntil) {
        showLoading(true);

        new Thread(() -> {
            try {
                Promotion promotion = new Promotion(title, shortDesc, fullDesc,
                        conditions, emoji, discount, validUntil);
                promotion.isActive = true;
                promotion.lastUpdated = System.currentTimeMillis();

                // TODO: Сохранить в БД

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Акция создана", Toast.LENGTH_SHORT).show();
                    loadPromotions();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error creating promotion: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка создания акции", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updatePromotion(Promotion promotion, String title, String shortDesc,
                                 String fullDesc, String conditions, String emoji,
                                 int discount, String validUntil) {
        showLoading(true);

        new Thread(() -> {
            try {
                promotion.title = title;
                promotion.shortDescription = shortDesc;
                promotion.fullDescription = fullDesc;
                promotion.conditions = conditions;
                promotion.emoji = emoji;
                promotion.discountPercent = discount;
                promotion.validUntil = validUntil;
                promotion.lastUpdated = System.currentTimeMillis();

                // TODO: Обновить в БД

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Акция обновлена", Toast.LENGTH_SHORT).show();
                    loadPromotions();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error updating promotion: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка обновления акции", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void togglePromotionActive(Promotion promotion, boolean isActive) {
        showLoading(true);

        new Thread(() -> {
            try {
                promotion.isActive = isActive;
                promotion.lastUpdated = System.currentTimeMillis();

                // TODO: Обновить в БД

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(),
                            isActive ? "Акция активирована" : "Акция деактивирована",
                            Toast.LENGTH_SHORT).show();
                    loadPromotions();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error toggling promotion: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void deletePromotion(Promotion promotion) {
        showLoading(true);

        new Thread(() -> {
            try {
                // TODO: Удалить из БД

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Акция удалена", Toast.LENGTH_SHORT).show();
                    loadPromotions();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error deleting promotion: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
}