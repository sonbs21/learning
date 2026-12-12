# Override forecast values using scheduled actions

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Override forecast values using scheduled actions**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/predictive-scaling-overriding-forecast-capacity.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Scheduled action*, *forecast*, *cron expression*, tên trường trên console, lệnh CLI và JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [08-07-00-ec2-auto-scaling-predictive-scaling.md](08-07-00-ec2-auto-scaling-predictive-scaling.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bước 1: (Tùy chọn) Phân tích dữ liệu time series](#1-bước-1-tùy-chọn-phân-tích-dữ-liệu-time-series)
2. [Bước 2: Tạo hai scheduled action](#2-bước-2-tạo-hai-scheduled-action)
   - [2.1 Scale theo lịch lặp lại](#21-scale-theo-lịch-lặp-lại)
   - [2.2 Xem thêm](#22-xem-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Đôi khi, bạn có thể có thông tin bổ sung về nhu cầu tương lai của ứng dụng mà phép tính dự báo không thể tính tới. Ví dụ, phép tính dự báo có thể đánh giá thấp capacity cần cho một sự kiện marketing sắp tới. Bạn có thể dùng scheduled action để tạm thời ghi đè dự báo trong các khoảng thời gian tương lai. Scheduled action có thể chạy định kỳ, hoặc vào một ngày giờ cụ thể khi có biến động nhu cầu một lần.

Ví dụ, bạn có thể tạo một scheduled action với minimum capacity cao hơn giá trị được dự báo. Khi chạy, Amazon EC2 Auto Scaling cập nhật minimum capacity của Auto Scaling group. Vì predictive scaling tối ưu cho capacity, một scheduled action có minimum capacity cao hơn giá trị dự báo sẽ được tôn trọng. Điều này ngăn capacity thấp hơn mong đợi. Để ngừng ghi đè dự báo, dùng scheduled action thứ hai để đưa minimum capacity về thiết lập ban đầu.

Quy trình sau phác thảo các bước ghi đè dự báo trong các khoảng thời gian tương lai.

> **Quan trọng**
> Chủ đề này giả định bạn đang cố ghi đè dự báo để scale tới capacity **cao hơn** mức được dự báo. Nếu bạn cần tạm thời giảm capacity mà không bị predictive scaling policy can thiệp, hãy dùng chế độ *forecast only* thay thế. Khi ở chế độ forecast only, predictive scaling tiếp tục tạo dự báo nhưng sẽ không tự động tăng capacity. Khi đó bạn có thể theo dõi mức sử dụng tài nguyên và tự giảm kích thước group khi cần. Để biết thêm về scale thủ công, xem [Manual scaling for Amazon EC2 Auto Scaling](08-04-ec2-auto-scaling-scaling-manually.md).

**💡 Giải thích thêm**

| Muốn | Cách |
|---|---|
| Capacity **cao hơn** dự báo trong một khoảng thời gian | 2 scheduled action: nâng **Min** lúc bắt đầu, trả **Min** về cũ lúc kết thúc |
| Tạm **giảm** capacity | Chuyển policy sang *forecast only*, rồi giảm thủ công |

Cơ chế: predictive scaling không bao giờ đẩy capacity xuống dưới **Min**, nên nâng Min là cách ép capacity cao hơn dự báo.

---

## 1. Bước 1: (Tùy chọn) Phân tích dữ liệu time series

**📘 Theo docs AWS**

Bắt đầu bằng việc phân tích dữ liệu time series của dự báo. Đây là bước tùy chọn, nhưng hữu ích nếu bạn muốn hiểu chi tiết dự báo.

1. **Lấy dự báo**

   Sau khi dự báo được tạo, bạn có thể query một khoảng thời gian cụ thể trong dự báo. Mục tiêu của query là có cái nhìn đầy đủ về dữ liệu time series của một khoảng thời gian cụ thể.

   Query của bạn có thể gồm tối đa hai ngày dữ liệu dự báo tương lai. Nếu bạn đã dùng predictive scaling một thời gian, bạn cũng có thể truy cập dữ liệu dự báo trong quá khứ. Tuy nhiên, khoảng thời gian tối đa giữa start time và end time là 30 ngày.

   Để lấy dự báo bằng lệnh AWS CLI [get-predictive-scaling-forecast](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/get-predictive-scaling-forecast.html), cung cấp các tham số sau trong lệnh:
   - Nhập tên Auto Scaling group vào tham số `--auto-scaling-group-name`.
   - Nhập tên policy vào tham số `--policy-name`.
   - Nhập start time vào tham số `--start-time` để chỉ trả về dữ liệu dự báo từ thời điểm chỉ định trở đi.
   - Nhập end time vào tham số `--end-time` để chỉ trả về dữ liệu dự báo trước thời điểm chỉ định.

   ```bash
   aws autoscaling get-predictive-scaling-forecast --auto-scaling-group-name my-asg \
       --policy-name cpu40-predictive-scaling-policy \
       --start-time "2021-05-19T17:00:00Z" \
       --end-time "2021-05-19T23:00:00Z"
   ```

   Nếu thành công, lệnh trả về dữ liệu tương tự ví dụ sau.

   ```json
   {
       "LoadForecast": [
           {
               "Timestamps": [
                   "2021-05-19T17:00:00+00:00",
                   "2021-05-19T18:00:00+00:00",
                   "2021-05-19T19:00:00+00:00",
                   "2021-05-19T20:00:00+00:00",
                   "2021-05-19T21:00:00+00:00",
                   "2021-05-19T22:00:00+00:00",
                   "2021-05-19T23:00:00+00:00"
               ],
               "Values": [
                   153.0655799339254,
                   128.8288551285919,
                   107.1179447150675,
                   197.3601844551528,
                   626.4039934516954,
                   596.9441277518481,
                   677.9675713779869
               ],
               "MetricSpecification": {
                   "TargetValue": 40.0,
                   "PredefinedMetricPairSpecification": {
                       "PredefinedMetricType": "ASGCPUUtilization"
                   }
               }
           }
       ],
       "CapacityForecast": {
           "Timestamps": [
               "2021-05-19T17:00:00+00:00",
               "2021-05-19T18:00:00+00:00",
               "2021-05-19T19:00:00+00:00",
               "2021-05-19T20:00:00+00:00",
               "2021-05-19T21:00:00+00:00",
               "2021-05-19T22:00:00+00:00",
               "2021-05-19T23:00:00+00:00"
           ],
           "Values": [
               2.0,
               2.0,
               2.0,
               2.0,
               4.0,
               4.0,
               4.0
           ]
       },
       "UpdateTime": "2021-05-19T01:52:50.118000+00:00"
   }
   ```

   Response gồm hai dự báo: `LoadForecast` và `CapacityForecast`. `LoadForecast` cho thấy dự báo tải theo giờ. `CapacityForecast` cho thấy giá trị dự báo của capacity cần theo từng giờ để xử lý tải dự báo trong khi duy trì `TargetValue` 40.0 (CPU utilization trung bình 40%).
2. **Xác định khoảng thời gian mục tiêu**

   Xác định giờ hoặc các giờ mà biến động nhu cầu một lần sẽ xảy ra. Hãy nhớ rằng ngày giờ hiển thị trong dự báo là UTC.

**💡 Giải thích thêm**

Đọc output mẫu theo giờ (UTC):

| Giờ | 17 | 18 | 19 | 20 | 21 | 22 | 23 |
|---|---|---|---|---|---|---|---|
| `LoadForecast` (làm tròn) | 153 | 129 | 107 | 197 | 626 | 597 | 678 |
| `CapacityForecast` | 2 | 2 | 2 | 2 | 4 | 4 | 4 |

Giới hạn query: tương lai tối đa 2 ngày; khoảng start–end tối đa 30 ngày.

---

## 2. Bước 2: Tạo hai scheduled action

**📘 Theo docs AWS**

Tiếp theo, tạo hai scheduled action cho khoảng thời gian cụ thể mà ứng dụng sẽ có tải cao hơn dự báo. Ví dụ, nếu bạn có một sự kiện marketing sẽ đưa traffic tới site trong một khoảng thời gian giới hạn, bạn có thể lên lịch một action một lần để cập nhật minimum capacity khi sự kiện bắt đầu. Sau đó, lên lịch một action khác để đưa minimum capacity về thiết lập ban đầu khi sự kiện kết thúc.

**Để tạo hai scheduled action cho sự kiện một lần (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Automatic scaling**, trong **Scheduled actions**, chọn **Create scheduled action**.
4. Điền các thiết lập scheduled action sau:
   1. Nhập **Name** cho scheduled action.
   2. Ở **Min**, nhập minimum capacity mới cho Auto Scaling group. **Min** phải nhỏ hơn hoặc bằng maximum size của group. Nếu giá trị **Min** lớn hơn maximum size của group, bạn phải cập nhật **Max**.
   3. Ở **Recurrence**, chọn **Once**.
   4. Ở **Time zone**, chọn một time zone. Nếu không chọn time zone, `ETC/UTC` được dùng mặc định.
   5. Định nghĩa **Specific start time**.
5. Chọn **Create**.

   Console hiển thị các scheduled action của Auto Scaling group.
6. Cấu hình scheduled action thứ hai để đưa minimum capacity về thiết lập ban đầu vào cuối sự kiện. Predictive scaling chỉ có thể scale capacity khi giá trị bạn đặt cho **Min** thấp hơn giá trị dự báo.

**Để tạo hai scheduled action cho sự kiện một lần (AWS CLI)**

Để dùng AWS CLI tạo scheduled action, dùng lệnh [put-scheduled-update-group-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scheduled-update-group-action.html).

Ví dụ, hãy định nghĩa một lịch duy trì minimum capacity ba instance vào ngày 19 tháng 5 lúc 5:00 PM trong tám giờ. Các lệnh sau cho thấy cách triển khai kịch bản này.

Lệnh [put-scheduled-update-group-action](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/put-scheduled-update-group-action.html) đầu tiên ra lệnh cho Amazon EC2 Auto Scaling cập nhật minimum capacity của Auto Scaling group chỉ định lúc 5:00 PM UTC ngày 19 tháng 5 năm 2021.

```bash
aws autoscaling put-scheduled-update-group-action --scheduled-action-name my-event-start \
  --auto-scaling-group-name my-asg --start-time "2021-05-19T17:00:00Z" --minimum-capacity 3
```

Lệnh thứ hai ra lệnh cho Amazon EC2 Auto Scaling đặt minimum capacity của group là một lúc 1:00 AM UTC ngày 20 tháng 5 năm 2021.

```bash
aws autoscaling put-scheduled-update-group-action --scheduled-action-name my-event-end \
  --auto-scaling-group-name my-asg --start-time "2021-05-20T01:00:00Z" --minimum-capacity 1
```

Sau khi bạn thêm các scheduled action này vào Auto Scaling group, Amazon EC2 Auto Scaling làm như sau:

- Lúc 5:00 PM UTC ngày 19 tháng 5 năm 2021, scheduled action đầu tiên chạy. Nếu group hiện có ít hơn ba instance, group scale out lên ba instance. Trong thời gian này và tám giờ tiếp theo, Amazon EC2 Auto Scaling có thể tiếp tục scale out nếu capacity dự đoán cao hơn capacity thực tế hoặc nếu có một dynamic scaling policy đang có hiệu lực.
- Lúc 1:00 AM UTC ngày 20 tháng 5 năm 2021, scheduled action thứ hai chạy. Action này đưa minimum capacity về thiết lập ban đầu vào cuối sự kiện.

**💡 Giải thích thêm**

```
19/05 17:00 UTC  my-event-start  → Min = 3   (group < 3 instance thì scale out lên 3)
   ... 8 giờ: vẫn có thể scale out thêm theo dự báo hoặc dynamic scaling policy ...
20/05 01:00 UTC  my-event-end    → Min = 1   (về thiết lập ban đầu)
```

Ghi chú về chính trang gốc: bước 4.4 của console ghi time zone mặc định là `ETC/UTC` (chữ hoa). Bản dịch giữ nguyên như trang gốc.

### 2.1 Scale theo lịch lặp lại

**📘 Theo docs AWS**

Để ghi đè dự báo cho cùng một khoảng thời gian mỗi tuần, hãy tạo hai scheduled action và cung cấp logic ngày giờ bằng một cron expression.

Định dạng cron expression gồm năm trường cách nhau bởi khoảng trắng: [Minute] [Hour] [Day_of_Month] [Month_of_Year] [Day_of_Week]. Các trường có thể chứa bất kỳ giá trị hợp lệ nào, kể cả ký tự đặc biệt.

Ví dụ, cron expression sau chạy action vào mỗi thứ Ba lúc 6:30 AM. Dấu sao được dùng làm wildcard để khớp mọi giá trị của một trường.

```
30 6 * * 2
```

### 2.2 Xem thêm

**📘 Theo docs AWS**

Để biết thêm về cách tạo, liệt kê, sửa và xóa scheduled action, xem [Scheduled scaling for Amazon EC2 Auto Scaling](08-05-00-ec2-auto-scaling-scheduled-scaling.md).
