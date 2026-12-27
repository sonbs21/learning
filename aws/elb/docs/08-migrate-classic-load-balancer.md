# Chuyển đổi (migrate) Classic Load Balancer

> Nguồn: [Migrate your Classic Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/migrate-classic-load-balancer.html)

ELB hỗ trợ Application, Network, Gateway và Classic Load Balancer. So sánh tính năng: [Elastic Load Balancing features](https://aws.amazon.com/elasticloadbalancing/features/).

Bạn có thể chuyển **Classic Load Balancer đang chạy trong VPC** sang **Application Load Balancer** hoặc **Network Load Balancer**.

## Lợi ích khi chuyển từ Classic Load Balancer

Mỗi loại load balancer có tính năng riêng — hãy xem xét để chọn loại phù hợp.

### Chuyển sang Application Load Balancer

Dùng ALB thay cho CLB có các lợi ích:

- Hỗ trợ:
  - [Path condition](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-listeners.html#path-conditions), [Host condition](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-listeners.html#host-conditions) và [HTTP header condition](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-listeners.html#http-header-conditions).
  - **Redirect** request từ URL này sang URL khác, và định tuyến request tới **nhiều ứng dụng trên một EC2 instance**.
  - Trả về **HTTP response tùy chỉnh**.
  - Đăng ký target **bằng địa chỉ IP**, đăng ký **Lambda function** làm target — kể cả target **nằm ngoài VPC** của load balancer.
  - **Xác thực người dùng** qua danh tính doanh nghiệp hoặc mạng xã hội.
  - Ứng dụng container trên **Amazon ECS**.
  - Giám sát sức khỏe **từng service độc lập**.
- **Access log** chứa nhiều thông tin hơn và được lưu ở **định dạng nén**.
- **Hiệu năng tổng thể tốt hơn**.

### Chuyển sang Network Load Balancer

Dùng NLB thay cho CLB có các lợi ích:

- Hỗ trợ:
  - **IP tĩnh** — gắn được **một Elastic IP cho mỗi subnet** được bật cho load balancer.
  - Đăng ký target **bằng địa chỉ IP**, kể cả target nằm ngoài VPC của load balancer.
  - Định tuyến request tới **nhiều ứng dụng trên một EC2 instance**.
  - Ứng dụng container trên **Amazon ECS**.
  - Giám sát sức khỏe **từng service độc lập**.
- Xử lý được **workload biến động** và mở rộng tới **hàng triệu request mỗi giây**.

## Cách 1: Chuyển bằng migration wizard

Migration wizard dùng cấu hình của Classic Load Balancer để **tạo ALB hoặc NLB tương đương** — tiết kiệm thời gian và công sức hơn các cách khác.

> **Lưu ý:** Wizard **tạo một load balancer mới**, **không chuyển đổi** Classic Load Balancer hiện có. Bạn phải **tự chuyển traffic** sang load balancer mới.

**Giới hạn:**
- Tên load balancer mới **không được trùng** với load balancer **cùng loại, cùng Region** đã có.
- Tag có key bắt đầu bằng `aws:` **không được chuyển**.

**Khi chuyển sang Application Load Balancer:**
- Nếu CLB chỉ có **một subnet**, bạn phải chỉ định **subnet thứ hai**.
- Nếu listener HTTP/HTTPS dùng **health check TCP**, protocol health check sẽ đổi thành **HTTP** và path đặt là `/`.
- Nếu listener HTTPS dùng security policy **tùy chỉnh hoặc không được hỗ trợ**, wizard dùng **security policy mặc định** của loại load balancer mới.

**Khi chuyển sang Network Load Balancer:**
- Các loại instance sau **sẽ không được đăng ký** vào target group mới: C1, CC1, CC2, CG1, CG2, CR1, CS1, G1, G2, HI1, HS1, M1, M2, M3, T1.
- Một số cài đặt health check có thể **không chuyển được** sang target group mới; các thay đổi này hiển thị ở phần tóm tắt (summary) của wizard.
- Nếu CLB có **SSL listener**, wizard tạo **TLS listener** dùng certificate và security policy của SSL listener đó.

### Quy trình dùng migration wizard

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, mục **Load Balancing**, chọn **Load Balancers**.
3. Chọn Classic Load Balancer muốn chuyển.
4. Trong phần **Details** của load balancer, chọn **Launch migration wizard**.
5. Chọn **Migrate to Application Load Balancer** hoặc **Migrate to Network Load Balancer** để mở wizard.
6. Ở **Name new load balancer**, nhập tên vào **Load balancer name**.
7. Ở **Name new target group and review targets**, nhập tên vào **Target group name**.
8. (Tùy chọn) Ở **Targets**, xem lại các instance sẽ được đăng ký vào target group mới.
9. (Tùy chọn) Ở **Review tags**, xem lại các tag sẽ gắn cho load balancer mới.
10. Ở **Summary for Application Load Balancer** / **Summary for Network Load Balancer**, xem lại và xác nhận cấu hình wizard đã gán.
11. Khi hài lòng, chọn **Create Application Load Balancer** / **Create Network Load Balancer** để bắt đầu chuyển.

## Cách 2: Chuyển bằng load balancer copy utility

Các tiện ích nằm trong repository **Elastic Load Balancing Tools** trên GitHub của AWS.

**Tài nguyên:**
- [Elastic Load Balancing Tools](https://github.com/aws/elastic-load-balancing-tools)
- [Classic Load Balancer to Application Load Balancer copy utility](https://github.com/aws/elastic-load-balancing-tools/tree/master/application-load-balancer-copy-utility)
- [Classic Load Balancer to Network Load Balancer copy utility](https://github.com/aws/elastic-load-balancing-tools/tree/master/network-load-balancer-copy-utility)

## Cách 3: Chuyển thủ công

Hướng dẫn chung để tạo ALB hoặc NLB **tương đương** với Classic Load Balancer trong VPC, dùng Console, AWS CLI hoặc SDK. Xem [Bắt đầu với ELB](03-getting-started.md). Sau khi chuyển xong, bạn có thể tận dụng các tính năng của load balancer mới.

### Bước 1: Tạo load balancer mới

1. Tạo load balancer mới với **cùng scheme** (internet-facing hoặc internal), **cùng subnet** và **cùng security group** như Classic Load Balancer.
2. Tạo **một target group** với **cùng cài đặt health check** như Classic Load Balancer.
3. Làm một trong hai:
   - Nếu CLB đang gắn với **Auto Scaling group**, gắn target group vào Auto Scaling group → các instance của Auto Scaling cũng được đăng ký vào target group.
   - Hoặc đăng ký EC2 instance vào target group.
4. Tạo một hoặc nhiều **listener**, mỗi listener có **default rule** chuyển tiếp (forward) request tới target group. Với HTTPS listener, có thể dùng **cùng certificate** như CLB. Khuyến nghị dùng **security policy mặc định**.
5. Nếu CLB có tag, xem lại và **thêm các tag liên quan** cho load balancer mới.

### Bước 2: Chuyển traffic dần dần sang load balancer mới

1. Dán **DNS name** của load balancer mới vào thanh địa chỉ trình duyệt. Nếu hoạt động, trang mặc định của ứng dụng sẽ hiện ra.
2. Tạo **bản ghi DNS mới** gắn domain với load balancer mới. Nếu DNS hỗ trợ **weighting (trọng số)**, đặt **weight 1** cho bản ghi mới và **weight 9** cho bản ghi cũ → **10%** traffic tới load balancer mới, **90%** tới load balancer cũ.
3. Giám sát load balancer mới để đảm bảo nó nhận traffic và định tuyến request tới instance.

   > **Quan trọng:** **TTL của bản ghi DNS là 60 giây**. DNS server sẽ cache bản ghi trong 60 giây khi thay đổi đang lan truyền → vẫn có thể định tuyến tới load balancer cũ **tới 60 giây** sau bước trước. Trong thời gian lan truyền, traffic có thể tới **một trong hai** load balancer.

4. Tiếp tục điều chỉnh weight cho tới khi **toàn bộ traffic** đi tới load balancer mới. Sau đó có thể xóa bản ghi DNS của load balancer cũ.

### Bước 3: Cập nhật policy, script và code

Sau khi chuyển, cần:

- Cập nhật **IAM policy** dùng API version **2012-06-01** sang **2015-12-01**.
- Cập nhật quy trình dùng **CloudWatch metric** namespace `AWS/ELB` sang `AWS/ApplicationELB` hoặc `AWS/NetworkELB`.
- Cập nhật script dùng lệnh CLI **`aws elb`** sang **`aws elbv2`**.
- Cập nhật **CloudFormation template** dùng resource `AWS::ElasticLoadBalancing::LoadBalancer` sang các resource `AWS::ElasticLoadBalancingV2`.
- Cập nhật code dùng ELB API version **2012-06-01** sang **2015-12-01**.

**Tài nguyên:**
- [elbv2](https://docs.aws.amazon.com/cli/latest/reference/elbv2/index.html) — AWS CLI Command Reference
- [Elastic Load Balancing API Reference version 2015-12-01](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/)
- [Quản lý danh tính và truy cập cho ELB](04-security/03-identity-and-access-management.md)
- [Application Load Balancer metrics](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/load-balancer-cloudwatch-metrics.html#load-balancer-metrics-alb)
- [Network Load Balancer metrics](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/load-balancer-cloudwatch-metrics.html#load-balancer-metrics-nlb)
- [AWS::ElasticLoadBalancingV2::LoadBalancer](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-elasticloadbalancingv2-loadbalancer.html) — AWS CloudFormation User Guide

### Bước 4: Xóa load balancer cũ

Có thể xóa Classic Load Balancer sau khi:
- **Toàn bộ traffic** đã được chuyển sang load balancer mới.
- **Mọi request đang xử lý** trên load balancer cũ đã hoàn tất.

## Ngăn người dùng tạo Classic Load Balancer

- Cả ELB API **V2** và **V1** đều có action `CreateLoadBalancer`:
  - **Classic Load Balancer** dùng action **V1** — tạo **load balancer và listener cùng lúc**.
  - **ALB, NLB, GWLB** dùng action **V2** — chỉ tạo load balancer; listener được tạo riêng bằng action V2 `CreateListener`.
- Xem [Actions của ELB V2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancingv2.html) và [ELB V1](https://docs.aws.amazon.com/service-authorization/latest/reference/list_awselasticloadbalancing.html).
- Policy dưới đây **từ chối `CreateLoadBalancer` khi request có chỉ định listener protocol**. Vì Classic Load Balancer **bắt buộc có ít nhất một listener khi tạo**, policy này **chặn việc tạo CLB** — nhưng **không chặn** các loại load balancer khác (vì chúng tạo listener bằng action riêng).

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Deny",
            "Action": "elasticloadbalancing:CreateLoadBalancer",
            "Resource": [
                "arn:aws:elasticloadbalancing:*:*:loadbalancer/*"
            ],
            "Condition": {
                "Null": {
                    "elasticloadbalancing:ListenerProtocol": false
                }
            }
        }
    ]
}
```
