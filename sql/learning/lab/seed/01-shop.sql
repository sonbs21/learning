-- Dữ liệu cửa hàng online dùng xuyên suốt các bài. Cố định nhờ setseed → mọi người ra cùng số liệu.
SELECT setseed(0.42);

CREATE TABLE customers (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email       text NOT NULL UNIQUE,
    full_name   text NOT NULL,
    city        text NOT NULL,
    created_at  timestamptz NOT NULL
);

CREATE TABLE products (
    id        bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      text NOT NULL,
    category  text NOT NULL,
    price     numeric(12,0) NOT NULL CHECK (price > 0),
    stock     integer NOT NULL CHECK (stock >= 0)
);

CREATE TABLE orders (
    id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id  bigint NOT NULL REFERENCES customers(id),
    status       text NOT NULL CHECK (status IN ('pending','paid','shipped','cancelled')),
    created_at   timestamptz NOT NULL
);

CREATE TABLE order_items (
    order_id    bigint NOT NULL REFERENCES orders(id),
    product_id  bigint NOT NULL REFERENCES products(id),
    quantity    integer NOT NULL CHECK (quantity > 0),
    unit_price  numeric(12,0) NOT NULL,
    PRIMARY KEY (order_id, product_id)
);

INSERT INTO customers (email, full_name, city, created_at)
SELECT 'user' || g || '@example.com',
       (ARRAY['Nguyễn','Trần','Lê','Phạm','Hoàng','Vũ'])[1 + floor(random()*6)::int] || ' ' ||
       (ARRAY['An','Bình','Chi','Dũng','Hà','Khoa','Linh','Minh','Nam','Thảo'])[1 + floor(random()*10)::int],
       (ARRAY['Hà Nội','Hồ Chí Minh','Đà Nẵng','Hải Phòng','Cần Thơ'])[1 + floor(random()*5)::int],
       timestamptz '2024-01-01' + random() * interval '700 days'
FROM generate_series(1, 10000) g;

INSERT INTO products (name, category, price, stock)
SELECT c || ' #' || g, c,
       (10 + floor(random()*490)) * 1000,
       floor(random()*200)::int
FROM generate_series(1, 1000) g,
     LATERAL (SELECT (ARRAY['Sách','Điện thoại','Laptop','Áo','Giày','Đồ gia dụng'])[1 + (g % 6)] AS c) x;

INSERT INTO orders (customer_id, status, created_at)
SELECT 1 + floor(random()*10000)::bigint,
       (ARRAY['pending','paid','paid','shipped','shipped','shipped','cancelled'])[1 + floor(random()*7)::int],
       timestamptz '2024-06-01' + random() * interval '540 days'
FROM generate_series(1, 100000);

-- Mỗi đơn 1–4 dòng hàng, không trùng sản phẩm trong cùng đơn
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1 + floor(random()*3)::int, p.price
FROM orders o
CROSS JOIN LATERAL (
    SELECT DISTINCT 1 + floor(random()*1000)::bigint AS pid
    FROM generate_series(1, 1 + (o.id % 4)) WHERE o.id IS NOT NULL
) pick
JOIN products p ON p.id = pick.pid;

ANALYZE;
