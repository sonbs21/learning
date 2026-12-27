# Route server peer logging

> Nguồn: **Amazon VPC User Guide — Route server peer logging**
> <https://docs.aws.amazon.com/vpc/latest/userguide/route-server-peer-logging.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giá](#1-giá)
2. [Định dạng log ví dụ](#2-định-dạng-log-ví-dụ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng VPC Route Server peer logging khi bạn cần:

- Giám sát tình trạng của BGP session và BFD session
- Xử lý sự cố kết nối
- Xem lại các thay đổi session trong quá khứ
- Theo dõi trạng thái mạng

---

<a id="pricing"></a>

## 1. Giá

**📘 Theo docs AWS**

- **CloudWatch**: Phí nhập (ingestion) và lưu trữ dữ liệu cho vended log được áp dụng khi bạn publish route server peer log tới CloudWatch Logs.
- **S3**: Phí nhập và lưu trữ dữ liệu cho vended log được áp dụng khi bạn publish route server peer log tới Amazon S3.
- **Data Firehose**: Áp dụng phí nhập và phân phối tiêu chuẩn.

Vended log là log từ các dịch vụ AWS cụ thể, có giá theo bậc khối lượng và được phân phối tới CloudWatch Logs, Amazon S3 hoặc Amazon Data Firehose. Để biết thêm thông tin, mở [Amazon CloudWatch Pricing](https://aws.amazon.com/cloudwatch/pricing/), chọn **Logs** và tìm **Vended Logs**.

---

<a id="example-log-format"></a>

## 2. Định dạng log ví dụ

**📘 Theo docs AWS**

```
{
    "resource_arn": "arn:aws:ec2:us-east-1:111122223333:route-server-peer/rsp-1234567890abcdef0",
    "event_timestamp": 1746643505367,
    "type": "RouteStatus",
    "status": "ADVERTISED",
    "message": {
        "prefix": "10.24.34.0/32",
        "asPath": "65000",
        "med": 100,
        "nextHopIp": "10.24.34.1"
    }
}

{
    "resource_arn": "arn:aws:ec2:us-east-1:111122223333:route-server-peer/rsp-1234567890abcdef0",
    "event_timestamp": 1746643490000,
    "type": "BGPStatus",
    "status": "UP",
    "message": null
}
```

Trong đó:

- `resource_arn` là ARN của route server peer.
- `event_timestamp` là timestamp của sự kiện.
- `type` là loại sự kiện log được tạo ra (`RouteStatus`, `BGPStatus`, `BFDStatus`).
- Trường `status` là cập nhật trạng thái.
  - Với thông điệp loại `RouteStatus`
    - `ADVERTISED` (route được peer quảng bá)
    - `UPDATED` (route đang có được peer cập nhật)
    - `WITHDRAWN` (route bị peer rút lại)
  - Với các cập nhật `BFDStatus` và `BGPStatus`
    - `UP`, `DOWN`.
- Trường `message` hiện chỉ dùng cho các thuộc tính route của loại thông điệp RouteStatus, nhưng có thể được điền thông tin liên quan cho bất kỳ loại nào.

**AWS Management Console**

Để tạo route server peer log:

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, ở mục **Virtual private cloud**, chọn **Route servers**.
1. Trên trang **Route servers**, chọn **Route server peers**.
1. Chọn tab **Log delivery**.
1. Chọn **Add log delivery**.
1. Chọn một đích và cấu hình các thiết lập:
   - Amazon CloudWatch Logs
     - **Log type**: Loại log cần phân phối. Loại log duy nhất được hỗ trợ là `EVENT_LOGS`.
     - **Destination log group**: CloudWatch log group sẽ nhận log. Bạn có thể chọn một log group đang có hoặc tạo mới (ví dụ: /aws/vpc/route-server-peers).
     - **Field selection**: Các trường dữ liệu đưa vào log.
     - **Output format**: Cách định dạng log:
       - JSON: Định dạng có cấu trúc để máy tính xử lý
       - Text: Định dạng văn bản thuần
     - **Field delimiter**: Khi dùng định dạng Text, đây là ký tự phân tách các trường (ví dụ: dấu phẩy, tab, dấu cách).
   - Amazon S3
     - Cross account - Gửi log tới tài khoản AWS khác
       - **Log type**: Loại log cần phân phối. Loại log duy nhất được hỗ trợ là `EVENT_LOGS`.
       - **Delivery destination ARN**: Amazon Resource Name của S3 bucket ở tài khoản AWS khác sẽ nhận log.
       - **Field selection**: Các trường dữ liệu đưa vào log.
       - **Suffix**: Phần đuôi thêm vào tên file log (ví dụ: .log, .txt).
       - **Hive-compatible**: Khi bật, tổ chức log theo cấu trúc thư mục dùng được với các công cụ dựa trên Hive, để tìm kiếm dễ hơn bằng các dịch vụ như Amazon Athena.
       - **Field delimiter**: Khi dùng định dạng Text, đây là ký tự phân tách các trường.
     - In current account
       - **Log type**: Loại log cần phân phối. Loại log duy nhất được hỗ trợ là `EVENT_LOGS`.
       - **Destination S3 bucket**: S3 bucket trong tài khoản của bạn sẽ nhận log. Bạn có thể chỉ định đường dẫn thư mục con.
       - **Field selection**: Các trường dữ liệu đưa vào log.
       - **Suffix**: Phần đuôi thêm vào tên file log (ví dụ: .log, .txt).
       - **Hive-compatible**: Khi bật, tổ chức log theo cấu trúc thư mục dùng được với các công cụ dựa trên Hive, để tìm kiếm dễ hơn.
       - **Field delimiter**: Khi dùng định dạng Text, đây là ký tự phân tách các trường.
   - Amazon Data Firehose
     - Cross account
       - **Log type**: Loại log cần phân phối. Loại log duy nhất được hỗ trợ là `EVENT_LOGS`.
       - **Delivery destination ARN**: Amazon Resource Name của Firehose delivery stream ở tài khoản AWS khác.
       - **Field selection**: Các trường dữ liệu đưa vào log.
       - **Field delimiter**: Khi dùng định dạng Text, đây là ký tự phân tách các trường.
     - In current account
       - **Log type**: Loại log cần phân phối. Loại log duy nhất được hỗ trợ là `EVENT_LOGS`.
       - **Delivery destination stream**: Firehose delivery stream trong tài khoản của bạn sẽ nhận log. Stream phải dùng loại source "Direct Put".
       - **Field selection**: Các trường dữ liệu đưa vào log.
       - **Output format**: Cách định dạng log:
         - JSON: Định dạng có cấu trúc để máy tính xử lý
         - Text: Định dạng văn bản thuần
       - **Field delimiter**: Khi dùng định dạng Text, đây là ký tự phân tách các trường.

**Dòng lệnh**

Các lệnh trong phần này link tới *AWS CLI Command Reference*. Tài liệu đó mô tả chi tiết các tùy chọn bạn có thể dùng khi chạy lệnh.

Để tạo route server peer log:

1. Dùng lệnh [put-delivery-source](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/logs/put-delivery-source.html).
   - Request ví dụ

     ```
     aws logs put-delivery-source --name "source-rsp-1234567890abcdef0" --resource-arn "arn:aws:ec2:us-east-1:111122223333:route-server-peer/rsp-1234567890abcdef0" --log-type "EVENT_LOGS"
     ```

   - Response ví dụ

     ```
     {
          "deliverySource": {
             "name": "source-rsp-1234567890abcdef0",
             "arn": "arn:aws:logs:us-east-1:111122223333:delivery-source:source-rsp-1234567890abcdef0",
             "resourceArns": [
                 "arn:aws:ec2:us-east-1:111122223333:route-server-peer/rsp-1234567890abcdef0"
             ],
             "service": "ec2",
             "logType": "EVENT_LOGS"
         }
     }
     ```

1. Dùng lệnh [put-delivery-destination](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/logs/put-delivery-destination.html).
   - Ví dụ AWS CLI sau tạo một route server log. Log được phân phối tới log group chỉ định.
   - Request ví dụ

     ```
     aws logs put-delivery-destination --name "destination-rsp-abcdef01234567890" --destination-resource-arn "arn:aws:logs:us-east-1:111122223333:log-group:/aws/vendedlogs/ec2/route-server-peer/EVENT_LOGS/rsp-abcdef01234567890"
     ```

   - Response ví dụ

     ```
     {
          "deliveryDestination": {
             "name": "destination-rsp-abcdef01234567890",
             "arn": "arn:aws:logs:us-east-1:111122223333:delivery-destination:destination-rsp-abcdef01234567890",
             "deliveryDestinationType": "CWL",
             "deliveryDestinationConfiguration": {
                 "destinationResourceArn": "arn:aws:logs:us-east-1:111122223333:log-group:/aws/vendedlogs/ec2/route-server-peer/EVENT_LOGS/rsp-abcdef01234567890"
             }
         }
     }
     ```

1. Dùng lệnh [create-delivery](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/logs/create-delivery.html).
   - Request ví dụ

     ```
     aws logs create-delivery --delivery-source-name "source-rsp-1234567890abcdef0" --delivery-destination-arn "arn:aws:logs:us-east-1:111122223333:delivery-destination:destination-rsp-abcdef01234567890"
     ```

   - Response ví dụ

     ```
     {
          "delivery": {
             "id": "1234567890abcdef0",
             "arn": "arn:aws:logs:us-east-1:111122223333:delivery:1234567890abcdef0",
             "deliverySourceName": "source-rsp-1234567890abcdef0",
             "deliveryDestinationArn": "arn:aws:logs:us-east-1:111122223333:delivery-destination:destination-rsp-abcdef01234567890",
             "deliveryDestinationType": "CWL",
             "recordFields": [
                 "resource_arn",
                 "event_timestamp",
                 "type",
                 "status",
                 "message"
             ]
         }
     }
     ```
