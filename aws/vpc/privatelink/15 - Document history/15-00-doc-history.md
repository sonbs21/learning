# Document history for AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Document history for AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/doc-history.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bảng sau mô tả các lần phát hành của AWS PrivateLink. Cột ngày ghi theo dạng ngày/tháng/năm.

| Thay đổi | Mô tả | Ngày |
| --- | --- | --- |
| [Private DNS for service network resource associations](15-00-doc-history.md) | Sửa lại phần mô tả cách thiết lập private DNS của service network resource association phối hợp với thiết lập của service network endpoint hoặc service network VPC association, bao gồm cả resource configuration loại ARN, và ghi rõ giá trị mặc định của thiết lập này. | 26/11/2026 |
| [CloudWatch metrics for resource and service-network endpoints](15-00-doc-history.md) | Resource VPC endpoint và service-network VPC endpoint giờ publish CloudWatch metric vào namespace `AWS/VpcLattice`. | 19/11/2026 |
| [Update resource gateway DNS resolution](15-00-doc-history.md) | Giờ bạn có thể đổi thiết lập Resource Config DNS Resolution của một resource gateway sau khi tạo. | 17/11/2026 |
| [Transit gateway network function attachment support](../05%20-%20Share%20your%20services/05-02-configure-endpoint-service.md) | Endpoint service có thể cấp quyền và chấp nhận kết nối cho transit gateway network function attachment loại Gateway Load Balancer. | 17/11/2026 |
| [Endpoint updates](15-00-doc-history.md) | Giờ bạn có thể thêm subnet vào service-network VPC endpoint, và bật hoặc tắt private DNS trên resource VPC endpoint và service-network VPC endpoint. VPC Lattice cũng tái sử dụng private hosted zone hiện có cho các group resource configuration có cùng group domain. | 17/11/2026 |
| [Resource gateways in shared subnets](15-00-doc-history.md) | Tài khoản participant giờ có thể tạo resource gateway và resource configuration trong VPC subnet được share. | 10/11/2026 |
| [Access resources and service networks](../07%20-%20Access%20VPC%20resources/07-00-privatelink-access-resources.md) | AWS PrivateLink hỗ trợ truy cập tài nguyên và service network qua ranh giới VPC và tài khoản. | 01/12/2024 |
| [Cross-Region access](15-00-doc-history.md) | Service provider có thể host dịch vụ ở một Region và cung cấp nó ở một tập các AWS Region. Service consumer chọn một service Region khi tạo endpoint. | 26/11/2024 |
| [Designated IP addresses](15-00-doc-history.md) | Bạn có thể chỉ định địa chỉ IP cho endpoint network interface khi tạo hoặc sửa VPC endpoint. | 17/08/2023 |
| [IPv6 support](15-00-doc-history.md) | Bạn có thể cấu hình Gateway Load Balancer endpoint service và Gateway Load Balancer endpoint để hỗ trợ cả địa chỉ IPv4 và IPv6, hoặc chỉ địa chỉ IPv6. | 12/12/2022 |
| [Contributor Insights](../13%20-%20CloudWatch%20metrics/13-00-privatelink-cloudwatch-metrics.md#privatelink-contributor-insights) | Bạn có thể dùng các quy tắc Contributor Insights dựng sẵn để nhận diện những endpoint cụ thể đóng góp nhiều nhất vào các CloudWatch metric của AWS PrivateLink. | 18/08/2022 |
| [IPv6 support](../05%20-%20Share%20your%20services/05-00-privatelink-share-your-services.md#endpoint-service-ip-address-type) | Service provider có thể bật endpoint service của mình chấp nhận request IPv6, ngay cả khi dịch vụ backend chỉ hỗ trợ IPv4. Nếu một endpoint service chấp nhận request IPv6, service consumer có thể bật hỗ trợ IPv6 cho interface endpoint của họ để truy cập endpoint service qua IPv6. | 11/05/2022 |
| [CloudWatch metrics](../13%20-%20CloudWatch%20metrics/13-00-privatelink-cloudwatch-metrics.md) | AWS PrivateLink publish các CloudWatch metric cho interface endpoint, Gateway Load Balancer endpoint và endpoint service của bạn. | 27/01/2022 |
| [Gateway Load Balancer endpoints](../06%20-%20Access%20virtual%20appliances/06-00-vpce-gateway-load-balancer.md) | Bạn có thể tạo một Gateway Load Balancer endpoint trong VPC để định tuyến lưu lượng tới một VPC endpoint service mà bạn đã cấu hình bằng Gateway Load Balancer. | 10/11/2020 |
| [VPC endpoint policies](../12%20-%20Identity%20and%20access%20management/12-03-vpc-endpoints-access.md) | Bạn có thể gắn một IAM policy vào interface VPC endpoint của một dịch vụ AWS để kiểm soát quyền truy cập dịch vụ đó. | 23/03/2020 |
| [Condition keys for VPC endpoints and endpoint services](../12%20-%20Identity%20and%20access%20management/12-00-vpc-endpoints-iam.md) | Bạn có thể dùng các EC2 condition key để kiểm soát quyền truy cập VPC endpoint và endpoint service. | 06/03/2020 |
| [Tag VPC endpoints and endpoint services on creation](15-00-doc-history.md) | Bạn có thể thêm tag khi tạo VPC endpoint và endpoint service. | 05/02/2020 |
| [Private DNS names](15-00-doc-history.md) | Bạn có thể truy cập các dịch vụ dựa trên AWS PrivateLink từ trong VPC bằng private DNS name. | 06/01/2020 |
| [VPC endpoint services](15-00-doc-history.md) | Bạn có thể tạo endpoint service của riêng mình và cho phép các tài khoản AWS và user khác kết nối tới dịch vụ qua một interface VPC endpoint. Bạn có thể chào bán endpoint service của mình dưới dạng đăng ký trên AWS Marketplace. | 28/11/2017 |
| [Interface VPC endpoints for AWS services](15-00-doc-history.md) | Bạn có thể tạo một interface endpoint để kết nối tới các dịch vụ AWS tích hợp với AWS PrivateLink mà không cần dùng internet gateway hay thiết bị NAT. | 08/11/2017 |
| [VPC endpoints for DynamoDB](../03%20-%20Access%20AWS%20services/03-07-02-vpc-endpoints-ddb.md) | Bạn có thể tạo một gateway VPC endpoint để truy cập Amazon DynamoDB từ VPC mà không cần dùng internet gateway hay thiết bị NAT. | 16/08/2017 |
| [VPC endpoints for Amazon S3](../03%20-%20Access%20AWS%20services/03-07-01-vpc-endpoints-s3.md) | Bạn có thể tạo một gateway VPC endpoint để truy cập Amazon S3 từ VPC mà không cần dùng internet gateway hay thiết bị NAT. | 11/05/2015 |
