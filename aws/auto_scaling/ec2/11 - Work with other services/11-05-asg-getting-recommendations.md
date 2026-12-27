# Get instance type recommendations with AWS Compute Optimizer

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Get instance type recommendations with AWS Compute Optimizer**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-getting-recommendations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Compute Optimizer*, *finding*, *recommendation*, tên thiết lập trên console và tên instance type giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [11-00-ec2-auto-scaling-integrations.md](11-00-ec2-auto-scaling-integrations.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giới hạn](#1-giới-hạn)
2. [Findings](#2-findings)
3. [Xem recommendation](#3-xem-recommendation)
4. [Lưu ý khi đánh giá recommendation](#4-lưu-ý-khi-đánh-giá-recommendation)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS cung cấp recommendation về Amazon EC2 instance type để giúp bạn cải thiện hiệu năng, tiết kiệm chi phí, hoặc cả hai, bằng các tính năng do AWS Compute Optimizer cung cấp. Bạn có thể dùng các recommendation này để quyết định có chuyển sang instance type mới trong Auto Scaling group hay không.

Để đưa ra recommendation, Compute Optimizer phân tích thông số instance hiện có và lịch sử metric gần đây. Dữ liệu tổng hợp sau đó được dùng để đề xuất những Amazon EC2 instance type được tối ưu nhất để xử lý workload hiệu năng hiện tại. Recommendation được trả về kèm giá instance theo giờ.

> **Note**
> Để nhận recommendation từ Compute Optimizer, trước tiên bạn phải opt in vào Compute Optimizer. Để biết thêm thông tin, xem [Getting started with AWS Compute Optimizer](https://docs.aws.amazon.com/compute-optimizer/latest/ug/getting-started.html) trong *AWS Compute Optimizer User Guide*.

**Chủ đề**
- [Giới hạn](#1-giới-hạn)
- [Findings](#2-findings)
- [Xem recommendation](#3-xem-recommendation)
- [Lưu ý khi đánh giá recommendation](#4-lưu-ý-khi-đánh-giá-recommendation)

---

## 1. Giới hạn

**📘 Theo docs AWS**

Compute Optimizer tạo recommendation cho các instance trong Auto Scaling group được cấu hình để launch và chạy các instance type M, C, R, T và X. Tuy nhiên, nó không tạo recommendation cho các instance type -g chạy bộ xử lý AWS Graviton2 (ví dụ C6g), và cho các instance type -n có hiệu năng băng thông mạng cao hơn (ví dụ M5n).

Auto Scaling group cũng phải được cấu hình để chạy một instance type duy nhất (tức là không có mixed instance types), không được gắn scaling policy, và có cùng giá trị cho desired, minimum và maximum capacity (tức là Auto Scaling group có số instance cố định). Compute Optimizer tạo recommendation cho instance trong các Auto Scaling group đáp ứng *tất cả* các yêu cầu cấu hình này.

**💡 Giải thích thêm**

Checklist để group nhận được recommendation (phải đạt **tất cả**):

| Điều kiện | Yêu cầu |
|---|---|
| Họ instance type | M, C, R, T hoặc X |
| Loại trừ | -g (Graviton2, ví dụ C6g) và -n (băng thông mạng cao, ví dụ M5n) |
| Số instance type trong group | 1 (không mixed instance types) |
| Scaling policy | Không có |
| Capacity | desired = minimum = maximum (số instance cố định) |

---

## 2. Findings

**📘 Theo docs AWS**

Compute Optimizer phân loại findings cho Auto Scaling group như sau:
- **Not optimized** – Một Auto Scaling group được xem là not optimized khi Compute Optimizer đã xác định được một recommendation có thể mang lại hiệu năng tốt hơn cho workload của bạn.
- **Optimized** – Một Auto Scaling group được xem là optimized khi Compute Optimizer xác định group được provision đúng để chạy workload của bạn, dựa trên instance type đã chọn. Với tài nguyên optimized, đôi khi Compute Optimizer có thể đề xuất một instance type thế hệ mới.
- **None** – Không có recommendation cho Auto Scaling group này. Điều này có thể xảy ra nếu bạn mới opt in vào Compute Optimizer chưa tới 12 giờ, hoặc khi Auto Scaling group đã chạy chưa tới 30 giờ, hoặc khi Auto Scaling group hay instance type không được Compute Optimizer hỗ trợ. Để biết thêm thông tin, xem phần [Giới hạn](#1-giới-hạn).

**💡 Giải thích thêm**

| Finding | Ý nghĩa | Có recommendation không? |
|---|---|---|
| Not optimized | Có instance type cho hiệu năng tốt hơn | Có |
| Optimized | Group đang được provision đúng | Đôi khi (instance type thế hệ mới) |
| None | Opt in < 12 giờ, group chạy < 30 giờ, hoặc không được hỗ trợ (xem mục 1) | Không |

---

## 3. Xem recommendation

**📘 Theo docs AWS**

Sau khi opt in vào Compute Optimizer, bạn có thể xem findings và recommendation mà nó tạo ra cho các Auto Scaling group của bạn. Nếu bạn mới opt in, recommendation có thể chưa có trong tối đa 12 giờ.

**Xem recommendation được tạo cho một Auto Scaling group**

1. Mở Compute Optimizer console tại [https://console.aws.amazon.com/compute-optimizer/](https://console.aws.amazon.com/compute-optimizer/).

   Trang Dashboard mở ra.

2. Chọn **View recommendations for all Auto Scaling groups**.
3. Chọn Auto Scaling group của bạn.
4. Chọn **View detail**.

   Màn hình chuyển sang hiển thị tối đa ba recommendation instance khác nhau trong một view được cấu hình sẵn, dựa trên thiết lập bảng mặc định. Nó cũng cung cấp dữ liệu CloudWatch metric gần đây (average CPU utilization, average network in và average network out) cho Auto Scaling group.

Quyết định xem bạn có muốn dùng một trong các recommendation hay không. Quyết định xem nên tối ưu để cải thiện hiệu năng, để giảm chi phí, hay kết hợp cả hai.

Để thay đổi instance type trong Auto Scaling group, hãy cập nhật launch template hoặc cập nhật Auto Scaling group để dùng launch configuration mới. Các instance hiện có tiếp tục dùng cấu hình trước đó. Để cập nhật các instance hiện có, hãy terminate chúng để Auto Scaling group thay thế, hoặc để automatic scaling dần dần thay instance cũ bằng instance mới dựa trên [termination policies](../08%20-%20Scale%20your%20group/08-08-00-as-instance-termination.md) của bạn.

> **Note**
> Với các tính năng maximum instance lifetime và instance refresh, bạn cũng có thể thay thế các instance hiện có trong Auto Scaling group để launch instance mới dùng launch template hoặc launch configuration mới. Để biết thêm thông tin, xem [Replace Auto Scaling instances based on maximum instance lifetime](../09%20-%20Replace%20your%20instances/09-02-asg-max-instance-lifetime.md) và [Use an instance refresh to update instances in an Auto Scaling group](../09%20-%20Replace%20your%20instances/09-01-00-asg-instance-refresh.md).

**💡 Giải thích thêm**

Sau khi chọn được instance type mới, trang này nêu các cách đưa nó vào group:

| Bước | Cách làm |
|---|---|
| Đổi cấu hình | Cập nhật launch template, hoặc cho group dùng launch configuration mới |
| Instance hiện có | Vẫn chạy cấu hình cũ cho tới khi được thay |
| Thay instance | Terminate để group thay thế · để automatic scaling thay dần theo termination policy · maximum instance lifetime · instance refresh |

---

## 4. Lưu ý khi đánh giá recommendation

**📘 Theo docs AWS**

Trước khi chuyển sang instance type mới, hãy cân nhắc những điều sau:
- Recommendation không dự báo mức sử dụng của bạn. Recommendation dựa trên mức sử dụng lịch sử trong khoảng 14 ngày gần nhất. Hãy chắc chắn chọn một instance type được kỳ vọng đáp ứng nhu cầu sử dụng trong tương lai.
- Tập trung vào các metric được vẽ đồ thị để xác định mức sử dụng thực tế có thấp hơn capacity của instance hay không. Bạn cũng có thể xem dữ liệu metric (average, peak, percentile) trong CloudWatch để đánh giá thêm recommendation EC2 instance. Ví dụ, chú ý xem các metric phần trăm CPU thay đổi thế nào trong ngày và có những đỉnh cần được đáp ứng hay không. Để biết thêm thông tin, xem [Viewing available metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/viewing_metrics_with_cloudwatch.html) trong *Amazon CloudWatch User Guide*.
- Compute Optimizer có thể đưa ra recommendation cho burstable performance instance, tức là các instance T3, T3a và T2. Nếu bạn định kỳ burst vượt baseline, hãy đảm bảo bạn có thể tiếp tục làm vậy dựa trên số vCPU của instance type mới. Để biết thêm thông tin, xem [CPU credits and baseline performance for burstable performance instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/burstable-credits-baseline-concepts.html) trong *Amazon EC2 User Guide*.
- Nếu bạn đã mua Reserved Instance, On-Demand Instance của bạn có thể được tính phí như Reserved Instance. Trước khi thay đổi instance type hiện tại, trước tiên hãy đánh giá tác động lên mức sử dụng (utilization) và độ bao phủ (coverage) của Reserved Instance.
- Cân nhắc chuyển sang các instance thế hệ mới hơn, khi có thể.
- Khi chuyển sang một instance family khác, hãy đảm bảo instance type hiện tại và instance type mới tương thích, ví dụ về virtualization, architecture hoặc network type. Để biết thêm thông tin, xem [Compatibility for resizing instances](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-instance-resize.html#resize-limitations) trong *Amazon EC2 User Guide*.
- Cuối cùng, hãy cân nhắc performance risk rating được cung cấp cho mỗi recommendation. Performance risk cho biết mức công sức bạn có thể cần bỏ ra để xác minh instance type được đề xuất có đáp ứng yêu cầu hiệu năng của workload hay không. Chúng tôi cũng khuyến nghị kiểm thử tải và hiệu năng kỹ lưỡng trước và sau khi thực hiện bất kỳ thay đổi nào.

**Tài nguyên bổ sung**
Ngoài các chủ đề trên trang này, xem các tài nguyên sau:
- [Amazon EC2 Instance Types](https://aws.amazon.com/ec2/instance-types/)
- [AWS Compute Optimizer User Guide](https://docs.aws.amazon.com/compute-optimizer/latest/ug/)

**💡 Giải thích thêm**

Các mốc thời gian xuất hiện trên trang này:

| Mốc | Ý nghĩa |
|---|---|
| 12 giờ | Sau khi opt in, recommendation có thể chưa có trong khoảng này |
| 30 giờ | Group chạy chưa đủ thì finding là None |
| 14 ngày | Khoảng lịch sử sử dụng mà recommendation dựa vào (không phải dự báo) |
