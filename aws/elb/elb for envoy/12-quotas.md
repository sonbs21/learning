# Quota của Elastic Load Balancing for Envoy

> Nguồn: [Quotas for Elastic Load Balancing for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/quotas.html)

Bảng sau liệt kê các quota của ELB for Envoy.

| Quota | Mặc định | Điều chỉnh được |
|---|---|---|
| Số proxy mỗi Region mỗi account | 25 | Có |
| Số Availability Zone mỗi proxy | Ít nhất 2 | Không |
| Kích thước file cấu hình | 128 KB | Không |
| Kích thước configuration archive | 10 MB nén, 50 MB giải nén | Không |
| Số entry trong configuration archive | 50 | Không |
| Số ACM certificate mỗi proxy | 25 | Có |
| Số proxy mỗi ACM certificate | 100 | Không |
| Số proxy mỗi AWS WAF web ACL | 100 | Có |

Với quota điều chỉnh được, bạn có thể yêu cầu tăng qua **Service Quotas**.
