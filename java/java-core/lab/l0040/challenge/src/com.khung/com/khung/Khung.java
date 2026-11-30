package com.khung;

import java.lang.reflect.Field;
import java.util.StringJoiner;

public class Khung {
    // Biến object thành chuỗi kiểu JSON bằng cách đọc thẳng các field (kể cả private).
    public static String sangJson(Object o) throws IllegalAccessException {
        StringJoiner j = new StringJoiner(", ", "{", "}");
        for (Field f : o.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            j.add("\"" + f.getName() + "\": " + f.get(o));
        }
        return j.toString();
    }
}
