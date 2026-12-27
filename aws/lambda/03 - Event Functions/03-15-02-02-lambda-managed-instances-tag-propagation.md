# Tag propagation

> Nguồn: **AWS Lambda Developer Guide — Tag propagation**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-tag-propagation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình tag propagation](#1-cấu-hình-tag-propagation)
2. [Ví dụ](#2-ví-dụ)
3. [Hành vi của tag propagation](#3-hành-vi-của-tag-propagation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với tag propagation, bạn có thể chỉ định một tập tag trong cấu hình capacity provider, và Lambda tự động áp dụng các tag đó cho mọi managed resource mà nó tạo, gồm Amazon EC2 instance, Amazon EBS volume và ENI. Điều này đảm bảo việc gắn tag nhất quán cho phân bổ chi phí, service control policy (SCP) và các yêu cầu tuân thủ mà không cần can thiệp thủ công hoặc tự động hóa tùy chỉnh.

## 1. Cấu hình tag propagation

**📘 Theo docs AWS**

Chỉ định cài đặt `PropagateTags` khi tạo hoặc cập nhật một capacity provider bằng API `CreateCapacityProvider` hoặc `UpdateCapacityProvider`.

**Các tham số của PropagateTags:**

- **Mode** (bắt buộc) – Chế độ tag propagation:
  - `Explicit` – Áp dụng các tag chỉ định trong `ExplicitTags` cho managed resource.
  - `None` – Tắt tag propagation. Không có custom tag nào được áp dụng cho managed resource, trừ các system tag được áp dụng mặc định.
- **ExplicitTags** (bắt buộc khi Mode là `Explicit`) – Một map các cặp key-value để áp dụng cho managed resource. Bạn có thể chỉ định tới 40 tag.

> **Quan trọng**
>
> Tag propagation chỉ áp dụng cho các managed resource mới được cấp phát sau khi cấu hình được áp dụng. Các resource hiện có không được gắn tag hồi tố.

## 2. Ví dụ

**📘 Theo docs AWS**

**Tạo một capacity provider có tag propagation (AWS CLI):**

```bash
aws lambda create-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --vpc-config SubnetIds=subnet-12345,subnet-67890,SecurityGroupIds=sg-12345 \
  --permissions-config CapacityProviderOperatorRoleArn=arn:aws:iam::123456789012:role/MyOperatorRole \
  --propagate-tags '{"Mode": "Explicit", "ExplicitTags": {"CostCenter": "12345", "Environment": "Production"}}'
```

**Cập nhật một capacity provider hiện có để bật tag propagation:**

```bash
aws lambda update-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --propagate-tags '{"Mode": "Explicit", "ExplicitTags": {"CostCenter": "12345", "Environment": "Production"}}'
```

**Tắt tag propagation:**

```bash
aws lambda update-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --propagate-tags '{"Mode": "None"}'
```

**💡 Giải thích thêm**

AWS CLI 2.32.21 chưa có tùy chọn `--propagate-tags`. Nếu CLI báo tùy chọn không hợp lệ, hãy cập nhật AWS CLI.

## 3. Hành vi của tag propagation

**📘 Theo docs AWS**

- Các thay đổi về cấu hình `PropagateTags` chỉ ảnh hưởng tới các resource được cấp phát sau khi cập nhật. Các resource đã khởi chạy trước đó giữ nguyên tag ban đầu.
- Các tag của tag propagation tách biệt với tham số `Tags` trên chính capacity provider. Tag của capacity provider định danh resource capacity provider; các tag được lan truyền áp dụng cho các managed resource mà capacity provider khởi chạy.
- Các tag được lan truyền được tính vào giới hạn tag của AWS resource trên các resource đích.

**💡 Giải thích thêm**

| Cài đặt | Gắn tag lên |
| --- | --- |
| `Tags` | Chính capacity provider |
| `PropagateTags` | EC2 instance, EBS volume, ENI do capacity provider tạo |

Muốn tách chi phí EC2 theo team thì dùng `PropagateTags`; chỉ đặt `Tags` là chưa đủ.
