# Configure an Auto Scaling group to use instance weights

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure an Auto Scaling group to use instance weights**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-mixed-instances-groups-instance-weighting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ (weight, unit, desired capacity…) và tên tham số giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md](07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Những điều cần cân nhắc](#1-những-điều-cần-cân-nhắc)
2. [Hành vi khi dùng instance weight](#2-hành-vi-khi-dùng-instance-weight)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi dùng nhiều instance type, bạn có thể chỉ định bao nhiêu đơn vị (unit) gắn với mỗi instance type, rồi chỉ định capacity của group bằng cùng đơn vị đo đó. Tùy chọn chỉ định capacity này gọi là weight.

Ví dụ, giả sử bạn chạy một ứng dụng nặng về tính toán, chạy tốt nhất với ít nhất 8 vCPU và 15 GiB RAM. Nếu bạn dùng `c5.2xlarge` làm đơn vị cơ sở, bất kỳ EC2 instance type nào sau đây cũng đáp ứng nhu cầu ứng dụng.

**Ví dụ instance type**

| Instance type | vCPU | Memory (GiB) |
|---|---|---|
| c5.2xlarge | 8 | 16 |
| c5.4xlarge | 16 | 32 |
| c5.12xlarge | 48 | 96 |
| c5.18xlarge | 72 | 144 |
| c5.24xlarge | 96 | 192 |

Mặc định, mọi instance type có weight bằng nhau bất kể kích thước. Nói cách khác, dù Amazon EC2 Auto Scaling launch instance type lớn hay nhỏ, mỗi instance đều được tính như nhau vào desired capacity của Auto Scaling group.

Tuy nhiên, với weight, bạn gán một giá trị số cho biết bao nhiêu đơn vị gắn với mỗi instance type. Ví dụ, nếu các instance có kích thước khác nhau, một instance `c5.2xlarge` có thể có weight là 2, và một `c5.4xlarge` (lớn gấp đôi) có thể có weight là 4, v.v. Khi đó, lúc Amazon EC2 Auto Scaling scale group, các weight này chuyển thành số đơn vị mà mỗi instance được tính vào desired capacity.

Weight **không thay đổi** việc Amazon EC2 Auto Scaling chọn launch instance type nào; việc đó do các allocation strategy quyết định. Để biết thêm, xem [Allocation strategies for multiple instance types](07-01-03-02-allocation-strategies.md).

> **Quan trọng**
> Để cấu hình Auto Scaling group đáp ứng desired capacity theo số vCPU hoặc lượng memory của mỗi instance type, chúng tôi khuyên dùng attribute-based instance type selection. Việc đặt tham số `DesiredCapacityType` tự động chỉ định số đơn vị gắn với mỗi instance type dựa trên giá trị bạn đặt cho tham số này. Để biết thêm, xem [Create mixed instances group using attribute-based instance type selection](07-01-03-03-create-mixed-instances-group-attribute-based-instance-type-selection.md).

**Các trang con**

- [Configure an Auto Scaling group to use weights](07-01-03-05-01-configure-auto-scaling-group-to-use-weights.md)
- [Spot price per unit hour example](07-01-03-05-02-weights-spot-price-per-unit-hour-example.md)

**💡 Giải thích thêm**

| | Không có weight (mặc định) | Có weight |
|---|---|---|
| Mỗi instance tính vào desired capacity | 1 | Giá trị weight của instance type đó (ví dụ `c5.2xlarge` = 2, `c5.4xlarge` = 4) |
| Ai chọn instance type để launch | Allocation strategy | Vẫn là allocation strategy |

---

## 1. Những điều cần cân nhắc

**📘 Theo docs AWS**

Phần này bàn về những điều cần cân nhắc chính để triển khai weight hiệu quả.

- Chọn một vài instance type khớp với nhu cầu hiệu năng của ứng dụng. Quyết định weight mà mỗi instance type được tính vào desired capacity của Auto Scaling group dựa trên khả năng của nó. Các weight này áp dụng cho instance hiện tại và tương lai.
- Tránh khoảng cách lớn giữa các weight. Ví dụ, đừng chỉ định weight 1 cho một instance type khi instance type lớn hơn kế tiếp có weight 200. Chênh lệch giữa weight nhỏ nhất và lớn nhất cũng không nên quá cực đoan. Chênh lệch weight quá lớn có thể ảnh hưởng xấu tới việc tối ưu chi phí – hiệu năng.
- Chỉ định desired capacity của group bằng **đơn vị**, không phải số instance. Ví dụ, nếu dùng weight theo vCPU, hãy đặt số core mong muốn và cả minimum lẫn maximum.
- Đặt weight và desired capacity sao cho desired capacity lớn hơn weight lớn nhất **ít nhất hai đến ba lần**.

Lưu ý những điều sau khi cập nhật group có sẵn:

- Khi thêm weight vào group có sẵn, hãy bao gồm weight cho **mọi** instance type đang được dùng.
- Khi thêm hoặc đổi weight, Amazon EC2 Auto Scaling sẽ launch hoặc terminate instance để đạt desired capacity dựa trên giá trị weight mới.
- Nếu bạn gỡ một instance type, các instance đang chạy thuộc loại đó giữ weight cuối cùng của chúng, kể cả khi không còn được định nghĩa.

---

## 2. Hành vi khi dùng instance weight

**📘 Theo docs AWS**

Khi bạn dùng instance weight, Amazon EC2 Auto Scaling hoạt động như sau:

- Capacity hiện tại sẽ bằng hoặc cao hơn desired capacity. Capacity hiện tại có thể vượt desired capacity nếu các instance được launch vượt quá số đơn vị desired capacity còn lại. Ví dụ, giả sử bạn chỉ định hai instance type, `c5.2xlarge` và `c5.12xlarge`, và gán instance weight 2 cho `c5.2xlarge` và 12 cho `c5.12xlarge`. Nếu còn năm đơn vị để đạt desired capacity, và Amazon EC2 Auto Scaling cấp một `c5.12xlarge`, desired capacity bị vượt bảy đơn vị.
- Khi launch instance, Amazon EC2 Auto Scaling ưu tiên phân bố capacity qua các Availability Zone và tôn trọng allocation strategy hơn là tránh vượt desired capacity.
- Amazon EC2 Auto Scaling có thể vượt giới hạn maximum capacity để duy trì cân bằng giữa các Availability Zone, dùng các allocation strategy bạn ưu tiên. Giới hạn cứng mà Amazon EC2 Auto Scaling áp dụng là **desired capacity cộng weight lớn nhất** của bạn.

**💡 Giải thích thêm**

Ví dụ trong trang, tính theo đơn vị:

```
còn thiếu 5 đơn vị → launch 1 × c5.12xlarge (weight 12) → dư 12 − 5 = 7 đơn vị
giới hạn cứng = desired capacity + weight lớn nhất
```
