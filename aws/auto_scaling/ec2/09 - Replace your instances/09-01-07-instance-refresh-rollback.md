# Undo changes with a manual or auto rollback

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Undo changes with a manual or auto rollback**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/instance-refresh-rollback.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Rollback*, *manual/auto rollback*, *desired configuration*, trạng thái alarm (`ALARM`, `OK`, `INSUFFICIENT_DATA`), tham số JSON và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lưu ý](#1-lưu-ý)
2. [Bắt đầu rollback thủ công](#2-bắt-đầu-rollback-thủ-công)
3. [Bắt đầu instance refresh với auto rollback](#3-bắt-đầu-instance-refresh-với-auto-rollback)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể rollback một instance refresh vẫn đang diễn ra. Bạn không thể rollback sau khi nó đã kết thúc. Tuy nhiên, bạn có thể cập nhật Auto Scaling group lần nữa bằng cách bắt đầu một instance refresh mới.

Khi rollback, Amazon EC2 Auto Scaling thay các instance đã được triển khai tới thời điểm đó. Các instance mới khớp cấu hình bạn lưu lần cuối trên Auto Scaling group trước khi bắt đầu instance refresh.

Amazon EC2 Auto Scaling cung cấp các cách rollback sau:

- Manual rollback: Bạn tự bắt đầu rollback để đảo ngược những gì đã được triển khai tới điểm rollback.
- Auto rollback: Amazon EC2 Auto Scaling tự động đảo ngược những gì đã triển khai nếu instance refresh thất bại vì lý do nào đó hoặc nếu bất kỳ CloudWatch alarm nào bạn chỉ định chuyển sang trạng thái `ALARM`.

**💡 Giải thích thêm**

| | Manual rollback | Auto rollback |
|---|---|---|
| Ai kích hoạt | Bạn | Amazon EC2 Auto Scaling |
| Khi nào | Bất kỳ lúc nào refresh còn đang chạy | Refresh thất bại hoặc alarm chỉ định vào `ALARM` |
| Kết quả | Instance đã triển khai được thay lại theo cấu hình lưu lần cuối trước refresh | Như bên trái |

Refresh đã xong → không rollback được, chỉ có thể start refresh mới.

---

## 1. Lưu ý

**📘 Theo docs AWS**

Các lưu ý sau áp dụng khi dùng rollback:

- Tùy chọn rollback chỉ có nếu bạn chỉ định desired configuration khi bắt đầu instance refresh.
- Bạn chỉ có thể rollback về version trước của launch template nếu version đó là một version đánh số cụ thể. Tùy chọn rollback không có nếu Auto Scaling group được cấu hình dùng launch template version `$Latest` hoặc `$Default`.
- Bạn cũng không thể rollback về một launch template được cấu hình dùng AMI alias từ AWS Systems Manager Parameter Store.
- Cấu hình bạn lưu lần cuối trên Auto Scaling group phải ở trạng thái ổn định. Nếu không ổn định, quy trình rollback vẫn diễn ra, nhưng cuối cùng sẽ thất bại. Cho tới khi bạn xử lý vấn đề, Auto Scaling group có thể ở trạng thái lỗi, không còn launch instance thành công được. Việc này có thể ảnh hưởng tính khả dụng của dịch vụ hoặc ứng dụng.

**💡 Giải thích thêm**

Điều kiện để rollback được, theo trang:

- [x] Có desired configuration khi start refresh
- [x] Group dùng version launch template đánh số (không `$Latest`/`$Default`)
- [x] Launch template không dùng AMI alias từ Parameter Store
- [x] Cấu hình cũ ở trạng thái ổn định (nếu không: rollback chạy rồi thất bại, group có thể không launch được)

---

## 2. Bắt đầu rollback thủ công

**📘 Theo docs AWS**

**Console**

**Để bắt đầu rollback instance refresh thủ công (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.
3. Trên tab **Instance refresh**, trong **Active instance refresh**, chọn **Actions**, **Start rollback**.
4. Khi được hỏi xác nhận, chọn **Confirm**.

**AWS CLI**

**Để bắt đầu rollback instance refresh thủ công (AWS CLI)**

Dùng lệnh [rollback-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/rollback-instance-refresh.html) từ AWS CLI và cung cấp tên Auto Scaling group.

```bash
aws autoscaling rollback-instance-refresh --auto-scaling-group-name my-asg
```

Output mẫu:

```json
{
    "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
}
```

> **Mẹo**
> Nếu lệnh này báo lỗi, hãy đảm bảo bạn đã cập nhật AWS CLI cục bộ lên version mới nhất.

---

## 3. Bắt đầu instance refresh với auto rollback

**📘 Theo docs AWS**

Dùng tính năng auto rollback, bạn có thể tự động rollback instance refresh khi nó thất bại, như khi có lỗi hoặc một Amazon CloudWatch alarm chỉ định chuyển sang trạng thái `ALARM`.

Nếu bạn bật auto rollback, và có lỗi khi thay instance, instance refresh cố hoàn tất mọi lần thay thế trong một giờ trước khi thất bại và rollback. Các lỗi này thường do những thứ như EC2 launch thất bại, health check cấu hình sai, hoặc không bỏ qua hay không cho phép terminate các instance ở trạng thái `Standby` hoặc được bảo vệ khỏi scale in.

Chỉ định CloudWatch alarm là tùy chọn. Để chỉ định một alarm, trước tiên bạn cần tạo nó. Bạn có thể chỉ định metric alarm và composite alarm. Để biết cách tạo alarm, xem [Amazon CloudWatch User Guide](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/). Lấy Elastic Load Balancing metric làm ví dụ, nếu bạn dùng Application Load Balancer, bạn có thể dùng các metric `HTTPCode_ELB_5XX_Count` và `HTTPCode_ELB_4XX_Count`.

**Lưu ý**

- Nếu bạn chỉ định CloudWatch alarm nhưng không bật auto rollback, và trạng thái alarm chuyển sang `ALARM`, instance refresh thất bại mà không rollback.
- Bạn có thể chọn tối đa 10 alarm khi bắt đầu instance refresh.
- Khi chọn CloudWatch alarm, alarm phải ở trạng thái tương thích. Nếu trạng thái alarm là `INSUFFICIENT_DATA` hoặc `ALARM`, bạn nhận lỗi khi cố bắt đầu instance refresh.
- Khi tạo alarm cho Amazon EC2 Auto Scaling dùng, alarm nên bao gồm cách xử lý các data point bị thiếu. Nếu một metric thường xuyên thiếu data point theo thiết kế, trạng thái alarm là `INSUFFICIENT_DATA` trong những khoảng đó. Khi điều này xảy ra, Amazon EC2 Auto Scaling không thể thay instance cho tới khi có data point mới. Để buộc alarm giữ trạng thái `ALARM` hoặc `OK` trước đó, bạn có thể chọn bỏ qua dữ liệu thiếu. Để biết thêm, xem [Configuring how alarms treat missing data](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/AlarmThatSendsEmail.html#alarms-and-missing-data) trong *Amazon CloudWatch User Guide*.

**💡 Giải thích thêm**

| Alarm | Auto rollback | Alarm vào `ALARM` → |
|---|---|---|
| Có | Bật | Thất bại **và** rollback |
| Có | Tắt | Thất bại, **không** rollback |
| Không | Bật | Chỉ rollback khi refresh thất bại (lỗi kéo dài 1 giờ) |

- Tối đa 10 alarm; alarm đang `INSUFFICIENT_DATA` hoặc `ALARM` → không start được.
- Metric hay thiếu data → `INSUFFICIENT_DATA` → refresh không thay được instance → cấu hình bỏ qua missing data.

**Console**

**Để bắt đầu instance refresh với auto rollback (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.
3. Trên tab **Instance refresh**, trong **Active instance refresh**, chọn **Start instance refresh**.
4. Làm theo quy trình [Start an instance refresh (console)](09-01-03-start-instance-refresh.md#1-bắt-đầu-instance-refresh-console) và cấu hình thiết lập instance refresh khi cần.
5. (Tùy chọn) Dưới **Refresh settings**, ở **CloudWatch alarm**, chọn **Enable CloudWatch alarms**, rồi chọn một hoặc nhiều alarm để phát hiện vấn đề và làm thao tác thất bại nếu một alarm chuyển sang trạng thái `ALARM`.
6. Dưới **Rollback settings**, chọn **Enable auto rollback** để tự động rollback một instance refresh thất bại về cấu hình bạn lưu lần cuối trên Auto Scaling group trước khi bắt đầu instance refresh.
7. Xem lại các lựa chọn, rồi chọn **Start instance refresh**.

**AWS CLI**

**Để bắt đầu instance refresh với auto rollback (AWS CLI)**

Dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) và chỉ định `true` cho tùy chọn `AutoRollback` trong `Preferences`.

Ví dụ sau cho thấy cách bắt đầu một instance refresh sẽ tự động rollback nếu có gì thất bại. Thay các giá trị tham số bằng giá trị của bạn.

```bash
aws autoscaling start-instance-refresh --cli-input-json file://config.json
```

Nội dung `config.json`.

```json
{
    "AutoScalingGroupName": "my-asg",
    "DesiredConfiguration": {
      "LaunchTemplate": {
          "LaunchTemplateName": "my-launch-template",
          "Version": "1"
       }
    },
    "Preferences": {
      "AutoRollback": true
    }
}
```

Ngoài ra, để tự động rollback khi instance refresh thất bại hoặc khi một CloudWatch alarm chỉ định ở trạng thái `ALARM`, hãy chỉ định tùy chọn `AlarmSpecification` trong `Preferences` và cung cấp tên alarm, như ví dụ sau. Thay các giá trị tham số bằng giá trị của bạn.

```json
{
    "AutoScalingGroupName": "my-asg",
    "DesiredConfiguration": {
      "LaunchTemplate": {
          "LaunchTemplateName": "my-launch-template",
          "Version": "1"
       }
    },
    "Preferences": {
      "AutoRollback": true,
      "AlarmSpecification": { "Alarms": [ "my-alarm" ] }
    }
}
```

Nếu thành công, lệnh trả về output tương tự như sau.

```json
{
  "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
}
```

> **Mẹo**
> Nếu lệnh này báo lỗi, hãy đảm bảo bạn đã cập nhật AWS CLI cục bộ lên version mới nhất.

**💡 Giải thích thêm**

Hai `config.json` chỉ khác nhau ở `Preferences`:

| Ví dụ | `Preferences` | Rollback khi |
|---|---|---|
| 1 | `"AutoRollback": true` | Refresh thất bại |
| 2 | + `"AlarmSpecification": { "Alarms": [ "my-alarm" ] }` | Refresh thất bại **hoặc** `my-alarm` vào `ALARM` |

Cả hai đều có `DesiredConfiguration` với version đánh số `"1"` — đúng điều kiện ở mục 1.
