package com.example.icarservice.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Adapter.RecommendationAdapter;
import com.example.icarservice.R;
import com.example.icarservice.Decoration.RecommendationItem;

import java.util.ArrayList;
import java.util.List;

public class RecommendationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private RecommendationAdapter adapter;
    private List<RecommendationItem> recommendationList;

    public RecommendationsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recommendations, container, false);

        recyclerView = view.findViewById(R.id.recommendationsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        initializeRecommendations();

        adapter = new RecommendationAdapter(recommendationList);
        recyclerView.setAdapter(adapter);

        return view;
    }

    private void initializeRecommendations() {
        recommendationList = new ArrayList<>();

        recommendationList.add(new RecommendationItem(
                "Регулярное ТО",
                "• Масло и фильтр: каждые 10-15 тыс. км\n" +
                        "• Воздушный фильтр: каждые 20-30 тыс. км\n" +
                        "• Салонный фильтр: каждые 15-20 тыс. км\n" +
                        "• Тормозная жидкость: каждые 2 года\n" +
                        "• Антифриз: каждые 2-3 года"
        ));

        recommendationList.add(new RecommendationItem(
                "Проверка шин",
                "• Давление: проверяйте каждые 2 недели\n" +
                        "• Глубина протектора: минимум 1.6 мм\n" +
                        "• Сезонная смена: весна/осень\n" +
                        "• Балансировка: при каждой смене шин"
        ));

        recommendationList.add(new RecommendationItem(
                "Тормозная система",
                "• Тормозные колодки: замена каждые 40-60 тыс. км\n" +
                        "• Тормозные диски: проверка при замене колодок\n" +
                        "• Тормозная жидкость: замена каждые 2 года"
        ));

        recommendationList.add(new RecommendationItem(
                "Двигатель и трансмиссия",
                "• Прогрев двигателя: 2-3 минуты перед поездкой\n" +
                        "• Масло в КПП: замена каждые 60-80 тыс. км\n" +
                        "• Ремень ГРМ: замена по регламенту производителя"
        ));

        recommendationList.add(new RecommendationItem(
                "Электрика и аккумулятор",
                "• Аккумулятор: проверка клемм и заряда\n" +
                        "• Свечи зажигания: замена каждые 30-50 тыс. км\n" +
                        "• Фары и сигналы: регулярная проверка"
        ));

        recommendationList.add(new RecommendationItem(
                "Кузов и стекла",
                "• Мойка: регулярная, особенно зимой\n" +
                        "• Восковая обработка: 2-3 раза в год\n" +
                        "• Щетки стеклоочистителя: замена ежегодно"
        ));
    }
}