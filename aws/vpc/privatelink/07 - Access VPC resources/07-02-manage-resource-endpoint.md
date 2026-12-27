# Manage resource endpoints

> Nguồn: **AWS PrivateLink Guide — Manage resource endpoints**
> <https://docs.aws.amazon.com/vpc/latest/privatelink/manage-resource-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xóa endpoint](#1-xóa-endpoint)
2. [Cập nhật endpoint](#2-cập-nhật-endpoint)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Sau khi tạo một resource endpoint, bạn có thể quản lý security group, thiết lập private DNS hoặc tag của nó.

---

<a id="delete-resource-endpoint"></a>

## 1. Xóa endpoint

**📘 Theo docs AWS**

Khi không còn dùng một VPC endpoint, bạn có thể xóa nó.

**Để xóa endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn endpoint.
1. Chọn **Actions**, **Delete VPC endpoints**.
1. Khi được yêu cầu xác nhận, nhập **delete**.
1. Chọn **Delete**.

**Để xóa endpoint bằng command line**

- [delete-vpc-endpoints](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-vpc-endpoints.html) (AWS CLI)
- [Remove-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Remove-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

---

<a id="update-resource-endpoint"></a>

## 2. Cập nhật endpoint

**📘 Theo docs AWS**

Bạn có thể cập nhật một VPC endpoint. Với resource endpoint, bạn có thể bật hoặc tắt private DNS, và thay đổi private DNS preference cùng các domain được chỉ định. Để biết thêm thông tin, xem [Custom domain names for resource consumers](../10%20-%20Resource%20configuration/10-00-resource-configuration.md#custom-domain-name-resource-consumers).

**Để cập nhật endpoint bằng console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Endpoints**.
1. Chọn endpoint.
1. Chọn **Actions**, rồi chọn tùy chọn phù hợp.
1. Làm theo các bước trên console để gửi cập nhật.

**Để cập nhật endpoint bằng command line**

- [modify-vpc-endpoint](https://docs.aws.amazon.com/cli/latest/reference/ec2/modify-vpc-endpoint.html) (AWS CLI)
- [Edit-EC2VpcEndpoint](https://docs.aws.amazon.com/powershell/latest/reference/items/Edit-EC2VpcEndpoint.html) (AWS Tools for Windows PowerShell)

Ví dụ sau thay đổi một resource VPC endpoint để VPC Lattice provision private hosted zone cho các domain đã xác minh và cho `example.com` và `*.example.org`. Thay đổi chỉ áp dụng cho các resource configuration được thêm sau khi cập nhật.

```
aws ec2 modify-vpc-endpoint \
  --vpc-endpoint-id vpce-0123456789abcdef0 \
  --dns-options '{"PrivateDnsPreference":"VERIFIED_DOMAINS_AND_SPECIFIED_DOMAINS","PrivateDnsSpecifiedDomains":["example.com","*.example.org"]}'
```

Ví dụ sau bật private DNS trên một endpoint hiện có.

```
aws ec2 modify-vpc-endpoint \
  --vpc-endpoint-id vpce-0123456789abcdef0 \
  --private-dns-enabled
```
