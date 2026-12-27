package com.donhang;

import com.donhang.model.DonHang;
import com.khung.Khung;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println(Khung.sangJson(new DonHang("D1", 50_000)));
    }
}
