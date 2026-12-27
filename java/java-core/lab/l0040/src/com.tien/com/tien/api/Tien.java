package com.tien.api;

import com.tien.noibo.BangTyGia;

public record Tien(long dong) {
    public double sangUsd() { return dong / BangTyGia.usd(); }
}
