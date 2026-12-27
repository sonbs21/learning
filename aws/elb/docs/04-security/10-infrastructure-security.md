# Bảo mật hạ tầng trong Elastic Load Balancing

> Nguồn: [Infrastructure security in Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/infrastructure-security.html)

ELB là dịch vụ managed, được bảo vệ bởi lớp bảo mật mạng toàn cầu của AWS. Xem [AWS Cloud Security](https://aws.amazon.com/security/) và [Infrastructure Protection — Security Pillar, AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/security-pillar/infrastructure-protection.html).

Bạn truy cập ELB qua mạng bằng các API call do AWS công bố. Client phải hỗ trợ:

- **TLS** — **bắt buộc TLS 1.2, khuyến nghị TLS 1.3**.
- **Cipher suite có Perfect Forward Secrecy (PFS)**, như **DHE** (Ephemeral Diffie-Hellman) hoặc **ECDHE** (Elliptic Curve Ephemeral Diffie-Hellman). Hầu hết hệ thống hiện đại (như **Java 7 trở lên**) đều hỗ trợ.

## Cô lập mạng (Network isolation)

- **VPC** là mạng ảo trong vùng cô lập logic của riêng bạn trên AWS Cloud. **Subnet** là một dải địa chỉ IP trong VPC.
- Khi tạo load balancer, bạn chỉ định **một hoặc nhiều subnet** cho các node của load balancer. Có thể đăng ký EC2 instance trong các subnet của VPC với load balancer. Xem [Amazon VPC User Guide](https://docs.aws.amazon.com/vpc/latest/userguide/).
- Load balancer có thể là **internet-facing** hoặc **internal**. **Internal load balancer chỉ định tuyến được request từ client có quyền truy cập VPC** của load balancer.
- Load balancer gửi request tới target qua **IP private** → **target không cần IP public**.
- Để gọi ELB API từ VPC bằng IP private (không qua Internet), dùng **AWS PrivateLink**. Xem [Truy cập ELB qua interface endpoint (AWS PrivateLink)](11-aws-privatelink.md).

## Kiểm soát traffic mạng

Các cách bảo vệ traffic mạng khi dùng load balancer:

1. **Dùng secure listener** để mã hóa giao tiếp giữa client và load balancer.
   - ALB: **HTTPS** listener. NLB: **TLS** listener. CLB: cả **HTTPS và TLS**.
   - Chọn từ các **security policy định sẵn** để quy định cipher suite và phiên bản protocol.
   - Quản lý server certificate bằng **ACM** hoặc **IAM**.
   - Dùng **SNI (Server Name Indication)** để phục vụ **nhiều website bảo mật trên một secure listener**. SNI **tự động bật** khi bạn gắn **nhiều hơn một server certificate** vào secure listener.
2. **Security group của ALB và CLB** chỉ nên nhận traffic từ client cụ thể. Phải cho phép **inbound từ client trên listener port** và **outbound tới client**.
3. **Security group của EC2 instance** chỉ nên nhận traffic **từ load balancer**. Phải cho phép inbound từ load balancer trên **listener port** và **health check port**.
4. Cấu hình **ALB xác thực người dùng** an toàn qua identity provider hoặc danh tính doanh nghiệp. Xem [Authenticate users using an Application Load Balancer](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/listener-authenticate-users.html).
5. Dùng **AWS WAF** với ALB để cho phép hoặc chặn request dựa trên rule trong **web ACL (web access control list)**. Xem [AWS WAF](https://docs.aws.amazon.com/waf/latest/developerguide/waf-chapter.html).
