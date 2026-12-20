package com.example.myallowance;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ExpensesActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private ExpenseAdapter adapter;
    private EditText etTitle, etAmount;
    private Button btnAddExpense;
    private RecyclerView rvExpenses;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        if (getSupportActionBar() != null && categoryName != null) {
            getSupportActionBar().setTitle(categoryName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTitle = findViewById(R.id.etExpenseTitle);
        etAmount = findViewById(R.id.etExpenseAmount);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        rvExpenses = findViewById(R.id.rvExpenses);

        db = ExpenseDatabase.getDatabase(this);

        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expense -> {
            new AlertDialog.Builder(ExpensesActivity.this)
                    .setTitle("Delete Expense")
                    .setMessage("Are you sure you want to delete " + expense.title + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                            db.expenseDao().delete(expense);
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        rvExpenses.setAdapter(adapter);

        btnAddExpense.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();

            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter title and amount", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            long now = System.currentTimeMillis();

            ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                db.expenseDao().insert(new Expense(categoryId, title, amount, now));
            });

            etTitle.setText("");
            etAmount.setText("");
        });

        db.expenseDao().getByCategory(categoryId).observe(this, expenses -> {
            adapter.setExpenses(expenses);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}