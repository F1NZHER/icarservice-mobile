package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.Promotion;
import com.example.icarservice.R;

import java.util.List;

public class PromotionsAdapter extends RecyclerView.Adapter<PromotionsAdapter.PromotionViewHolder> {

    private List<Promotion> promotionsList;

    public PromotionsAdapter(List<Promotion> promotionsList) {
        this.promotionsList = promotionsList;
    }

    @NonNull
    @Override
    public PromotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_promotion_card, parent, false);
        return new PromotionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PromotionViewHolder holder, int position) {
        Promotion promotion = promotionsList.get(position);
        holder.bind(promotion);
    }

    @Override
    public int getItemCount() {
        return promotionsList != null ? promotionsList.size() : 0;
    }

    static class PromotionViewHolder extends RecyclerView.ViewHolder {
        private View cardPromotion, layoutFront, layoutBack;
        private TextView tvPromotionEmoji, tvPromotionTitle, tvPromotionShortDesc,
                tvDiscountPercent, tvValidUntil;
        private TextView tvPromotionTitleBack, tvPromotionFullDesc, tvPromotionConditions;

        private boolean isFrontVisible = true;

        public PromotionViewHolder(@NonNull View itemView) {
            super(itemView);

            cardPromotion = itemView.findViewById(R.id.cardPromotion);
            layoutFront = itemView.findViewById(R.id.layoutFront);
            layoutBack = itemView.findViewById(R.id.layoutBack);

            // Front side views
            tvPromotionEmoji = itemView.findViewById(R.id.tvPromotionEmoji);
            tvPromotionTitle = itemView.findViewById(R.id.tvPromotionTitle);
            tvPromotionShortDesc = itemView.findViewById(R.id.tvPromotionShortDesc);
            tvDiscountPercent = itemView.findViewById(R.id.tvDiscountPercent);
            tvValidUntil = itemView.findViewById(R.id.tvValidUntil);

            // Back side views
            tvPromotionTitleBack = itemView.findViewById(R.id.tvPromotionTitleBack);
            tvPromotionFullDesc = itemView.findViewById(R.id.tvPromotionFullDesc);
            tvPromotionConditions = itemView.findViewById(R.id.tvPromotionConditions);

            setupClickListeners();
        }

        private void setupClickListeners() {
            cardPromotion.setOnClickListener(v -> flipCard());
        }

        private void flipCard() {
            if (isFrontVisible) {
                // Flip to back
                flipToBack();
            } else {
                // Flip to front
                flipToFront();
            }
            isFrontVisible = !isFrontVisible;
        }

        private void flipToBack() {
            Animation flipOut = AnimationUtils.loadAnimation(itemView.getContext(), R.anim.flip_out);
            Animation flipIn = AnimationUtils.loadAnimation(itemView.getContext(), R.anim.flip_in);

            flipOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    layoutFront.setVisibility(View.GONE);
                    layoutBack.setVisibility(View.VISIBLE);
                    layoutBack.startAnimation(flipIn);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });

            layoutFront.startAnimation(flipOut);
        }

        private void flipToFront() {
            Animation flipOut = AnimationUtils.loadAnimation(itemView.getContext(), R.anim.flip_out);
            Animation flipIn = AnimationUtils.loadAnimation(itemView.getContext(), R.anim.flip_in);

            flipOut.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    layoutBack.setVisibility(View.GONE);
                    layoutFront.setVisibility(View.VISIBLE);
                    layoutFront.startAnimation(flipIn);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });

            layoutBack.startAnimation(flipOut);
        }

        public void bind(Promotion promotion) {
            if (promotion != null) {
                // Reset to front side when binding
                isFrontVisible = true;
                layoutFront.setVisibility(View.VISIBLE);
                layoutBack.setVisibility(View.GONE);

                // Front side data
                tvPromotionEmoji.setText(promotion.emoji);
                tvPromotionTitle.setText(promotion.title);
                tvPromotionShortDesc.setText(promotion.shortDescription);
                tvDiscountPercent.setText("-" + promotion.discountPercent + "%");
                tvValidUntil.setText(promotion.validUntil);

                // Back side data
                tvPromotionTitleBack.setText(promotion.title);
                tvPromotionFullDesc.setText(promotion.fullDescription);
                tvPromotionConditions.setText(promotion.conditions);
            }
        }
    }
}