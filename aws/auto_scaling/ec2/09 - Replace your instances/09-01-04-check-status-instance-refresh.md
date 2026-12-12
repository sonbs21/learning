# Monitor an instance refresh using the AWS Management Console or AWS CLI

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Monitor an instance refresh using the AWS Management Console or AWS CLI**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/check-status-instance-refresh.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên trạng thái (`Pending`, `InProgress`…), tên tab/cột trên console, lệnh CLI và output giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Theo dõi và kiểm tra trạng thái instance refresh](#1-theo-dõi-và-kiểm-tra-trạng-thái-instance-refresh)
2. [Các trạng thái của instance refresh](#2-các-trạng-thái-của-instance-refresh)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể theo dõi một instance refresh đang diễn ra hoặc tra trạng thái các instance refresh trong sáu tuần gần nhất bằng AWS Management Console hoặc AWS CLI.

---

## 1. Theo dõi và kiểm tra trạng thái instance refresh

**📘 Theo docs AWS**

Để theo dõi và kiểm tra trạng thái của instance refresh, dùng một trong các cách sau:

**Console**

> **Mẹo**
> Trong quy trình này, các cột được nêu tên lẽ ra đã được hiển thị. Để hiển thị cột bị ẩn hoặc đổi số hàng hiển thị, chọn biểu tượng bánh răng ở góc trên bên phải của phần đó để mở preferences modal. Cập nhật thiết lập khi cần rồi chọn **Confirm**.

**Để theo dõi và kiểm tra trạng thái instance refresh (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang.
3. Trên tab **Instance refresh**, dưới **Instance refresh history**, bạn có thể xác định trạng thái request bằng cách xem cột **Status**. Thao tác chuyển sang trạng thái `Pending` trong khi khởi tạo. Sau đó trạng thái sẽ nhanh chóng đổi thành `InProgress`. Khi mọi instance đã được cập nhật, trạng thái đổi thành `Successful`.
4. Bạn có thể theo dõi thêm việc thành công hay thất bại của các activity đang diễn ra bằng cách xem scaling activity của group. Trên tab **Activity**, dưới **Activity history**, khi instance refresh bắt đầu, bạn thấy các mục khi instance bị terminate và một tập mục khác khi instance được launch. Nếu có nhiều scaling activity, bạn có thể xem thêm bằng cách chọn biểu tượng **>** ở đầu activity history. Để biết cách xử lý các vấn đề có thể khiến activity thất bại, xem [Troubleshoot issues in Amazon EC2 Auto Scaling](../16%20-%20Troubleshoot/16-00-troubleshooting.md).
5. (Tùy chọn) Trên tab **Instance management**, dưới **Instances**, bạn có thể xem tiến độ của từng instance cụ thể khi cần.

**AWS CLI**

**Để theo dõi và kiểm tra trạng thái instance refresh (AWS CLI)**

Dùng lệnh [describe-instance-refreshes](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-instance-refreshes.html) sau.

```bash
aws autoscaling describe-instance-refreshes --auto-scaling-group-name my-asg
```

Sau đây là output mẫu.

Các instance refresh được sắp xếp theo thời gian bắt đầu. Các instance refresh vẫn đang diễn ra được mô tả trước.

```json
{
  "InstanceRefreshes":[
    {
      "InstanceRefreshId":"08b91cf7-8fa6-48af-b6a6-d227f40f1b9b",
      "AutoScalingGroupName":"my-asg",
      "Status":"InProgress",
      "StatusReason":"Waiting for instances to warm up before continuing. For example: i-0645704820a8e83ff is warming up.",
      "StartTime":"2023-11-24T16:46:52+00:00",
      "PercentageComplete":50,
      "InstancesToUpdate":0,
      "Preferences":{
        "MaxHealthyPercentage":120,
        "MinHealthyPercentage":90,
        "InstanceWarmup":60,
        "SkipMatching":false,
        "AutoRollback":true,
        "ScaleInProtectedInstances":"Ignore",
        "StandbyInstances":"Ignore"
      }
    },
    {
      "InstanceRefreshId":"0e151305-1e57-4a32-a256-1fd14157c5ec",
      "AutoScalingGroupName":"my-asg",
      "Status":"Successful",
      "StartTime":"2023-11-22T13:53:37+00:00",
      "EndTime":"2023-11-22T13:59:45+00:00",
      "PercentageComplete":100,
      "InstancesToUpdate":0,
      "Preferences":{
        "MaxHealthyPercentage":120,
        "MinHealthyPercentage":90,
        "InstanceWarmup":60,
        "SkipMatching":false,
        "AutoRollback":true,
        "ScaleInProtectedInstances":"Ignore",
        "StandbyInstances":"Ignore"
      }
    }
  ]
}
```

Bạn có thể theo dõi thêm việc thành công hay thất bại của các activity đang diễn ra bằng cách xem scaling activity của group. Scaling activity cũng giúp bạn đi sâu vào chi tiết để xử lý vấn đề với instance refresh. Để biết thêm, xem [Troubleshoot issues in Amazon EC2 Auto Scaling](../16%20-%20Troubleshoot/16-00-troubleshooting.md).

**💡 Giải thích thêm**

| Ở đâu | Xem gì |
|---|---|
| Tab **Instance refresh** → **Instance refresh history** | Cột **Status** |
| Tab **Activity** → **Activity history** | Các mục terminate/launch của refresh |
| Tab **Instance management** | Tiến độ từng instance |
| `describe-instance-refreshes` | `Status`, `StatusReason`, `PercentageComplete`, `Preferences` — refresh đang chạy đứng đầu |

Trong output mẫu: refresh đang chạy ở 50%, `StatusReason` cho biết đang chờ instance warm up.

---

## 2. Các trạng thái của instance refresh

**📘 Theo docs AWS**

Khi bạn bắt đầu instance refresh, nó vào trạng thái **Pending**. Nó chuyển từ **Pending** sang **InProgress** cho tới khi đạt **Successful**, **Failed**, **Cancelled**, **RollbackSuccessful**, hoặc **RollbackFailed**.

Một instance refresh có thể có các trạng thái sau:

| Trạng thái | Mô tả |
|---|---|
| Pending | Request đã được tạo, nhưng instance refresh chưa bắt đầu. |
| InProgress | Instance refresh đang diễn ra. |
| Successful | Instance refresh hoàn tất thành công. |
| Failed | Instance refresh không hoàn tất được. Bạn có thể xử lý sự cố bằng status reason và scaling activity. |
| Cancelling | Một instance refresh đang diễn ra đang bị hủy. |
| Cancelled | Instance refresh đã bị hủy. |
| RollbackInProgress | Instance refresh đang được rollback. |
| RollbackFailed | Rollback không hoàn tất được. Bạn có thể xử lý sự cố bằng status reason và scaling activity. |
| RollbackSuccessful | Rollback hoàn tất thành công. |
| Baking | Đang chờ bake time đã chỉ định sau khi instance refresh cập nhật xong instance. |

**💡 Giải thích thêm**

```
Pending → InProgress → (Baking) → Successful
                    ↘ Failed
                    ↘ Cancelling → Cancelled
                    ↘ RollbackInProgress → RollbackSuccessful / RollbackFailed
```

Trạng thái kết thúc theo trang: **Successful**, **Failed**, **Cancelled**, **RollbackSuccessful**, **RollbackFailed**.
