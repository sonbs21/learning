# Create a warm pool for an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Create a warm pool for an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/create-warm-pool.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên nút và trường trên console giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-08-00-ec2-auto-scaling-warm-pools.md](07-08-00-ec2-auto-scaling-warm-pools.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo warm pool](#1-tạo-warm-pool)
2. [Chọn instance type với mixed instance group](#2-chọn-instance-type-với-mixed-instance-group)
3. [Xóa warm pool](#3-xóa-warm-pool)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này mô tả cách tạo warm pool cho Auto Scaling group.

> **Quan trọng**
> Trước khi tiếp tục, hãy hoàn tất [điều kiện tiên quyết](07-08-00-ec2-auto-scaling-warm-pools.md#2-điều-kiện-tiên-quyết) để tạo warm pool và xác nhận bạn đã tạo lifecycle hook cho Auto Scaling group.

---

## 1. Tạo warm pool

**📘 Theo docs AWS**

Dùng quy trình sau để tạo warm pool cho Auto Scaling group.

**Để tạo warm pool (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh một group hiện có.

   Một split pane mở ra ở cuối trang.
3. Chọn tab **Instance management**.
4. Dưới **Warm pool**, chọn **Create warm pool**.
5. Để cấu hình warm pool, làm như sau:
   1. Ở **Warm pool instance state**, chọn trạng thái bạn muốn instance chuyển sang khi vào warm pool. Mặc định là `Stopped`.
   2. Ở **Minimum warm pool size**, nhập số instance tối thiểu cần duy trì trong warm pool.
   3. Ở **Instance reuse**, chọn check box **Reuse on scale in** để cho phép instance trong Auto Scaling group quay về warm pool khi scale in.
   4. Ở **Warm pool size**, chọn một trong các tùy chọn có sẵn:
      - **Default specification**: Kích thước warm pool được xác định bằng hiệu giữa maximum capacity và desired capacity của Auto Scaling group. Tùy chọn này đơn giản hóa việc quản lý warm pool. Sau khi tạo warm pool, kích thước của nó có thể được cập nhật dễ dàng chỉ bằng cách điều chỉnh maximum capacity của group.
      - **Custom specification**: Kích thước warm pool được xác định bằng hiệu giữa một giá trị tùy chỉnh và desired capacity của Auto Scaling group. Tùy chọn này cho bạn sự linh hoạt quản lý kích thước warm pool độc lập với maximum capacity của group.
6. Xem phần **Estimated warm pool size based on current settings** để xác nhận default hoặc custom specification áp dụng vào kích thước warm pool thế nào. Hãy nhớ, kích thước warm pool phụ thuộc vào desired capacity của Auto Scaling group, giá trị này sẽ thay đổi nếu group scale.
7. Chọn **Create**.

**💡 Giải thích thêm**

Các trường khi tạo warm pool trên console:

| Trường | Ý nghĩa | Mặc định / ghi chú |
|---|---|---|
| **Warm pool instance state** | Trạng thái instance khi vào pool | `Stopped` |
| **Minimum warm pool size** | Số instance tối thiểu trong pool | |
| **Instance reuse** → **Reuse on scale in** | Cho instance quay về pool khi scale in | |
| **Warm pool size** → Default specification | max − desired | Đổi kích thước bằng cách đổi max capacity |
| **Warm pool size** → Custom specification | giá trị tùy chỉnh − desired | Độc lập với max capacity |

Kích thước pool phụ thuộc desired capacity, nên sẽ đổi khi group scale.

---

## 2. Chọn instance type với mixed instance group

**📘 Theo docs AWS**

Auto Scaling ưu tiên các instance type đã có trong warm pool trong sự kiện scaling khi group được cấu hình mixed instances policy. Hành vi launch:

1. Auto Scaling thử launch instance bằng các instance type có sẵn trong warm pool.
2. Nếu warm launch thất bại, Auto Scaling thử cold launch bằng mọi instance type còn lại trong mixed instances policy.

**Ví dụ**

Nếu bạn cấu hình Auto Scaling group với 10 instance type và warm pool chứa 6 trong số đó. Khi scale out, Auto Scaling trước tiên thử 6 instance type từ warm pool. Nếu không thành công, Auto Scaling thử mọi instance type đã cấu hình qua cold launch.

Điều này cho bạn lợi ích hiệu năng của warm pool khi có thể, đồng thời vẫn giữ sự linh hoạt của toàn bộ cấu hình mixed instances.

**💡 Giải thích thêm**

```
scale out (ví dụ của trang: 10 type trong policy, 6 type có trong pool)
  1. warm launch: thử 6 type trong warm pool
  2. thất bại → cold launch: thử mọi type đã cấu hình
```

---

## 3. Xóa warm pool

**📘 Theo docs AWS**

Khi bạn không còn cần warm pool, dùng quy trình sau để xóa nó.

**Để xóa warm pool (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh một group hiện có.

   Một split pane mở ra ở cuối trang.
3. Chọn tab **Instance management**.
4. Ở **Warm pool**, chọn **Actions**, **Delete**.
5. Khi được hỏi xác nhận, chọn **Delete**.
