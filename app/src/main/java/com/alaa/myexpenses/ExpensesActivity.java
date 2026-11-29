package com.alaa.myexpenses;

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
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        if (getSupportActionBar() != null && categoryName != null) {
            getSupportActionBar().setTitle(categoryName);
        }

        db = ExpenseDatabase.getDatabase(this);

        EditText etTitle = findViewById(R.id.etExpenseTitle);
        EditText etAmount = findViewById(R.id.etExpenseAmount);
        Button btnAdd = findViewById(R.id.btnAddExpense);
        RecyclerView rv = findViewById(R.id.rvExpenses);

        adapter = new ExpenseAdapter(expense -> {
            new AlertDialog.Builder(ExpensesActivity.this)
                    .setTitle("حذف المصروف")
                    .setMessage("هل تريد حذف مصروف «" + expense.title + "»؟")
                    .setPositiveButton("حذف", (dialog, which) -> {
                        ExpenseDatabase.databaseWriteExecutor.execute(() -> db.expenseDao().delete(expense));
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        db.expenseDao().getByCategory(categoryId).observe(this, expenses -> {
            adapter.setList(expenses);
        });

        btnAdd.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            if (title.isEmpty() || amountStr.isEmpty() || categoryId == -1) {
                Toast.makeText(this, "أدخل الوصف والمبلغ", Toast.LENGTH_SHORT).show();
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
    }
}