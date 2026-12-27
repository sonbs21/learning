# Syntax for AWS IP address range JSON

> Nguồn: **Amazon VPC User Guide — Syntax for AWS IP address range JSON**
> <https://docs.aws.amazon.com/vpc/latest/userguide/aws-ip-syntax.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các dải chồng lấn](#1-các-dải-chồng-lấn)
2. [Tìm hiểu thêm](#2-tìm-hiểu-thêm)
3. [Ghi chú phát hành](#3-ghi-chú-phát-hành)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS công bố các dải địa chỉ IP hiện hành của mình ở định dạng JSON. Để lấy file JSON, xem [Download the JSON file](04-05-00-aws-ip-ranges.md#aws-ip-download). Cú pháp của file JSON như sau.

```json
{
  "syncToken": "0123456789",
  "createDate": "yyyy-mm-dd-hh-mm-ss",
  "prefixes": [
    {
      "ip_prefix": "cidr",
      "region": "region",
      "network_border_group": "network_border_group",
      "service": "subset"
    }
  ],
  "ipv6_prefixes": [
    {
      "ipv6_prefix": "cidr",
      "region": "region",
      "network_border_group": "network_border_group",
      "service": "subset"
    }
  ]
}
```

**syncToken**

Thời điểm công bố, theo định dạng Unix epoch time.

- Kiểu: String
- Ví dụ: `"syncToken": "1416435608"`

**createDate**

Ngày giờ công bố, theo định dạng UTC YY-MM-DD-hh-mm-ss.

- Kiểu: String
- Ví dụ: `"createDate": "2014-11-19-23-29-02"`

**prefixes**

Các IP prefix của các dải địa chỉ IPv4.

- Kiểu: Array

**ipv6\_prefixes**

Các IP prefix của các dải địa chỉ IPv6.

- Kiểu: Array

**ip\_prefix**

Dải địa chỉ public IPv4, theo ký pháp CIDR. Lưu ý rằng AWS có thể quảng bá một prefix bằng các dải cụ thể hơn. Ví dụ, prefix 96.127.0.0/17 trong file có thể được quảng bá thành 96.127.0.0/21, 96.127.8.0/21, 96.127.32.0/19 và 96.127.64.0/18.

- Kiểu: String
- Ví dụ: `"ip_prefix": "198.51.100.2/24"`

**ipv6\_prefix**

Dải địa chỉ public IPv6, theo ký pháp CIDR. Lưu ý rằng AWS có thể quảng bá một prefix bằng các dải cụ thể hơn.

- Kiểu: String
- Ví dụ: `"ipv6_prefix": "2001:db8:1234::/64"`

**network\_border\_group**

Tên của network border group, tức một tập duy nhất các Availability Zone hoặc Local Zone mà từ đó AWS quảng bá địa chỉ IP, hoặc `GLOBAL`. Traffic của các dịch vụ `GLOBAL` có thể được hút về hoặc xuất phát từ nhiều (có thể là tất cả) Availability Zone hoặc Local Zone mà từ đó AWS quảng bá địa chỉ IP.

- Kiểu: String
- Ví dụ: `"network_border_group": "us-west-2-lax-1"`

**region**

AWS Region hoặc `GLOBAL`. Traffic của các dịch vụ `GLOBAL` có thể được hút về hoặc xuất phát từ nhiều (có thể là tất cả) AWS Region.

- Kiểu: String
- Giá trị hợp lệ: `af-south-1` \| `ap-east-1` \| `ap-east-2` \| `ap-northeast-1` \| `ap-northeast-2` \| `ap-northeast-3` \| `ap-south-1` \| `ap-south-2` \| `ap-southeast-1` \| `ap-southeast-2` \| `ap-southeast-3` \| `ap-southeast-4` \| `ap-southeast-5` \| `ap-southeast-6` \| `ap-southeast-7` \| `ca-central-1` \| `ca-west-1` \| `cn-north-1` \| `cn-northwest-1` \| `eu-central-1` \| `eu-central-2` \| `eu-north-1` \| `eu-south-1` \| `eu-south-2` \| `eu-west-1` \| `eu-west-2` \| `eu-west-3` \| `il-central-1` \| `mx-central-1` \| `me-central-1` \| `me-south-1` \| `sa-east-1` \| `us-east-1` \| `us-east-2` \| `us-gov-east-1` \| `us-gov-west-1` \| `us-west-1` \| `us-west-2` \| `GLOBAL`
- Ví dụ: `"region": "us-east-1"`

**service**

Tập con của các dải địa chỉ IP. Các địa chỉ liệt kê cho `API_GATEWAY` chỉ dùng cho traffic đi ra (egress). Chỉ định `AMAZON` để lấy tất cả dải địa chỉ IP (nghĩa là mọi tập con khác cũng nằm trong tập `AMAZON`). Tuy nhiên, một số dải địa chỉ IP chỉ nằm trong tập `AMAZON` (nghĩa là không có trong tập con nào khác).

- Kiểu: String
- Giá trị hợp lệ: `AMAZON` \| `AMAZON_APPFLOW` \| `AMAZON_CONNECT` \| `API_GATEWAY` \| `AURORA_DSQL` \| `CHIME_MEETINGS` \| `CHIME_VOICECONNECTOR` \| `CLOUD9` \| `CLOUDFRONT` \| `CLOUDFRONT_ORIGIN_FACING` \| `CODEBUILD` \| `DYNAMODB` \| `EBS` \| `EC2` \| `EC2_INSTANCE_CONNECT` \| `GLOBALACCELERATOR` \| `IVS_LOW_LATENCY` \| `IVS_REALTIME` \| `KINESIS_VIDEO_STREAMS` \| `MEDIA_PACKAGE_V2` \| `ROUTE53` \| `ROUTE53_HEALTHCHECKS` \| `ROUTE53_HEALTHCHECKS_PUBLISHING` \| `ROUTE53_RESOLVER` \| `S3` \| `WORKSPACES_GATEWAYS`
- Ví dụ: `"service": "AMAZON"`

---

<a id="aws-ip-range-overlaps"></a>

## 1. Các dải chồng lấn

**📘 Theo docs AWS**

Các dải địa chỉ IP mà bất kỳ service code nào trả về cũng được service code `AMAZON` trả về. Ví dụ, mọi dải địa chỉ IP do service code `S3` trả về cũng được service code `AMAZON` trả về.

Khi dịch vụ A dùng tài nguyên của dịch vụ B, sẽ có những dải địa chỉ IP được cả service code của A lẫn của B trả về. Tuy nhiên, các dải này chỉ dành riêng cho dịch vụ A dùng, dịch vụ B không dùng được. Ví dụ, Amazon S3 dùng tài nguyên của Amazon EC2, nên có những dải địa chỉ IP được cả service code `S3` và `EC2` trả về. Tuy nhiên các dải này chỉ dành riêng cho Amazon S3. Vì vậy, service code `S3` trả về mọi dải địa chỉ IP dành riêng cho Amazon S3. Để xác định các dải địa chỉ IP dành riêng cho Amazon EC2, hãy tìm các dải được service code `EC2` trả về nhưng không được service code `S3` trả về.

**💡 Giải thích thêm**

- Có thể hiểu như tập hợp: `AMAZON` chứa tất cả; dải riêng của EC2 = `EC2` **trừ đi** `S3`.

---

<a id="aws-ip-learn-more"></a>

## 2. Tìm hiểu thêm

**📘 Theo docs AWS**

Phần này cung cấp link tới thông tin bổ sung cho các service code khác nhau.

- `AMAZON_APPFLOW` – [IP address ranges](https://docs.aws.amazon.com/appflow/latest/userguide/general.html)
- `AMAZON_CONNECT` – [Set up your network](https://docs.aws.amazon.com/connect/latest/adminguide/ccp-networking.html)
- `CHIME_MEETINGS` – [Configuring for media and signaling](https://docs.aws.amazon.com/chime-sdk/latest/dg/network-config.html#media-signaling)
- `CLOUDFRONT` – [Locations and IP address ranges of CloudFront edge servers](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/LocationsOfEdgeServers.html)
- `DYNAMODB` – [IP address ranges](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/AccessingDynamoDB.html#Using.IPRanges)
- `EC2` – [Public IPV4 addresses](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#concepts-public-addresses)
- `EC2_INSTANCE_CONNECT` – [EC2 Instance Connect prerequisites](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-connect-prerequisites.html#ec2-instance-connect-setup-security-group)
- `GLOBALACCELERATOR` – [Location and IP address ranges of Global Accelerator edge servers](https://docs.aws.amazon.com/global-accelerator/latest/dg/introduction-ip-ranges.html)
- `ROUTE53` – [IP address ranges of Amazon Route 53 servers](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/route-53-ip-addresses.html)
- `ROUTE53_HEALTHCHECKS` – [IP address ranges of Amazon Route 53 servers](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/route-53-ip-addresses.html)
- `ROUTE53_HEALTHCHECKS_PUBLISHING` – [IP address ranges of Amazon Route 53 servers](https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/route-53-ip-addresses.html)
- `WORKSPACES_GATEWAYS` – [PCoIP gateway servers](https://docs.aws.amazon.com/workspaces/latest/adminguide/workspaces-port-requirements.html#gateway_IP)

---

<a id="aws-ip-release-notes"></a>

## 3. Ghi chú phát hành

**📘 Theo docs AWS**

Bảng sau mô tả các cập nhật về cú pháp của `ip-ranges.json`. AWS cũng thêm các mã Region mới mỗi khi ra mắt Region.

| Mô tả | Ngày phát hành |
| --- | --- |
| Thêm service code IVS\_LOW\_LATENCY. | 29/07/2025 |
| Thêm service code AURORA\_DSQL. | 21/05/2025 |
| Thêm service code IVS\_REALTIME. | 11/06/2024 |
| Thêm service code MEDIA\_PACKAGE\_V2. | 09/05/2023 |
| Thêm service code CLOUDFRONT\_ORIGIN\_FACING. | 12/10/2021 |
| Thêm service code ROUTE53\_RESOLVER. | 24/06/2021 |
| Thêm service code EBS. | 12/05/2021 |
| Thêm service code KINESIS\_VIDEO\_STREAMS. | 19/11/2020 |
| Thêm service code CHIME\_MEETINGS và CHIME\_VOICECONNECTOR. | 19/06/2020 |
| Thêm service code AMAZON\_APPFLOW. | 09/06/2020 |
| Thêm hỗ trợ network border group. | 07/04/2020 |
| Thêm service code WORKSPACES\_GATEWAYS. | 30/03/2020 |
| Thêm service code ROUTE53\_HEALTHCHECK\_PUBLISHING. | 30/01/2020 |
| Thêm service code API\_GATEWAY. | 26/09/2019 |
| Thêm service code EC2\_INSTANCE\_CONNECT. | 26/06/2019 |
| Thêm service code DYNAMODB. | 25/04/2019 |
| Thêm service code GLOBALACCELERATOR. | 20/12/2018 |
| Thêm service code AMAZON\_CONNECT. | 20/06/2018 |
| Thêm service code CLOUD9. | 20/06/2018 |
| Thêm service code CODEBUILD. | 19/04/2018 |
| Thêm service code S3. | 28/02/2017 |
| Thêm hỗ trợ các dải địa chỉ IPv6. | 22/08/2016 |
| Phát hành lần đầu | 19/11/2014 |
