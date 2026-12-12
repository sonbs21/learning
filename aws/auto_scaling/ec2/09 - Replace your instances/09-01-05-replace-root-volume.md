# Replace root volumes during instance refresh

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Replace root volumes during instance refresh**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/replace-root-volume.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Root volume*, *Replace Root Volume*, tên lifecycle state, lifecycle action, tham số JSON và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-01-00-asg-instance-refresh.md](09-01-00-asg-instance-refresh.md)

---

## Mục lục

1. [Cách hoạt động](#1-cách-hoạt-động)
2. [Yêu cầu](#2-yêu-cầu)
3. [Bắt đầu instance refresh với Replace Root Volume](#3-bắt-đầu-instance-refresh-với-replace-root-volume)
4. [Giới hạn](#4-giới-hạn)
5. [Dùng lifecycle hook với replace root volume](#5-dùng-lifecycle-hook-với-replace-root-volume)

---

## 1. Cách hoạt động

**📘 Theo docs AWS**

Thay root volume cập nhật instance bằng cách chỉ thay root EBS volume trong khi instance vẫn chạy. Việc này loại bỏ nhu cầu launch instance mới và tránh các giới hạn capacity có thể gặp. Quá trình này giữ lại mọi tài nguyên khác của instance, gồm:

- Network interface và địa chỉ IP
- Các EBS volume không phải root
- Instance store volume và dữ liệu
- Security group và IAM role

Trong khi thay root volume, ứng dụng tiếp tục chạy trên instance hiện có. Root volume ban đầu được detach, một root volume mới được tạo từ AMI bạn chỉ định, rồi được attach vào cùng instance đó. Root volume ban đầu được tự động xóa sau khi thay thành công.

Khi bạn dùng replace root volume strategy, instance đi qua các lifecycle state sau:

1. `ReplacingRootVolume` - Bắt đầu thay root volume
2. `ReplacingRootVolume:Wait` - Chờ lifecycle hook hoàn tất (nếu có cấu hình)
3. `ReplacingRootVolume:Proceed` - Tiếp tục thay thế
4. `RootVolumeReplaced` - Thay thế hoàn tất thành công

Sau khi thay root volume xong, Auto Scaling health check các instance đã cập nhật. Nếu thay root volume thất bại cho một instance, Auto Scaling đánh dấu instance đó để terminate và thay bằng một instance mới.

**💡 Giải thích thêm**

```
ReplacingRootVolume → ReplacingRootVolume:Wait (nếu có hook) → ReplacingRootVolume:Proceed → RootVolumeReplaced
   → health check → thất bại thì terminate + thay instance mới
```

---

## 2. Yêu cầu

**📘 Theo docs AWS**

- Auto Scaling group phải dùng mixed instances policy
- Mọi override trong mixed instances policy phải chỉ định `ImageId`
- AMI chỉ được chứa một root volume duy nhất
- Mọi instance phải khớp cấu hình launch template của group
- Bạn phải bắt đầu instance refresh với một desired configuration có mixed instances policy chứa các override `ImageId`.

---

## 3. Bắt đầu instance refresh với Replace Root Volume

**📘 Theo docs AWS**

**Để bắt đầu instance refresh với Replace Root Volume (AWS CLI)**

Dùng lệnh [start-instance-refresh](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/start-instance-refresh.html) sau để bắt đầu instance refresh từ AWS CLI. Bạn có thể chỉ định mọi preference muốn đổi trong một file cấu hình JSON. Khi tham chiếu file cấu hình, cung cấp đường dẫn và tên file như ví dụ sau.

```bash
aws autoscaling start-instance-refresh --cli-input-json file://config.json
```

Nội dung `config.json`:

**Ví dụ**

```json
{
  "AutoScalingGroupName": "my-asg",
  "Strategy" : "ReplaceRootVolume",
  "DesiredConfiguration":{
    "MixedInstancesPolicy":{
      "LaunchTemplate": {
        "LaunchTemplateSpecification": {
          "LaunchTemplateId":"my-launch-template",
          "Version": "1"
        },
        "Overrides": [
          {
            "InstanceType":"c5.large",
            "ImageId":"ami-1234example"
          },
          {
            "InstanceType":"m5.large",
            "ImageId":"ami-2345example"
          }
        ]
      }
    }
  },
  "Preferences": {
    "InstanceWarmup": 60,
    "MinHealthyPercentage": 90,
    "AutoRollback": true,
    "ScaleInProtectedInstances": Ignore,
    "StandbyInstances": Ignore
  }
}
```

Nếu không cung cấp preference, giá trị mặc định được dùng. Để biết thêm, xem [Understand the default values for an instance refresh](09-01-02-understand-instance-refresh-default-values.md).

Output mẫu:

```json
{
    "InstanceRefreshId": "08b91cf7-8fa6-48af-b6a6-d227f40f1b9b"
}
```

**💡 Giải thích thêm**

- Khác với refresh thường: thêm `"Strategy": "ReplaceRootVolume"` và `DesiredConfiguration` có mixed instances policy mà **mỗi** override có `ImageId` (đúng yêu cầu ở mục 2).
- Lỗi của trang gốc: `Ignore` trong `Preferences` không có dấu ngoặc kép nên JSON không hợp lệ; phải là `"Ignore"`. Bản dịch giữ nguyên như trang gốc.

---

## 4. Giới hạn

**📘 Theo docs AWS**

- Bạn không thể bắt đầu instance refresh với Replace Root Volume nếu EC2 Auto Scaling group hoặc desired configuration của instance refresh dùng launch template version `$Latest` hoặc `$Default`.
- Bạn không thể bắt đầu instance refresh với Replace Root Volume trên một Amazon EC2 Auto Scaling Group nếu nó chứa instance có instance type không có trong mixed instances policy.
- Trong instance refresh với Replace Root Volume, bạn chỉ có thể attach instance có type nằm trong mixed instances policy của desired configuration.
- Bạn không thể bắt đầu instance refresh với Replace Root Volume trên EC2 Auto Scaling Group có warm pool.
- Bạn không thể thêm warm pool vào Amazon EC2 Auto Scaling group đang có instance refresh với Replace Root Volume hoạt động.

**💡 Giải thích thêm**

| Không được | Lý do (theo trang) |
|---|---|
| Version `$Latest` / `$Default` | Không hỗ trợ |
| Instance type ngoài mixed instances policy | Không start được; không attach được trong lúc refresh |
| Warm pool | Không start được nếu có; không thêm được khi đang chạy |

---

## 5. Dùng lifecycle hook với replace root volume

**📘 Theo docs AWS**

Instance đang được thay root volume đi theo các lần chuyển vòng đời riêng, cho phép bạn gọi hành động (ví dụ một Lambda function) trước và/hoặc sau khi thay. Để biết thêm về lifecycle state trong khi thay root volume, xem [Lifecycle state transitions for instances undergoing root volume replacement](../07%20-%20Auto%20Scaling%20groups/07-07-01-lifecycle-hooks-overview.md#2-chuyển-trạng-thái-khi-thay-root-volume).

Để biết thêm về việc thêm lifecycle hook, xem [Add lifecycle hooks to your Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-07-05-adding-lifecycle-hooks.md). Để biết thêm về việc hoàn tất lifecycle action, xem [Complete a lifecycle action in an Auto Scaling group](../07%20-%20Auto%20Scaling%20groups/07-07-06-completing-lifecycle-hooks.md).

Trước khi thay root volume, lifecycle hook có thể hữu ích trong các kịch bản sau:

- Bạn muốn tắt ứng dụng một cách êm trước khi root volume bị thay và instance được reboot.
- Bạn muốn chuyển dữ liệu từ root volume sang nơi khác trước khi volume bị thay.

Sau khi thay root volume, lifecycle hook có thể hữu ích trong các kịch bản sau:

- Bạn muốn kiểm tra instance đã hoàn toàn sẵn sàng với AMI mới trước khi bắt đầu nhận traffic.
- Bạn muốn bootstrap dữ liệu ứng dụng trước đây có trên root volume.

Khi thêm lifecycle hook, hãy cân nhắc những điều sau:

- Khi một lifecycle hook được cấu hình cho lifecycle action `autoscaling:EC2_INSTANCE_TERMINATING`, một instance sắp được thay root volume sẽ tạm dừng để thực hiện hành động tùy chỉnh khi đạt trạng thái `ReplacingRootVolume:Wait`.
- Khi một lifecycle hook được cấu hình cho lifecycle action `autoscaling:EC2_INSTANCE_LAUNCHING`, một instance vừa được thay root volume sẽ tạm dừng để thực hiện hành động tùy chỉnh khi đạt trạng thái `Pending:Wait`.

Khi instance đạt wait state, Amazon EC2 Auto Scaling gửi thông báo. Thông báo lifecycle hook của Auto Scaling chứa trường `Action` với giá trị `ReplaceRootVolume` để cho biết instance đang được thay root volume.

Ví dụ của các thông báo này có trong phần EventBridge của hướng dẫn này. Để biết thêm, xem [Instance refresh replace root volume lifecycle events](../11%20-%20Work%20with%20other%20services/11-08-02-instance-refresh-eventbridge-events.md#2-lifecycle-event-của-replace-root-volume-trong-instance-refresh).

**💡 Giải thích thêm**

| Hook | Dừng ở | Dùng để (theo trang) |
|---|---|---|
| `autoscaling:EC2_INSTANCE_TERMINATING` | `ReplacingRootVolume:Wait` (trước khi thay) | Tắt êm ứng dụng; chuyển dữ liệu khỏi root volume |
| `autoscaling:EC2_INSTANCE_LAUNCHING` | `Pending:Wait` (sau khi thay) | Kiểm tra sẵn sàng với AMI mới; bootstrap lại dữ liệu |

Thông báo có `"Action": "ReplaceRootVolume"` để phân biệt với launch/terminate thường.
