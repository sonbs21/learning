# How predictive scaling works

> Nguồn: **Amazon EC2 Auto Scaling User Guide — How predictive scaling works**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/predictive-scaling-policy-overview.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên chế độ (*forecast only*, *forecast and scale*), tên API/thuộc tính (`SchedulingBufferTime`, `MaxCapacityBreachBehavior`…) và tên thiết lập trên console giữ nguyên. Tên Region giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-00-ec2-auto-scaling-predictive-scaling.md](08-07-00-ec2-auto-scaling-predictive-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách hoạt động](#1-cách-hoạt-động)
2. [Giới hạn maximum capacity](#2-giới-hạn-maximum-capacity)
3. [Lưu ý](#3-lưu-ý)
4. [Region được hỗ trợ](#4-region-được-hỗ-trợ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Chủ đề này giải thích cách predictive scaling hoạt động và mô tả những điều cần cân nhắc khi tạo predictive scaling policy.

---

## 1. Cách hoạt động

**📘 Theo docs AWS**

Để dùng predictive scaling, hãy tạo một predictive scaling policy chỉ định CloudWatch metric cần theo dõi và phân tích. Để predictive scaling bắt đầu dự báo giá trị tương lai, metric này phải có ít nhất 24 giờ dữ liệu.

Sau khi bạn tạo policy, predictive scaling bắt đầu phân tích dữ liệu metric của tối đa 14 ngày qua để nhận diện các mẫu. Nó dùng phân tích này để tạo ra dự báo theo giờ về nhu cầu capacity cho 48 giờ tới. Dự báo được cập nhật mỗi 6 giờ bằng dữ liệu CloudWatch mới nhất. Khi có dữ liệu mới, predictive scaling có thể liên tục cải thiện độ chính xác của các dự báo tương lai.

Khi bạn bật predictive scaling lần đầu, nó chạy ở chế độ *forecast only*. Ở chế độ này, nó tạo dự báo capacity nhưng không thực sự scale Auto Scaling group dựa trên các dự báo đó. Điều này cho phép bạn đánh giá độ chính xác và mức phù hợp của dự báo. Bạn có thể xem dữ liệu dự báo bằng API operation `GetPredictiveScalingForecast` hoặc AWS Management Console.

Sau khi xem xét dữ liệu dự báo và quyết định bắt đầu scale dựa trên dữ liệu đó, hãy chuyển scaling policy sang chế độ *forecast and scale*. Ở chế độ này:

- Nếu dự báo cho thấy tải tăng, Amazon EC2 Auto Scaling sẽ tăng capacity bằng cách scale out.
- Nếu dự báo cho thấy tải giảm, nó sẽ **không** scale in để gỡ capacity. Nếu bạn muốn gỡ capacity không còn cần, bạn phải tạo dynamic scaling policy.

Mặc định, Amazon EC2 Auto Scaling scale Auto Scaling group vào đầu mỗi giờ dựa trên dự báo cho giờ đó. Bạn có thể tùy chọn chỉ định thời điểm bắt đầu sớm hơn bằng thuộc tính `SchedulingBufferTime` trong API operation `PutScalingPolicy` hoặc thiết lập **Pre-launch instances** trong AWS Management Console. Việc này khiến Amazon EC2 Auto Scaling launch instance mới trước nhu cầu được dự báo, cho chúng thời gian boot và sẵn sàng xử lý traffic.

Để hỗ trợ launch instance mới trước nhu cầu được dự báo, AWS **rất khuyến nghị** bạn bật *default instance warmup* cho Auto Scaling group. Thiết lập này chỉ định một khoảng thời gian sau scale-out activity, trong đó Amazon EC2 Auto Scaling sẽ không scale in, ngay cả khi dynamic scaling policy cho thấy capacity nên giảm. Điều này giúp bạn đảm bảo instance mới launch có đủ thời gian để bắt đầu phục vụ traffic tăng thêm trước khi bị cân nhắc cho thao tác scale in. Để biết thêm, xem [Set the default instance warmup for an Auto Scaling group](08-03-00-ec2-auto-scaling-default-instance-warmup.md).

**💡 Giải thích thêm**

Các con số của trang:

| | Giá trị |
|---|---|
| Dữ liệu tối thiểu để bắt đầu dự báo | 24 giờ |
| Dữ liệu quá khứ được phân tích | Tối đa 14 ngày |
| Dự báo | Theo giờ, cho 48 giờ tới |
| Tần suất cập nhật dự báo | Mỗi 6 giờ |

| Chế độ | Tạo dự báo | Scale out | Scale in |
|---|---|---|---|
| *forecast only* (mặc định khi mới bật) | Có | Không | Không |
| *forecast and scale* | Có | Có | **Không** — cần dynamic scaling policy |

Thời điểm scale: đầu mỗi giờ; muốn sớm hơn thì dùng `SchedulingBufferTime` / **Pre-launch instances**, kèm default instance warmup để instance mới không bị scale in quá sớm.

---

## 2. Giới hạn maximum capacity

**📘 Theo docs AWS**

Auto Scaling group có thiết lập maximum capacity giới hạn số EC2 instance tối đa có thể được launch cho group. Mặc định, khi scaling policy được đặt, chúng không thể tăng capacity cao hơn maximum capacity.

Ngoài ra, bạn có thể cho phép maximum capacity của group tự động tăng nếu capacity dự báo tiến gần hoặc vượt maximum capacity của Auto Scaling group. Để bật hành vi này, dùng các thuộc tính `MaxCapacityBreachBehavior` và `MaxCapacityBuffer` trong API operation `PutScalingPolicy` hoặc thiết lập **Max capacity behavior** trong AWS Management Console.

> **Cảnh báo**
> Hãy thận trọng khi cho phép maximum capacity tự động tăng. Việc này có thể dẫn tới launch nhiều instance hơn dự định nếu maximum capacity đã tăng không được theo dõi và quản lý. Maximum capacity đã tăng sau đó trở thành maximum capacity bình thường mới của Auto Scaling group cho tới khi bạn cập nhật thủ công. Maximum capacity **không** tự động giảm về maximum ban đầu.

**💡 Giải thích thêm**

| Thiết lập | Hành vi khi dự báo chạm/vượt max |
|---|---|
| Mặc định | Không vượt max |
| `MaxCapacityBreachBehavior` + `MaxCapacityBuffer` / **Max capacity behavior** | Tự nâng max — và max mới **giữ nguyên** tới khi bạn tự sửa |

---

## 3. Lưu ý

**📘 Theo docs AWS**

- Xác nhận predictive scaling có phù hợp với workload của bạn không. Một workload phù hợp với predictive scaling nếu nó thể hiện các mẫu tải lặp lại đặc trưng theo ngày trong tuần hoặc giờ trong ngày. Để kiểm tra điều này, cấu hình predictive scaling policy ở chế độ *forecast only* rồi tham khảo các khuyến nghị trên console. Amazon EC2 Auto Scaling cung cấp khuyến nghị dựa trên quan sát về hiệu năng tiềm năng của policy. Hãy đánh giá dự báo và các khuyến nghị trước khi để predictive scaling chủ động scale ứng dụng.
- Predictive scaling cần ít nhất 24 giờ dữ liệu lịch sử để bắt đầu dự báo. Tuy nhiên, dự báo hiệu quả hơn nếu dữ liệu lịch sử trải dài trọn hai tuần. Nếu bạn cập nhật ứng dụng bằng cách tạo Auto Scaling group mới và xóa group cũ, thì Auto Scaling group mới cần 24 giờ dữ liệu tải lịch sử trước khi predictive scaling có thể bắt đầu tạo dự báo lại. Bạn có thể dùng custom metric để tổng hợp metric qua cả Auto Scaling group cũ và mới. Nếu không, bạn có thể phải chờ vài ngày để có dự báo chính xác hơn.
- Chọn một load metric thể hiện chính xác toàn bộ tải của ứng dụng và là khía cạnh quan trọng nhất của ứng dụng để scale theo.
- Dùng dynamic scaling cùng predictive scaling giúp bạn bám sát đường cong nhu cầu của ứng dụng, scale in trong giai đoạn traffic thấp và scale out khi traffic cao hơn dự kiến. Khi nhiều scaling policy cùng hoạt động, mỗi policy xác định desired capacity một cách độc lập, và desired capacity được đặt bằng giá trị **lớn nhất** trong số đó. Ví dụ, nếu cần 10 instance để giữ target utilization trong một target tracking scaling policy, và cần 8 instance để giữ target utilization trong một predictive scaling policy, thì desired capacity của group được đặt là 10. Nếu bạn mới làm quen với dynamic scaling, AWS khuyến nghị dùng target tracking scaling policy. Để biết thêm, xem [Dynamic scaling for Amazon EC2 Auto Scaling](08-06-00-as-scale-based-on-demand.md).
- Một giả định cốt lõi của predictive scaling là Auto Scaling group đồng nhất và mọi instance có capacity bằng nhau. Nếu điều này không đúng với group của bạn, capacity dự báo có thể không chính xác. Do đó, hãy thận trọng khi tạo predictive scaling policy cho [mixed instances group](../07%20-%20Auto%20Scaling%20groups/07-01-03-00-ec2-auto-scaling-mixed-instances-groups.md), vì các instance thuộc type khác nhau có thể được cấp phát với capacity không bằng nhau. Sau đây là một số ví dụ capacity dự báo sẽ không chính xác:
  - Predictive scaling policy dựa trên CPU utilization, nhưng số vCPU trên mỗi Auto Scaling instance khác nhau giữa các instance type.
  - Predictive scaling policy dựa trên network in hoặc network out, nhưng network bandwidth throughput của mỗi Auto Scaling instance khác nhau giữa các instance type. Ví dụ, instance type M5 và M5n tương tự nhau, nhưng instance type M5n cung cấp network throughput cao hơn đáng kể.

**💡 Giải thích thêm**

| Lưu ý | Ý chính |
|---|---|
| Phù hợp? | Cần mẫu tải lặp lại theo ngày trong tuần / giờ trong ngày; thử bằng *forecast only* + xem khuyến nghị trên console |
| Dữ liệu | Tối thiểu 24 giờ, tốt nhất 2 tuần; tạo group mới thay group cũ → đếm lại từ đầu (trừ khi dùng custom metric gộp cả hai) |
| Metric | Thể hiện toàn bộ tải, khía cạnh quan trọng nhất |
| Kết hợp dynamic scaling | Desired = **max** của các policy (ví dụ: target tracking 10, predictive 8 → 10) |
| Mixed instances group | Instance không đồng đều (vCPU, băng thông mạng) → dự báo có thể sai |

---

## 4. Region được hỗ trợ

**📘 Theo docs AWS**

- US East (N. Virginia)
- US East (Ohio)
- US West (N. California)
- US West (Oregon)
- Africa (Cape Town)
- Asia Pacific (Hong Kong)
- Asia Pacific (Hyderabad)
- Asia Pacific (Jakarta)
- Asia Pacific (Melbourne)
- Asia Pacific (Mumbai)
- Asia Pacific (Osaka)
- Asia Pacific (Seoul)
- Asia Pacific (Singapore)
- Asia Pacific (Sydney)
- Asia Pacific (Tokyo)
- Canada (Central)
- Canada West (Calgary)
- China (Beijing)
- China (Ningxia)
- Europe (Frankfurt)
- Europe (Ireland)
- Europe (London)
- Europe (Milan)
- Europe (Paris)
- Europe (Spain)
- Europe (Stockholm)
- Europe (Zurich)
- Israel (Tel Aviv)
- Middle East (Bahrain)
- Middle East (UAE)
- South America (São Paulo)
- AWS GovCloud (US-East)
- AWS GovCloud (US-West)
