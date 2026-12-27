# Ghi log API call của Elastic Load Balancing bằng AWS CloudTrail

> Nguồn: [Log API calls for Elastic Load Balancing using AWS CloudTrail](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/cloudtrail-logs.html)

ELB được tích hợp với **AWS CloudTrail** — dịch vụ ghi lại các hành động của user, role hoặc dịch vụ AWS.

- CloudTrail ghi **mọi API call** tới ELB dưới dạng **event**, gồm cả call từ Console và từ code.
- Mỗi event cho biết request gì, **IP nguồn**, **thời gian**, và các chi tiết khác.

Thông tin danh tính (identity) cho biết request được thực hiện:
- Bằng thông tin đăng nhập **root user** hoặc **user**.
- Thay cho một user của **IAM Identity Center**.
- Bằng **thông tin đăng nhập tạm thời** của role hoặc federated user.
- Bởi **dịch vụ AWS khác**.

CloudTrail được **bật sẵn** khi tạo account. **Event history** cung cấp bản ghi **xem được, tìm kiếm được, tải về được và bất biến** của **management event trong 90 ngày gần nhất** ở một Region. **Xem Event history miễn phí.** Xem [Working with CloudTrail Event history](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/view-cloudtrail-events.html).

Để lưu bản ghi liên tục **quá 90 ngày**, tạo **trail** hoặc **CloudTrail Lake event data store**.

### CloudTrail trail

