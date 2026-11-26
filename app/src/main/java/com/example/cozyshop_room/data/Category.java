package com.example.cozyshop_room.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Сущность «Категория» - таблица categories в shop.db.
 */
@Entity(tableName = "categories")
public class Category {

    @PrimaryKey
    public int id;                 // INTEGER NOT NULL

    @ColumnInfo(name = "name")
    public String name;            // TEXT

    @ColumnInfo(name = "icon")
    public String icon;            // TEXT - имя drawable, например "ic_cat_fruits"

    @ColumnInfo(name = "color")
    public String color;           // TEXT - цвет категории, например "#E07A3F"

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
