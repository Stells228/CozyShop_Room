package com.example.cozyshop_room.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.cozyshop_room.R;
import com.example.cozyshop_room.data.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Список категорий. Позиция 0 - «Все товары» (её нет в БД, это добавляем сами),
 * дальше идут категории из таблицы categories.
 */
public class CategoryAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final Context context;
    private final List<Category> categories = new ArrayList<>();

    public CategoryAdapter(Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    public void setCategories(List<Category> list) {
        categories.clear();
        categories.addAll(list);
        notifyDataSetChanged();
    }

    /** null - значит выбран пункт «Все товары». */
    @Override
    public Category getItem(int position) {
        return position == 0 ? null : categories.get(position - 1);
    }

    @Override
    public int getCount() {
        return categories.size() + 1;
    }

    @Override
    public long getItemId(int position) {
        Category c = getItem(position);
        return c == null ? 0 : c.id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_category, parent, false);
            h = new ViewHolder();
            h.icon = convertView.findViewById(R.id.ivCategoryIcon);
            h.name = convertView.findViewById(R.id.tvCategoryName);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Category c = getItem(position);
        if (c == null) {
            h.name.setText(R.string.cozy_all_products);
            h.icon.setImageResource(R.drawable.ic_cat_all);
        } else {
            h.name.setText(c.name);
            h.icon.setImageResource(CozyIcons.resolve(context, c.icon));
        }
        return convertView;
    }

    private static class ViewHolder {
        ImageView icon;
        TextView name;
    }
}
