# Configure termination policies for Amazon EC2 Auto Scaling

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Configure termination policies for Amazon EC2 Auto Scaling**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-termination-policies.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên các termination policy định sẵn (`Default`, `AllocationStrategy`…), *allocation strategy*, *billing hour* giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-08-00-as-instance-termination.md](08-08-00-as-instance-termination.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Default termination policy hoạt động thế nào](#1-default-termination-policy-hoạt-động-thế-nào)
2. [Default termination policy và mixed instances group](#2-default-termination-policy-và-mixed-instances-group)
3. [Các termination policy định sẵn](#3-các-termination-policy-định-sẵn)
4. [Trang con](#4-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Một termination policy cung cấp các tiêu chí Amazon EC2 Auto Scaling tuân theo để terminate instance theo một thứ tự cụ thể. Mặc định, Amazon EC2 Auto Scaling dùng một termination policy được thiết kế để terminate trước các instance đang dùng cấu hình lỗi thời. Bạn có thể đổi termination policy để kiểm soát instance nào quan trọng nhất cần terminate trước.

Khi Amazon EC2 Auto Scaling terminate instance, nó cố duy trì cân bằng giữa các Availability Zone được bật cho Auto Scaling group. Duy trì cân bằng theo zone được **ưu tiên hơn** termination policy. Nếu một Availability Zone có nhiều instance hơn các zone khác, Amazon EC2 Auto Scaling áp termination policy lên zone mất cân bằng trước. Nếu các Availability Zone đã cân bằng, nó áp termination policy trên mọi Zone.

> **Lưu ý**
> Amazon EC2 Auto Scaling chỉ áp termination policy lên các instance không bị Auto Scaling group xem là unhealthy. Do đó, các instance bị Auto Scaling health check đánh dấu unhealthy sẽ bỏ qua việc đánh giá termination policy.
>
> Để biết thêm, xem [Design your applications to gracefully handle instance termination](08-08-04-gracefully-handle-instance-termination.md).

**💡 Giải thích thêm**

```
1. Cân bằng Availability Zone (ưu tiên cao nhất) → chọn zone có nhiều instance hơn
2. Trong zone đó → áp termination policy
Instance unhealthy → không đi qua termination policy
```

---

## 1. Default termination policy hoạt động thế nào

**📘 Theo docs AWS**

Khi Amazon EC2 Auto Scaling cần terminate một instance, trước tiên nó xác định Availability Zone (hoặc các Zone) nào có nhiều instance nhất và có ít nhất một instance không được bảo vệ khỏi scale in. Sau đó, nó đánh giá các instance không được bảo vệ trong Availability Zone đã xác định như sau:

**Instance dùng cấu hình lỗi thời**

- **Với group dùng launch template** – Xác định có instance nào dùng cấu hình lỗi thời không, ưu tiên theo thứ tự:
  1. Trước tiên, kiểm tra instance được launch bằng launch configuration.
  2. Sau đó, kiểm tra instance được launch bằng một launch template khác thay vì launch template hiện tại.
  3. Cuối cùng, kiểm tra instance dùng version cũ nhất của launch template hiện tại.
- **Với group dùng launch configuration** – Xác định có instance nào dùng launch configuration cũ nhất không.

Nếu không tìm thấy instance nào có cấu hình lỗi thời, hoặc có nhiều instance để chọn, Amazon EC2 Auto Scaling xét tiêu chí tiếp theo là instance gần tới giờ tính tiền kế tiếp.

**Instance gần tới giờ tính tiền kế tiếp**

Xác định trong các instance thỏa tiêu chí trước, instance nào gần giờ tính tiền kế tiếp nhất. Nếu nhiều instance gần như nhau, terminate ngẫu nhiên một instance. Việc này giúp bạn tận dụng tối đa các instance được tính tiền theo giờ. Tuy nhiên, phần lớn việc sử dụng EC2 hiện được tính tiền theo giây, nên tối ưu này mang lại ít lợi ích hơn. Để biết thêm, xem [Amazon EC2 pricing](https://aws.amazon.com/ec2/pricing/).

Lưu đồ sau minh họa cách default termination policy hoạt động với group dùng launch template.

![Lưu đồ cho thấy cách Auto Scaling group dùng default termination policy để terminate instance.](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/termination-policy-default-flowchart-diagram.png)

**💡 Giải thích thêm**

Default termination policy (group dùng launch template), lọc dần:

```
Zone có nhiều instance nhất (và có instance không được bảo vệ)
  → instance launch bằng launch configuration?
  → instance dùng launch template khác?
  → instance dùng version cũ nhất của launch template hiện tại?
  → gần giờ tính tiền kế tiếp nhất?
  → hòa → chọn ngẫu nhiên
```

---

## 2. Default termination policy và mixed instances group

**📘 Theo docs AWS**

Amazon EC2 Auto Scaling áp thêm tiêu chí khi terminate instance trong [mixed instances group](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md).

Khi Amazon EC2 Auto Scaling cần terminate một instance, trước tiên nó xác định purchase option nào (Spot hay On-Demand) nên bị terminate dựa trên thiết lập của group. Việc này đảm bảo group dần tiến tới tỉ lệ Spot và On-Demand instance đã chỉ định.

Sau đó nó áp termination policy độc lập trong từng Availability Zone. Nó xác định Spot hay On-Demand Instance nào, ở Availability Zone nào, cần terminate để giữ các Availability Zone cân bằng. Logic tương tự áp dụng cho mixed instances group có định nghĩa weight cho các instance type.

Trong mỗi zone, default termination policy hoạt động như sau để xác định instance không được bảo vệ nào, trong purchase option đã xác định, có thể bị terminate:

1. Xác định có instance nào có thể bị terminate để cải thiện mức khớp với [allocation strategy](../07%20-%20Auto%20Scaling%20groups/07-01-03-02-allocation-strategies.md) chỉ định cho Auto Scaling group. Nếu không xác định được instance nào cho việc tối ưu, hoặc có nhiều instance để chọn, việc đánh giá tiếp tục.
2. Xác định có instance nào dùng cấu hình lỗi thời không, ưu tiên theo thứ tự:
   1. Trước tiên, kiểm tra instance được launch bằng launch configuration.
   2. Sau đó, kiểm tra instance được launch bằng một launch template khác thay vì launch template hiện tại.
   3. Cuối cùng, kiểm tra instance dùng version cũ nhất của launch template hiện tại.

   Nếu không tìm thấy instance nào có cấu hình lỗi thời, hoặc có nhiều instance để chọn, việc đánh giá tiếp tục.
3. Xác định có instance nào gần giờ tính tiền kế tiếp nhất không. Nếu nhiều instance gần như nhau, chọn ngẫu nhiên một instance.

**💡 Giải thích thêm**

Mixed instances group thêm hai bước so với mục 1:

```
0. Chọn purchase option (Spot / On-Demand) để giữ tỉ lệ đã đặt
1. (theo từng zone) khớp hơn với allocation strategy?
2. cấu hình lỗi thời? (như mục 1)
3. gần giờ tính tiền kế tiếp? → hòa thì ngẫu nhiên
```

---

## 3. Các termination policy định sẵn

**📘 Theo docs AWS**

Bạn chọn từ các termination policy định sẵn sau:

- **`Default`** – Terminate instance theo default termination policy.
- **`AllocationStrategy`** – Terminate instance trong Auto Scaling group để các instance còn lại khớp với allocation strategy của loại instance đang bị terminate (Spot Instance hoặc On-Demand Instance). Policy này hữu ích khi các instance type ưu tiên của bạn đã thay đổi. Nếu Spot allocation strategy là `lowest-price`, bạn có thể dần cân bằng lại phân bố Spot Instance qua N Spot pool giá thấp nhất. Nếu Spot allocation strategy là `capacity-optimized`, bạn có thể dần cân bằng lại phân bố Spot Instance qua các Spot pool có nhiều Spot capacity khả dụng hơn. Bạn cũng có thể dần thay On-Demand Instance của type có độ ưu tiên thấp hơn bằng On-Demand Instance của type có độ ưu tiên cao hơn.
- **`OldestLaunchTemplate`** – Terminate instance có launch template cũ nhất. Với policy này, các instance dùng launch template không phải hiện tại bị terminate trước, tiếp theo là các instance dùng version cũ nhất của launch template hiện tại. Policy này hữu ích khi bạn đang cập nhật group và loại dần các instance của cấu hình trước.
- **`OldestLaunchConfiguration`** – Terminate instance có launch configuration cũ nhất. Policy này hữu ích khi bạn đang cập nhật group và loại dần các instance của cấu hình trước. Với policy này, các instance dùng launch configuration không phải hiện tại bị terminate trước.
- **`ClosestToNextInstanceHour`** – Terminate instance gần giờ tính tiền kế tiếp nhất. Policy này giúp bạn tận dụng tối đa các instance tính phí theo giờ.
- **`NewestInstance`** – Terminate instance mới nhất trong group. Policy này hữu ích khi bạn đang thử nghiệm một launch configuration mới nhưng không muốn giữ nó trong production.
- **`OldestInstance`** – Terminate instance cũ nhất trong group. Tùy chọn này hữu ích khi bạn đang nâng cấp các instance trong Auto Scaling group lên một EC2 instance type mới. Bạn có thể dần thay instance của type cũ bằng instance của type mới.

> **Lưu ý**
> Amazon EC2 Auto Scaling luôn cân bằng instance giữa các Availability Zone trước, bất kể dùng termination policy nào. Kết quả là bạn có thể gặp tình huống một số instance mới hơn bị terminate trước instance cũ hơn. Ví dụ, khi có một Availability Zone mới được thêm gần đây, hoặc khi một Availability Zone có nhiều instance hơn các Availability Zone khác mà group dùng.

**💡 Giải thích thêm**

| Policy | Terminate trước | Dùng khi (theo trang) |
|---|---|---|
| `Default` | Theo mục 1 / mục 2 | — |
| `AllocationStrategy` | Instance làm lệch allocation strategy | Instance type ưu tiên đã đổi |
| `OldestLaunchTemplate` | Launch template không hiện tại → version cũ nhất | Loại dần cấu hình cũ |
| `OldestLaunchConfiguration` | Launch configuration không hiện tại | Loại dần cấu hình cũ |
| `ClosestToNextInstanceHour` | Gần giờ tính tiền nhất | Instance tính phí theo giờ |
| `NewestInstance` | Instance mới nhất | Thử launch configuration mới, không giữ |
| `OldestInstance` | Instance cũ nhất | Chuyển dần sang instance type mới |

Mọi policy đều đứng **sau** việc cân bằng Availability Zone, nên "cũ nhất/mới nhất" là trong zone được chọn.

---

## 4. Trang con

- [08-08-01-01 — Change the termination policy for an Auto Scaling group](08-08-01-01-custom-termination-policy.md)
