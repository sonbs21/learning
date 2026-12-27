# Xem resource map của ALB

> Nguồn: [View the Application Load Balancer resource map](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/view-resource-map.html)

**Resource map** của ALB hiển thị **tương tác** kiến trúc của load balancer: listener, rule, target group và target. Nó cũng làm nổi bật **mối quan hệ và đường định tuyến** giữa các resource, cho bạn hình ảnh trực quan về cấu hình load balancer.

**Xem resource map:**
1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn load balancer.
4. Chọn tab **Resource map**.

## Thành phần của resource map

### Chế độ xem (Map views)
- Có hai chế độ: **Overview** và **Unhealthy Target Map**. **Overview** được chọn mặc định, hiển thị mọi resource. **Unhealthy Target Map** chỉ hiển thị **target không khỏe** và resource liên quan.
- Dùng **Unhealthy Target Map** để xử lý target **không qua health check**. Xem [Xử lý target không khỏe bằng resource map](../06-troubleshooting.md).

### Nhóm resource (Resource groups)
Resource map có **4 nhóm**, mỗi nhóm một loại resource: **Listeners**, **Rules**, **Target groups**, **Targets**.

### Ô resource (Resource tiles)
- Mỗi resource có một **ô** hiển thị chi tiết của nó.
- **Rê chuột** lên ô → làm nổi bật quan hệ với resource khác.
- **Chọn** ô → làm nổi bật quan hệ và hiển thị thêm chi tiết:
  - **rule conditions:** điều kiện của từng rule.
  - **target group health summary:** số target đăng ký theo từng trạng thái sức khỏe.
  - **target health status:** trạng thái sức khỏe hiện tại và mô tả của target.

> **Lưu ý:** Tắt **Show resource details** để ẩn chi tiết bổ sung.

- Mỗi ô có **link** tới trang chi tiết của resource:
  - **Listeners:** chọn `protocol:port`, ví dụ `HTTP:80`.
  - **Rules:** chọn action của rule, ví dụ `Forward to target group`.
  - **Target groups:** chọn tên target group, ví dụ `my-target-group`.
  - **Targets:** chọn ID target, ví dụ `i-1234567890abcdef0`.

### Xuất resource map
Chọn **Export** để xuất chế độ xem hiện tại của resource map ra **PDF**.
