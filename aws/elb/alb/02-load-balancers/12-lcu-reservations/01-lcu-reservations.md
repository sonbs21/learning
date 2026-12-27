# Capacity reservation (LCU reservation) cho ALB

> Nguồn: [Capacity reservations for your Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/capacity-unit-reservation.html)

**Load balancer Capacity Unit (LCU) reservation** cho phép **giữ trước một capacity tối thiểu cố định** cho load balancer. ALB tự co giãn theo workload phát hiện được. Khi cấu hình capacity tối thiểu, load balancer **vẫn co giãn lên/xuống** theo traffic, nhưng **không xuống thấp hơn** mức tối thiểu đã cấu hình.

**Nên dùng LCU reservation khi:**
- Sắp có **sự kiện** với traffic tăng đột biến, bất thường, và muốn chắc load balancer chịu được.
- Traffic **đột biến khó đoán** trong thời gian ngắn do bản chất workload.
- Thiết lập load balancer để **onboard/migrate** dịch vụ vào một thời điểm cụ thể và cần **bắt đầu với capacity cao** thay vì chờ auto-scaling.
- **Di chuyển workload giữa các load balancer** và muốn load balancer đích có quy mô bằng load balancer nguồn.

**Nội dung:** [Yêu cầu reservation](02-request-reservation.md) · [Cập nhật hoặc hủy](03-update-or-cancel-reservation.md) · [Giám sát](04-monitor-reservation.md)

## Ước tính capacity cần thiết

- Để xác định lượng capacity cần giữ, khuyến nghị **load testing** hoặc xem **dữ liệu workload lịch sử** đại diện cho traffic sắp tới. ELB console có thể ước tính capacity cần giữ dựa trên traffic đã xem.
- Hoặc dùng CloudWatch metric **`PeakLCUs`**. `PeakLCUs` tính cả các **đỉnh** trong mẫu traffic mà load balancer phải co giãn **trên mọi chiều scaling**. Nó **khác** `ConsumedLCUs` — metric chỉ tổng hợp các **chiều tính phí**. Khuyến nghị dùng `PeakLCUs` để reservation đủ khi load balancer co giãn. Khi ước tính, dùng **`Sum` theo từng phút** của `PeakLCUs`.
- Nếu không có dữ liệu lịch sử và không load test được, dùng **LCU reservation calculator**. Calculator dùng dữ liệu từ các workload lịch sử AWS quan sát được và **có thể không đại diện** cho workload của bạn. Xem [Load Balancer Capacity Unit Reservation Calculator](https://exampleloadbalancer.com/ondemand_capacity_reservation_calculator.html).

## Giá trị tối thiểu và tối đa của LCU reservation

Tổng reservation phải **ít nhất 100 LCU**. Giá trị tối đa do **quota của account** quyết định. Xem [Quota](../../07-quotas.md).
