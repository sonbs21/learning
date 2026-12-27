# Subnet CIDR reservations

> Nguồn: **Amazon VPC User Guide — Subnet CIDR reservations**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subnet-cidr-reservation.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Làm việc với subnet CIDR reservation bằng console](#1-làm-việc-với-subnet-cidr-reservation-bằng-console)
2. [Làm việc với subnet CIDR reservation bằng AWS CLI](#2-làm-việc-với-subnet-cidr-reservation-bằng-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

*Subnet CIDR reservation* là một dải địa chỉ IPv4 hoặc IPv6 bạn để riêng ra để AWS không gán chúng cho các network interface của bạn. Nhờ đó, bạn có thể dành riêng các IPv4 hoặc IPv6 CIDR block (còn gọi là "prefix") để dùng với network interface.

Khi tạo subnet CIDR reservation, bạn chỉ định sẽ dùng các địa chỉ IP dành riêng như thế nào. Có các tùy chọn sau:

- **Prefix** — Cho phép bạn gán một prefix cho một network interface. Để biết thêm thông tin, xem [Assign prefixes to Amazon EC2 network interfaces](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-prefix-eni.html) trong *Amazon EC2 User Guide*.
- **Explicit** — Cho phép bạn tự gán một địa chỉ IP riêng lẻ cho một network interface.

Các quy tắc sau áp dụng cho subnet CIDR reservation:

- Khi bạn tạo subnet CIDR reservation, dải địa chỉ IP có thể gồm những địa chỉ đang được dùng. Việc tạo subnet reservation không bỏ gán địa chỉ IP nào đang được dùng.
- Bạn có thể dành riêng nhiều dải CIDR cho mỗi subnet. Khi bạn dành riêng nhiều dải CIDR trong cùng VPC, các dải CIDR không được chồng lấn.
- Khi bạn dành riêng nhiều hơn một dải trong subnet cho Prefix Delegation, và Prefix Delegation được cấu hình gán tự động, AWS chọn ngẫu nhiên các địa chỉ IP để gán cho network interface.
- Khi bạn xóa một subnet reservation, các địa chỉ IP chưa dùng trở lại khả dụng để AWS gán cho network interface. Việc xóa subnet reservation không bỏ gán địa chỉ IP nào đang được dùng.
- Loại reservation ảnh hưởng tới số địa chỉ IP khả dụng của subnet. Nếu bạn tạo prefix reservation, số này giảm ngay lập tức. Nếu bạn tạo explicit reservation, số này giảm khi các địa chỉ IP được gán.

Để biết thêm về ký pháp Classless Inter-Domain Routing (CIDR), xem [IP addressing for your VPCs and subnets](../04%20-%20IP%20addressing/04-00-vpc-ip-addressing.md).

**💡 Giải thích thêm**

- Mục đích: ngăn AWS **tự động** lấy các địa chỉ đó đem gán lung tung, để dành cho **bạn** gán có chủ đích.

---

<a id="edit-subnet-cidr-reservations"></a>

## 1. Làm việc với subnet CIDR reservation bằng console

**📘 Theo docs AWS**

Bạn có thể tạo và quản lý subnet CIDR reservation như sau.

**Sửa subnet CIDR reservation**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane, chọn **Subnets**.
1. Chọn subnet.
1. Chọn tab **CIDR reservations** để xem thông tin về các subnet CIDR reservation đang có.
1. Để thêm hoặc gỡ subnet CIDR reservation, chọn **Actions**, **Edit CIDR reservations** rồi làm như sau:
   - Để thêm một IPv4 CIDR reservation, chọn **IPv4**, **Add IPv4 CIDR reservation**. Chọn loại reservation, nhập dải CIDR, rồi chọn **Add**.
   - Để thêm một IPv6 CIDR reservation, chọn **IPv6**, **Add IPv6 CIDR reservation**. Chọn loại reservation, nhập dải CIDR, rồi chọn **Add**.
   - Để gỡ một CIDR reservation, chọn **Remove** ở subnet CIDR reservation đó.

---

<a id="work-with-subnet-cidr-reservations"></a>

## 2. Làm việc với subnet CIDR reservation bằng AWS CLI

**📘 Theo docs AWS**

Bạn có thể dùng AWS CLI để tạo và quản lý subnet CIDR reservation.

<a id="Create-subnet-cidr-reservations"></a>

### 2.1. Tạo subnet CIDR reservation

Bạn có thể dùng [create-subnet-cidr-reservation](https://docs.aws.amazon.com/cli/latest/reference/ec2/create-subnet-cidr-reservation.html) để tạo subnet CIDR reservation.

```
aws ec2 create-subnet-cidr-reservation --subnet-id subnet-03c51e2eEXAMPLE --reservation-type prefix --cidr 2600:1f13:925:d240:3a1b::/80
```

Sau đây là output ví dụ.

```json
{
    "SubnetCidrReservation": {
        "SubnetCidrReservationId": "scr-044f977c4eEXAMPLE",
        "SubnetId": "subnet-03c51e2ef5EXAMPLE",
        "Cidr": "2600:1f13:925:d240:3a1b::/80",
        "ReservationType": "prefix",
        "OwnerId": "123456789012"
    }
}
```

<a id="view-subnet-cidr-reservations"></a>

### 2.2. Xem subnet CIDR reservation

Bạn có thể dùng [get-subnet-cidr-reservations](https://docs.aws.amazon.com/cli/latest/reference/ec2/get-subnet-cidr-reservations.html) để xem chi tiết của subnet CIDR reservation.

```
aws ec2 get-subnet-cidr-reservations --subnet-id subnet-05eef9fb78EXAMPLE
```

<a id="delete-subnet-cidr-reservations"></a>

### 2.3. Xóa subnet CIDR reservation

Bạn có thể dùng [delete-subnet-cidr-reservation](https://docs.aws.amazon.com/cli/latest/reference/ec2/delete-subnet-cidr-reservation.html) để xóa subnet CIDR reservation.

```
aws ec2 delete-subnet-cidr-reservation --subnet-cidr-reservation-id scr-044f977c4eEXAMPLE
```
