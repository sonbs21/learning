# Consolidate and manage network CIDR blocks with managed prefix lists

> Nguồn: **Amazon VPC User Guide — Consolidate and manage network CIDR blocks with managed prefix lists**
> <https://docs.aws.amazon.com/vpc/latest/userguide/managed-prefix-lists.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khái niệm và quy tắc của prefix list](#1-khái-niệm-và-quy-tắc-của-prefix-list)
2. [Quản lý danh tính và truy cập cho prefix list](#2-quản-lý-danh-tính-và-truy-cập-cho-prefix-list)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Managed prefix list là một tập gồm một hoặc nhiều CIDR block. Bạn có thể dùng prefix list để việc cấu hình và bảo trì security group và route table dễ dàng hơn. Bạn có thể tạo một prefix list từ các địa chỉ IP thường dùng, rồi tham chiếu chúng như một tập hợp trong các quy tắc security group và route, thay vì tham chiếu từng địa chỉ. Ví dụ, bạn có thể gộp các quy tắc security group có CIDR block khác nhau nhưng cùng port và giao thức thành một quy tắc duy nhất dùng prefix list. Nếu bạn mở rộng mạng và cần cho phép traffic từ một CIDR block khác, bạn chỉ cần cập nhật prefix list liên quan và mọi security group dùng prefix list đó đều được cập nhật. Bạn cũng có thể dùng managed prefix list với các tài khoản AWS khác thông qua Resource Access Manager (RAM).

Có hai loại prefix list:

- **Customer-managed prefix list** — Các tập dải địa chỉ IP do bạn định nghĩa và quản lý. Bạn có thể chia sẻ prefix list với các tài khoản AWS khác, cho phép các tài khoản đó tham chiếu prefix list trong tài nguyên của họ.
- **AWS-managed prefix list** — Các tập dải địa chỉ IP của các dịch vụ AWS. Bạn không thể tạo, sửa, chia sẻ hay xóa AWS-managed prefix list.

**Các chủ đề**

- [Customer-managed prefix lists](04-04-01-00-working-with-managed-prefix-lists.md)
- [AWS-managed prefix lists](04-04-02-working-with-aws-managed-prefix-lists.md)
- [Optimize AWS infrastructure management with prefix lists](04-04-03-managed-prefix-lists-referencing.md)

**💡 Giải thích thêm**

- Prefix list giống như **đặt tên cho một nhóm CIDR**: sửa ở một chỗ, mọi security group và route đang tham chiếu đều theo.

---

<a id="managed-prefix-lists-concepts"></a>

## 1. Khái niệm và quy tắc của prefix list

**📘 Theo docs AWS**

Một prefix list gồm các *entry*. Mỗi entry gồm một CIDR block và, tùy chọn, một mô tả cho CIDR block đó.

**Customer-managed prefix list**

Các quy tắc sau áp dụng cho customer-managed prefix list:

- Một prefix list chỉ hỗ trợ một loại địa chỉ IP duy nhất (IPv4 hoặc IPv6). Bạn không thể kết hợp CIDR block IPv4 và IPv6 trong cùng một prefix list.
- Một prefix list chỉ áp dụng cho Region nơi bạn tạo nó.
- Khi tạo prefix list, bạn phải chỉ định số entry tối đa mà prefix list có thể hỗ trợ.
- Khi bạn tham chiếu một prefix list trong một tài nguyên, số entry tối đa của prefix list được tính vào quota về số entry của tài nguyên đó. Ví dụ, nếu bạn tạo một prefix list với tối đa 20 entry và tham chiếu nó trong một quy tắc security group, nó được tính là 20 quy tắc security group. Các quy tắc này tính vào số quy tắc tối đa của security group, tức giá trị MaxRules nếu bạn có đặt.
- Khi bạn tham chiếu một prefix list trong route table, các quy tắc về độ ưu tiên route được áp dụng. Để biết thêm thông tin, xem [Route priority for prefix lists](../06%20-%20Subnets/06-05-04-route-tables-priority.md#route-priority-managed-prefix-list).
- Bạn có thể sửa một prefix list. Khi bạn thêm hoặc bớt entry, AWS tạo một phiên bản mới của prefix list. Các tài nguyên tham chiếu prefix list luôn dùng phiên bản hiện tại (mới nhất). Bạn có thể khôi phục các entry từ một phiên bản trước của prefix list; việc này cũng tạo ra một phiên bản mới.
- Có các quota liên quan đến prefix list. Để biết thêm thông tin, xem [Customer-managed prefix lists](../13%20-%20Quotas/13-00-amazon-vpc-limits.md#vpc-quotas-managed-prefix-lists).
- Customer-managed prefix list có ở tất cả [AWS Region](https://aws.amazon.com/about-aws/global-infrastructure/regions_az/) thương mại (bao gồm GovCloud (US) và các Region Trung Quốc).

**AWS-managed prefix list**

Các quy tắc sau áp dụng cho AWS-managed prefix list:

- Bạn không thể tạo, sửa, chia sẻ hay xóa AWS-managed prefix list.
- Các AWS-managed prefix list khác nhau có trọng số (weight) khác nhau khi bạn dùng chúng. Để biết thêm thông tin, xem [AWS-managed prefix list weight](04-04-02-working-with-aws-managed-prefix-lists.md#aws-managed-prefix-list-weights).
- Bạn không thể xem số phiên bản của AWS-managed prefix list.

**💡 Giải thích thêm**

- Quota tính theo **số entry tối đa** bạn khai báo, không phải số entry đang có. Prefix list khai tối đa 20 mà mới có 3 entry vẫn chiếm 20 quy tắc.

---

<a id="managed-prefix-lists-iam"></a>

## 2. Quản lý danh tính và truy cập cho prefix list

**📘 Theo docs AWS**

Theo mặc định, user không có quyền tạo, xem, sửa hay xóa prefix list. Bạn có thể tạo một IAM policy và gắn nó vào một role cho phép user làm việc với prefix list.

Để xem danh sách các Amazon VPC action cùng các resource và condition key có thể dùng trong IAM policy, xem [Actions, resources, and condition keys for Amazon EC2](https://docs.aws.amazon.com/service-authorization/latest/reference/list_amazonec2.html) trong *Service Authorization Reference*.

Policy ví dụ sau cho phép user xem và làm việc chỉ với prefix list `pl-123456abcde123456`. User không thể tạo hay xóa prefix list.

```json
{
    "Version":"2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "ec2:GetManagedPrefixListAssociations",
                "ec2:GetManagedPrefixListEntries",
                "ec2:ModifyManagedPrefixList",
                "ec2:RestoreManagedPrefixListVersion"
            ],
            "Resource": "arn:aws:ec2:us-east-1:123456789012:prefix-list/pl-123456abcde123456"
        },
        {
            "Effect": "Allow",
            "Action": "ec2:DescribeManagedPrefixLists",
            "Resource": "*"
        }
    ]
}
```

Để biết thêm về cách dùng IAM trong Amazon VPC, xem [Identity and access management for Amazon VPC](../09%20-%20Security/09-03-00-security-iam.md).
