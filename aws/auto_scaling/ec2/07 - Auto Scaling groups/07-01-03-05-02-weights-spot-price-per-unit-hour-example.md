# Spot price per unit hour example

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Spot price per unit hour example**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/weights-spot-price-per-unit-hour-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ kỹ thuật giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-01-03-05-00-instance-weighting.md](07-01-03-05-00-instance-weighting.md)

---

## 1. Giá Spot mỗi giờ instance

**📘 Theo docs AWS**

Bảng sau so sánh giá theo giờ của Spot Instance ở các Availability Zone khác nhau tại US East (Northern Virginia) với giá On-Demand Instance trong cùng Region. Giá hiển thị là giá ví dụ, không phải giá hiện tại. Đây là chi phí của bạn tính theo mỗi giờ *instance*.

**Ví dụ: Giá Spot mỗi giờ instance**

| Instance type | us-east-1a | us-east-1b | us-east-1c | Giá On-Demand |
|---|---|---|---|---|
| c5.2xlarge | $0.180 | $0.191 | $0.170 | $0.34 |
| c5.4xlarge | $0.341 | $0.361 | $0.318 | $0.68 |
| c5.12xlarge | $0.779 | $0.777 | $0.777 | $2.04 |
| c5.18xlarge | $1.207 | $1.475 | $1.357 | $3.06 |
| c5.24xlarge | $1.555 | $1.555 | $1.555 | $4.08 |

---

## 2. Giá Spot mỗi giờ đơn vị

**📘 Theo docs AWS**

Với instance weight, bạn có thể đánh giá chi phí dựa trên những gì bạn dùng tính theo mỗi giờ *đơn vị* (unit hour). Bạn có thể xác định giá mỗi giờ đơn vị bằng cách chia giá của một instance type cho số đơn vị mà nó đại diện. Với On-Demand Instance, giá mỗi giờ đơn vị là như nhau khi triển khai một instance type hay một kích thước khác của cùng instance type đó. Ngược lại, giá Spot mỗi giờ đơn vị thay đổi theo Spot pool.

Ví dụ sau cho thấy cách tính giá Spot mỗi giờ đơn vị khi dùng instance weight. Để dễ tính, giả sử bạn chỉ muốn launch Spot Instance ở `us-east-1a`. Giá mỗi giờ đơn vị được ghi trong bảng sau.

**Ví dụ: Giá Spot mỗi giờ đơn vị**

| Instance type | us-east-1a | Instance weight | Giá mỗi giờ đơn vị |
|---|---|---|---|
| c5.2xlarge | $0.180 | 2 | $0.090 |
| c5.4xlarge | $0.341 | 4 | $0.085 |
| c5.12xlarge | $0.779 | 12 | $0.065 |
| c5.18xlarge | $1.207 | 18 | $0.067 |
| c5.24xlarge | $1.555 | 24 | $0.065 |

**💡 Giải thích thêm**

```
giá mỗi giờ đơn vị = giá mỗi giờ instance ÷ instance weight
ví dụ c5.2xlarge: $0.180 ÷ 2 = $0.090
```

Theo bảng thứ hai, ở `us-east-1a` các instance lớn (`c5.12xlarge`, `c5.24xlarge`, $0.065) rẻ hơn tính theo đơn vị so với `c5.2xlarge` ($0.090), dù giá mỗi instance cao hơn. Với On-Demand thì giá mỗi đơn vị như nhau giữa các kích thước (ví dụ $0.34 ÷ 2 = $0.68 ÷ 4 = $0.17).
