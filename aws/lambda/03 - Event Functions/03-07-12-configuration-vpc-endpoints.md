# Connecting inbound interface VPC endpoints for Lambda

> Nguồn: **AWS Lambda Developer Guide — Connecting inbound interface VPC endpoints for Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-vpc-endpoints.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Những điều cần cân nhắc với Lambda interface endpoint](#1-những-điều-cần-cân-nhắc-với-lambda-interface-endpoint)
2. [Tạo interface endpoint cho Lambda](#2-tạo-interface-endpoint-cho-lambda)
3. [Tạo interface endpoint policy cho Lambda](#3-tạo-interface-endpoint-policy-cho-lambda)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Nếu bạn dùng Amazon Virtual Private Cloud (Amazon VPC) để đặt các tài nguyên AWS, bạn có thể thiết lập kết nối giữa VPC và Lambda. Bạn có thể dùng kết nối này để gọi Lambda function mà không đi qua internet công cộng.

Để thiết lập kết nối riêng tư giữa VPC và Lambda, tạo một [interface VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/vpce-interface.html). Interface endpoint chạy trên nền [AWS PrivateLink](https://aws.amazon.com/privatelink). Với AWS PrivateLink, bạn có thể truy cập riêng tư các Lambda API mà không cần internet gateway, thiết bị NAT, kết nối VPN hay kết nối AWS Direct Connect. Các instance trong VPC không cần địa chỉ IP công khai để giao tiếp với Lambda API. Traffic giữa VPC và Lambda không rời khỏi mạng AWS.

Mỗi interface endpoint được đại diện bởi một hoặc nhiều [elastic network interface](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-eni.html) trong các subnet của bạn. Network interface cung cấp một địa chỉ IP riêng làm điểm vào cho traffic tới Lambda.

**💡 Giải thích thêm**

Trang này nói về chiều **đi vào**: tài nguyên trong VPC gọi Lambda. Endpoint không phải thứ giúp code function truy cập tài nguyên trong VPC.

## 1. Những điều cần cân nhắc với Lambda interface endpoint

**📘 Theo docs AWS**

Trước khi thiết lập interface endpoint cho Lambda, hãy xem [Interface endpoint properties and limitations](https://docs.aws.amazon.com/vpc/latest/privatelink/vpce-interface.html#vpce-interface-limitations) trong *Amazon VPC User Guide*.

Bạn có thể gọi mọi thao tác Lambda API từ VPC. Ví dụ, bạn có thể gọi Lambda function bằng cách gọi API `Invoke` từ bên trong VPC. Để xem danh sách đầy đủ các Lambda API, xem [Actions](<https://docs.aws.amazon.com/lambda/latest/dg/API_Operations.html>) trong Lambda API reference.

`use1-az3` là một Region có dung lượng hạn chế cho Lambda VPC function. Bạn không nên dùng subnet trong availability zone này với Lambda function, vì có thể làm giảm khả năng dự phòng giữa các zone khi có sự cố.

### 1.1 Keep-alive cho kết nối lâu dài

Lambda dọn các kết nối nhàn rỗi theo thời gian, nên bạn phải dùng chỉ thị keep-alive để duy trì kết nối lâu dài. Cố dùng lại một kết nối nhàn rỗi khi gọi function sẽ gây lỗi kết nối. Để duy trì kết nối lâu dài, dùng chỉ thị keep-alive ứng với runtime của bạn. Để xem ví dụ, xem [Reusing Connections with Keep-Alive in Node.js](https://docs.aws.amazon.com/sdk-for-javascript/v3/developer-guide/node-reusing-connections.html) trong *AWS SDK for JavaScript Developer Guide*.

### 1.2 Cân nhắc về chi phí

Không có thêm chi phí khi truy cập Lambda function qua interface endpoint. Để biết thêm về giá Lambda, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

Giá tiêu chuẩn của AWS PrivateLink áp dụng cho interface endpoint của Lambda. Tài khoản AWS của bạn bị tính phí cho mỗi giờ một interface endpoint được provision ở từng Availability Zone, và cho dữ liệu được xử lý qua interface endpoint. Để biết thêm về giá interface endpoint, xem [AWS PrivateLink pricing](https://aws.amazon.com/privatelink/pricing/).

### 1.3 Cân nhắc về VPC peering

Bạn có thể kết nối các VPC khác với VPC có interface endpoint bằng [VPC peering](https://docs.aws.amazon.com/vpc/latest/peering/what-is-vpc-peering.html). VPC peering là một kết nối mạng giữa hai VPC. Bạn có thể thiết lập VPC peering connection giữa hai VPC của riêng bạn, hoặc với một VPC ở tài khoản AWS khác. Các VPC cũng có thể ở hai AWS Region khác nhau.

Traffic giữa các VPC đã peer ở lại trong mạng AWS và không đi qua internet công cộng. Khi các VPC đã peer, các tài nguyên như Amazon Elastic Compute Cloud (Amazon EC2) instance, Amazon Relational Database Service (Amazon RDS) instance, hoặc Lambda function có bật VPC ở cả hai VPC đều truy cập được Lambda API qua interface endpoint tạo ở một trong các VPC.

## 2. Tạo interface endpoint cho Lambda

**📘 Theo docs AWS**

Bạn có thể tạo interface endpoint cho Lambda bằng Amazon VPC console hoặc AWS Command Line Interface (AWS CLI). Xem thêm [Creating an interface endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/vpce-interface.html#create-interface-endpoint) trong *Amazon VPC User Guide*.

**Để tạo interface endpoint cho Lambda (console)**

1. Mở [trang Endpoints](https://console.aws.amazon.com/vpc/home?#Endpoints) của Amazon VPC console.
2. Chọn **Create Endpoint**.
3. Ở **Service category**, xác minh **AWS services** được chọn.
4. Ở **Service Name**, chọn **com.amazonaws.*region*.lambda**. Xác minh **Type** là **Interface**.
5. Chọn một VPC và các subnet.
6. Để bật private DNS cho interface endpoint, chọn check box **Enable DNS Name**. Chúng tôi khuyến nghị bật private DNS name cho các VPC endpoint của dịch vụ AWS. Việc này đảm bảo các request dùng public service endpoint, như request gửi qua AWS SDK, được phân giải tới VPC endpoint của bạn.
7. Ở **Security group**, chọn một hoặc nhiều security group.
8. Chọn **Create endpoint**.

Để dùng tùy chọn private DNS, bạn phải đặt các thuộc tính `enableDnsHostnames` và `enableDnsSupport` của VPC. Xem thêm [Viewing and updating DNS support for your VPC](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-dns.html#vpc-dns-updating) trong *Amazon VPC User Guide*. Nếu bạn bật private DNS cho interface endpoint, bạn có thể gửi API request tới Lambda bằng DNS name mặc định của nó cho Region, ví dụ `lambda.us-east-1.amazonaws.com`. Để xem thêm các service endpoint, xem [Service endpoints and quotas](https://docs.aws.amazon.com/general/latest/gr/aws-service-information.html) trong *AWS General Reference*.

Xem thêm [Accessing a service through an interface endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/vpce-interface.html#access-service-though-endpoint) trong *Amazon VPC User Guide*.

Để biết thông tin về cách tạo và cấu hình endpoint bằng CloudFormation, xem resource [AWS::EC2::VPCEndpoint](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-vpcendpoint.html) trong *AWS CloudFormation User Guide*.

**Để tạo interface endpoint cho Lambda (AWS CLI)**

Dùng lệnh [create-vpc-endpoint](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/create-vpc-endpoint.html) và chỉ định VPC ID, loại VPC endpoint (interface), service name, các subnet dùng endpoint, và các security group gắn với network interface của endpoint. Ví dụ:

```
aws ec2 create-vpc-endpoint 
  --vpc-id vpc-ec43eb89
  --vpc-endpoint-type Interface
  --service-name com.amazonaws.us-east-1.lambda
  --subnet-id subnet-abababab
  --security-group-id sg-1a2b3c4d
```

**💡 Giải thích thêm**

Lệnh trên chép nguyên từ docs gốc và thiếu dấu `\` ở cuối các dòng. Thêm `\` vào cuối mỗi dòng (trừ dòng cuối) trước khi chạy.

## 3. Tạo interface endpoint policy cho Lambda

**📘 Theo docs AWS**

Để kiểm soát ai được dùng interface endpoint và user được truy cập Lambda function nào, bạn có thể gắn một endpoint policy vào endpoint. Policy chỉ định các thông tin sau:

- Principal được thực hiện action.
- Các action mà principal được thực hiện.
- Các tài nguyên mà principal được thực hiện action trên đó.

Xem thêm [Controlling access to services with VPC endpoints](https://docs.aws.amazon.com/vpc/latest/privatelink/vpc-endpoints-access.html) trong *Amazon VPC User Guide*.

**Ví dụ: Interface endpoint policy cho các action của Lambda**

Sau đây là một ví dụ endpoint policy cho Lambda. Khi được gắn vào endpoint, policy này cho phép user `MyUser` gọi function `my-function`.

> **Lưu ý**
>
> Bạn cần đưa cả function ARN qualified và unqualified vào resource.

```
{
   "Statement":[
      {
         "Principal":
         { 
             "AWS": "arn:aws:iam::111122223333:user/MyUser" 
         },
         "Effect":"Allow",
         "Action":[
            "lambda:InvokeFunction"
         ],
         "Resource": [
               "arn:aws:lambda:us-east-2:123456789012:function:my-function",
               "arn:aws:lambda:us-east-2:123456789012:function:my-function:*"
            ]
      }
   ]
}
```

Để cho function truy cập tài nguyên trong VPC thuộc tài khoản AWS khác, xem [Giving Lambda Event Functions access to a resource in an Amazon VPC in another account](03-07-10-configuration-vpc-cross-account.md).
