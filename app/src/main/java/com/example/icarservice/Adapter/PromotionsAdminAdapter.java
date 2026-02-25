package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.Promotion;
import com.example.icarservice.R;

import java.util.List;

public class PromotionsAdminAdapter extends RecyclerView.Adapter<PromotionsAdminAdapter.PromotionViewHolder> {

    private List<Promotion> promotionList;
    private OnPromotionActionListener listener;

    public interface OnPromotionActionListener {
        void onEditPromotion(Promotion promotion);
        void onDeletePromotion(Promotion promotion);
        void onToggleActive(Promotion promotion, boolean isActive);
    }

    public PromotionsAdminAdapter(List<Promotion> promotionList, OnPromotionActionListener listener) {
        this.promotionList = promotionList;
        this.listener = listener;
    }

    public void updateData(List<Promotion> newList) {
        this.promotionList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PromotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_promotion_admin, parent, false);
        return new PromotionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PromotionViewHolder holder, int position) {
        Promotion promotion = promotionList.get(position);
        holder.bind(promotion);
    }

    @Override
    public int getItemCount() {
        return promotionList.size();
    }

    class PromotionViewHolder extends RecyclerView.ViewHolder {
        private TextView tvEmoji, tvTitle, tvShortDesc, tvDiscount, tvValidUntil, tvStatus;
        private Button btnEdit, btnDelete, btnToggleActive;
        private CardView cardView;

        PromotionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvShortDesc = itemView.findViewById(R.id.tvShortDesc);
            tvDiscount = itemView.findViewById(R.id.tvDiscount);
            tvValidUntil = itemView.findViewById(R.id.tvValidUntil);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnToggleActive = itemView.findViewById(R.id.btnToggleActive);
            cardView = itemView.findViewById(R.id.cardView);
        }

        void bind(Promotion promotion) {
            tvEmoji.setText(promotion.emoji);
            tvTitle.setText(promotion.title);
            tvShortDesc.setText(promotion.shortDescription);
            tvDiscount.setText("-" + promotion.discountPercent + "%");
            tvValidUntil.setText("до " + promotion.validUntil);

            if (promotion.isActive) {
                tvStatus.setText("Активна");
                tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                btnToggleActive.setText("Деактивировать");
                cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.white));
            } else {
                tvStatus.setText("Неактивна");
                tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                btnToggleActive.setText("Активировать");
                cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.background_light));
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditPromotion(promotion);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeletePromotion(promotion);
                }
            });

            btnToggleActive.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleActive(promotion, !promotion.isActive);
                }
            });
        }
    }
}