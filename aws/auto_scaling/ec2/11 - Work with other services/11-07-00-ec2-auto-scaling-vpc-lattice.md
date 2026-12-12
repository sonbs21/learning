# Manage traffic flow with a VPC Lattice target group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Manage traffic flow with a VPC Lattice target group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-vpc-lattice.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *VPC Lattice*, *service network*, *service*, *listener*, *listener rule*, *target group*, *health check* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các trang con](#1-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Amazon VPC Lattice để quản lý luồng traffic và các API call giữa các ứng dụng và service chạy trên những tài nguyên riêng biệt, chẳng hạn Auto Scaling group hoặc Lambda function. VPC Lattice là một application networking service cho phép bạn kết nối, bảo mật và giám sát tất cả các service của mình qua nhiều account và virtual private cloud (VPC). Để tìm hiểu thêm về VPC Lattice, xem [What is VPC Lattice?](https://docs.aws.amazon.com/vpc-lattice/latest/ug/)

Để bắt đầu với VPC Lattice, trước tiên hãy tạo các tài nguyên VPC Lattice cần thiết để các tài nguyên trong một VPC được liên kết với một service network có thể kết nối với nhau. Các tài nguyên này gồm service, listener, listener rule và target group.

Để liên kết một Auto Scaling group với một VPC Lattice service, hãy tạo một target group cho service, định tuyến request tới các instance được đăng ký theo instance ID, và thêm một listener vào service để gửi request tới target group. Sau đó, attach target group vào Auto Scaling group. Amazon EC2 Auto Scaling tự động đăng ký các EC2 instance làm target trong target group. Về sau, khi Amazon EC2 Auto Scaling cần terminate một instance, nó tự động hủy đăng ký instance khỏi target group trước khi terminate.

Sau khi bạn attach target group, nó là điểm vào cho mọi request đến Auto Scaling group của bạn. Như ví dụ trong sơ đồ sau, các request đến sau đó có thể được định tuyến tới target group phù hợp bằng các listener rule được chỉ định cho một VPC Lattice service.

![VPC Lattice định tuyến traffic tới các target đã đăng ký trong hai Auto Scaling group bằng path-based routing.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/vpc-lattice-diagram-auto-scaling-groups.png)

Khi traffic được định tuyến qua VPC Lattice tới Auto Scaling group, VPC Lattice cân bằng request giữa các instance trong group bằng round robin load balancing. VPC Lattice cũng có thể giám sát health của các instance đã đăng ký và chỉ định tuyến traffic tới các instance healthy.

Để giữ instance sẵn sàng cho request đến, bạn có thể tùy chọn thêm VPC Lattice health check vào Auto Scaling group. Bằng cách này, nếu một trong các EC2 instance bị lỗi, Auto Scaling group tự động launch một instance mới để thay thế. Hành vi của VPC Lattice health check tương tự hành vi của Elastic Load Balancing health check. Health check mặc định của Auto Scaling group chỉ là EC2 health check.

Để tìm hiểu thêm về VPC Lattice, xem [Simplify Service-to-Service Connectivity, Security, and Monitoring with Amazon VPC Lattice – Now Generally Available](https://aws.amazon.com/blogs/aws/simplify-service-to-service-connectivity-security-and-monitoring-with-amazon-vpc-lattice-now-generally-available/) trên AWS Blog.

**💡 Giải thích thêm**

Chuỗi liên kết theo trang này:

```
Client trong service network
   → VPC Lattice service
       → listener → listener rule (ví dụ path-based)
           → target group (đăng ký theo instance ID)
               → Auto Scaling group (đã attach target group)
                   → EC2 instance (round robin)
```

| Việc | Ai làm |
|---|---|
| Đăng ký instance vào target group | Auto Scaling (tự động) |
| Deregister trước khi terminate | Auto Scaling (tự động) |
| Chỉ gửi traffic tới instance healthy | VPC Lattice |
| Thay instance mà VPC Lattice báo unhealthy | Chỉ khi bật VPC Lattice health check (mặc định chỉ EC2) |

---

## 1. Các trang con

- [11-07-01 — Prepare to attach a target group](11-07-01-getting-started-vpc-lattice.md)
- [11-07-02 — Attach a VPC Lattice target group](11-07-02-attach-vpc-lattice-target-group-asg.md)
- [11-07-03 — Verify the attachment status](11-07-03-verify-target-group-attachment-status.md)
