# Tạo Application Load Balancer

> Nguồn: [Create an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/create-application-load-balancer.html)

ALB nhận request từ client và phân phối tới các target trong target group, như EC2 instance. Xem [ELB hoạt động như thế nào](../../docs/02-how-elastic-load-balancing-works.md).

## Điều kiện tiên quyết

- Quyết định **AZ** và **loại IP** mà ứng dụng hỗ trợ. Cấu hình VPC của load balancer với subnet ở mỗi AZ đó. Nếu ứng dụng hỗ trợ cả IPv4 và IPv6, subnet phải có **cả CIDR IPv4 và IPv6**. Triển khai **ít nhất một target ở mỗi AZ**. Xem [Subnet cho load balancer](01-application-load-balancers.md#subnet-cho-load-balancer).
- Security group của target instance phải cho phép traffic trên **listener port** từ IP của client (nếu target chỉ định bằng instance ID) hoặc từ các **node của load balancer** (nếu target chỉ định bằng IP). Xem [Rule khuyến nghị](04-update-security-groups.md#rule-khuyến-nghị).
- Security group của target instance phải cho phép traffic từ load balancer trên **health check port**, bằng health check protocol.

## Tạo load balancer

Khi tạo ALB, bạn tạo load balancer, **ít nhất một listener** và **ít nhất một target group**. Load balancer sẵn sàng xử lý request khi có **ít nhất một target khỏe mạnh ở mỗi AZ đã bật**.

### Console

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
2. Trong thanh điều hướng, chọn **Load Balancers**.
3. Chọn **Create load balancer**.
4. Ở **Application Load Balancer**, chọn **Create**.
5. **Basic configuration**
   1. **Load balancer name:** phải duy nhất trong các load balancer của bạn ở Region. Tối đa **32 ký tự**, chỉ chữ, số và gạch nối. Không bắt đầu/kết thúc bằng gạch nối, không bắt đầu bằng `internal-`. **Không đổi được tên** sau khi tạo.
   2. **Scheme:** **Internet-facing** (định tuyến request từ client tới target qua internet) hoặc **Internal** (định tuyến tới target bằng IP private).
   3. **Load balancer IP address type:** **IPv4** nếu client dùng IPv4; **Dualstack** nếu client dùng cả IPv4 và IPv6; **Dualstack without public IPv4** nếu client chỉ dùng IPv6.
6. **Network mapping**
   1. **VPC:** chọn VPC đã chuẩn bị. Với load balancer internet-facing, chỉ hiện các VPC **có internet gateway**.
   2. (Tùy chọn) **IP pools:** chọn **Use IPAM pool for public IPv4 addresses**. Xem [IPAM IP address pool](01-application-load-balancers.md#ipam-ip-address-pool).
   3. **Availability Zones and subnets:** bật zone theo một trong các cách:
      - chọn subnet từ **ít nhất 2** Availability Zone;
      - chọn subnet từ **ít nhất 1** Local Zone;
      - chọn **1** Outpost subnet.

      Với load balancer **Dualstack**, phải chọn subnet có **cả CIDR IPv4 và IPv6**.
7. **Security groups:** security group mặc định của VPC được chọn sẵn; có thể chọn thêm. Để tạo mới, chọn **create a new security group** — xem [Create a security group](https://docs.aws.amazon.com/vpc/latest/userguide/creating-security-groups.html).
8. **Listeners and routing**
   1. Mặc định là listener nhận **HTTP trên port 80**. Giữ nguyên hoặc đổi **Protocol** và **Port**.
   2. **Default action:** chọn target group để chuyển tiếp traffic. Để tạo mới, chọn **Create target group** — xem [Tạo target group](../04-target-groups/02-create-target-group.md).
   3. (Tùy chọn) Chọn **Add listener tag** và nhập key/value.
   4. (Tùy chọn) Chọn **Add listener** để thêm listener khác (ví dụ HTTPS).
9. **Secure listener settings** — chỉ xuất hiện **khi thêm HTTPS listener**:
   1. **Security policy:** chọn policy đáp ứng yêu cầu — xem [Security policy](../03-listeners/04-security-policies.md).
   2. **Default SSL/TLS certificate:**
      - Certificate tạo/import bằng ACM → chọn **From ACM** rồi chọn certificate.
      - Certificate import bằng IAM → chọn **From IAM** rồi chọn certificate.
      - Chưa có certificate ACM nhưng có certificate cho load balancer → chọn **Import certificate** và nhập thông tin. Nếu không, chọn **Request new ACM certificate** — xem [ACM User Guide](https://docs.aws.amazon.com/acm/latest/userguide/gs.html).
   3. (Tùy chọn) Chọn **Mutual authentication (mTLS)**, và chọn policy để bật ALPN. Xem [Mutual TLS](../03-listeners/08-mutual-tls/01-mutual-tls.md).
10. **Optimize with service integrations:** (tùy chọn) tích hợp dịch vụ AWS khác — xem [Tích hợp](13-integrations.md).
11. **Load balancer tags:** (tùy chọn) mở **Load balancer tags**, chọn **Add new tag**, nhập key/value. Xem [Gắn tag](08-tag-load-balancer.md).
12. **Summary:** xem lại cấu hình, chọn **Create load balancer**. Một số attribute mặc định được áp dụng khi tạo; có thể xem và sửa sau. Xem [Attribute của load balancer](01-application-load-balancers.md#attribute-của-load-balancer).

### AWS CLI

Dùng lệnh [`create-load-balancer`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-load-balancer.html). Ví dụ tạo load balancer internet-facing với 2 AZ và một security group:

```bash
aws elbv2 create-load-balancer \
    --name my-load-balancer \
    --type application \
    --subnets subnet-1234567890abcdef0 subnet-0abcdef1234567890 \
    --security-groups sg-1111222233334444
```

Tạo load balancer **internal** — thêm `--scheme`:

```bash
aws elbv2 create-load-balancer \
    --name my-load-balancer \
    --type application \
    --scheme internal \
    --subnets subnet-1234567890abcdef0 subnet-0abcdef1234567890 \
    --security-groups sg-1111222233334444
```

Tạo load balancer **dualstack** — thêm `--ip-address-type`:

```bash
aws elbv2 create-load-balancer \
    --name my-load-balancer \
    --type application \
    --ip-address-type dualstack \
    --subnets subnet-1234567890abcdef0 subnet-0abcdef1234567890 \
    --security-groups sg-1111222233334444
```

Thêm listener: dùng lệnh [`create-listener`](https://docs.aws.amazon.com/cli/latest/reference/elbv2/create-listener.html). Ví dụ: xem [Tạo HTTP listener](../03-listeners/02-create-http-listener.md) và [Tạo HTTPS listener](../03-listeners/05-create-https-listener.md).

### CloudFormation

Định nghĩa resource [`AWS::ElasticLoadBalancingV2::LoadBalancer`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-loadbalancer.html):

```yaml
Resources:
  myLoadBalancer:
    Type: 'AWS::ElasticLoadBalancingV2::LoadBalancer'
    Properties:
      Name: my-alb
      Type: application
      Scheme: internal
      IpAddressType: dualstack
      Subnets: 
        - !Ref subnet-AZ1
        - !Ref subnet-AZ2
      SecurityGroups: 
        - !Ref mySecurityGroup
      Tags: 
        - Key: "department"
          Value: "123"
```

Thêm listener: định nghĩa resource [`AWS::ElasticLoadBalancingV2::Listener`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-elasticloadbalancingv2-listener.html). Ví dụ: xem [Tạo HTTP listener](../03-listeners/02-create-http-listener.md) và [Tạo HTTPS listener](../03-listeners/05-create-https-listener.md).

## Kiểm tra load balancer

Sau khi tạo, xác nhận EC2 instance đã qua health check ban đầu, rồi kiểm tra load balancer gửi traffic tới chúng. Muốn xóa load balancer: xem [Xóa load balancer](09-delete-load-balancer.md).

1. Sau khi tạo xong, chọn **Close**.
2. Trong thanh điều hướng, chọn **Target Groups**.
3. Chọn target group vừa tạo.
4. Chọn **Targets** và xác nhận instance đã sẵn sàng. Trạng thái **`initial`** thường nghĩa là instance đang được đăng ký, hoặc chưa qua đủ số health check tối thiểu để được coi là khỏe. Khi có ít nhất một instance khỏe, có thể kiểm tra load balancer. Xem [Trạng thái sức khỏe target](../04-target-groups/03-health-checks/01-health-checks.md).
5. Trong thanh điều hướng, chọn **Load Balancers**.
6. Chọn load balancer vừa tạo.
7. Chọn **Description** và copy DNS name (ví dụ `my-load-balancer-1234567890abcdef.elb.us-east-2.amazonaws.com`).
   - Internet-facing: dán DNS name vào trình duyệt có kết nối internet.
   - Internal: dán vào trình duyệt có kết nối private tới VPC.

   Nếu cấu hình đúng, trình duyệt hiển thị trang mặc định của server.
8. Nếu trang không hiển thị:
   - Vấn đề DNS: xem [Routing traffic to an ELB load balancer](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/routing-to-elb-load-balancer.html).
   - Vấn đề load balancer: xem [Xử lý sự cố](../06-troubleshooting.md).

## Bước tiếp theo

- [Thêm listener rule](../03-listeners/07-listener-rules/01-listener-rules.md)
- [Cấu hình attribute của load balancer](07-edit-load-balancer-attributes.md)
- [Cấu hình attribute của target group](../04-target-groups/04-edit-target-group-attributes.md)
- [HTTPS listener] [Thêm certificate vào danh sách certificate tùy chọn](../03-listeners/06-update-https-listener.md)
- [Cấu hình tính năng giám sát](../05-monitoring/01-monitoring.md)
