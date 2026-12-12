# Mô hình trách nhiệm chung

> Nguồn: [Shared responsibility model](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/security-shared-responsibility.html)

Bảo mật trên cloud là ưu tiên cao nhất tại AWS. Là khách hàng AWS, bạn được hưởng lợi từ data center và kiến trúc mạng được xây dựng để đáp ứng yêu cầu của những tổ chức khắt khe nhất về bảo mật.

Bảo mật là **trách nhiệm chung giữa AWS và bạn**. [Mô hình trách nhiệm chung](https://aws.amazon.com/compliance/shared-responsibility-model/) mô tả điều này là bảo mật *của* cloud và bảo mật *trong* cloud:

- **Bảo mật của cloud (Security of the cloud):** AWS chịu trách nhiệm bảo vệ hạ tầng chạy các dịch vụ AWS, đồng thời cung cấp các dịch vụ bạn có thể dùng an toàn. Bên kiểm toán độc lập thường xuyên kiểm tra và xác minh hiệu quả bảo mật trong các [AWS Compliance Programs](https://aws.amazon.com/compliance/programs/). Các chương trình tuân thủ áp dụng cho ELB for Envoy: xem [AWS Services in Scope by Compliance Program](https://aws.amazon.com/compliance/services-in-scope/).
- **Bảo mật trong cloud (Security in the cloud):** trách nhiệm của bạn phụ thuộc dịch vụ AWS bạn dùng, cùng các yếu tố khác như mức độ nhạy cảm của dữ liệu, yêu cầu của công ty, và luật/quy định áp dụng.

Tài liệu này giúp bạn áp dụng mô hình trách nhiệm chung khi dùng ELB for Envoy: cách cấu hình ELB for Envoy để đạt mục tiêu bảo mật và tuân thủ, và cách dùng các dịch vụ AWS khác để giám sát và bảo vệ tài nguyên ELB for Envoy.
