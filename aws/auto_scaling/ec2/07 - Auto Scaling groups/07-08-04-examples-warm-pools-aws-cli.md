# Examples for creating and managing warm pools with the AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Examples for creating and managing warm pools with the AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/examples-warm-pools-aws-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI giữ nguyên như trang gốc (kể cả ký tự `/` cuối dòng, xem ghi chú ở phần 0).
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-08-00-ec2-auto-scaling-warm-pools.md](07-08-00-ec2-auto-scaling-warm-pools.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Ví dụ 1: Giữ instance ở trạng thái `Stopped`](#1-ví-dụ-1-giữ-instance-ở-trạng-thái-stopped)
2. [Ví dụ 2: Giữ instance ở trạng thái `Running`](#2-ví-dụ-2-giữ-instance-ở-trạng-thái-running)
3. [Ví dụ 3: Giữ instance ở trạng thái `Hibernated`](#3-ví-dụ-3-giữ-instance-ở-trạng-thái-hibernated)
4. [Ví dụ 4: Trả instance về warm pool khi scale in](#4-ví-dụ-4-trả-instance-về-warm-pool-khi-scale-in)
5. [Ví dụ 5: Chỉ định số instance tối thiểu trong warm pool](#5-ví-dụ-5-chỉ-định-số-instance-tối-thiểu-trong-warm-pool)
6. [Ví dụ 6: Định nghĩa kích thước warm pool bằng custom specification](#6-ví-dụ-6-định-nghĩa-kích-thước-warm-pool-bằng-custom-specification)
7. [Ví dụ 7: Định nghĩa kích thước warm pool cố định](#7-ví-dụ-7-định-nghĩa-kích-thước-warm-pool-cố-định)
8. [Ví dụ 8: Xóa warm pool](#8-ví-dụ-8-xóa-warm-pool)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể tạo và quản lý warm pool bằng AWS Management Console, AWS Command Line Interface (AWS CLI) hoặc SDK.

Các ví dụ sau hướng dẫn tạo và quản lý warm pool bằng AWS CLI.

**💡 Giải thích thêm**

- Ví dụ 1–7 đều dùng **một** lệnh `put-warm-pool`, chỉ khác tùy chọn. Ví dụ 8 dùng `delete-warm-pool`.
- Ghi chú về cú pháp: trang gốc viết `/` ở cuối dòng để xuống dòng lệnh. Trong bash, ký tự nối dòng là `\`; khi chạy thật, hãy đổi `/` thành `\` hoặc viết lệnh trên một dòng.

---

## 1. Ví dụ 1: Giữ instance ở trạng thái `Stopped`

**📘 Theo docs AWS**

Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool giữ instance ở trạng thái `Stopped`.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Stopped
```

---

## 2. Ví dụ 2: Giữ instance ở trạng thái `Running`

**📘 Theo docs AWS**

Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool giữ instance ở trạng thái `Running` thay vì `Stopped`.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Running
```

---

## 3. Ví dụ 3: Giữ instance ở trạng thái `Hibernated`

**📘 Theo docs AWS**

Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool giữ instance ở trạng thái `Hibernated` thay vì `Stopped`. Việc này cho phép bạn stop instance mà không xóa nội dung bộ nhớ (RAM).

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Hibernated
```

---

## 4. Ví dụ 4: Trả instance về warm pool khi scale in

**📘 Theo docs AWS**

Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool giữ instance ở trạng thái `Stopped` và có tùy chọn `--instance-reuse-policy`. Giá trị instance reuse policy `'{"ReuseOnScaleIn": true}'` báo Amazon EC2 Auto Scaling trả instance về warm pool khi Auto Scaling group scale in.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Stopped --instance-reuse-policy '{"ReuseOnScaleIn": true}'
```

---

## 5. Ví dụ 5: Chỉ định số instance tối thiểu trong warm pool

**📘 Theo docs AWS**

Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool duy trì tối thiểu 4 instance, để luôn có ít nhất 4 instance sẵn sàng xử lý các đợt traffic tăng đột biến.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Stopped --min-size 4
```

---

## 6. Ví dụ 6: Định nghĩa kích thước warm pool bằng custom specification

**📘 Theo docs AWS**

Mặc định, Amazon EC2 Auto Scaling quản lý kích thước warm pool bằng hiệu giữa maximum capacity và desired capacity của Auto Scaling group. Tuy nhiên, bạn có thể quản lý kích thước warm pool độc lập với maximum capacity của group bằng tùy chọn `--max-group-prepared-capacity`.

Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool và đặt số instance tối đa có thể tồn tại đồng thời trong cả warm pool lẫn Auto Scaling group. Nếu group có desired capacity 800, warm pool ban đầu sẽ có kích thước 100 khi khởi tạo sau khi chạy lệnh này.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Stopped --max-group-prepared-capacity 900
```

Để duy trì số instance tối thiểu trong warm pool, thêm tùy chọn `--min-size` vào lệnh, như sau.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Stopped --max-group-prepared-capacity 900 --min-size 25
```

**💡 Giải thích thêm**

`--max-group-prepared-capacity` là tổng số instance tối đa của **warm pool + group** cộng lại. Theo ví dụ của trang: 900 − 800 (desired) = 100 instance trong warm pool.

---

## 7. Ví dụ 7: Định nghĩa kích thước warm pool cố định

**📘 Theo docs AWS**

Nếu bạn đặt cùng giá trị cho tùy chọn `--max-group-prepared-capacity` và `--min-size`, warm pool có kích thước cố định. Ví dụ [put-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-warm-pool.html) sau tạo một warm pool duy trì kích thước không đổi là 10 instance.

```bash
aws autoscaling put-warm-pool --auto-scaling-group-name my-asg /
  --pool-state Stopped --min-size 10 --max-group-prepared-capacity 10
```

---

## 8. Ví dụ 8: Xóa warm pool

**📘 Theo docs AWS**

Dùng lệnh [delete-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-warm-pool.html) sau để xóa warm pool.

```bash
aws autoscaling delete-warm-pool --auto-scaling-group-name my-asg
```

Nếu có instance trong warm pool, hoặc có scaling activity đang diễn ra, dùng lệnh [delete-warm-pool](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/delete-warm-pool.html) với tùy chọn `--force-delete`. Tùy chọn này cũng terminate các Amazon EC2 instance và mọi lifecycle action còn dang dở.

```bash
aws autoscaling delete-warm-pool --auto-scaling-group-name my-asg --force-delete
```

**💡 Giải thích thêm**

Tóm tắt các tùy chọn trong 8 ví dụ:

| Tùy chọn | Ví dụ | Tác dụng |
|---|---|---|
| `--pool-state` | 1, 2, 3 | `Stopped` / `Running` / `Hibernated` |
| `--instance-reuse-policy '{"ReuseOnScaleIn": true}'` | 4 | Trả instance về pool khi scale in |
| `--min-size` | 5, 6, 7 | Số instance tối thiểu trong pool |
| `--max-group-prepared-capacity` | 6, 7 | Tổng tối đa pool + group (thay cho max capacity) |
| `--min-size` = `--max-group-prepared-capacity` | 7 | Kích thước pool cố định |
| `delete-warm-pool --force-delete` | 8 | Xóa cả khi còn instance/activity; terminate instance và lifecycle action dang dở |
