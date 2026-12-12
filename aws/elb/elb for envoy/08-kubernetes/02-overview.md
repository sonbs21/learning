# Tổng quan: ELB for Envoy với Kubernetes

> Nguồn: [Overview](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/kubernetes-overview.html)

Thông thường, Envoy Gateway chạy Envoy dưới dạng **pod do bạn sở hữu** — bạn phải lo sizing, co giãn, nâng cấp và vá CVE. Với ELB for Envoy, **ELB for Envoy chạy các Envoy proxy đó thay bạn**. Bạn vẫn giữ Kubernetes Gateway API và Envoy Gateway cho routing và policy.

## Cách hoạt động

- Một controller mã nguồn mở, **`elb-envoy-remote-infra-provider`**, triển khai **remote infrastructure provider API** của Envoy Gateway. Controller chạy như một **sidecar trong pod Envoy Gateway** và giao tiếp với Envoy Gateway qua **Unix domain socket**.
- Với **mỗi Gateway**, controller khởi tạo **một ELB for Envoy proxy** qua ELB for Envoy API. Trong chế độ **merged-gateways** của Envoy Gateway, nó khởi tạo **một proxy cho mỗi GatewayClass**. Controller sinh cấu hình bootstrap cho proxy để proxy **kết nối ngược về xDS server của Envoy Gateway**. Sau đó Envoy Gateway tiếp tục đẩy cấu hình routing tới proxy qua xDS.
- Controller cũng xử lý **phần mạng AWS** quanh proxy: phát hiện hoặc dùng subnet của bạn, tạo và duy trì security group, mở các rule trong security group của node mà backend cần. Nó publish địa chỉ của proxy lên **status của Gateway**. Khi bạn xóa Gateway, controller **xóa proxy và các security group nó đã tạo**.

![Envoy Gateway trên ELB for Envoy](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/images/eks_white_v2.png)

*Sơ đồ:* Trong Amazon EKS, bạn apply các resource Gateway API (Gateway, HTTPRoute) bằng `kubectl`. Pod Envoy Gateway chạy Envoy Gateway làm xDS server, cùng với remote infrastructure provider. Remote infrastructure provider gọi API `CreateProxy` của ELB for Envoy, tạo proxy trên 3 AZ trong account dịch vụ ELB for Envoy. Proxy nhận cấu hình routing từ Envoy Gateway qua xDS. Client gửi traffic tới proxy, proxy chuyển tiếp tới các pod trong cluster.

## Resource ELBProxyConfiguration

- Bạn **"opt-in"** một Gateway bằng một custom resource duy nhất: **`ELBProxyConfiguration`**. Đây là một **Gateway API policy**, gắn vào Gateway hoặc GatewayClass qua `targetRefs`.
- Resource chứa các cài đặt AWS cho proxy: IAM role của proxy (`roleArn`), địa chỉ IPv4/IPv6, subnet, security group, tag và proxy attribute.
- Controller **không động tới** các Gateway **không có** `ELBProxyConfiguration`.

## Yêu cầu tóm tắt

- **Amazon EKS**, với phiên bản Kubernetes mà bản Envoy Gateway của bạn hỗ trợ.
- **Envoy Gateway**, cấu hình làm remote infrastructure provider, với **leader election của chính nó bị tắt**.
- **Pod IP định tuyến được trong VPC**, ví dụ dùng Amazon VPC CNI.

> **Lưu ý:** Tích hợp này đang ở **giai đoạn phát triển sớm**. API version là **`v1alpha1`**.

## Khác biệt chính

Vì proxy chạy trên ELB for Envoy thay vì trong cluster, có vài điểm khác so với Envoy trong cluster:
- ELB for Envoy chạy và co giãn proxy → các cài đặt **replica và autoscaling của Kubernetes không áp dụng**.
- **Access log** phải dùng **network sink** (OpenTelemetry hoặc ALS), **không** dùng file sink.
- **Không hỗ trợ global rate limiting** → dùng **local rate limiting**.

## Vận hành

- `ELBProxyConfiguration` báo cáo nó đã gắn vào target hay chưa. Vấn đề hiển thị dưới dạng **Warning event trên Gateway**, ví dụ cấu hình bị API từ chối, hoặc thay đổi địa chỉ IP đòi hỏi tạo lại proxy.
- CRD **kiểm tra cài đặt ngay từ đầu** và từ chối những gì ELB for Envoy API sẽ từ chối — ví dụ tổ hợp IPv4/IPv6 không hợp lệ, chỉ có một subnet, hoặc đổi proxy role sau khi tạo. Bạn phát hiện lỗi **ngay lúc `kubectl apply`** thay vì vài phút sau.
- Có thể gắn `ELBProxyConfiguration` vào **một Gateway** hoặc **cả một GatewayClass**. Trong chế độ merged-gateways, mọi Gateway trong một class **dùng chung một proxy**.
