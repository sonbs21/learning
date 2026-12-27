# Các replica đủ điều kiện làm leader (Eligible Leader Replicas)

> Eligible Leader Replicas (ELR — KIP-966): cách bầu leader an toàn hơn, cách bật/tắt và lưu ý về cấu hình `min.insync.replicas`.
>
> Nguồn: <https://kafka.apache.org/44/operations/eligible-leader-replicas/> (Apache Kafka 4.4, Apache License 2.0)

## Tổng quan (Overview)

Kể từ Apache Kafka 4.0, Eligible Leader Replicas ([KIP-966 Part 1](https://cwiki.apache.org/confluence/x/mpOzDw)) đã có sẵn cho người dùng như một cải tiến cho cơ chế replication (sao chép dữ liệu) của Kafka (ELR được bật mặc định trên các cluster mới kể từ 4.1). Vì quy tắc "strict min ISR" (min ISR nghiêm ngặt) đã được áp dụng chung — nghĩa là high watermark (mốc offset cao nhất mà consumer được phép đọc) của partition dữ liệu không thể tăng nếu kích thước ISR (in-sync replicas — tập replica đang đồng bộ với leader) nhỏ hơn min ISR (`min.insync.replicas`) — nên một số replica không nằm trong ISR trở nên an toàn để làm leader. KRaft controller lưu những replica này trong trường của PartitionRecord có tên `Eligible Leader Replicas`. Trong quá trình bầu leader (leader election), controller sẽ chọn leader theo thứ tự sau:

  * Nếu ISR không rỗng, chọn một replica trong đó.
  * Nếu ELR không rỗng, chọn một replica không bị fenced (không bị cô lập/chặn khỏi cluster).
  * Chọn leader được biết gần nhất nếu nó không bị fenced. Đây là hành vi tương tự như trước bản 4.0 khi tất cả replica đều offline.

## Nâng cấp & hạ cấp (Upgrade & Downgrade)

ELR không được bật mặc định ở bản 4.0. Để bật giao thức mới trên server, đặt `eligible.leader.replicas.version=1`. Sau khi nâng cấp, KRaft controller sẽ bắt đầu theo dõi ELR.

Việc hạ cấp là an toàn, thực hiện bằng cách đặt `eligible.leader.replicas.version=0`.

## Công cụ (Tool)

Có thể kiểm tra các trường ELR thông qua API DescribeTopicPartitions. Admin client có thể lấy thông tin ELR bằng cách describe (mô tả) các topic.

Lưu ý rằng khi tính năng ELR được bật:

  * Cấu hình `min.insync.replicas` ở cấp cluster sẽ được thêm vào nếu chưa có. Giá trị của nó giống với cấu hình tĩnh trong controller đang hoạt động (active controller).
  * Không được phép xóa cấu hình `min.insync.replicas` ở cấp cluster.
  * Nếu `min.insync.replicas` ở cấp cluster được cập nhật, kể cả khi giá trị không đổi, toàn bộ trạng thái ELR sẽ bị xóa.
  * Giá trị `min.insync.replicas` đã đặt trước đó trong cấu hình cấp broker sẽ bị gỡ bỏ. Vui lòng đặt ở cấp cluster nếu cần.
  * Không được phép thay đổi cấu hình `min.insync.replicas` ở cấp broker.
  * Nếu `min.insync.replicas` được cập nhật cho một topic, trạng thái ELR (của topic đó) sẽ bị xóa.

---

Trang trước: [Giao thức transaction](11-transaction-protocol.md) · Trang tiếp theo: [Tổng quan về bảo mật](<../07 - Security/01-security-overview.md>)
