package com.shop;

import com.tien.api.Tien;

public class Main {
    public static void main(String[] args) {
        Tien t = new Tien(500_000);
        System.out.println(t + " = " + t.sangUsd() + " USD");
        System.out.println("module của tôi: " + Main.class.getModule().getName());
    }
}
