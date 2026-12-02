# Biểu thức filter (Filter expressions)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/vector-sets/filtered-search/>
> Dùng biểu thức filter để tinh chỉnh kết quả tìm kiếm theo độ tương đồng vector với Redis vector sets


## Tổng quan (Overview)

Tìm kiếm có lọc (filtered search) cho phép bạn kết hợp tìm kiếm theo độ tương đồng vector với lọc theo giá trị vô hướng (scalar filtering). Bạn có thể gắn thuộc tính JSON cho các phần tử trong vector set, rồi lọc kết quả bằng các thuộc tính đó trong các truy vấn [`VSIM`](https://redis.io/docs/latest/commands/vsim).

Điều này cho phép các truy vấn như:

```bash
VSIM movies VALUES 3 0.5 0.8 0.2 FILTER '.year >= 1980 and .rating > 7'
```

## Gán thuộc tính (Assigning attributes)

Bạn có thể gắn thuộc tính khi thêm một vector mới bằng đối số `SETATTR`:

```bash
VADD vset VALUES 3 1 1 1 a SETATTR '{"year": 1950}'
```

Hoặc cập nhật chúng sau bằng lệnh [`VSETATTR`](https://redis.io/docs/latest/commands/vsetattr):

```bash
VSETATTR vset a '{"year": 1960}'
```

Bạn có thể lấy thuộc tính bằng lệnh [`VGETATTR`](https://redis.io/docs/latest/commands/vgetattr):

```bash
VGETATTR vset a
```

## Lọc trong khi tìm kiếm tương đồng (Filtering during similarity search)

Để lọc theo thuộc tính, truyền tuỳ chọn `FILTER` cho lệnh [`VSIM`](https://redis.io/docs/latest/commands/vsim):

```bash
VSIM vset VALUES 3 0 0 0 FILTER '.year > 1950'
```

Lệnh này chỉ trả về các phần tử thoả cả độ tương đồng vector lẫn biểu thức filter.

## Cú pháp biểu thức (Expression syntax)

Biểu thức hỗ trợ cú pháp quen thuộc giống JavaScript:

- Số học (Arithmetic): `+`, `-`, `*`, `/`, `%`, `**`
- So sánh (Comparison): `==`, `!=`, `>`, `<`, `>=`, `<=`
- Logic (Logical): `and`, `or`, `not` (hoặc `&&`, `||`, `!`)
- Kiểm tra thuộc (Containment): `in`
- Nhóm (Grouping): Dấu ngoặc `()`

Dùng ký hiệu dấu chấm để truy cập các field thuộc tính, ví dụ `.year`, `.rating`.

> Chỉ hỗ trợ các field ở cấp cao nhất (ví dụ `.genre`, nhưng không hỗ trợ `.movie.genre`).

## Các kiểu dữ liệu được hỗ trợ (Supported data types)

- Số (Numbers)
- String
- Boolean (được chuyển thành 1 hoặc 0)
- Mảng (Arrays) (dùng cho `in`)

Nếu một field bị thiếu hoặc không hợp lệ, phần tử đó bị bỏ qua mà không báo lỗi.

## FILTER-EF

Tuỳ chọn `FILTER-EF` kiểm soát số node ứng viên mà engine xem xét để tìm đủ kết quả thoả filter. Giá trị mặc định là `COUNT * 100`.

```bash
VSIM vset VALUES 3 0 0 0 COUNT 10 FILTER '.year > 2000' FILTER-EF 500
```

- Dùng giá trị cao hơn cho các filter hiếm khớp.
- Dùng `FILTER-EF 0` để quét bao nhiêu cũng được cho tới khi đáp ứng đủ yêu cầu.
- Engine sẽ dừng sớm nếu đã tìm được đủ kết quả chất lượng cao.

## Ví dụ (Examples)

```bash
# Filter by year range
VSIM movies VALUES 3 0.5 0.8 0.2 FILTER '.year >= 1980 and .year < 1990'

# Filter by genre and rating
VSIM movies VALUES 3 0.5 0.8 0.2 FILTER '.genre == "action" and .rating > 8.0'

# Use IN with array
VSIM movies VALUES 3 0.5 0.8 0.2 FILTER '.director in ["Spielberg", "Nolan"]'

# Math and logic
VSIM movies VALUES 3 0.5 0.8 0.2 FILTER '(.year - 2000) ** 2 < 100 and .rating / 2 > 4'
```

(Lần lượt: lọc theo khoảng năm; lọc theo thể loại và điểm đánh giá; dùng `in` với mảng; kết hợp toán học và logic.)

## Mẹo (Tips)

- Thuộc tính bị thiếu được coi là không khớp.
- Dùng `FILTER-EF` để cân chỉnh giữa độ phủ (recall) và hiệu năng.
- Kết hợp nhiều thuộc tính để lọc chi tiết hơn.

## Xem thêm (See also)

- [VSIM](https://redis.io/docs/latest/commands/vsim)
- [VADD](https://redis.io/docs/latest/commands/vadd)
- [VSETATTR](https://redis.io/docs/latest/commands/vsetattr)
- [VGETATTR](https://redis.io/docs/latest/commands/vgetattr)
