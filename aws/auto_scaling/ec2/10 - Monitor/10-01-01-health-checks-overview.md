# About the health checks for your Auto Scaling group

> Nguồn: **Amazon EC2 Auto Scaling User Guide — About the health checks for your Auto Scaling group**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/health-checks-overview.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Health check*, *status check*, *scheduled event*, *application status check*, *connection draining (deregistration delay)*, tên trạng thái (`running`, `impaired`, `Unhealthy`…), tên process và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [10-01-00-ec2-auto-scaling-health-checks.md](10-01-00-ec2-auto-scaling-health-checks.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các loại health check](#1-các-loại-health-check)
2. [Amazon EC2 health check](#2-amazon-ec2-health-check)
3. [Elastic Load Balancing health check](#3-elastic-load-balancing-health-check)
4. [VPC Lattice health check](#4-vpc-lattice-health-check)
5. [Cách Amazon EC2 Auto Scaling giảm thiểu downtime](#5-cách-amazon-ec2-auto-scaling-giảm-thiểu-downtime)
6. [Health check cho instance trong warm pool](#6-health-check-cho-instance-trong-warm-pool)
7. [Lưu ý về health check](#7-lưu-ý-về-health-check)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này tổng quan các loại health check có sẵn và mô tả các lưu ý chính khi tích hợp health check của Amazon EC2 Auto Scaling với ứng dụng.

---

## 1. Các loại health check

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling có thể xác định health status của một instance `InService` bằng một hoặc nhiều health check sau:

| Loại health check | Kiểm tra gì |
|---|---|
| Amazon EC2 status check và scheduled event | Kiểm tra instance đang chạy. Kiểm tra các vấn đề phần cứng hoặc phần mềm bên dưới có thể làm suy giảm instance. Đây là loại health check mặc định của Auto Scaling group. |
| Elastic Load Balancing health check | Kiểm tra load balancer có báo instance healthy không, xác nhận instance có sẵn sàng xử lý request không. Để chạy loại health check này, bạn phải bật nó cho Auto Scaling group. |
| VPC Lattice health check | Kiểm tra VPC Lattice có báo instance healthy không, xác nhận instance có sẵn sàng xử lý request không. Để chạy loại health check này, bạn phải bật nó cho Auto Scaling group. |
| Amazon EBS health check | Kiểm tra EBS volume có truy cập được và qua I/O status check không. Để chạy loại health check này, bạn phải bật nó cho Auto Scaling group. |
| Custom health check | Kiểm tra mọi vấn đề khác có thể cho thấy instance có vấn đề về health, theo custom health check của bạn. |

**💡 Giải thích thêm**

| Loại | Mặc định |
|---|---|
| EC2 status check + scheduled event | **Luôn bật** |
| ELB, VPC Lattice, EBS | Phải tự bật |
| Custom | Do bạn định nghĩa |

---

## 2. Amazon EC2 health check

**📘 Theo docs AWS**

Sau khi một instance launch, nó được attach vào Auto Scaling group và vào trạng thái `InService`. Để biết thêm về các lifecycle state khác nhau của instance trong Auto Scaling group, xem [Amazon EC2 Auto Scaling instance lifecycle](../01%20-%20What%20is%20Amazon%20EC2%20Auto%20Scaling/01-02-instance-lifecycle.md).

Amazon EC2 Auto Scaling định kỳ kiểm tra health status của mọi instance trong Auto Scaling group để đảm bảo chúng đang chạy và ở tình trạng tốt.

**Status check**

Amazon EC2 Auto Scaling dùng kết quả của Amazon EC2 instance status check và system status check để xác định health status của instance. Nếu instance ở bất kỳ trạng thái Amazon EC2 nào khác `running`, hoặc nếu status của status check trở thành `impaired`, Amazon EC2 Auto Scaling xem instance là unhealthy và thay nó. Việc này gồm khi instance có bất kỳ trạng thái nào sau:

- `stopping`
- `stopped`
- `shutting-down`
- `terminated`

Amazon EC2 status check không cần cấu hình đặc biệt nào và luôn được bật. Để biết thêm, xem [Types of status checks](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/monitoring-system-instance-status-check.html#types-of-instance-status-checks) trong *Amazon EC2 User Guide*.

> **Quan trọng**
> Amazon EC2 Auto Scaling để status check thỉnh thoảng thất bại mà không hành động gì. Khi một status check thất bại, Amazon EC2 Auto Scaling chờ vài phút để AWS khắc phục vấn đề. Nó không lập tức đánh dấu instance `Unhealthy` khi status của status check trở thành `impaired`. Ngoài ra, EC2 Auto Scaling không đánh dấu instance `Unhealthy` nếu một status check trả về `insufficient-data`.
>
> Tuy nhiên, nếu Amazon EC2 Auto Scaling phát hiện một instance không còn ở trạng thái `running`, tình huống này được xem là thất bại ngay lập tức. Trong trường hợp này, nó lập tức đánh dấu instance `Unhealthy` và thay nó.

**Application status check**

Application status check mở rộng tín hiệu Amazon EC2 status check tới ứng dụng của bạn. Chúng theo dõi ứng dụng trên instance có phản hồi lời gọi HTTP hoặc HTTPS hay không. Khi một instance trong Auto Scaling group có application status check được gắn và được tính vào tổng hợp (aggregation), Amazon EC2 Auto Scaling đánh giá application status tổng thể. Nếu status báo `impaired`, Amazon EC2 Auto Scaling xem instance là unhealthy và thay nó. Không cần cấu hình thêm cho Auto Scaling group.

Application status check được tạo và quản lý trong Amazon EC2, không phải trong Amazon EC2 Auto Scaling. Để biết thêm về việc thiết lập application status check cho group, xem [Use application status checks with an Auto Scaling group](10-01-06-use-application-status-checks-auto-scaling-group.md).

**Scheduled event**

Amazon EC2 thỉnh thoảng có thể lên lịch sự kiện trên instance để chạy sau một mốc thời gian cụ thể. Để biết thêm, xem [Scheduled events for your instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/monitoring-instances-status-check_sched.html) trong *Amazon EC2 User Guide*.

Nếu một instance bị ảnh hưởng bởi scheduled event, Amazon EC2 Auto Scaling xem instance là unhealthy và thay nó. Trong trường hợp Amazon EC2 Auto Scaling có độ tin cậy cao rằng instance bị suy giảm (ví dụ GPU bị xuống cấp), việc thay diễn ra ngay. Trong các trường hợp khác, Amazon EC2 Auto Scaling chờ scheduled event bắt đầu.

**💡 Giải thích thêm**

| Tín hiệu | Phản ứng của Auto Scaling |
|---|---|
| Trạng thái EC2 khác `running` (`stopping`, `stopped`, `shutting-down`, `terminated`) | `Unhealthy` **ngay**, thay |
| Status check `impaired` | Chờ vài phút cho AWS khắc phục, rồi mới xử lý |
| Status check `insufficient-data` | Không đánh dấu `Unhealthy` |
| Application status check `impaired` | Unhealthy, thay (không cần cấu hình group) |
| Scheduled event | Unhealthy; thay ngay nếu chắc chắn suy giảm (vd. GPU), không thì chờ sự kiện bắt đầu |

---

## 3. Elastic Load Balancing health check

**📘 Theo docs AWS**

Khi bạn bật Elastic Load Balancing health check cho Auto Scaling group, Amazon EC2 Auto Scaling có thể dùng kết quả của các health check đó để xác định health status của instance.

Trước khi có thể bật Elastic Load Balancing health check cho Auto Scaling group, bạn phải cấu hình một Elastic Load Balancing load balancer và cấu hình health check cho nó để xác định instance có healthy không. Để biết thêm, xem [Prepare to attach an Elastic Load Balancing load balancer](../11%20-%20Work%20with%20other%20services/11-06-01-getting-started-elastic-load-balancing.md).

Sau khi bạn attach load balancer vào Auto Scaling group, những điều sau xảy ra:

- Amazon EC2 Auto Scaling đăng ký các instance trong Auto Scaling group với load balancer.
- Sau khi một instance đăng ký xong, nó vào trạng thái `InService` và sẵn sàng dùng với load balancer.

Mặc định, Amazon EC2 Auto Scaling bỏ qua kết quả của Elastic Load Balancing health check. Sau khi bạn bật các health check này cho Auto Scaling group, khi Elastic Load Balancing báo một instance đã đăng ký là `Unhealthy`, Amazon EC2 Auto Scaling đánh dấu instance `Unhealthy` ở lần health check định kỳ tiếp theo và thay nó.

Nếu connection draining (deregistration delay) được bật cho load balancer, Amazon EC2 Auto Scaling chờ các request đang xử lý hoàn tất hoặc hết timeout tối đa rồi mới terminate instance unhealthy.

> **Lưu ý**
> Để xem hướng dẫn attach load balancer và bật Elastic Load Balancing health check cho Auto Scaling group, xem [Attach an Elastic Load Balancing load balancer to your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-06-02-attach-load-balancer-asg.md).
>
> Khi bạn bật Elastic Load Balancing health check cho một group, Amazon EC2 Auto Scaling có thể thay các instance mà Elastic Load Balancing báo unhealthy, nhưng chỉ sau khi load balancer ở trạng thái `InService`. Để biết thêm, xem [Verify the attachment status of your load balancer](../11%20-%20Work%20with%20other%20services/11-06-04-load-balancer-status.md).

---

## 4. VPC Lattice health check

**📘 Theo docs AWS**

Mặc định, Amazon EC2 Auto Scaling bỏ qua kết quả của VPC Lattice health check. Bạn có thể tùy chọn bật các health check này cho Auto Scaling group. Sau khi bật, khi VPC Lattice báo một instance đã đăng ký là `Unhealthy`, Amazon EC2 Auto Scaling đánh dấu instance `Unhealthy` ở lần health check định kỳ tiếp theo và thay nó. Quá trình đăng ký instance rồi kiểm tra health giống cách Elastic Load Balancing health check hoạt động.

> **Lưu ý**
> Để xem hướng dẫn attach VPC Lattice target group và bật VPC Lattice health check cho Auto Scaling group, xem [Attach a VPC Lattice target group to your Auto Scaling group](../11%20-%20Work%20with%20other%20services/11-07-02-attach-vpc-lattice-target-group-asg.md).
>
> Khi bạn bật VPC Lattice health check cho một group, Amazon EC2 Auto Scaling có thể thay các instance mà VPC Lattice báo unhealthy, nhưng chỉ sau khi target group ở trạng thái `InService`. Để biết thêm, xem [Verify the attachment status of your VPC Lattice target group](../11%20-%20Work%20with%20other%20services/11-07-03-verify-target-group-attachment-status.md).

**💡 Giải thích thêm**

| | ELB | VPC Lattice |
|---|---|---|
| Mặc định | Bỏ qua kết quả | Bỏ qua kết quả |
| Sau khi bật | Báo `Unhealthy` → lần check định kỳ tiếp theo đánh dấu `Unhealthy` → thay | Như ELB |
| Chỉ có hiệu lực khi | Load balancer `InService` | Target group `InService` |
| Trước khi terminate | Chờ connection draining (nếu bật) | — |

---

## 5. Cách Amazon EC2 Auto Scaling giảm thiểu downtime

**📘 Theo docs AWS**

Mặc định, instance mới được cấp phát cùng lúc instance hiện có bị terminate, việc này có thể khiến request mới không được nhận cho tới khi instance mới hoạt động đầy đủ.

Nếu Amazon EC2 Auto Scaling xác định instance nào không còn chạy (hoặc đã bị đánh dấu `Unhealthy` bằng lệnh [set-instance-health](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/set-instance-health.html)), nó thay chúng ngay. Tuy nhiên, nếu phát hiện các instance khác unhealthy, Amazon EC2 Auto Scaling dùng cách sau để phục hồi khỏi lỗi. Cách này giảm thiểu mọi downtime có thể xảy ra do vấn đề tạm thời hoặc health check cấu hình sai.

- Nếu một scaling activity đang diễn ra và Auto Scaling group thấp hơn desired capacity từ 10 phần trăm trở lên, Amazon EC2 Auto Scaling chờ scaling activity đang diễn ra rồi mới thay instance unhealthy.
- Khi scale out, Amazon EC2 Auto Scaling chờ instance qua health check ban đầu. Nó cũng chờ default instance warmup kết thúc để đảm bảo instance mới đã sẵn sàng.
- Sau khi instance warm up xong và group đã tăng lên hơn 90 phần trăm desired capacity, Amazon EC2 Auto Scaling thay instance unhealthy như sau:
  - Amazon EC2 Auto Scaling chỉ thay tối đa 10 phần trăm desired capacity của group mỗi lần. Nó làm vậy cho tới khi mọi instance unhealthy được thay.
  - Khi thay instance, nó chờ instance mới qua health check ban đầu. Nó cũng chờ default instance warmup kết thúc rồi mới tiếp tục.

> **Lưu ý**
> Nếu kích thước Auto Scaling group đủ nhỏ để giá trị 10 phần trăm nhỏ hơn một, Amazon EC2 Auto Scaling thay vào đó thay instance unhealthy từng cái một. Việc này có thể gây một ít downtime cho group.
>
> Bạn có thể sửa giá trị mặc định 10 phần trăm bằng cách [đặt instance maintenance policy](../07%20-%20Auto%20Scaling%20groups/07-06-02-00-set-instance-maintenance-policy-on-group.md) để đổi tốc độ Auto Scaling thay instance unhealthy. Tuy nhiên, Auto Scaling vẫn có thể điều tiết (throttle) tốc độ nó đánh dấu instance là unhealthy.
>
> Ví dụ, nếu mọi instance trong Auto Scaling group bị Elastic Load Balancing health check báo unhealthy và load balancer ở trạng thái `InService`, Amazon EC2 Auto Scaling có thể đánh dấu ít instance unhealthy hơn mỗi lần. Việc này có thể dẫn tới số instance được thay mỗi lần ít hơn nhiều so với 10 phần trăm áp dụng trong các kịch bản khác. Điều này cho bạn thời gian sửa vấn đề mà Amazon EC2 Auto Scaling không tự động terminate toàn bộ group.

**💡 Giải thích thêm**

| Trường hợp | Cách thay |
|---|---|
| Instance không còn chạy, hoặc bị `set-instance-health` đánh dấu | Thay ngay |
| Unhealthy khác, đang scaling và thiếu ≥ 10% desired | Chờ scaling activity xong |
| Group > 90% desired, instance đã warm up | Thay tối đa 10% desired mỗi lần, chờ health check + warmup giữa các đợt |
| 10% < 1 instance | Thay từng cái → có thể downtime |
| ELB báo **toàn bộ** group unhealthy | Có thể đánh dấu ít hơn nữa → có thời gian sửa |

---

## 6. Health check cho instance trong warm pool

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling cũng thực hiện health check trên instance trong warm pool. Để biết thêm, xem [View health check status and the reason for health check failures](../07%20-%20Auto%20Scaling%20groups/07-08-03-warm-pools-health-checks-monitor-view-status.md).

---

## 7. Lưu ý về health check

**📘 Theo docs AWS**

Sau đây là những lưu ý khi dùng health check của Amazon EC2 Auto Scaling.

- Nếu bạn cần điều gì đó xảy ra trên instance đang terminate, hoặc trên instance đang khởi động, bạn có thể dùng lifecycle hook. Các hook này cho phép bạn thực hiện hành động tùy chỉnh khi Amazon EC2 Auto Scaling launch hoặc terminate instance. Để biết thêm, xem [Amazon EC2 Auto Scaling lifecycle hooks](../07%20-%20Auto%20Scaling%20groups/07-07-00-lifecycle-hooks.md).
- Amazon EC2 Auto Scaling không cung cấp cách gỡ Amazon EC2 status check và scheduled event khỏi health check của nó. Nếu bạn không muốn instance bị thay, AWS khuyến nghị suspend process `ReplaceUnhealthy` và `HealthCheck` cho từng Auto Scaling group. Để biết thêm, xem [Suspend and resume Amazon EC2 Auto Scaling processes](../08%20-%20Scale%20your%20group/08-09-00-as-suspend-resume-processes.md).
- Để đặt lại thủ công health status của một instance unhealthy thành `Healthy`, bạn có thể thử dùng lệnh [set-instance-health](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/set-instance-health.html). Nếu gặp lỗi, có lẽ là vì instance đã đang terminate. Nói chung, đặt health status của instance trở lại `Healthy` bằng lệnh [set-instance-health](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/set-instance-health.html) chỉ hữu ích khi process `ReplaceUnhealthy` hoặc process `Terminate` bị suspend.
- Nếu bạn cần xử lý sự cố một instance mà không bị health check can thiệp, bạn có thể đưa instance vào trạng thái `Standby`. Amazon EC2 Auto Scaling không thực hiện health check trên instance ở trạng thái `Standby` cho tới khi bạn đưa instance trở lại phục vụ. Để biết thêm, xem [Temporarily remove instances from your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-12-as-enter-exit-standby.md).
- Khi instance bị terminate, mọi Elastic IP address gắn với nó bị gỡ liên kết và không tự động gắn với instance mới. Bạn phải tự gắn Elastic IP address với instance mới, hoặc làm tự động bằng giải pháp dựa trên lifecycle hook. Để biết thêm, xem [Elastic IP addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/elastic-ip-addresses-eip.html) trong *Amazon EC2 User Guide*.
- Tương tự, khi instance bị terminate, các EBS volume được attach bị detach (hoặc bị xóa tùy thuộc tính `DeleteOnTermination` của volume). Bạn phải tự attach các EBS volume này vào instance mới, hoặc làm tự động bằng giải pháp dựa trên lifecycle hook. Để biết thêm, xem [Attach an Amazon EBS volume to an instance](https://docs.aws.amazon.com/ebs/latest/userguide/ebs-attaching-volume.html) trong *Amazon EBS User Guide*.

**💡 Giải thích thêm**

| Muốn | Theo trang |
|---|---|
| Làm gì đó lúc launch/terminate | Lifecycle hook |
| Không cho thay instance | Suspend `ReplaceUnhealthy` + `HealthCheck` (không gỡ được EC2 status check) |
| Đặt lại `Healthy` | `set-instance-health` — chỉ có ích khi `ReplaceUnhealthy` hoặc `Terminate` bị suspend |
| Debug instance không bị health check | `Standby` |
| Giữ Elastic IP / EBS volume | Không tự chuyển sang instance mới → làm tay hoặc lifecycle hook |
