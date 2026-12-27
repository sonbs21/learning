# Evaluate your predictive scaling policies

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Evaluate your predictive scaling policies**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/predictive-scaling-graphs.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên cột, tên đường trên biểu đồ, tên thiết lập trên console và công thức giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-00-ec2-auto-scaling-predictive-scaling.md](08-07-00-ec2-auto-scaling-predictive-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xem khuyến nghị predictive scaling](#1-xem-khuyến-nghị-predictive-scaling)
2. [Xem biểu đồ theo dõi predictive scaling](#2-xem-biểu-đồ-theo-dõi-predictive-scaling)
3. [Trang con](#3-trang-con)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trước khi dùng predictive scaling policy để scale Auto Scaling group, hãy xem các khuyến nghị và dữ liệu khác của policy trên Amazon EC2 Auto Scaling console. Điều này quan trọng vì bạn không muốn predictive scaling policy scale capacity thực tế cho tới khi bạn biết các dự đoán của nó là chính xác.

Nếu Auto Scaling group là group mới, hãy cho Amazon EC2 Auto Scaling 24 giờ để tạo dự báo đầu tiên.

Khi Amazon EC2 Auto Scaling tạo dự báo, nó dùng dữ liệu lịch sử. Nếu Auto Scaling group chưa có nhiều dữ liệu lịch sử gần đây, Amazon EC2 Auto Scaling có thể tạm thời điền ngược (backfill) dự báo bằng các giá trị tổng hợp tạo từ các giá trị tổng hợp lịch sử hiện có. Dự báo được backfill cho tối đa hai tuần trước ngày tạo policy.

---

## 1. Xem khuyến nghị predictive scaling

**📘 Theo docs AWS**

Để phân tích hiệu quả, Amazon EC2 Auto Scaling nên có ít nhất hai predictive scaling policy để so sánh. (Tuy nhiên, bạn vẫn có thể xem kết quả cho một policy duy nhất.) Khi bạn tạo nhiều policy, bạn có thể đánh giá một policy dùng một metric so với một policy dùng metric khác. Bạn cũng có thể đánh giá tác động của các tổ hợp target value và metric khác nhau. Sau khi các predictive scaling policy được tạo, Amazon EC2 Auto Scaling ngay lập tức bắt đầu đánh giá policy nào sẽ scale group tốt hơn.

**Để xem khuyến nghị trên Amazon EC2 Auto Scaling console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Auto scaling**, dưới **Predictive scaling policies**, bạn có thể xem chi tiết một policy cùng khuyến nghị của AWS. Khuyến nghị cho bạn biết predictive scaling policy có làm tốt hơn so với không dùng nó hay không.

   Nếu bạn không chắc predictive scaling policy có phù hợp với group hay không, hãy xem các cột **Availability impact** và **Cost impact** để chọn policy đúng. Thông tin của mỗi cột cho bạn biết tác động của policy.
   - **Availability impact**: Mô tả policy có tránh được tác động tiêu cực tới tính khả dụng bằng cách cấp phát đủ instance để xử lý workload hay không, so với không dùng policy.
   - **Cost impact**: Mô tả policy có tránh được tác động tiêu cực tới chi phí bằng cách không over-provision instance hay không, so với không dùng policy. Khi over-provision quá nhiều, instance bị dùng dưới mức hoặc nhàn rỗi, điều này chỉ làm tăng tác động chi phí.

   Nếu bạn có nhiều policy, một tag **Best prediction** hiển thị cạnh tên của policy cho nhiều lợi ích về tính khả dụng nhất với chi phí thấp hơn. Availability impact được đặt trọng số lớn hơn.
4. (Tùy chọn) Để chọn khoảng thời gian mong muốn cho kết quả khuyến nghị, chọn giá trị từ dropdown **Evaluation period**: **2 days**, **1 week**, **2 weeks**, **4 weeks**, **6 weeks**, hoặc **8 weeks**. Mặc định, evaluation period là hai tuần gần nhất. Evaluation period dài hơn cung cấp nhiều data point hơn cho kết quả khuyến nghị. Tuy nhiên, thêm data point có thể không cải thiện kết quả nếu mẫu tải của bạn đã thay đổi, như sau một giai đoạn nhu cầu bất thường. Trong trường hợp này, bạn có thể có khuyến nghị tập trung hơn bằng cách xem dữ liệu gần đây hơn.

> **Lưu ý**
> Khuyến nghị chỉ được tạo cho các policy ở chế độ **Forecast only**. Tính năng khuyến nghị hoạt động tốt hơn khi policy ở chế độ **Forecast only** suốt evaluation period. Nếu bạn bắt đầu một policy ở chế độ **Forecast and scale** rồi sau đó chuyển sang **Forecast only**, kết quả của policy đó có khả năng bị thiên lệch. Đó là vì policy đã đóng góp vào capacity thực tế.

**💡 Giải thích thêm**

| Cột / tag | Trả lời câu hỏi |
|---|---|
| **Availability impact** | Policy có cấp đủ instance cho workload không? |
| **Cost impact** | Policy có tránh over-provision không? |
| **Best prediction** | Policy tốt nhất trong số nhiều policy (ưu tiên availability) |

- Nên có ≥ 2 policy để so sánh; khuyến nghị chỉ có cho policy ở **Forecast only** (và tốt nhất là ở chế độ đó suốt evaluation period).
- **Evaluation period** mặc định 2 tuần; mẫu tải vừa đổi thì chọn khoảng ngắn hơn.

---

## 2. Xem biểu đồ theo dõi predictive scaling

**📘 Theo docs AWS**

Trên Amazon EC2 Auto Scaling console, bạn có thể xem dự báo của các ngày, tuần hoặc tháng trước để hình dung policy hoạt động tốt thế nào theo thời gian. Bạn cũng có thể dùng thông tin này để đánh giá độ chính xác của dự đoán khi quyết định có để policy scale capacity thực tế hay không.

**Để xem biểu đồ theo dõi predictive scaling trên Amazon EC2 Auto Scaling console**

1. Chọn một policy từ danh sách **Predictive scaling policies**.
2. Trong phần **Monitoring**, bạn có thể xem dự báo quá khứ và tương lai của policy cho load và capacity so với giá trị thực tế. Biểu đồ **Load** cho thấy dự báo tải và giá trị thực tế của load metric bạn đã chọn. Biểu đồ **Capacity** cho thấy số instance được policy dự đoán. Nó cũng bao gồm số instance thực tế đã launch. Đường dọc phân tách giá trị lịch sử với dự báo tương lai. Các biểu đồ này có sẵn ngay sau khi policy được tạo.
3. (Tùy chọn) Để thay đổi lượng dữ liệu lịch sử hiển thị trên biểu đồ, chọn giá trị từ dropdown **Evaluation period** ở đầu trang. Evaluation period không biến đổi dữ liệu trên trang này theo bất kỳ cách nào. Nó chỉ thay đổi lượng dữ liệu lịch sử được hiển thị.

Hình sau cho thấy biểu đồ **Load** và **Capacity** khi dự báo đã được áp dụng nhiều lần. Predictive scaling dự báo tải dựa trên dữ liệu tải lịch sử. Tải mà ứng dụng tạo ra được biểu diễn bằng tổng của CPU utilization, network in/out, request nhận được, hoặc custom metric của mỗi instance trong Auto Scaling group. Predictive scaling tính nhu cầu capacity tương lai dựa trên dự báo tải và target utilization bạn muốn đạt cho scaling metric.

![Biểu đồ predictive scaling](https://docs.aws.amazon.com/autoscaling/ec2/userguide/images/predictive-scaling-graphs.png)

**So sánh dữ liệu trong biểu đồ Load**

Mỗi đường ngang thể hiện một tập data point khác nhau được báo cáo theo khoảng một giờ:

1. **Actual observed load** dùng statistic SUM cho load metric đã chọn để cho thấy tổng tải theo giờ trong quá khứ.
2. **Load predicted by the policy** cho thấy dự đoán tải theo giờ. Dự đoán này dựa trên hai tuần quan sát tải thực tế trước đó.

**So sánh dữ liệu trong biểu đồ Capacity**

Mỗi đường ngang thể hiện một tập data point khác nhau được báo cáo theo khoảng một giờ:

1. **Actual observed capacity** cho thấy capacity thực tế trong quá khứ của Auto Scaling group khi metric [GroupTotalInstances](../10%20-%20Monitor/10-03-02-ec2-auto-scaling-metrics.md#1-auto-scaling-group-metrics) được bật. Capacity này phụ thuộc vào các scaling policy khác và minimum group size trong khoảng thời gian đã chọn.
2. **Capacity predicted by the policy** cho thấy capacity nền (baseline) bạn có thể kỳ vọng có vào đầu mỗi giờ khi policy ở chế độ **Forecast and scale**.
3. **Inferred required capacity** cho thấy capacity lý tưởng để duy trì scaling metric ở target value bạn đã chọn.
4. **Minimum capacity** cho thấy minimum capacity của Auto Scaling group.
5. **Maximum capacity** cho thấy maximum capacity của Auto Scaling group.

Để tính inferred required capacity, AWS bắt đầu bằng giả định mỗi instance được sử dụng như nhau ở một target value chỉ định. Trên thực tế, các instance không được sử dụng như nhau. Tuy nhiên, bằng cách giả định mức sử dụng trải đều giữa các instance, AWS có thể ước lượng khả năng của lượng capacity cần thiết. Nhu cầu capacity sau đó được tính là tỉ lệ nghịch với scaling metric bạn đã dùng cho predictive scaling policy. Nói cách khác, khi capacity tăng, scaling metric giảm cùng tốc độ. Ví dụ, nếu capacity tăng gấp đôi, scaling metric phải giảm một nửa.

Công thức của inferred required capacity:

`sum of (actualCapacityUnits*scalingMetricValue)/(targetUtilization)`

Ví dụ, AWS lấy `actualCapacityUnits` (`10`) và `scalingMetricValue` (`30`) cho một giờ cụ thể. Sau đó AWS lấy `targetUtilization` bạn đã chỉ định trong predictive scaling policy (`60`) và tính inferred required capacity cho cùng giờ đó. Kết quả trả về giá trị `5`. Nghĩa là năm là lượng capacity suy ra cần có để duy trì capacity tỉ lệ nghịch trực tiếp với target value của scaling metric.

> **Lưu ý**
> Có nhiều đòn bẩy để bạn điều chỉnh và cải thiện mức tiết kiệm chi phí và tính khả dụng của ứng dụng.
> - Bạn dùng predictive scaling cho capacity nền và dynamic scaling để xử lý capacity bổ sung. Dynamic scaling hoạt động độc lập với predictive scaling, scale in và out dựa trên mức sử dụng hiện tại. Trước tiên, Amazon EC2 Auto Scaling tính số instance khuyến nghị cho mỗi dynamic scaling policy. Sau đó, nó scale dựa trên policy cho số instance lớn nhất.
> - Để cho phép scale in xảy ra khi tải giảm, Auto Scaling group nên luôn có ít nhất một dynamic scaling policy có bật phần scale in.
> - Bạn có thể cải thiện hiệu năng scaling bằng cách đảm bảo minimum và maximum capacity không quá hạn chế. Một policy có số instance khuyến nghị không nằm trong khoảng minimum và maximum capacity sẽ bị ngăn scale in và out.

**💡 Giải thích thêm**

| Biểu đồ | Đường | Ý nghĩa |
|---|---|---|
| **Load** | Actual observed load | Tổng tải thực tế theo giờ (SUM) |
| **Load** | Load predicted by the policy | Tải dự đoán theo giờ (dựa trên 2 tuần trước) |
| **Capacity** | Actual observed capacity | Capacity thực tế (cần bật `GroupTotalInstances`) |
| **Capacity** | Capacity predicted by the policy | Capacity nền đầu mỗi giờ nếu ở **Forecast and scale** |
| **Capacity** | Inferred required capacity | Capacity lý tưởng để giữ scaling metric ở target |
| **Capacity** | Minimum / Maximum capacity | Giới hạn của group |

Ví dụ công thức của trang: (10 × 30) ÷ 60 = **5** — 10 instance đang ở mức 30 tương đương 5 instance ở mức target 60.

---

## 3. Trang con

- [08-07-03-01 — Monitor metrics with CloudWatch](08-07-03-01-monitor-predictive-scaling-cloudwatch.md)
