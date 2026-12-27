# Ghi log API call của ELB for Envoy bằng AWS CloudTrail

> Nguồn: [Logging ELB for Envoy API calls using AWS CloudTrail](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/security-cloudtrail.html)

ELB for Envoy tích hợp với **AWS CloudTrail** — dịch vụ ghi lại hành động của user, role hoặc dịch vụ AWS trong ELB for Envoy. CloudTrail ghi các API call dưới dạng **event**, gồm call từ ELB for Envoy console và call từ code tới ELB for Envoy API.

**Event source trong CloudTrail:** `elb-proxy.amazonaws.com`

**Các API được ghi:**
- `CreateProxy`
- `GetProxy`
- `ListProxies`
- `DeleteProxy`
- `UpdateProxyConfiguration`
- `UpdateProxyNetworkConfiguration`
- `UpdateProxyAttributes`
- `AssociateCertificate`
- `DisassociateCertificate`
- `TagResource`

Lưu ý:
- Nếu tạo **trail**, bạn có thể bật gửi liên tục CloudTrail event (gồm event ELB for Envoy) tới **Amazon S3 bucket**.
- Nếu không cấu hình trail, vẫn xem được các event gần nhất trong CloudTrail console tại **Event history**.
- Từ thông tin thu thập, bạn biết được **request gì** đã gửi tới ELB for Envoy, **IP nguồn**, **ai** gửi, **khi nào**, và các chi tiết khác.
- Mọi hành động ELB for Envoy đều được CloudTrail ghi lại và được mô tả trong [Elastic Load Balancing for Envoy API Reference](https://docs.aws.amazon.com/elasticloadbalancing/elb-proxy/latest/APIReference/).
- Tìm hiểu thêm về CloudTrail: [AWS CloudTrail User Guide](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-user-guide.html).

> Ghi chú người dịch: trang gốc trỏ link API Reference tới `.../elasticloadbalancing/latest/APIReference/` (API của ALB/NLB/GWLB); ở đây dùng link API Reference của ELB for Envoy như trong bài [What is ELB for Envoy](../01-what-is-elb-for-envoy.md).
