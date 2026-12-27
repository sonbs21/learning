# Identity-based policy examples for AWS PrivateLink

> Nguồn: **AWS PrivateLink Guide — Identity-based policy examples for AWS PrivateLink**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/security_iam_id-based-policy-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kiểm soát việc sử dụng VPC endpoint](#1-kiểm-soát-việc-sử-dụng-vpc-endpoint)
2. [Kiểm soát việc tạo VPC endpoint dựa trên chủ sở hữu dịch vụ](#2-kiểm-soát-việc-tạo-vpc-endpoint-dựa-trên-chủ-sở-hữu-dịch-vụ)
3. [Kiểm soát private DNS name có thể chỉ định cho VPC endpoint service](#3-kiểm-soát-private-dns-name-có-thể-chỉ-định-cho-vpc-endpoint-service)
4. [Kiểm soát service name có thể chỉ định cho VPC endpoint service](#4-kiểm-soát-service-name-có-thể-chỉ-định-cho-vpc-endpoint-service)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Mặc định, user và role không có quyền tạo hoặc sửa tài nguyên AWS PrivateLink. Để cấp cho user quyền thực hiện action trên các tài nguyên họ cần, IAM administrator có thể tạo IAM policy.

Để biết cách tạo một IAM identity-based policy bằng các JSON policy document ví dụ này, xem [Create IAM policies (console)](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create-console.html) trong *IAM User Guide*.

Để biết chi tiết về các action và loại tài nguyên do AWS PrivateLink định nghĩa, bao gồm định dạng ARN của từng loại tài nguyên, xem [Actions, resources, and condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html) trong *Service Authorization Reference*.

---

<a id="endpoints-example"></a>

## 1. Kiểm soát việc sử dụng VPC endpoint

**📘 Theo docs AWS**

Mặc định, user không có quyền làm việc với endpoint. Bạn có thể tạo một identity-based policy cấp cho user quyền tạo, sửa, describe và xóa endpoint. Dưới đây là một ví dụ.

```json
{
    "Version":"2012-10-17",
    "Statement":[
        {
            "Effect": "Allow",
            "Action":"ec2:*VpcEndpoint*",
            "Resource":"*"
        }
    ]
}
```

Để biết thông tin về cách kiểm soát quyền truy cập dịch vụ bằng VPC endpoint, xem [Control access to VPC endpoints using endpoint policies](12-03-vpc-endpoints-access.md).

---

<a id="create-endpoints-example"></a>

## 2. Kiểm soát việc tạo VPC endpoint dựa trên chủ sở hữu dịch vụ

**📘 Theo docs AWS**

Bạn có thể dùng condition key `ec2:VpceServiceOwner` để kiểm soát VPC endpoint nào có thể được tạo, dựa trên ai sở hữu dịch vụ (`amazon`, `aws-marketplace` hoặc account ID). Ví dụ sau cấp quyền tạo VPC endpoint với chủ sở hữu dịch vụ được chỉ định. Để dùng ví dụ này, thay Region, account ID và chủ sở hữu dịch vụ.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:CreateVpcEndpoint",
            "Resource": [
                "arn:aws:ec2:us-east-1:111111111111:vpc/*",
                "arn:aws:ec2:us-east-1:111111111111:security-group/*",
                "arn:aws:ec2:us-east-1:111111111111:subnet/*",
                "arn:aws:ec2:us-east-1:111111111111:route-table/*"
            ]
        },
        {
            "Effect": "Allow",
            "Action": "ec2:CreateVpcEndpoint",
            "Resource": [
                "arn:aws:ec2:us-east-1:111111111111:vpc-endpoint/*"
            ],
            "Condition": {
                "StringEquals": {
                    "ec2:VpceServiceOwner": [
                        "amazon"
                    ]
                }
            }
        }
    ]
}
```

---

<a id="private-dns-name-example"></a>

## 3. Kiểm soát private DNS name có thể chỉ định cho VPC endpoint service

**📘 Theo docs AWS**

Bạn có thể dùng condition key `ec2:VpceServicePrivateDnsName` để kiểm soát VPC endpoint service nào có thể được sửa hoặc tạo, dựa trên private DNS name liên kết với VPC endpoint service. Ví dụ sau cấp quyền tạo VPC endpoint service với private DNS name được chỉ định. Để dùng ví dụ này, thay Region, account ID và private DNS name.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "ec2:ModifyVpcEndpointServiceConfiguration",
                "ec2:CreateVpcEndpointServiceConfiguration"
            ],
            "Resource": [
                "arn:aws:ec2:us-east-1:111111111111:vpc-endpoint-service/*"
            ],
            "Condition": {
                "StringEquals": {
                    "ec2:VpceServicePrivateDnsName": [
                        "example.com"
                    ]
                }
            }
        }
    ]
}
```

---

<a id="service-names-example"></a>

## 4. Kiểm soát service name có thể chỉ định cho VPC endpoint service

**📘 Theo docs AWS**

Bạn có thể dùng condition key `ec2:VpceServiceName` để kiểm soát VPC endpoint nào có thể được tạo, dựa trên tên VPC endpoint service. Ví dụ sau cấp quyền tạo VPC endpoint với service name được chỉ định. Để dùng ví dụ này, thay Region, account ID và service name.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": "ec2:CreateVpcEndpoint",
            "Resource": [
                "arn:aws:ec2:us-east-1:111111111111:vpc/*",
                "arn:aws:ec2:us-east-1:111111111111:security-group/*",
                "arn:aws:ec2:us-east-1:111111111111:subnet/*",
                "arn:aws:ec2:us-east-1:111111111111:route-table/*"
            ]
        },
        {
            "Effect": "Allow",
            "Action": "ec2:CreateVpcEndpoint",
            "Resource": [
                "arn:aws:ec2:us-east-1:111111111111:vpc-endpoint/*"
            ],
            "Condition": {
                "StringEquals": {
                    "ec2:VpceServiceName": [
                        "com.amazonaws.111111111111.s3"
                    ]
                }
            }
        }
    ]
}
```

**💡 Giải thích thêm**

- Giá trị `com.amazonaws.111111111111.s3` trong ví dụ của trang gốc có **account ID ở vị trí của Region**. Service name của dịch vụ AWS có dạng `com.amazonaws.<region>.s3`, nên hãy thay chỗ đó bằng mã Region.
