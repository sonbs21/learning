# Networking for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Networking for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-networking.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các lựa chọn kết nối](#1-các-lựa-chọn-kết-nối)
2. [Public subnet với internet gateway](#2-public-subnet-với-internet-gateway)
   - [2.1. IPv4 với internet gateway](#21-ipv4-với-internet-gateway)
   - [2.2. IPv6 với internet gateway](#22-ipv6-với-internet-gateway)
   - [2.3. IPv6 với egress-only internet gateway](#23-ipv6-với-egress-only-internet-gateway)
3. [VPC endpoint](#3-vpc-endpoint)
4. [Private subnet với NAT gateway](#4-private-subnet-với-nat-gateway)
5. [Chọn một lựa chọn kết nối](#5-chọn-một-lựa-chọn-kết-nối)
6. [Bước tiếp theo](#6-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi chạy các function Lambda Managed Instances, bạn cần cấu hình kết nối mạng để cho phép các Lambda Event Function truy cập resource ngoài VPC. Điều này gồm các AWS service như Amazon S3 và DynamoDB. Kết nối cũng cần cho việc truyền dữ liệu telemetry tới CloudWatch Logs và X-Ray.

**💡 Giải thích thêm**

Đây là khác biệt dễ vấp nhất so với Lambda (default): function chạy trên instance trong VPC của **bạn**, nên không có đường ra mạng thì ngay cả log cũng không gửi được.

## 1. Các lựa chọn kết nối

**📘 Theo docs AWS**

Có ba cách chính để cấu hình kết nối VPC, mỗi cách đánh đổi khác nhau về chi phí, bảo mật và độ phức tạp.

## 2. Public subnet với internet gateway

**📘 Theo docs AWS**

Lựa chọn này dùng một public subnet có truy cập internet trực tiếp qua internet gateway. Bạn có thể chọn giữa cấu hình IPv4 và IPv6.

### 2.1. IPv4 với internet gateway

**📘 Theo docs AWS**

**Để cấu hình kết nối IPv4 với internet gateway, làm theo:**

1. Tạo hoặc dùng một public subnet có sẵn với một IPv4 CIDR block.
2. Gắn một internet gateway vào VPC của bạn.
3. Cập nhật route table để định tuyến traffic `0.0.0.0/0` tới internet gateway.
4. Đảm bảo các resource được gán địa chỉ IPv4 public hoặc Elastic IP address.
5. Cấu hình security group để cho phép traffic đi ra trên các port cần thiết.

Cấu hình này cung cấp kết nối hai chiều, cho phép cả kết nối đi ra từ function của bạn và kết nối đi vào từ internet.

### 2.2. IPv6 với internet gateway

**📘 Theo docs AWS**

**Để cấu hình kết nối IPv6 với internet gateway, làm theo:**

1. Bật IPv6 trên VPC của bạn.
2. Tạo hoặc dùng một public subnet có sẵn đã được gán một IPv6 CIDR block.
3. Gắn một internet gateway vào VPC của bạn (cùng một internet gateway có thể xử lý cả IPv4 và IPv6).
4. Cập nhật route table để định tuyến traffic `::/0` tới internet gateway.
5. Xác minh các AWS service bạn cần truy cập có hỗ trợ IPv6 trong Region của bạn.
6. Cấu hình security group để cho phép traffic đi ra trên các port cần thiết.

Cấu hình này cung cấp kết nối hai chiều bằng địa chỉ IPv6.

### 2.3. IPv6 với egress-only internet gateway

**📘 Theo docs AWS**

**Để cấu hình kết nối IPv6 với egress-only internet gateway, làm theo:**

1. Bật IPv6 trên VPC của bạn.
2. Tạo hoặc dùng một public subnet có sẵn đã được gán một IPv6 CIDR block.
3. Gắn một egress-only internet gateway vào VPC của bạn.
4. Cập nhật route table để định tuyến traffic `::/0` tới egress-only internet gateway.
5. Xác minh các AWS service bạn cần truy cập có hỗ trợ IPv6 trong Region của bạn.
6. Cấu hình security group để cho phép traffic đi ra trên các port cần thiết.

Cấu hình này cung cấp kết nối chỉ đi ra, ngăn các kết nối đi vào từ internet trong khi vẫn cho phép function của bạn khởi tạo các kết nối đi ra.

## 3. VPC endpoint

**📘 Theo docs AWS**

VPC endpoint cho phép bạn kết nối riêng tư VPC của mình tới các AWS service được hỗ trợ mà không cần internet gateway, thiết bị NAT, kết nối VPN hoặc kết nối AWS Direct Connect. Traffic giữa VPC của bạn và AWS service không rời khỏi mạng của Amazon.

**Để cấu hình VPC endpoint, làm theo:**

1. Mở Amazon VPC console tại [console.aws.amazon.com/vpc/](http://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Endpoints**.
3. Chọn **Create endpoint**.
4. Ở **Service category**, chọn **AWS services**.
5. Ở **Service name**, chọn service endpoint bạn cần (ví dụ, `com.amazonaws.region.s3` cho Amazon S3).
6. Ở **VPC**, chọn VPC của bạn.
7. Ở **Subnets**, chọn các subnet nơi bạn muốn tạo network interface của endpoint. Để có tính sẵn sàng cao, chọn subnet ở nhiều Availability Zone.
8. Ở **Security groups**, chọn các security group để gắn với network interface của endpoint. Các security group phải cho phép traffic đi vào từ security group của function trên các port cần thiết.
9. Chọn **Create endpoint**.

Lặp lại các bước này cho từng AWS service mà function của bạn cần truy cập.

**💡 Giải thích thêm**

- Các bước trên áp dụng cho endpoint loại **Interface**. Riêng S3 và DynamoDB còn có loại **Gateway**: gắn vào route table thay vì subnet và security group, và không tính thêm phí. Nên ưu tiên loại Gateway cho hai service này.
- Nếu không có đường ra internet, nhớ tạo endpoint cho CloudWatch Logs (`com.amazonaws.region.logs`), và cho X-Ray nếu dùng tracing.

## 4. Private subnet với NAT gateway

**📘 Theo docs AWS**

Lựa chọn này dùng một NAT gateway để cung cấp truy cập internet cho các resource trong private subnet trong khi vẫn giữ chúng riêng tư.

**Để cấu hình một private subnet với NAT gateway, làm theo:**

1. Tạo một public subnet (nếu chưa có) với một CIDR block.
2. Gắn một internet gateway vào VPC của bạn.
3. Tạo một NAT gateway trong public subnet và gán một Elastic IP address.
4. Cập nhật route table của public subnet để thêm một route: `0.0.0.0/0` → internet gateway.
5. Tạo hoặc dùng một private subnet có sẵn với một CIDR block.
6. Cập nhật route table của private subnet để thêm một route: `0.0.0.0/0` → NAT gateway.
7. Cấu hình security group để cho phép traffic đi ra trên các port cần thiết.

Để có tính sẵn sàng cao, deploy một NAT gateway ở mỗi Availability Zone và cấu hình route table theo từng Availability Zone để dùng NAT gateway tại chỗ. Việc này tránh phí truyền dữ liệu giữa các AZ và cải thiện khả năng chống chịu.

**💡 Giải thích thêm**

Đường đi của một request ra ngoài: instance trong private subnet → NAT gateway trong public subnet → internet gateway → internet. Capacity provider phải trỏ tới **private** subnet, không phải public subnet.

## 5. Chọn một lựa chọn kết nối

**📘 Theo docs AWS**

Hãy cân nhắc các yếu tố sau khi chọn một lựa chọn kết nối:

**Public subnet với internet gateway**

- Cấu hình đơn giản nhất với chi phí thấp nhất
- Phù hợp cho môi trường phát triển và test
- Resource có thể nhận kết nối đi vào từ internet (cần cân nhắc về bảo mật)
- Hỗ trợ cả IPv4 và IPv6

**VPC endpoint**

- Bảo mật cao nhất, traffic nằm trong mạng AWS
- Độ trễ thấp hơn so với định tuyến qua internet
- Được khuyến nghị cho môi trường production có yêu cầu bảo mật nghiêm ngặt
- Chi phí cao hơn, tính theo endpoint, theo Availability Zone và theo GB được xử lý
- Cần một endpoint ở mỗi Availability Zone để có tính sẵn sàng cao

**Private subnet với NAT gateway**

- Resource vẫn riêng tư, không có truy cập đi vào từ internet
- Kiến trúc tiêu chuẩn của doanh nghiệp
- Hỗ trợ mọi traffic internet IPv4
- Chi phí trung bình với phí NAT gateway theo giờ và phí xử lý dữ liệu
- Chỉ hỗ trợ IPv4

**💡 Giải thích thêm**

| Tình huống | Nên chọn |
| --- | --- |
| Học, thử nghiệm | Public subnet, security group không mở port đi vào |
| Production, chỉ gọi AWS service | VPC endpoint |
| Production, cần gọi API bên ngoài AWS | Private subnet với NAT gateway |

## 6. Bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Hiểu về [bảo mật và quyền cho Lambda Managed Instances](03-15-02-04-lambda-managed-instances-security.md)
