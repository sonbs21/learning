# Elastic Load Balancing là gì?

> Nguồn: [What is Elastic Load Balancing?](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/what-is-load-balancing.html)

**Elastic Load Balancing (ELB)** tự động phân phối lưu lượng (traffic) đến tới nhiều **target** — như EC2 instance, container và địa chỉ IP — nằm trong một hoặc nhiều **Availability Zone (AZ)**.

- ELB **giám sát sức khỏe (health check)** các target đã đăng ký và **chỉ định tuyến traffic tới target khỏe mạnh**.
- ELB **tự co giãn năng lực xử lý** của chính nó theo lượng traffic đến thay đổi theo thời gian.

## Lợi ích của load balancer

Load balancer phân bổ khối lượng công việc (workload) lên nhiều tài nguyên tính toán, ví dụ nhiều máy chủ ảo. Nhờ đó:

- **Tăng tính sẵn sàng (availability) và khả năng chịu lỗi (fault tolerance)** cho ứng dụng.
- Có thể **thêm hoặc bớt tài nguyên tính toán** khỏi load balancer khi nhu cầu thay đổi, **mà không làm gián đoạn** luồng request tổng thể tới ứng dụng.
- Có thể cấu hình **health check** để theo dõi sức khỏe tài nguyên — load balancer chỉ gửi request tới target khỏe mạnh.
- Có thể **giao việc mã hóa/giải mã (TLS) cho load balancer**, để các tài nguyên tính toán tập trung vào công việc chính của chúng.

## Các tính năng của Elastic Load Balancing

ELB hỗ trợ các loại load balancer sau. Bạn chọn loại phù hợp nhất với nhu cầu. Tài liệu chi tiết cho từng loại thế hệ hiện tại:

| Loại | Tài liệu |
|------|----------|
| Application Load Balancer (ALB) | [User Guide for Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/) |
| Network Load Balancer (NLB) | [User Guide for Network Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/) |
| Gateway Load Balancer (GWLB) | [User Guide for Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/) |
| Elastic Load Balancing for Envoy | [User Guide for Elastic Load Balancing for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/what-is.html) |

> **Lưu ý:** **Classic Load Balancer** là thế hệ trước. AWS khuyến nghị chuyển sang load balancer thế hệ hiện tại. Xem [Migrate your Classic Load Balancer](08-migrate-classic-load-balancer.md).

Thông tin thêm: [Elastic Load Balancing features](https://aws.amazon.com/elasticloadbalancing/features/).

## Truy cập Elastic Load Balancing

Bạn có thể tạo, truy cập và quản lý load balancer qua các giao diện sau:

- **AWS Management Console** — giao diện web để truy cập ELB.
- **AWS Command Line Interface (AWS CLI)** — dòng lệnh cho nhiều dịch vụ AWS, gồm ELB. Chạy được trên Windows, macOS và Linux. Xem [AWS Command Line Interface](https://aws.amazon.com/cli/).
- **AWS SDKs** — API theo từng ngôn ngữ lập trình, tự lo nhiều chi tiết kết nối như tính chữ ký (signature) cho request, xử lý retry và lỗi. Xem [AWS SDKs](https://aws.amazon.com/developer/tools/).
- **Query API** — các hành động API cấp thấp nhất, gọi qua HTTPS request. Dùng Query API là cách trực tiếp nhất để truy cập ELB, nhưng ứng dụng của bạn phải **tự xử lý** các chi tiết như tạo hash ký request và xử lý lỗi:
  - Application, Network và Gateway Load Balancer — [API version 2015-12-01](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/)
  - Elastic Load Balancing for Envoy — [API version 2026-11-25](https://docs.aws.amazon.com/elasticloadbalancing/elb-proxy/latest/APIReference/)
  - Classic Load Balancer — [API version 2012-06-01](https://docs.aws.amazon.com/elasticloadbalancing/2012-06-01/APIReference/)

## Các dịch vụ liên quan

ELB phối hợp với các dịch vụ sau để tăng tính sẵn sàng và khả năng mở rộng của ứng dụng:

- **Amazon EC2** — máy chủ ảo chạy ứng dụng trên cloud. Có thể cấu hình load balancer để định tuyến traffic tới EC2 instance. Xem [Amazon EC2 User Guide](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/).
- **Amazon EC2 Auto Scaling** — đảm bảo luôn chạy đúng số instance mong muốn kể cả khi có instance bị lỗi. Khi bật ELB cho Auto Scaling group, instance do Auto Scaling **khởi chạy sẽ tự động được đăng ký** với load balancer, và instance bị **dừng sẽ tự động bị hủy đăng ký**. Xem [Amazon EC2 Auto Scaling User Guide](https://docs.aws.amazon.com/autoscaling/ec2/userguide/).
- **AWS Certificate Manager (ACM)** — khi tạo HTTPS listener, có thể dùng certificate do ACM cấp. Load balancer dùng certificate này để **kết thúc (terminate) kết nối** và giải mã request từ client.
- **Amazon CloudWatch** — giám sát load balancer và thực hiện hành động khi cần. Xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/).
- **Amazon ECS** — chạy, dừng và quản lý Docker container trên cụm EC2 instance. Có thể cấu hình load balancer để định tuyến traffic tới container. Xem [Amazon Elastic Container Service Developer Guide](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/).
- **AWS Global Accelerator** — cải thiện tính sẵn sàng và hiệu năng của ứng dụng; phân phối traffic tới nhiều load balancer ở một hoặc nhiều Region. Xem [AWS Global Accelerator Developer Guide](https://docs.aws.amazon.com/global-accelerator/latest/dg/).
- **Route 53** — dịch vụ DNS, giúp truy cập website bằng tên miền (vd. `www.example.com`) thay vì địa chỉ IP. Có thể dùng Route 53 để ánh xạ tên miền tới load balancer. Xem [Amazon Route 53 Developer Guide](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/).
- **AWS WAF** — dùng cùng **Application Load Balancer** để cho phép hoặc chặn request dựa trên các rule trong **web ACL**. Xem [AWS WAF Developer Guide](https://docs.aws.amazon.com/waf/latest/developerguide/).

## Giá

Với load balancer, bạn **chỉ trả tiền cho những gì bạn dùng**. Xem [Elastic Load Balancing pricing](https://aws.amazon.com/elasticloadbalancing/pricing/).
