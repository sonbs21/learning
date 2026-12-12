# Elastic Load Balancing for Envoy là gì?

> Nguồn: [What is Elastic Load Balancing for Envoy?](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/what-is.html)

**Elastic Load Balancing for Envoy (ELB for Envoy)** chạy [Envoy](https://www.envoyproxy.io/docs) (proxy mã nguồn mở) **thay cho bạn**.

- **Bạn** cung cấp cấu hình Envoy. **ELB for Envoy** lo việc khởi tạo (provision) proxy, co giãn theo traffic, vá (patch) hệ điều hành, và duy trì tính sẵn sàng cao trên nhiều Availability Zone.
- Proxy chạy **trong VPC của bạn** → bạn vẫn kiểm soát mạng, security group và quyền IAM.
- Có thể (tùy chọn) gắn **AWS WAF web ACL** để kiểm tra traffic đi qua proxy.
- ELB for Envoy thuộc họ Elastic Load Balancing, cùng với Application Load Balancer và Network Load Balancer.
- **ALB và NLB là lựa chọn đúng cho hầu hết nhu cầu load balancing thông thường.** ELB for Envoy dành cho khách hàng cần **toàn bộ tính năng của Envoy** và **data plane lập trình được**, dưới dạng dịch vụ managed.

**Nội dung:**
- [ELB for Envoy hoạt động như thế nào](#elb-for-envoy-hoạt-động-như-thế-nào)
- [Trách nhiệm của bạn và của dịch vụ](#trách-nhiệm-của-bạn-và-của-dịch-vụ)
- [Tính năng của ELB for Envoy](#tính-năng-của-elb-for-envoy)
- [Các dịch vụ liên quan](#các-dịch-vụ-liên-quan)
- [Truy cập ELB for Envoy](#truy-cập-elb-for-envoy)
- [Dành cho người mới](#dành-cho-người-mới)

## ELB for Envoy hoạt động như thế nào

**Proxy** là tài nguyên bạn tạo ra. Nó là **điểm liên lạc duy nhất** của client, và chạy Envoy với cấu hình bạn cung cấp.

Khi tạo proxy, bạn cung cấp:

- **Configuration file** — file **bootstrap YAML** của Envoy.
- **Configuration archive** (tùy chọn) — file **ZIP** chứa các file phụ trợ mà cấu hình tham chiếu tới.
- **Proxy version** — phiên bản Envoy mà proxy chạy.
- **Proxy role** — IAM role mà proxy dùng để đẩy log và gọi các dịch vụ AWS khác.
- **Ít nhất 2 subnet** ở **các AZ khác nhau** trong **cùng một VPC**.
- **Ít nhất 1 security group**.
- **Cấu hình địa chỉ IP** cho IPv4 và IPv6.

ELB for Envoy chạy cấu hình của bạn trên các **ELB for Envoy node** do nó quản lý. Proxy được cấp một **DNS name duy nhất** trỏ tới các địa chỉ IP trong VPC của bạn. **Security group** của bạn kiểm soát traffic tới proxy. ELB for Envoy duy trì tính sẵn sàng cao trên các AZ bạn chọn và **co giãn proxy** khi traffic thay đổi.

Chi tiết về trạng thái proxy, loại địa chỉ IP và DNS name: xem [How proxies work](04-proxies/02-how-proxies-work.md).

## Trách nhiệm của bạn và của dịch vụ

| Bạn chịu trách nhiệm | ELB for Envoy chịu trách nhiệm |
|---|---|
| Đảm bảo **cấu hình Envoy đúng** | **Đo tải** của proxy và **co giãn** để xử lý thêm traffic |
| Thiết lập **công cụ debug và quan sát (visibility)** cần thiết | Vận hành proxy với **tính sẵn sàng cao** |
| **Tinh chỉnh cấu hình** để tối ưu hiệu năng | **Vá hệ điều hành** định kỳ |
| | **Kiểm định (qualify)** các bản phát hành Envoy mã nguồn mở mới |

## Tính năng của ELB for Envoy

- **Cấu hình Envoy của riêng bạn** — mang file bootstrap Envoy và (tùy chọn) configuration archive. Proxy cũng có thể nhận cấu hình từ **control plane của riêng bạn qua xDS**. Xem [How the proxy runs Envoy](05-envoy-configuration/02-how-envoy-runs.md).
- **Extension lập trình được** — dùng **Lua script** và **WebAssembly (Wasm) filter** trong cấu hình. **Lua chạy với tập thư viện chuẩn bị giới hạn**; **Wasm chỉ chạy trên runtime V8**. Xem [Envoy configuration limits and unsupported features](05-envoy-configuration/04-envoy-limits.md).
- **Tự động co giãn và tính sẵn sàng cao** — ELB for Envoy co giãn proxy theo traffic và chạy proxy trên **ít nhất 2 AZ**.
- **Kiểm soát mạng** — proxy chạy trong VPC với security group của bạn. Chọn địa chỉ **internet-facing** hoặc **internal** cho **IPv4 và IPv6 độc lập với nhau**, kể cả **dual-stack**.
- **TLS với AWS Certificate Manager** — gắn **ACM certificate** vào proxy và tham chiếu chúng trong listener. Xem [Terminate TLS with an ACM certificate](06-tls-acm-certificate.md).
- **Bảo vệ bằng AWS WAF** — gắn AWS WAF web ACL của bạn vào proxy để kiểm tra traffic. Xem [Protect a proxy with AWS WAF](07-aws-waf.md).
- **Mã hóa cấu hình** — mặc định cấu hình được mã hóa bằng **AWS owned key**; có thể dùng **customer managed key của AWS KMS** thay thế. Xem [Security in ELB for Envoy](09-security/01-security-overview.md).
- **Tích hợp Kubernetes** — dùng proxy ELB for Envoy với **Envoy Gateway** trong cluster Kubernetes. Xem [Use ELB for Envoy with Kubernetes](08-kubernetes/01-kubernetes.md).
- **Giám sát** — proxy đẩy **metric lên Amazon CloudWatch** và **log Envoy lên Amazon CloudWatch Logs**. Xem [Monitor a proxy](10-monitoring/01-monitoring-overview.md).

## Các dịch vụ liên quan

- **Elastic Load Balancing** — ELB for Envoy là một phần của ELB. Với load balancing thông thường, xem [User Guide for Application Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/application/) và [User Guide for Network Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/network/).
- **Amazon EC2 và Amazon VPC** — proxy chạy trong VPC của bạn; security group kiểm soát traffic tới proxy.
- **AWS Certificate Manager** — cung cấp certificate để proxy **terminate TLS**.
- **AWS WAF** — kiểm tra traffic đi qua proxy khi bạn gắn web ACL.
- **AWS Key Management Service** — mã hóa cấu hình proxy bằng customer managed key bạn chọn.
- **Amazon CloudWatch** — thu thập metric của proxy và log Envoy.
- **AWS CloudTrail** — ghi lại các API call ELB for Envoy trong account. Xem [Security in ELB for Envoy](09-security/01-security-overview.md).
- **AWS IAM** — kiểm soát ai được quản lý proxy, và cung cấp **proxy role** mà proxy sử dụng.

## Truy cập ELB for Envoy

- **AWS Management Console** — trong Amazon EC2 console, chọn **Proxies** ở thanh điều hướng.
- **AWS CLI** — dùng các lệnh **`aws elb-proxy`**. Xem các bước cài đặt tại [Set up ELB for Envoy](02-set-up.md).
- **AWS SDK và ELB for Envoy API** — gọi trực tiếp API hoặc qua AWS SDK. Xem [Elastic Load Balancing for Envoy API Reference](https://docs.aws.amazon.com/elasticloadbalancing/elb-proxy/latest/APIReference/).
- **Kubernetes** — quản lý proxy từ cluster bằng **Envoy Gateway**. Xem [Use ELB for Envoy with Kubernetes](08-kubernetes/01-kubernetes.md).

## Dành cho người mới

Nếu mới dùng ELB for Envoy, hãy bắt đầu theo thứ tự:

1. [Set up ELB for Envoy](02-set-up.md)
2. [Get started: create your first proxy](03-get-started.md)
3. [How proxies work](04-proxies/02-how-proxies-work.md)
4. [How the proxy runs Envoy](05-envoy-configuration/02-how-envoy-runs.md)
