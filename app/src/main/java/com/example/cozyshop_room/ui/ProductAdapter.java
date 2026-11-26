package com.example.cozyshop_room.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import com.example.cozyshop_room.R;
import com.example.cozyshop_room.data.Category;
import com.example.cozyshop_room.data.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Квадратные карточки товаров для сетки 2хN. */
public class ProductAdapter extends ArrayAdapter<Product> {

    private final LayoutInflater inflater;
    private final Map<Integer, Category> categoriesById = new HashMap<>();
    private final float corner;

    public ProductAdapter(Context context) {
        super(context, 0);
        inflater = LayoutInflater.from(context);
        corner = 22 * context.getResources().getDisplayMetrics().density;
    }

    public void setCategories(List<Category> categories) {
        categoriesById.clear();
        for (Category c : categories) categoriesById.put(c.id, c);
    }

    public Category categoryOf(Product p) {
        return categoriesById.get(p.categoryId);
    }

    public void setProducts(List<Product> products) {
        clear();
        addAll(products);   // addAll сам вызывает notifyDataSetChanged()
    }

    public static String formatPrice(double price) {
        return String.format(Locale.getDefault(), "%,.0f ₽", price);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_product_tile, parent, false);
            h = new ViewHolder();
            h.top = convertView.findViewById(R.id.tileTop);
            h.icon = convertView.findViewById(R.id.ivProductIcon);
            h.name = convertView.findViewById(R.id.tvProductName);
            h.price = convertView.findViewById(R.id.tvProductPrice);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Product p = getItem(position);
        if (p == null) return convertView;
        Category c = categoriesById.get(p.categoryId);

        h.name.setText(p.name);
        h.price.setText(formatPrice(p.price));
        h.icon.setImageResource(CozyIcons.resolve(getContext(), c != null ? c.icon : null));

        // верхняя половина карточки - мягкий цвет категории, скруглена только сверху
        int color = CozyIcons.parseColor(c != null ? c.color : null);
        GradientDrawable topBg = new GradientDrawable();
        topBg.setColor(ColorUtils.setAlphaComponent(color, 0x48));
        topBg.setCornerRadii(new float[]{corner, corner, corner, corner, 0, 0, 0, 0});
        h.top.setBackground(topBg);

        return convertView;
    }

    private static class ViewHolder {
        View top;
        ImageView icon;
        TextView name, price;
    }
}
