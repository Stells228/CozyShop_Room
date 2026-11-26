package com.example.cozyshop_room.data;

import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

@Dao
public interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY id")
    List<Category> getAll();
}
