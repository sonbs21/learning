# Resilience in Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Resilience in Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/disaster-recovery-resiliency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Region*, *Availability Zone*, *fail over*, *cross-zone load balancing*, *health check*, *control plane* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [12-00-security.md](12-00-security.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tài nguyên liên quan](#1-tài-nguyên-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hạ tầng toàn cầu của AWS được xây dựng xoay quanh các AWS Region và Availability Zone. AWS Region cung cấp nhiều Availability Zone tách biệt và cô lập về mặt vật lý, được kết nối bằng mạng có độ trễ thấp, thông lượng cao và dự phòng cao. Với Availability Zone, bạn có thể thiết kế và vận hành ứng dụng và database tự động fail over giữa các zone mà không bị gián đoạn. Availability Zone có tính sẵn sàng, khả năng chịu lỗi và khả năng mở rộng cao hơn hạ tầng truyền thống gồm một hoặc nhiều data center.

Để biết thêm về AWS Region và Availability Zone, xem [AWS Global Infrastructure](https://aws.amazon.com/about-aws/global-infrastructure/).

Để tận dụng sự dự phòng về mặt địa lý của thiết kế Availability Zone, hãy làm như sau:

- Trải Auto Scaling group của bạn trên nhiều Availability Zone.
- Duy trì ít nhất một instance ở mỗi Availability Zone.
- Attach một load balancer để phân phối traffic đến trên cùng các Availability Zone đó. Nếu bạn dùng Application Load Balancer, hãy đảm bảo mỗi EC2 instance nhận lượng traffic tương đương bằng cách giữ cross-zone load balancing ở trạng thái bật. Điều này giúp hạn chế tác động của tải tăng lên các instance hiện có trong một sự kiện failover, và cho khả năng phục hồi tốt hơn so với khi không có cross-zone load balancing.
- Đảm bảo Elastic Load Balancing health check được cấu hình đúng, và cũng được bật trên Auto Scaling group. Khi đó, nếu một instance không vượt qua health check, Elastic Load Balancing ngừng gửi traffic tới nó và định tuyến lại traffic tới các instance healthy, trong khi Amazon EC2 Auto Scaling thay thế instance unhealthy.

Amazon EC2 Auto Scaling hỗ trợ nhu cầu phục hồi (resiliency) của ứng dụng theo các cách sau:

- Kiểm tra instance về health và khả năng truy cập (reachability). Khi một instance trở nên unhealthy, nó tự động terminate instance đó và launch một instance mới.
- Nếu dynamic scaling policy đang có hiệu lực, tự động scale capacity theo traffic đến.
- Phát hiện vấn đề về độ tin cậy của các Amazon CloudWatch metric hỗ trợ scaling policy và tạm dừng hoạt động scale in khi không có metric đáng tin cậy, chẳng hạn khi thiếu data point.
- Cố gắng duy trì số instance tương đương ở mỗi Availability Zone được bật khi group scale.
- Dùng Availability Zone để duy trì tính sẵn sàng cao. Khi một Availability Zone trở nên unhealthy, Amazon EC2 Auto Scaling làm như sau:
  - Launch instance mới ở các Availability Zone khác được bật cho Auto Scaling group.
  - Phân phối lại instance trên tất cả Availability Zone được bật khi Availability Zone unhealthy trở lại healthy.
- Tiếp tục thử launch instance ở các Availability Zone được bật khác nếu một instance launch thất bại ở một Availability Zone nhất định.
- Tự động đăng ký và hủy đăng ký instance với các load balancer gắn với Auto Scaling group. Nhờ vậy, bạn không cần đăng ký và hủy đăng ký instance riêng lẻ.
- Sự cố control plane của các API Amazon EC2 Auto Scaling sẽ không ảnh hưởng tới việc scale của các Auto Scaling group hiện có.

**💡 Giải thích thêm**

Trang chia làm hai phần: **việc bạn nên làm** và **việc Auto Scaling tự làm**.

| Bạn làm | Auto Scaling tự làm |
|---|---|
| Trải group trên nhiều AZ, ≥ 1 instance/AZ | Thay instance unhealthy |
| Attach load balancer cùng các AZ; giữ cross-zone load balancing bật (ALB) | Scale theo traffic (khi có dynamic scaling policy) |
| Cấu hình đúng và bật ELB health check trên group | Tạm dừng scale in khi metric CloudWatch không đáng tin (thiếu data point) |
| | Cân bằng số instance giữa các AZ; khi một AZ unhealthy thì launch ở AZ khác, rồi phân phối lại khi AZ hồi phục |
| | Launch lỗi ở một AZ → thử AZ khác |
| | Tự đăng ký/hủy đăng ký instance với load balancer |
| | Group đang chạy vẫn scale dù control plane API gặp sự cố |

---

## 1. Tài nguyên liên quan

**📘 Theo docs AWS**

Để biết các tính năng hỗ trợ nhu cầu phục hồi dữ liệu do Amazon EBS cung cấp, xem [Resilience in Amazon Elastic Block Store](https://docs.aws.amazon.com/ebs/latest/userguide/disaster-recovery-resiliency.html) trong *Amazon EBS User Guide*.
