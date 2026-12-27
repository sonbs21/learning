# Xử lý sự cố (Troubleshooting)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/vector-sets/troubleshooting/>
> Chẩn đoán và gỡ lỗi các vấn đề khi làm việc với Redis vector sets


## Các thách thức thường gặp (Common challenges)

Vector set về bản chất là xấp xỉ (approximate). Điều đó khiến việc gỡ lỗi khó hơn so với các truy vấn khớp chính xác. Mục này giúp bạn hiểu các vấn đề liên quan tới recall, lọc (filtering) và cấu trúc đồ thị.

## Recall thấp hoặc thiếu kết quả (Low recall or missing results)

Nếu [`VSIM`](https://redis.io/docs/latest/commands/vsim) không trả về các phần tử như mong đợi:

- Tăng tham số `EF`:

  ```bash
  VSIM myset VALUES 3 ... COUNT 10 EF 1000
  ```

- Kiểm tra chế độ lượng tử hoá. Lượng tử hoá nhị phân (`BIN`) đánh đổi độ chính xác lấy tốc độ.
- Dùng `TRUTH` để so sánh kết quả với một lần quét tuyến tính (linear scan):

  ```bash
  VSIM myset VALUES 3 ... COUNT 10 TRUTH
  ```

  Cách này cho bạn kết quả chính xác nhất để kiểm chứng, nhưng chậm.

## Các vấn đề khi lọc (Filtering issues)

Filter sẽ âm thầm loại bỏ phần tử nếu:

- Một field bị thiếu trong thuộc tính của phần tử
- JSON không hợp lệ
- Kiểu dữ liệu không khớp với biểu thức (ví dụ `.rating > 8` khi `.rating` là string)

Hãy thử lấy thuộc tính bằng [`VGETATTR`](https://redis.io/docs/latest/commands/vgetattr):

```bash
VGETATTR myset myelement
```

Kiểm tra kỹ lại tên field, tính hợp lệ của JSON và kiểu giá trị.

## Sử dụng bộ nhớ bất thường (Unexpected memory usage)

Các vấn đề bộ nhớ có thể phát sinh từ:

- Vector lớn (dùng `REDUCE` để chiếu xuống ít chiều hơn)
- Giá trị `M` cao làm phình đồ thị liên kết
- Thuộc tính JSON lớn hoặc lồng nhau sâu
- Lưu vector `FP32` thô (`NOQUANT`)

Dùng lượng tử hoá `Q8` mặc định và thuộc tính gọn nhẹ để tiết kiệm bộ nhớ.

## Kiểm tra đồ thị (Inspecting the graph)

Dùng [`VLINKS`](https://redis.io/docs/latest/commands/vlinks) để xem xét các kết nối của một node:

```bash
VLINKS myset myelement WITHSCORES
```

- Giúp bạn kiểm tra xem có tồn tại các node bị cô lập hoặc kết nối yếu hay không.
- Hữu ích để giải thích recall kém.

## Đột biến khi xoá (Deletion spikes)

Các set lớn bị xoá bằng lệnh `DEL` có thể làm độ trễ tăng vọt trong chốc lát khi Redis thu hồi bộ nhớ và xây dựng lại các liên kết HNSW.

## Những điểm bất thường khi replication (Replication quirks)

- `VADD` với `REDUCE` không replicate ma trận chiếu ngẫu nhiên (random projection matrix).
- Các replica sẽ tạo ra các vector đã chiếu khác nhau cho cùng một đầu vào.

Điều này không ảnh hưởng tới tìm kiếm tương đồng nhưng có ảnh hưởng tới kết quả của [`VEMB`](https://redis.io/docs/latest/commands/vemb).

## Tóm tắt (Summary)

| Triệu chứng (Symptom)            | Thử cách này (Try this)                                   |
|----------------------------------|-----------------------------------------------------------|
| Recall kém                       | Dùng `EF` cao hơn, kiểm tra lượng tử hoá, dùng `TRUTH`     |
| Filter loại bỏ quá nhiều         | Kiểm tra thuộc tính bằng `VGETATTR`, đơn giản hoá biểu thức |
| Bộ nhớ tăng đột biến             | Dùng `REDUCE`, `Q8`, `M` nhỏ hơn, JSON gọn nhẹ             |
| Replication không khớp với REDUCE | Tránh phụ thuộc vào các vector đã chiếu từ replica        |

## Xem thêm (See also)

- [Tìm kiếm có lọc (Filtered Search)](https://redis.io/docs/latest/develop/data-types/vector-sets/filtered-search)
- [Sử dụng bộ nhớ (Memory Usage)](https://redis.io/docs/latest/develop/data-types/vector-sets/memory)
- [Hiệu năng (Performance)](https://redis.io/docs/latest/develop/data-types/vector-sets/performance)
