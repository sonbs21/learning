-- Bài 2: thêm hai cột có NULL vào dữ liệu cửa hàng. Chạy lại bao nhiêu lần cũng ra cùng kết quả.
ALTER TABLE products  ADD COLUMN IF NOT EXISTS discount_price numeric(12,0);
ALTER TABLE customers ADD COLUMN IF NOT EXISTS referred_by bigint REFERENCES customers(id);

-- Cứ 5 sản phẩm thì 1 sản phẩm được giảm 20%; còn lại: chưa có giá khuyến mãi (NULL)
UPDATE products  SET discount_price = CASE WHEN id % 5 = 0 THEN price * 0.8 END;
-- Cứ 4 khách thì 1 khách được người khác giới thiệu; còn lại: không ai giới thiệu (NULL)
UPDATE customers SET referred_by    = CASE WHEN id % 4 = 0 THEN id / 4 END;