- **Trail** gửi log file tới một **S3 bucket**.
- Trail tạo bằng **Console** luôn là **multi-Region**. Có thể tạo trail **single-Region** bằng AWS CLI.
- Khuyến nghị dùng **multi-Region** để ghi nhận hoạt động ở mọi Region; trail single-Region chỉ thấy event của Region đó.
- Xem [Creating a trail for your AWS account](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-create-and-update-a-trail.html) và [Creating a trail for an organization](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/creating-trail-organization.html).
- Một bản sao management event liên tục được gửi tới S3 **miễn phí phía CloudTrail**, nhưng **vẫn tính phí lưu trữ S3**. Xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/) và [Amazon S3 Pricing](https://aws.amazon.com/s3/pricing/).

### CloudTrail Lake event data store

- Cho phép chạy **truy vấn SQL** trên event. Event JSON dạng hàng được chuyển sang định dạng [Apache ORC](https://orc.apache.org/) (dạng cột, tối ưu cho truy xuất nhanh).
- Event được gom vào **event data store bất biến**, chọn lọc bằng [advanced event selectors](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake-concepts.html#adv-event-selectors) — quyết định event nào được lưu và truy vấn.
- Event data store và truy vấn **có tính phí**. [Pricing option](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-lake-manage-costs.html#cloudtrail-lake-manage-costs-pricing-option) bạn chọn quyết định chi phí ingest/lưu trữ và thời gian lưu giữ mặc định/tối đa. Xem [AWS CloudTrail Pricing](https://aws.amazon.com/cloudtrail/pricing/).

## Management event của ELB trong CloudTrail

- **Management event** là các thao tác **control plane** (quản lý tài nguyên). CloudTrail **mặc định ghi** management event. Xem [Logging management events](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/logging-management-events-with-cloudtrail.html#logging-management-events).
- ELB ghi các thao tác control plane dưới dạng management event. Danh sách thao tác:
  - **Application / Network / Gateway Load Balancer:** [API Reference version 2015-12-01](https://docs.aws.amazon.com/elasticloadbalancing/latest/APIReference/)
  - **Classic Load Balancer:** [API Reference version 2012-06-01](https://docs.aws.amazon.com/elasticloadbalancing/2012-06-01/APIReference/)

## Ví dụ event của ELB

- Một **event** là một request từ một nguồn bất kỳ, gồm API operation được gọi, thời gian, các tham số request…
- Log file **không phải stack trace có thứ tự** → event **không xuất hiện theo thứ tự** cụ thể nào.
- Các ví dụ dưới là user **Alice** dùng AWS CLI tạo và xóa load balancer:
  - `userAgent` → cho biết request từ **AWS CLI**.
  - `eventName` → cho biết **API được gọi**.
  - `userIdentity` → cho biết **ai** gọi.

### Ví dụ 1: `CreateLoadBalancer` (ELBv2 API)

```json
{
    "eventVersion": "1.03",
    "userIdentity": {
        "type": "IAMUser",
        "principalId": "123456789012",
        "arn": "arn:aws:iam::123456789012:user/Alice",
        "accountId": "123456789012",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "userName": "Alice"
    },
    "eventTime": "2016-04-01T15:31:48Z",
    "eventSource": "elasticloadbalancing.amazonaws.com",
    "eventName": "CreateLoadBalancer",
    "awsRegion": "us-west-2",
    "sourceIPAddress": "198.51.100.1",
    "userAgent": "aws-cli/1.10.10 Python/2.7.9 Windows/7 botocore/1.4.1",
    "requestParameters": {
        "subnets": ["subnet-8360a9e7","subnet-b7d581c0"],
        "securityGroups": ["sg-5943793c"],
        "name": "my-load-balancer",
        "scheme": "internet-facing"
    },
    "responseElements": {
        "loadBalancers":[{
            "type": "application",
            "loadBalancerName": "my-load-balancer",
            "vpcId": "vpc-3ac0fb5f",
            "securityGroups": ["sg-5943793c"],
            "state": {"code":"provisioning"},
            "availabilityZones": [
               {"subnetId":"subnet-8360a9e7","zoneName":"us-west-2a"},
               {"subnetId":"subnet-b7d581c0","zoneName":"us-west-2b"}
            ],
            "dNSName": "my-load-balancer-1836718677.us-west-2.elb.amazonaws.com",
            "canonicalHostedZoneId": "Z2P70J7HTTTPLU",
            "createdTime": "Apr 11, 2016 5:23:50 PM",
            "loadBalancerArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:loadbalancer/app/my-load-balancer/ffcddace1759e1d0",
            "scheme": "internet-facing"
        }]
    },
    "requestID": "b9960276-b9b2-11e3-8a13-f1ef1EXAMPLE",
    "eventID": "6f4ab5bd-2daa-4d00-be14-d92efEXAMPLE",
    "eventType": "AwsApiCall",
    "apiVersion": "2015-12-01",
    "recipientAccountId": "123456789012"
}
```

### Ví dụ 2: `DeleteLoadBalancer` (ELBv2 API)

```json
{
    "eventVersion": "1.03",
    "userIdentity": {
        "type": "IAMUser",
        "principalId": "123456789012",
        "arn": "arn:aws:iam::123456789012:user/Alice",
        "accountId": "123456789012",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "userName": "Alice"
    },
    "eventTime": "2016-04-01T15:31:48Z",
    "eventSource": "elasticloadbalancing.amazonaws.com",
    "eventName": "DeleteLoadBalancer",
    "awsRegion": "us-west-2",
    "sourceIPAddress": "198.51.100.1",
    "userAgent": "aws-cli/1.10.10 Python/2.7.9 Windows/7 botocore/1.4.1",
    "requestParameters": {
        "loadBalancerArn": "arn:aws:elasticloadbalancing:us-west-2:123456789012:loadbalancer/app/my-load-balancer/ffcddace1759e1d0"
    },
    "responseElements": null,
    "requestID": "349598b3-000e-11e6-a82b-298133eEXAMPLE",
    "eventID": "75e81c95-4012-421f-a0cf-babdaEXAMPLE",
    "eventType": "AwsApiCall",
    "apiVersion": "2015-12-01",
    "recipientAccountId": "123456789012"
}
```

### Ví dụ 3: `CreateLoadBalancer` (ELB API — Classic)

```json
{
    "eventVersion": "1.03",
    "userIdentity": {
        "type": "IAMUser",
        "principalId": "AIDAJDPLRKLG7UEXAMPLE",
        "arn": "arn:aws:iam::123456789012:user/Alice",
        "accountId": "123456789012",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "userName": "Alice"
    },
    "eventTime": "2016-04-01T15:31:48Z",
    "eventSource": "elasticloadbalancing.amazonaws.com",
    "eventName": "CreateLoadBalancer",
    "awsRegion": "us-west-2",
    "sourceIPAddress": "198.51.100.1",
    "userAgent": "aws-cli/1.10.10 Python/2.7.9 Windows/7 botocore/1.4.1",
    "requestParameters": {
        "subnets": ["subnet-12345678","subnet-76543210"],
        "loadBalancerName": "my-load-balancer",
        "listeners": [{
           "protocol": "HTTP",
           "loadBalancerPort": 80,
           "instanceProtocol": "HTTP",
           "instancePort": 80
        }]
    },
    "responseElements": {
        "dNSName": "my-loadbalancer-1234567890.elb.amazonaws.com"
    },
    "requestID": "b9960276-b9b2-11e3-8a13-f1ef1EXAMPLE",
    "eventID": "6f4ab5bd-2daa-4d00-be14-d92efEXAMPLE",
    "eventType": "AwsApiCall",
    "apiVersion": "2012-06-01",
    "recipientAccountId": "123456789012"
}
```

### Ví dụ 4: `DeleteLoadBalancer` (ELB API — Classic)

```json
{
    "eventVersion": "1.03",
    "userIdentity": {
        "type": "IAMUser",
        "principalId": "AIDAJDPLRKLG7UEXAMPLE",
        "arn": "arn:aws:iam::123456789012:user/Alice",
        "accountId": "123456789012",
        "accessKeyId": "AKIAIOSFODNN7EXAMPLE",
        "userName": "Alice"
    },
    "eventTime": "2016-04-08T12:39:25Z",
    "eventSource": "elasticloadbalancing.amazonaws.com",
    "eventName": "DeleteLoadBalancer",
    "awsRegion": "us-west-2",
    "sourceIPAddress": "198.51.100.1",
    "userAgent": "aws-cli/1.10.10 Python/2.7.9 Windows/7 botocore/1.4.1",
    "requestParameters": {
        "loadBalancerName": "my-load-balancer"
    },
    "responseElements": null,
    "requestID": "f0f17bb6-b9ba-11e3-9b20-999fdEXAMPLE",
    "eventID": "4f99f0e8-5cf8-4c30-b6da-3b69fEXAMPLE",
    "eventType": "AwsApiCall",
    "apiVersion": "2012-06-01",
    "recipientAccountId": "123456789012"
}
```

> Ghi chú người dịch: ví dụ 4 trên trang gốc thiếu dấu phẩy sau dòng `"eventID"`; ở đây đã bổ sung.

Xem nội dung chi tiết của bản ghi tại [CloudTrail record contents](https://docs.aws.amazon.com/awscloudtrail/latest/userguide/cloudtrail-event-reference-record-contents.html).
