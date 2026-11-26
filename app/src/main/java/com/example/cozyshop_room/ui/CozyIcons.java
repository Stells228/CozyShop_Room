package com.example.cozyshop_room.ui;

import android.content.Context;
import android.graphics.Color;

import com.example.cozyshop_room.R;

/** Мелкие помощники для оформления. */
public final class CozyIcons {

    private CozyIcons() { }

    /** Имя картинки из БД ("ic_cat_fruits") -> id ресурса R.drawable.ic_cat_fruits. */
    public static int resolve(Context context, String iconName) {
        if (iconName == null) return R.drawable.ic_cat_all;
        int id = context.getResources().getIdentifier(iconName, "drawable", context.getPackageName());
        return id != 0 ? id : R.drawable.ic_cat_all;
    }

    /** Картинка шапки под категорию: "ic_cat_fruits" -> R.drawable.header_fruits. */
    public static int header(Context context, String iconName) {
        if (iconName == null) return R.drawable.header_all;
        String name = iconName.replace("ic_cat_", "header_");
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        return id != 0 ? id : R.drawable.header_all;
    }

    /** Подпись под заголовком в шапке. */
    public static String tagline(String iconName) {
        if (iconName == null) return "маленький магазинчик уюта";
        switch (iconName) {
            case "ic_cat_fruits":  return "витаминный уголок";
            case "ic_cat_bakery":  return "только что из духовки";
            case "ic_cat_drinks":  return "согреться и выдохнуть";
            case "ic_cat_flowers": return "немного весны в доме";
            case "ic_cat_home":    return "мягкий свет и тёплый плед";
            case "ic_cat_plants":  return "зелёные соседи";
            default:               return "маленький магазинчик уюта";
        }
    }

    /** Строка "#E07A3F" из БД -> цвет; если что-то не так - терракотовый. */
    public static int parseColor(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return Color.parseColor("#C8622F");
        }
    }

    /** «1 товар», «3 товара», «7 товаров». */
    public static String productsWord(int n) {
        int n10 = n % 10, n100 = n % 100;
        if (n10 == 1 && n100 != 11) return n + " товар";
        if (n10 >= 2 && n10 <= 4 && (n100 < 12 || n100 > 14)) return n + " товара";
        return n + " товаров";
    }
}
