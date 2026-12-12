# Health Dashboard notifications for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Health Dashboard notifications for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/monitoring-personal-health-dashboard.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Health Dashboard*, *AWS Health* giữ nguyên; nội dung email ví dụ giữ nguyên tiếng Anh như bản gốc.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-00-as-monitoring-features.md](10-00-as-monitoring-features.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ thông báo](#1-ví-dụ-thông-báo)
   - [1.1 Thiếu security group](#11-thiếu-security-group)
   - [1.2 Thiếu launch template](#12-thiếu-launch-template)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Health Dashboard của bạn hỗ trợ các thông báo (notification) đến từ Amazon EC2 Auto Scaling. Các thông báo này giúp bạn nắm được và có hướng xử lý cho các vấn đề về hiệu năng hoặc tính sẵn sàng của tài nguyên có thể ảnh hưởng tới ứng dụng. Hiện chỉ có các sự kiện liên quan cụ thể tới việc thiếu security group và launch template.

Health Dashboard là một phần của dịch vụ AWS Health. Nó không cần thiết lập và bất kỳ người dùng nào đã xác thực trong tài khoản của bạn đều có thể xem. Để biết thêm thông tin, xem [Getting started with your AWS Health Dashboard](https://docs.aws.amazon.com/health/latest/ug/getting-started-health-dashboard.html).

Nếu bạn nhận được thông báo giống các thông báo sau, hãy coi đó là một cảnh báo (alarm) cần hành động.

**💡 Giải thích thêm**

| Sự kiện hiện có | Hậu quả | Cần làm |
|---|---|---|
| Thiếu security group | Mỗi lần scale out đều bị chặn | Đổi launch template / launch configuration đang phụ thuộc security group không còn tồn tại |
| Thiếu launch template | Mỗi lần scale out đều bị chặn | Chỉ định một launch template đang tồn tại |

---

## 1. Ví dụ thông báo

### 1.1 Thiếu security group

**📘 Theo docs AWS**

**Ví dụ: Auto Scaling group không scale out được do thiếu security group**

```
  Hello,

  At 2020-01-11 04:00 UTC, we detected an issue with your Auto Scaling group [ARN] in
  AWS account 123456789012.

  A security group associated with this Auto Scaling group cannot be found. Each time a 
  scale out operation is performed, it will be prevented until you make a change that 
  fixes the issue.

  We recommend that you review and update your Auto Scaling group configuration to change 
  the launch template or launch configuration that depends on the unavailable security 
  group.
        
  Sincerely, 
  Amazon Web Services
```

**💡 Giải thích thêm**

Nội dung chính: không tìm thấy security group gắn với Auto Scaling group; mỗi lần scale out sẽ bị chặn cho tới khi bạn sửa. Khuyến nghị: rà soát và cập nhật cấu hình group để đổi launch template hoặc launch configuration đang phụ thuộc security group không còn khả dụng.

### 1.2 Thiếu launch template

**📘 Theo docs AWS**

**Ví dụ: Auto Scaling group không scale out được do thiếu launch template**

```
  Hello,  

  At 2021-05-11 04:00 UTC, we detected an issue with your Auto Scaling group [ARN] in 
  AWS account 123456789012.

  The launch template associated with this Auto Scaling group cannot be found. Each time 
  a scale out operation is performed, it will be prevented until you make a change that 
  fixes the issue.

  We recommend that you review and update your Auto Scaling group configuration and 
  specify an existing launch template to use.
        
  Sincerely, 
  Amazon Web Services
```

**💡 Giải thích thêm**

Nội dung chính: không tìm thấy launch template gắn với Auto Scaling group; mỗi lần scale out sẽ bị chặn cho tới khi bạn sửa. Khuyến nghị: rà soát và cập nhật cấu hình group, chỉ định một launch template đang tồn tại.
