package com.alaa.myexpenses;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ExpenseDatabase.getDatabase(this);

        EditText etName = findViewById(R.id.etCategoryName);
        EditText etBudget = findViewById(R.id.etCategoryBudget);
        Button btnAdd = findViewById(R.id.btnAddCategory);
        RecyclerView rv = findViewById(R.id.rvCategories);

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
                        .setTitle("حذف التصنيف")
                        .setMessage("هل أنت متأكد من حذف «" + category.name + "»؟ سيتم حذف جميع مصاريفه أيضاً!")
                        .setPositiveButton("حذف", (dialog, which) -> {
                            Category catToDelete = new Category(category.name, category.budget);
                            catToDelete.id = category.id;
                            ExpenseDatabase.databaseWriteExecutor.execute(() -> db.categoryDao().delete(catToDelete));
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        db.categoryDao().getCategoriesWithTotal().observe(this, categories -> {
            adapter.setList(categories);
        });

        db.categoryDao().getAllExpensesTotal().observe(this, total -> {
            double totalVal = (total != null) ? total : 0.0;
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Total: " + totalVal);
            }
        });

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String budgetStr = etBudget.getText().toString().trim();
            if (name.isEmpty() || budgetStr.isEmpty()) {
                Toast.makeText(this, "أدخل الاسم والميزانية", Toast.LENGTH_SHORT).show();
                return;
            }
            double budget = Double.parseDouble(budgetStr);
            ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                db.categoryDao().insert(new Category(name, budget));
            });
            etName.setText("");
            etBudget.setText("");
        });
    }
}