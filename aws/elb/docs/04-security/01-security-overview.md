# Bảo mật trong Elastic Load Balancing

> Nguồn: [Security in Elastic Load Balancing](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/security.html)

Bảo mật trên cloud là ưu tiên cao nhất tại AWS. Là khách hàng AWS, bạn được hưởng lợi từ data center và kiến trúc mạng được xây dựng để đáp ứng yêu cầu của những tổ chức khắt khe nhất về bảo mật.

Bảo mật là **trách nhiệm chung giữa AWS và bạn** — xem [shared responsibility model](https://aws.amazon.com/compliance/shared-responsibility-model/):

- **Bảo mật *của* cloud (Security of the cloud):** AWS chịu trách nhiệm bảo vệ hạ tầng chạy các dịch vụ AWS. Bên kiểm toán độc lập thường xuyên kiểm tra, xác minh hiệu quả bảo mật trong các [AWS Compliance Programs](https://aws.amazon.com/compliance/programs/). Danh sách chương trình tuân thủ áp dụng cho ELB: [AWS Services in Scope by Compliance Program](https://aws.amazon.com/compliance/services-in-scope/).
- **Bảo mật *trong* cloud (Security in the cloud):** trách nhiệm của bạn tùy thuộc dịch vụ AWS bạn dùng, cùng với mức độ nhạy cảm của dữ liệu, yêu cầu của công ty và luật/quy định áp dụng.

Tài liệu này giúp bạn hiểu cách áp dụng mô hình trách nhiệm chung khi dùng ELB, cách cấu hình ELB đáp ứng mục tiêu bảo mật và tuân thủ, và cách dùng các dịch vụ AWS khác để giám sát và bảo vệ tài nguyên ELB.

**Với Gateway Load Balancer:**
- Bạn chịu trách nhiệm **chọn và thẩm định phần mềm** từ các nhà cung cấp appliance.
- Bạn phải tin tưởng phần mềm appliance để kiểm tra hoặc sửa đổi traffic từ load balancer — load balancer này hoạt động ở **tầng 3 (network layer) của mô hình OSI**.
- Các nhà cung cấp có tên trong [Elastic Load Balancing Partners](https://aws.amazon.com/elasticloadbalancing/partners/) đã tích hợp và thẩm định phần mềm với AWS, nên có thể tin tưởng hơn — nhưng **AWS không đảm bảo** tính bảo mật hay độ tin cậy của phần mềm từ các nhà cung cấp này.
- Xem [User Guide for Gateway Load Balancers](https://docs.aws.amazon.com/elasticloadbalancing/latest/gateway/).

## Nội dung

- [Bảo vệ dữ liệu](02-data-protection.md)
- [Quản lý danh tính và truy cập (IAM)](03-identity-and-access-management.md)
  - [ELB hoạt động với IAM như thế nào](04-how-elb-works-with-iam.md)
  - [Quyền API để tag tài nguyên khi tạo](05-tagging-resources-during-creation.md)
  - [Service-linked role](06-service-linked-role.md)
  - [AWS managed policy](07-aws-managed-policies.md)
- [Xác thực tuân thủ](08-compliance-validation.md)
- [Khả năng phục hồi](09-resilience.md)
- [Bảo mật hạ tầng](10-infrastructure-security.md)
- [AWS PrivateLink](11-aws-privatelink.md)
