# Khả năng mở rộng (Scalability)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/vector-sets/scalability/>
> Mở rộng Redis vector sets để xử lý các tập dữ liệu và khối lượng công việc lớn hơn


## Khả năng mở rộng trên nhiều instance (Multi-instance scalability)

Vector set có thể mở rộng theo chiều ngang (horizontally) bằng cách chia nhỏ (shard) dữ liệu ra nhiều instance Redis. Việc này được thực hiện bằng cách phân vùng (partition) tập dữ liệu một cách thủ công qua các key và node.

### Chiến lược ví dụ (Example strategy)

Bạn có thể shard dữ liệu bằng consistent hash (băm nhất quán):

```python
key_index = crc32(item) % 3
key = f"vset:{key_index}"
```

Sau đó thêm các phần tử vào các key khác nhau:

```bash
VADD vset:0 VALUES 3 0.1 0.2 0.3 item1
VADD vset:1 VALUES 3 0.4 0.5 0.6 item2
```

Để chạy tìm kiếm tương đồng trên tất cả các shard, hãy gửi lệnh [`VSIM`](https://redis.io/docs/latest/commands/vsim) tới từng key rồi gộp kết quả ở phía client:

```bash
VSIM vset:0 VALUES ... WITHSCORES
VSIM vset:1 VALUES ... WITHSCORES
VSIM vset:2 VALUES ... WITHSCORES
```

Sau đó kết hợp và sắp xếp kết quả theo score.

## Các đặc tính chính (Key properties)

- Các thao tác ghi ([`VADD`](https://redis.io/docs/latest/commands/vadd), [`VREM`](https://redis.io/docs/latest/commands/vrem)) mở rộng tuyến tính — bạn có thể chèn song song trên nhiều instance.
- Các thao tác đọc ([`VSIM`](https://redis.io/docs/latest/commands/vsim)) không mở rộng tuyến tính — bạn phải truy vấn tất cả các shard để có tập kết quả đầy đủ.
- Vector set nhỏ hơn cho truy vấn nhanh hơn, nên việc phân tán chúng giúp giảm thời gian truy vấn trên mỗi node.
- Gộp kết quả ở phía client giữ cho logic đơn giản và không thêm chi phí phía server.

## Lợi ích về tính sẵn sàng (Availability benefits)

Mô hình sharding này cũng cải thiện khả năng chịu lỗi (fault tolerance):

- Nếu một instance bị sập, bạn vẫn có thể lấy kết quả một phần từ các instance khác.
- Dùng timeout và cơ chế dự phòng trả kết quả một phần (partial fallback) để tăng khả năng chống chịu.

## Lưu ý về độ trễ (Latency considerations)

Để tránh độ trễ bị cộng dồn qua N instance:

- Gửi truy vấn tới tất cả các shard song song.
- Chờ phản hồi chậm nhất.

Điều này khiến tổng độ trễ gần bằng thời gian của shard chậm nhất, chứ không phải tổng thời gian của tất cả.

## Tóm tắt (Summary)

| Mục tiêu (Goal)           | Cách tiếp cận (Approach)                          |
|---------------------------|---------------------------------------------------|
| Mở rộng việc chèn         | Chia dữ liệu ra nhiều key và instance             |
| Mở rộng việc đọc          | Truy vấn tất cả các shard và gộp kết quả          |
| Tính sẵn sàng cao         | Chấp nhận kết quả một phần khi một số shard lỗi   |
| Duy trì hiệu năng         | Dùng shard nhỏ hơn để duyệt nhanh hơn trên mỗi node |

## Xem thêm (See also)

- [Hiệu năng (Performance)](https://redis.io/docs/latest/develop/data-types/vector-sets/performance)
- [Tìm kiếm có lọc (Filtered search)](https://redis.io/docs/latest/develop/data-types/vector-sets/filtered-search)
- [Sử dụng bộ nhớ (Memory usage)](https://redis.io/docs/latest/develop/data-types/vector-sets/memory)
