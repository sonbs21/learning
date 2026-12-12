# Dùng ELB for Envoy với Kubernetes

> Nguồn: [Use ELB for Envoy with Kubernetes](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/kubernetes.html)

Bạn có thể dùng ELB for Envoy để chạy Envoy proxy cho workload **Amazon EKS** mà **không phải vận hành Envoy trong cluster**.
- Bạn định nghĩa routing bằng các resource **Kubernetes Gateway API**, như `Gateway` và `HTTPRoute`.
- **Envoy Gateway** chạy trong cluster đóng vai trò **xDS control plane**.
- **Remote infrastructure provider** của nó gọi ELB for Envoy API để tạo proxy, còn AWS chạy proxy fleet trong account ELB for Envoy.

Nếu đã dùng Envoy Gateway, bạn **giữ nguyên** các resource Gateway API và xDS control plane — chỉ **nơi Envoy chạy** là thay đổi.

**Nội dung:**
- [Tổng quan](02-overview.md)
- [Bắt đầu](03-getting-started.md)
- [Tìm hiểu thêm](04-learn-more.md)
