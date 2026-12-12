# Application Load Balancer là gì?

> Nguồn: [What is an Application Load Balancer?](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/introduction.html)

**Elastic Load Balancing (ELB)** tự động phân phối traffic đến tới nhiều **target** — như EC2 instance, container và địa chỉ IP — ở một hoặc nhiều Availability Zone.
- ELB giám sát sức khỏe các target đã đăng ký và **chỉ định tuyến traffic tới target khỏe mạnh**.
- ELB co giãn load balancer khi traffic đến thay đổi theo thời gian, và có thể **tự động co giãn** cho đại đa số workload.

ELB hỗ trợ 4 loại load balancer: **Application Load Balancer**, **Network Load Balancer**, **Gateway Load Balancer** và **Classic Load Balancer**. Tài liệu này nói về **Application Load Balancer (ALB)**. Các loại khác:
- [User Guide for Network Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/)
- [User Guide for Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/)
- [User Guide for Classic Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/classic/)

## Các thành phần của Application Load Balancer

- **Load balancer** — **điểm liên lạc duy nhất** của client. Load balancer phân phối traffic tới các target (như EC2 instance) ở **nhiều AZ**, giúp tăng tính sẵn sàng của ứng dụng. Bạn thêm **một hoặc nhiều listener** vào load balancer.
- **Listener** — kiểm tra các yêu cầu kết nối từ client theo **protocol và port** bạn cấu hình. Các **rule** của listener quyết định cách load balancer định tuyến request tới target. Mỗi rule gồm:
  - một **độ ưu tiên (priority)**,
  - một hoặc nhiều **hành động (action)**,
  - một hoặc nhiều **điều kiện (condition)**.

  Khi điều kiện của rule được thỏa mãn, các action của nó được thực hiện. **Mỗi listener bắt buộc có một default rule**; các rule khác là tùy chọn.
- **Target group** — định tuyến request tới một hoặc nhiều **target đã đăng ký** (như EC2 instance) theo protocol và port bạn chỉ định. **Một target có thể đăng ký vào nhiều target group.** **Health check được cấu hình theo từng target group**, và được thực hiện trên mọi target của target group được tham chiếu bởi một listener rule.

Sơ đồ dưới minh họa các thành phần cơ bản: mỗi listener có một default rule; một listener có thêm rule khác định tuyến tới target group khác; và một target được đăng ký vào hai target group.

![Các thành phần của một Application Load Balancer cơ bản](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/images/component_architecture.png)

Xem thêm:
- [Load balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/application-load-balancers.html)
- [Listener](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-listeners.html)
- [Target group](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-target-groups.html)

## Tổng quan về Application Load Balancer

- ALB hoạt động ở **tầng ứng dụng — tầng 7 (Layer 7) của mô hình OSI**.
- Sau khi nhận request, ALB **duyệt các listener rule theo thứ tự ưu tiên** để chọn rule áp dụng, rồi chọn một target từ target group của rule đó.
- Có thể cấu hình listener rule để định tuyến request tới **các target group khác nhau dựa trên nội dung** của traffic ứng dụng.
- Việc định tuyến được thực hiện **độc lập cho từng target group**, kể cả khi một target đăng ký vào nhiều target group.
- **Thuật toán định tuyến** được cấu hình ở **cấp target group**. Mặc định là **round robin**; có thể chọn **least outstanding requests** (ít request đang chờ nhất).
- Có thể **thêm/bớt target** khỏi load balancer khi nhu cầu thay đổi, **mà không làm gián đoạn** luồng request tổng thể. ELB co giãn load balancer khi traffic thay đổi theo thời gian.
- Có thể cấu hình **health check** để giám sát sức khỏe các target, nhờ đó load balancer chỉ gửi request tới target khỏe mạnh.

Xem thêm [ELB hoạt động như thế nào](../docs/02-how-elastic-load-balancing-works.md).

## Lợi ích khi chuyển từ Classic Load Balancer

Dùng Application Load Balancer thay cho Classic Load Balancer có các lợi ích:

