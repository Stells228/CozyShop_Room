package com.example.cozyshop_room.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Сущность «Товар» - таблица products.
 * category_id - внешний ключ на categories.id (привязка товара к категории).
 */
@Entity(tableName = "products",
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "id",
                childColumns = "category_id",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("category_id"))
public class Product {

    // autoGenerate: при добавлении нового товара id = 0, и SQLite сам выдаст следующий номер
    @PrimaryKey(autoGenerate = true)
    public int id;                 // INTEGER NOT NULL

    @ColumnInfo(name = "name")
    public String name;            // TEXT

    @ColumnInfo(name = "description")
    public String description;     // TEXT

    @ColumnInfo(name = "price")
    public double price;           // REAL NOT NULL

    @ColumnInfo(name = "category_id")
    public int categoryId;         // INTEGER NOT NULL

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
