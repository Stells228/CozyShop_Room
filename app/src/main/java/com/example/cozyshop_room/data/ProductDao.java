package com.example.cozyshop_room.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ProductDao {

    /** Все товары. */
    @Query("SELECT * FROM products ORDER BY category_id, name")
    List<Product> getAll();

    /** Выборка: только товары выбранной категории. */
    @Query("SELECT * FROM products WHERE category_id = :categoryId ORDER BY name")
    List<Product> getByCategory(int categoryId);

    /** Добавить товар, вернёт id новой строки. */
    @Insert
    long insert(Product product);

    /** Удалить товар (Room ищет строку по первичному ключу id). */
    @Delete
    void delete(Product product);
}
