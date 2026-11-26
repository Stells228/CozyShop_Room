package com.example.cozyshop_room;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.cozyshop_room.data.AppDatabase;
import com.example.cozyshop_room.data.Category;
import com.example.cozyshop_room.data.DBHelperWithLoader;
import com.example.cozyshop_room.data.Product;
import com.example.cozyshop_room.ui.CategoryAdapter;
import com.example.cozyshop_room.ui.CozyIcons;
import com.example.cozyshop_room.ui.ProductAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CozyShop";

    // Room запрещает запросы в главном потоке, поэтому работаем в фоне
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private DrawerLayout drawer;
    private ListView lvCategories;
    private GridView gridProducts;
    private ImageView ivHeader;
    private TextView tvHeaderSubtitle, tvFilterTitle, tvFilterCount;
    private EditText etSearch;

    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;
    private AppDatabase db;

    private final List<Category> categories = new ArrayList<>();
    private Category currentCategory = null;   // null = Все товары»
    private String currentQuery = "";
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawer = findViewById(R.id.drawerLayout);
        lvCategories = findViewById(R.id.lvCategories);
        gridProducts = findViewById(R.id.gridProducts);
        ivHeader = findViewById(R.id.ivHeader);
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        tvFilterTitle = findViewById(R.id.tvFilterTitle);
        tvFilterCount = findViewById(R.id.tvFilterCount);
        etSearch = findViewById(R.id.etSearch);
        gridProducts.setEmptyView(findViewById(R.id.tvEmpty));

        categoryAdapter = new CategoryAdapter(this);
        productAdapter = new ProductAdapter(this);
        lvCategories.setAdapter(categoryAdapter);
        gridProducts.setAdapter(productAdapter);

        // Гамбургер открывает боковую панель
        findViewById(R.id.btnMenu).setOnClickListener(v -> drawer.openDrawer(GravityCompat.START));

        // Выбор категории в панели.
        lvCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectCategory(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // ListView снимает выделение при каждом касании - фильтр не сбрасываем
            }
        });
        lvCategories.setOnItemClickListener((parent, view, position, id) -> {
            selectCategory(position);
            drawer.closeDrawer(GravityCompat.START);
        });

        // Поиск по названию (выборка внутри выбранной категории)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                currentQuery = s.toString().trim();
                loadProducts();
            }
        });

        // Карточки: нажатие - подробнее, долгое нажатие - удалить
        gridProducts.setOnItemClickListener((parent, view, position, id) ->
                showProductDetails(productAdapter.getItem(position)));
        gridProducts.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(productAdapter.getItem(position));
            return true;
        });

        // Добавление товара
        findViewById(R.id.fabAdd).setOnClickListener(v -> showAddDialog());

        // «Назад» сначала закрывает панель
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        loadData();
    }

    // Загрузка: 1) копируем БД из assets, 2) проверяем её через Cursor, 3) Room
    private void loadData() {
        io.execute(() -> {
            DBHelperWithLoader helper = new DBHelperWithLoader(this);
            String report = manualCursorCheck(helper);
            helper.close();

            db = AppDatabase.get(this);
            List<Category> loaded = db.categoryDao().getAll();
            List<Product> products = db.productDao().getAll();

            main.post(() -> {
                Toast.makeText(this, report, Toast.LENGTH_LONG).show();
                categories.clear();
                categories.addAll(loaded);
                categoryAdapter.setCategories(loaded);
                productAdapter.setCategories(loaded);
                lvCategories.setItemChecked(0, true);
                selectedPosition = 0;
                showProducts(products);
            });
        });
    }

    /** Выборка вручную: читаем обе таблицы обычным SQL через Cursor и пишем в Logcat (мой фильтр). */
    private String manualCursorCheck(DBHelperWithLoader helper) {
        SQLiteDatabase sqlDb = helper.openDataBase();
        int catCount = 0, prodCount = 0;

        try (Cursor c = sqlDb.rawQuery("SELECT id, name, icon, color FROM categories", null)) {
            Log.d(TAG, " categories (Cursor) ");
            while (c.moveToNext()) {
                Log.d(TAG, c.getInt(0) + " | " + c.getString(1) + " | " + c.getString(2) + " | " + c.getString(3));
                catCount++;
            }
        }
        try (Cursor c = sqlDb.rawQuery("SELECT id, name, price, category_id FROM products", null)) {
            Log.d(TAG, " products (Cursor) ");
            while (c.moveToNext()) {
                Log.d(TAG, c.getInt(0) + " | " + c.getString(1) + " | " + c.getDouble(2) + " ₽ | кат. " + c.getInt(3));
                prodCount++;
            }
        }
        String report = "Cursor: категорий " + catCount + ", товаров " + prodCount;
        Log.d(TAG, report);
        return report;
    }
    // Выборка товаров
    private void selectCategory(int position) {
        if (db == null) return;
        lvCategories.setItemChecked(position, true);
        if (position == selectedPosition) return;
        selectedPosition = position;

        currentCategory = categoryAdapter.getItem(position);
        String icon = currentCategory == null ? null : currentCategory.icon;
        changeHeader(CozyIcons.header(this, icon), CozyIcons.tagline(icon));
        loadProducts();
    }

    /** Запрос к Room по категории + отбор по названию. */
    private void loadProducts() {
        if (db == null) return;
        final Category category = currentCategory;
        final String query = currentQuery.toLowerCase(Locale.ROOT);
        io.execute(() -> {
            List<Product> list = (category == null)
                    ? db.productDao().getAll()
                    : db.productDao().getByCategory(category.id);

            // Поиск по названию делаем: LIKE в SQLite не различает регистр
            // только для латиницы, и «апельсин» не нашёл бы «Апельсины».
            if (!query.isEmpty()) {
                List<Product> filtered = new ArrayList<>();
                for (Product p : list) {
                    if (p.name != null && p.name.toLowerCase(Locale.ROOT).contains(query)) filtered.add(p);
                }
                list = filtered;
            }
            final List<Product> result = list;
            main.post(() -> showProducts(result));
        });
    }

    private void showProducts(List<Product> products) {
        productAdapter.setProducts(products);
        String title = currentCategory == null ? getString(R.string.cozy_all_products) : currentCategory.name;
        if (!currentQuery.isEmpty()) title += " · «" + currentQuery + "»";
        tvFilterTitle.setText(title);
        tvFilterCount.setText(CozyIcons.productsWord(products.size()));
    }

    /** Плавная смена картинки в шапке. */
    private void changeHeader(int drawableRes, String subtitle) {
        ivHeader.animate().alpha(0f).setDuration(150).withEndAction(() -> {
            ivHeader.setImageResource(drawableRes);
            tvHeaderSubtitle.setText(subtitle);
            ivHeader.animate().alpha(1f).setDuration(250).start();
        }).start();
    }

    // Добавление
    private void showAddDialog() {
        if (db == null || categories.isEmpty()) return;

        View form = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        EditText etName = form.findViewById(R.id.etName);
        EditText etDescription = form.findViewById(R.id.etDescription);
        EditText etPrice = form.findViewById(R.id.etPrice);
        Spinner spCategory = form.findViewById(R.id.spCategory);
        ImageView ivPreview = form.findViewById(R.id.ivCategoryPreview);

        ArrayAdapter<Category> spAdapter = new ArrayAdapter<>(this, R.layout.item_spinner, categories);
        spAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spCategory.setAdapter(spAdapter);
        if (currentCategory != null) {
            spCategory.setSelection(categories.indexOf(currentCategory));
        }
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ivPreview.setImageResource(CozyIcons.resolve(MainActivity.this, categories.get(position).icon));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Новый товар")
                .setView(form)
                .setBackground(ContextCompat.getDrawable(this, R.drawable.bg_dialog))
                .setPositiveButton("Добавить", null)
                .setNegativeButton("Отмена", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceText = etPrice.getText().toString().trim().replace(',', '.');
            if (TextUtils.isEmpty(name)) {
                etName.setError("Как называется товар?");
                return;
            }
            double price;
            try {
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException e) {
                etPrice.setError("Укажите цену числом");
                return;
            }

            Product p = new Product();
            p.name = name;
            p.description = etDescription.getText().toString().trim();
            p.price = price;
            p.categoryId = ((Category) spCategory.getSelectedItem()).id;

            io.execute(() -> {
                db.productDao().insert(p);
                main.post(() -> {
                    Toast.makeText(this, "Добавлено: " + p.name, Toast.LENGTH_SHORT).show();
                    loadProducts();
                });
            });
            dialog.dismiss();
        }));
        dialog.show();
    }

    // Подробности и удаление
    private void showProductDetails(Product p) {
        if (p == null) return;
        Category c = productAdapter.categoryOf(p);
        String message = (TextUtils.isEmpty(p.description) ? "" : p.description + "\n\n")
                + "Категория: " + (c != null ? c.name : "—") + "\n"
                + "Цена: " + ProductAdapter.formatPrice(p.price);

        new MaterialAlertDialogBuilder(this)
                .setTitle(p.name)
                .setMessage(message)
                .setIcon(CozyIcons.resolve(this, c != null ? c.icon : null))
                .setBackground(ContextCompat.getDrawable(this, R.drawable.bg_dialog))
                .setPositiveButton("Закрыть", null)
                .setNegativeButton("Удалить", (d, w) -> deleteProduct(p))
                .show();
    }

    private void confirmDelete(Product p) {
        if (p == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("Удалить товар?")
                .setMessage("«" + p.name + "» исчезнет из лавки.")
                .setBackground(ContextCompat.getDrawable(this, R.drawable.bg_dialog))
                .setPositiveButton("Удалить", (d, w) -> deleteProduct(p))
                .setNegativeButton("Оставить", null)
                .show();
    }

    private void deleteProduct(Product p) {
        io.execute(() -> {
            db.productDao().delete(p);
            main.post(() -> {
                Toast.makeText(this, "Удалено: " + p.name, Toast.LENGTH_SHORT).show();
                loadProducts();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}