- Hỗ trợ [**path condition**](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/rule-condition-types.html#path-conditions) — chuyển tiếp request dựa trên **URL path**, giúp tách ứng dụng thành các service nhỏ hơn.
- Hỗ trợ [**host condition**](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/rule-condition-types.html#host-conditions) — chuyển tiếp request dựa trên **header Host** của HTTP, giúp **một load balancer phục vụ nhiều domain**.
- Hỗ trợ định tuyến dựa trên các trường của request, như [**HTTP header condition**](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/rule-condition-types.html#http-header-conditions), **method**, **query parameter** và **source IP**.
- Hỗ trợ định tuyến request tới **nhiều ứng dụng trên một EC2 instance**. Một instance hoặc IP có thể đăng ký vào nhiều target group, mỗi target group dùng **port khác nhau**.
- Hỗ trợ **redirect** request từ URL này sang URL khác.
- Hỗ trợ trả về **HTTP response tùy chỉnh**.
- Hỗ trợ đăng ký target **bằng địa chỉ IP**, kể cả target **nằm ngoài VPC** của load balancer.
- Hỗ trợ đăng ký **Lambda function** làm target.
- Hỗ trợ load balancer **xác thực người dùng** qua danh tính doanh nghiệp hoặc mạng xã hội **trước khi** định tuyến request.
- Hỗ trợ **ứng dụng container**. **Amazon ECS** có thể chọn một **port chưa dùng** khi lên lịch task và đăng ký task vào target group bằng port đó → sử dụng cluster hiệu quả hơn.
- Hỗ trợ **giám sát sức khỏe từng service độc lập**, vì health check được định nghĩa ở cấp target group và nhiều CloudWatch metric được báo cáo ở cấp target group. Gắn target group vào Auto Scaling group giúp **co giãn từng service** theo nhu cầu.
- **Access log** chứa nhiều thông tin hơn và được lưu ở **định dạng nén**.
- **Hiệu năng load balancer tốt hơn**.

So sánh tính năng giữa các loại load balancer: [Elastic Load Balancing features](https://aws.amazon.com/elasticloadbalancing/features/).

## Các dịch vụ liên quan

ELB phối hợp với các dịch vụ sau để tăng tính sẵn sàng và khả năng mở rộng của ứng dụng:

- **Amazon EC2** — máy chủ ảo chạy ứng dụng trên cloud. Có thể cấu hình load balancer định tuyến traffic tới EC2 instance.
- **Amazon EC2 Auto Scaling** — đảm bảo luôn chạy đúng số instance mong muốn kể cả khi instance lỗi, và tự động tăng/giảm số instance theo nhu cầu. Khi bật Auto Scaling với ELB, instance do Auto Scaling **khởi chạy được tự động đăng ký** vào target group, và instance bị **dừng được tự động hủy đăng ký**.
- **AWS Certificate Manager** — khi tạo **HTTPS listener**, có thể chỉ định certificate do ACM cấp. Load balancer dùng certificate để **terminate kết nối** và giải mã request từ client. Xem [SSL certificates](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/https-listener-certificates.html).
- **Amazon CloudWatch** — giám sát load balancer và thực hiện hành động khi cần. Xem [CloudWatch metrics](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-cloudwatch-metrics.html).
- **Amazon ECS** — chạy, dừng và quản lý Docker container trên cụm EC2 instance. Có thể cấu hình load balancer định tuyến traffic tới container. Xem [Service load balancing](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/service-load-balancing.html).
- **AWS Global Accelerator** — cải thiện tính sẵn sàng và hiệu năng ứng dụng. Dùng **accelerator** để phân phối traffic tới nhiều load balancer ở một hoặc nhiều AWS Region. Xem [AWS Global Accelerator Developer Guide](https://docs.aws.amazon.com/global-accelerator/latest/dg/).
- **Amazon Route 53** — giúp truy cập website bằng cách chuyển tên miền (ví dụ `www.example.com`) thành địa chỉ IP (ví dụ `192.0.2.1`). Có thể dùng Route 53 để ánh xạ tên miền tới load balancer. Xem [Routing traffic to an ELB load balancer](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/routing-to-elb-load-balancer.html).
- **AWS WAF** — dùng với ALB để **cho phép hoặc chặn request** dựa trên rule trong **web ACL**. Xem [AWS WAF](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-integrations.html#load-balancer-waf).

Để xem các dịch vụ đã tích hợp với load balancer, chọn load balancer trong AWS Management Console và mở tab **Integrated services**.

## Giá

Với load balancer, bạn **chỉ trả tiền cho những gì bạn dùng**. Xem [Elastic Load Balancing pricing](https://aws.amazon.com/elasticloadbalancing/pricing/).
