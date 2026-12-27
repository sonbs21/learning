# Use application status checks with an Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use application status checks with an Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/use-application-status-checks-auto-scaling-group.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Application status check*, *aggregation*, các giá trị status (`impaired`, `ok`…), system tag và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách Amazon EC2 Auto Scaling dùng application status check](#1-cách-amazon-ec2-auto-scaling-dùng-application-status-check)
2. [Thiết lập application status check cho Auto Scaling group](#2-thiết-lập-application-status-check-cho-auto-scaling-group)
3. [Health check grace period](#3-health-check-grace-period)
4. [Suppress application status check khi bảo trì](#4-suppress-application-status-check-khi-bảo-trì)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với application status check, Auto Scaling group của bạn có thể thay thế những instance có ứng dụng đã ngừng phản hồi, kể cả khi hạ tầng bên dưới vẫn healthy. Application status check giám sát xem ứng dụng trên instance có phản hồi các lời gọi HTTP hoặc HTTPS hay không. Khác với Amazon EC2 status check, vốn phát hiện vấn đề với instance hoặc hệ thống bên dưới, application status check phát hiện lỗi ở tầng ứng dụng. Ví dụ, chúng phát hiện một tiến trình web server đã ngừng phản hồi. Nếu các instance trong Auto Scaling group có application status check được gắn (associated) và được tính vào aggregation, Amazon EC2 Auto Scaling sẽ tự động terminate và thay thế những instance có application status tổng thể báo `impaired`. Không cần cấu hình thêm gì cho Auto Scaling group.

Application status check được tạo và quản lý trong Amazon EC2, không phải trong Amazon EC2 Auto Scaling. Hãy tạo application status check, gắn nó với các instance trong Auto Scaling group bằng tag, và xác minh rằng nó đang báo cáo đúng. Để biết thêm thông tin về cách tạo application status check, xem [Application status checks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/application-status-checks.html) trong *Amazon EC2 User Guide*.

**Điều kiện tiên quyết**
Để dùng application status check với Auto Scaling group, hãy đảm bảo bạn có:
- Một Auto Scaling group có ít nhất một instance.
- Một hoặc nhiều application status check được gắn với các instance trong group (thông qua tag).
- Một application endpoint lắng nghe tại một network port trên mỗi instance, phản hồi các lời gọi HTTP hoặc HTTPS trên port và path đã cấu hình trong check.

**💡 Giải thích thêm**

| | Amazon EC2 status check | Application status check |
|---|---|---|
| Phát hiện | Vấn đề với instance hoặc hệ thống bên dưới | Lỗi ở tầng ứng dụng (vd. web server ngừng phản hồi) |
| Cách kiểm tra | — | Gọi HTTP/HTTPS tới port + path đã cấu hình |
| Tạo và quản lý ở | Amazon EC2 | Amazon EC2 (không phải Auto Scaling) |

---

## 1. Cách Amazon EC2 Auto Scaling dùng application status check

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng application status đã aggregate (tổng thể) của mỗi instance. Khi application status tổng thể báo `impaired`, Amazon EC2 Auto Scaling terminate instance và launch một instance thay thế. Việc này duy trì desired capacity của group.

Amazon EC2 Auto Scaling không hành động dựa trên status của từng check riêng lẻ. Các check được đánh dấu `excluded` khỏi aggregation không ảnh hưởng tới application status tổng thể, và do đó không dẫn tới hành động của Amazon EC2 Auto Scaling. Các check bị suppress cũng không dẫn tới hành động của Amazon EC2 Auto Scaling.

Amazon EC2 Auto Scaling cũng không hành động với các giá trị application status khác `impaired`. Nếu status tổng thể là `ok`, `initializing`, `insufficient-data`, `not-applicable`, hoặc `suppressed`, Amazon EC2 Auto Scaling không thực hiện hành động nào dựa trên application status.

**💡 Giải thích thêm**

| Status tổng thể | Auto Scaling làm gì |
|---|---|
| `impaired` | Terminate instance và launch instance thay thế |
| `ok`, `initializing`, `insufficient-data`, `not-applicable`, `suppressed` | Không làm gì |

Check `excluded` khỏi aggregation hoặc bị suppress → không tính vào status tổng thể → không kích hoạt thay thế.

---

## 2. Thiết lập application status check cho Auto Scaling group

**📘 Theo docs AWS**

Để dùng application status check với một Auto Scaling group, hãy tạo một application status check trong Amazon EC2 rồi gắn nó với Auto Scaling group bằng system tag `aws:autoscaling:groupName`. Amazon EC2 Auto Scaling tự động áp tag này cho mọi instance trong group. Không cần thay đổi launch template. Các instance mới được gắn tự động khi chúng launch.

```
aws ec2 associate-application-status-check \
    --application-status-check-id asc-1234567890abcdef0 \
    --target-tag-associations Key=aws:autoscaling:groupName,Value=my-asg
```

Trong đó:
- `asc-1234567890abcdef0` — ID của application status check của bạn.
- `my-asg` — tên Auto Scaling group của bạn.

Khi check được tính vào aggregation, Amazon EC2 Auto Scaling tự động hành động với các instance có application status tổng thể báo `impaired`. Không cần cấu hình thêm gì cho Auto Scaling group.

Để biết thêm thông tin về cách tạo và gắn application status check, xem [Application status checks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/application-status-checks.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

```
1. Tạo application status check trong Amazon EC2  → có ID asc-...
2. associate-application-status-check với tag aws:autoscaling:groupName=my-asg
3. Auto Scaling tự gắn tag này cho mọi instance (kể cả instance mới launch)
   → check tự áp dụng, không cần sửa launch template
```

---

## 3. Health check grace period

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling dùng health check grace period để cho instance mới thời gian khởi động trước khi health check bắt đầu. Hãy đảm bảo grace period đủ dài để ứng dụng của bạn bắt đầu phản hồi các lời gọi health check sau khi instance launch. Nếu grace period quá ngắn, Amazon EC2 Auto Scaling có thể terminate và thay thế instance trước khi chúng sẵn sàng phục vụ traffic.

Để biết thêm thông tin, xem [Set the health check grace period for an Auto Scaling group](10-01-02-health-check-grace-period.md).

---

## 4. Suppress application status check khi bảo trì

**📘 Theo docs AWS**

Nếu cần patch hoặc bảo trì tại chỗ (in-place) một instance trong Auto Scaling group, bạn có thể tạm thời suppress application status check cho instance đó để Amazon EC2 Auto Scaling không terminate nó trong khoảng thời gian bảo trì. Để biết thêm thông tin về cách suppress application status check, xem [In-place patching and maintenance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/application-status-checks.html#asc-in-place-patching-and-maintenance) trong *Amazon EC2 User Guide*.
