package com.example.myallowance;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private CategoryAdapter adapter;
    private EditText etCategoryName, etBudget;
    private Button btnAdd;
    private RecyclerView rvCategories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCategoryName = findViewById(R.id.etCategoryName);
        etBudget = findViewById(R.id.etBudget);
        btnAdd = findViewById(R.id.btnAdd);
        rvCategories = findViewById(R.id.rvCategories);

        db = ExpenseDatabase.getDatabase(this);

        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onCategoryClick(CategoryTotal category) {
                Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                intent.putExtra("CATEGORY_ID", category.id);
                intent.putExtra("CATEGORY_NAME", category.name);
                startActivity(intent);
            }

            @Override
            public void onCategoryLongClick(CategoryTotal category) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete category")
                        .setMessage("Are you sure you want to delete " + category.name + "? All its expenses will also be deleted!")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            Category categoryToDelete = new Category(category.name, category.budget);
                            categoryToDelete.id = category.id;
                            ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                                db.categoryDao().delete(categoryToDelete);
                            });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
        rvCategories.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String name = etCategoryName.getText().toString().trim();
            String budgetStr = etBudget.getText().toString().trim();

            if (name.isEmpty() || budgetStr.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter category name and budget", Toast.LENGTH_SHORT).show();
                return;
            }

            double budget = Double.parseDouble(budgetStr);
            ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                db.categoryDao().insert(new Category(name, budget));
            });

            etCategoryName.setText("");
            etBudget.setText("");
        });

        db.categoryDao().getCategoriesWithTotal().observe(this, categories -> {
            adapter.setCategories(categories);
        });

        db.expenseDao().getAllExpenseTotal().observe(this, total -> {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Total: " + (total != null ? total : 0.0));
            }
        });
    }
}