package com.example.icarservice.Decoration;

import android.graphics.Rect;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class PromotionsItemDecoration extends RecyclerView.ItemDecoration {
    private final int spacing;

    public PromotionsItemDecoration(int spacing) {
        this.spacing = spacing;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);

        int position = parent.getChildAdapterPosition(view);

        if (position != state.getItemCount() - 1) {
            outRect.right = spacing;
        }

        if (position == 0) {
            outRect.left = spacing / 2;
        }
    }
}