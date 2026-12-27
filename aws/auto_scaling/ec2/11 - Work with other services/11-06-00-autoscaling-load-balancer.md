# Use Elastic Load Balancing to distribute incoming application traffic in your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use Elastic Load Balancing to distribute incoming application traffic in your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/autoscaling-load-balancer.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Load balancer*, *target group*, *health check*, tên các loại load balancer giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các loại Elastic Load Balancing](#1-các-loại-elastic-load-balancing)
2. [Các trang con](#2-các-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Elastic Load Balancing tự động phân phối traffic ứng dụng đến tới tất cả các EC2 instance bạn đang chạy. Elastic Load Balancing giúp quản lý các request đến bằng cách định tuyến traffic một cách tối ưu để không instance nào bị quá tải. Để dùng Elastic Load Balancing với Auto Scaling group, hãy [attach load balancer vào Auto Scaling group](11-06-02-attach-load-balancer-asg.md). Việc này đăng ký group với load balancer, đóng vai trò là điểm tiếp nhận duy nhất cho mọi web traffic đến Auto Scaling group của bạn.

Khi dùng Elastic Load Balancing với Auto Scaling group, bạn không cần đăng ký từng EC2 instance với load balancer. Các instance do Auto Scaling group launch được tự động đăng ký với load balancer. Tương tự, các instance bị Auto Scaling group terminate được tự động hủy đăng ký (deregister) khỏi load balancer.

Sau khi attach load balancer vào Auto Scaling group, bạn có thể cấu hình Auto Scaling group dùng các metric của Elastic Load Balancing (chẳng hạn Application Load Balancer request count per target) để scale số instance trong group khi nhu cầu biến động.

Tùy chọn, bạn có thể thêm Elastic Load Balancing health check vào Auto Scaling group để Amazon EC2 Auto Scaling có thể xác định và thay thế các instance unhealthy dựa trên các health check bổ sung này. Nếu không, bạn có thể tạo một CloudWatch alarm thông báo cho bạn nếu healthy host count của target group thấp hơn mức cho phép.

**Chủ đề**
- [Elastic Load Balancing types](#1-các-loại-elastic-load-balancing)
- [Prepare to attach a load balancer](11-06-01-getting-started-elastic-load-balancing.md)
- [Attach a load balancer](11-06-02-attach-load-balancer-asg.md)
- [Configure a load balancer](11-06-03-as-create-load-balancer-console.md)
- [Verify the attachment status](11-06-04-load-balancer-status.md)
- [Add an Availability Zone](11-06-05-as-add-az-console.md)
- [Remove an Availability Zone](11-06-06-as-remove-az-console.md)
- [Detach a load balancer](11-06-07-as-remove-load-balancer.md)
- [AWS CLI examples for working with Elastic Load Balancing](11-06-08-examples-elastic-load-balancing-aws-cli.md)

**💡 Giải thích thêm**

| Việc | Ai làm |
|---|---|
| Phân phối traffic tới các instance | Load balancer |
| Đăng ký instance mới launch | Auto Scaling (tự động) |
| Deregister instance bị terminate | Auto Scaling (tự động) |
| Scale theo metric ELB (ví dụ request count per target) | Bạn cấu hình sau khi attach |
| Thay instance mà ELB báo unhealthy | Chỉ khi bật ELB health check; nếu không, có thể dùng CloudWatch alarm để được báo |

---

## 1. Các loại Elastic Load Balancing

**📘 Theo docs AWS**

Elastic Load Balancing cung cấp bốn loại load balancer có thể dùng với Auto Scaling group: Application Load Balancer, Network Load Balancer, Gateway Load Balancer và Classic Load Balancer.

Có một khác biệt then chốt trong cách cấu hình các loại load balancer. Với Application Load Balancer, Network Load Balancer và Gateway Load Balancer, instance được đăng ký làm target trong một target group, và bạn định tuyến traffic tới target group. Với Classic Load Balancer, instance được đăng ký trực tiếp với load balancer.

**Application Load Balancer**
Định tuyến và cân bằng tải ở tầng ứng dụng (HTTP/HTTPS), và hỗ trợ path-based routing. Application Load Balancer có thể định tuyến request tới các port trên một hoặc nhiều target đã đăng ký, chẳng hạn EC2 instance, trong virtual private cloud (VPC) của bạn.

**Network Load Balancer**
Định tuyến và cân bằng tải ở tầng transport (TCP/UDP Layer-4), dựa trên thông tin địa chỉ trích từ header Layer-4. Network Load Balancer có thể xử lý traffic tăng đột biến, giữ source IP của client, và dùng một IP cố định trong suốt vòng đời của load balancer.

**Gateway Load Balancer**
Phân phối traffic tới một fleet appliance instance. Mang lại khả năng mở rộng, tính sẵn sàng và sự đơn giản cho các virtual appliance của bên thứ ba, như firewall, hệ thống phát hiện và ngăn chặn xâm nhập, và các appliance khác. Gateway Load Balancer làm việc với các virtual appliance hỗ trợ giao thức GENEVE. Cần tích hợp kỹ thuật bổ sung, vì vậy hãy tham khảo user guide trước khi chọn Gateway Load Balancer.

**Classic Load Balancer**
Định tuyến và cân bằng tải ở tầng transport (TCP/SSL), hoặc ở tầng ứng dụng (HTTP/HTTPS).

Để hiểu sâu hơn về các loại load balancer hiện có, xem các tài nguyên sau:
- [What is Elastic Load Balancing?](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/what-is-load-balancing.html)
- [What is an Application Load Balancer?](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/introduction.html)
- [What is a Network Load Balancer?](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/introduction.html)
- [What is a Gateway Load Balancer?](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/introduction.html)
- [What is a Classic Load Balancer?](https://docs.aws.amazon.com/elasticloadbalancing/latest/classic/introduction.html)

**💡 Giải thích thêm**

| Loại | Tầng | Instance đăng ký vào | Điểm nổi bật theo trang này |
|---|---|---|---|
| Application Load Balancer | Ứng dụng (HTTP/HTTPS) | Target group | Path-based routing |
| Network Load Balancer | Transport (TCP/UDP, Layer-4) | Target group | Chịu traffic đột biến, giữ source IP client, IP cố định |
| Gateway Load Balancer | (trang không nêu) | Target group | Cho virtual appliance (firewall, IDS/IPS…), cần GENEVE |
| Classic Load Balancer | Transport (TCP/SSL) hoặc ứng dụng (HTTP/HTTPS) | Trực tiếp load balancer | — |

---

## 2. Các trang con

- [11-06-01 — Prepare to attach a load balancer](11-06-01-getting-started-elastic-load-balancing.md)
- [11-06-02 — Attach a load balancer](11-06-02-attach-load-balancer-asg.md)
- [11-06-03 — Configure a load balancer](11-06-03-as-create-load-balancer-console.md)
- [11-06-04 — Verify the attachment status](11-06-04-load-balancer-status.md)
- [11-06-05 — Add an Availability Zone](11-06-05-as-add-az-console.md)
- [11-06-06 — Remove an Availability Zone](11-06-06-as-remove-az-console.md)
- [11-06-07 — Detach a load balancer](11-06-07-as-remove-load-balancer.md)
- [11-06-08 — AWS CLI examples for working with Elastic Load Balancing](11-06-08-examples-elastic-load-balancing-aws-cli.md)
