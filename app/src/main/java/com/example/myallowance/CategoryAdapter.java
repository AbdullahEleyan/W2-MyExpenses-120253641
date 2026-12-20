package com.example.myallowance;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>{
    private List<CategoryTotal> categories = new ArrayList<>();
    private final OnCategoryClickListener listener;
    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryTotal category);
        void onCategoryLongClick(CategoryTotal category);
    }
    public CategoryAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<CategoryTotal> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryTotal category = categories.get(position);
        holder.tvCategoryName.setText(category.name);
        holder.tvSpentBudget.setText(category.totalSpent + " / " + category.budget);
        if (category.totalSpent > category.budget) {
            holder.tvSpentBudget.setTextColor(Color.RED);
        }else{
            holder.tvSpentBudget.setTextColor(Color.BLACK);
        }
        holder.itemView.setOnClickListener( v ->{
            if (listener != null){
                listener.onCategoryClick(category);
            }
        });
        holder.itemView.setOnLongClickListener( v ->  {
            if(listener != null){
                listener.onCategoryLongClick(category);
            }
            return true;
        });
    }
    @Override
    public int getItemCount() {
        return categories.size();
    }
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        TextView tvSpentBudget;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tv_category_name);
            tvSpentBudget = itemView.findViewById(R.id.tv_spent_budget);
        }
    }
}
