# Replace Auto Scaling instances based on maximum instance lifetime

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Replace Auto Scaling instances based on maximum instance lifetime**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/asg-max-instance-lifetime.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - *Maximum instance lifetime*, *instance scale-in protection*, *instance maintenance policy*, tham số JSON và lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [09-00-ec2-auto-scaling-group-replacing-instances.md](09-00-ec2-auto-scaling-group-replacing-instances.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lưu ý](#1-lưu-ý)
2. [Đặt maximum instance lifetime](#2-đặt-maximum-instance-lifetime)
3. [Giới hạn](#3-giới-hạn)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Maximum instance lifetime chỉ định khoảng thời gian tối đa (tính bằng giây) một instance có thể in service trước khi bị terminate và thay thế. Một trường hợp dùng phổ biến có thể là yêu cầu thay instance theo lịch vì chính sách bảo mật nội bộ hoặc kiểm soát tuân thủ bên ngoài.

Bạn phải chỉ định giá trị ít nhất 86.400 giây (một ngày). Để xóa giá trị đã đặt trước đó, chỉ định giá trị mới là 0. Thiết lập này áp dụng cho mọi instance hiện tại và tương lai trong Auto Scaling group.

**💡 Giải thích thêm**

| Giá trị | Ý nghĩa |
|---|---|
| ≥ 86400 | Tuổi tối đa của instance (≥ 1 ngày) |
| 0 | Xóa thiết lập |
| < 86400 (khác 0) | Không hợp lệ |

---

## 1. Lưu ý

**📘 Theo docs AWS**

Sau đây là những lưu ý khi dùng tính năng này:

- Mỗi khi một instance cũ được thay và một instance mới launch, instance mới dùng launch template hoặc launch configuration hiện đang gắn với Auto Scaling group. Nếu launch template hoặc launch configuration chỉ định Amazon Machine Image (AMI) ID của một version khác của ứng dụng, version ứng dụng này sẽ được triển khai tự động.
- Đặt maximum instance lifetime quá thấp có thể khiến instance bị thay nhanh hơn mong muốn. Amazon EC2 Auto Scaling thường thay instance từng cái một, có khoảng dừng giữa các lần thay. Tuy nhiên, nếu maximum instance lifetime chỉ định không đủ thời gian để thay từng instance riêng lẻ, Amazon EC2 Auto Scaling phải thay nhiều hơn một instance mỗi lần. Nhiều instance có thể bị thay cùng lúc, tới 10 phần trăm current capacity của Auto Scaling group. Để tránh thay quá nhiều instance cùng lúc, hãy đặt maximum instance lifetime dài hơn hoặc dùng instance scale-in protection để tạm thời ngăn từng instance bị terminate. Để biết thêm, xem [Use instance scale-in protection to control instance termination](../08%20-%20Scale%20your%20group/08-08-03-ec2-auto-scaling-instance-protection.md).
- Mặc định, Amazon EC2 Auto Scaling tạo một scaling activity mới để terminate instance rồi terminate nó. Trong khi instance đang terminate, một scaling activity khác launch instance mới. Bạn có thể đổi hành vi này thành launch trước khi terminate bằng instance maintenance policy. Để biết thêm, xem [Instance maintenance policies](../07%20-%20Auto%20Scaling%20groups/07-06-00-ec2-auto-scaling-instance-maintenance-policy.md).

**💡 Giải thích thêm**

| Lưu ý | Theo trang |
|---|---|
| Instance thay thế dùng gì | Launch template / launch configuration **hiện tại** của group → AMI mới tự được triển khai |
| Lifetime quá thấp | Thay nhiều instance cùng lúc, tới 10% current capacity → đặt dài hơn hoặc dùng scale-in protection |
| Thứ tự mặc định | Terminate rồi launch → đổi sang launch trước bằng instance maintenance policy |

---

## 2. Đặt maximum instance lifetime

**📘 Theo docs AWS**

Khi tạo Auto Scaling group trên console, bạn không thể đặt maximum instance lifetime. Tuy nhiên, sau khi group được tạo, bạn có thể sửa nó để đặt maximum instance lifetime.

**Để đặt maximum instance lifetime cho group (console)**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/), và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**, hiển thị thông tin về group bạn đã chọn.
3. Trên tab **Details**, chọn **Advanced configurations**, **Edit**.
4. Ở **Maximum instance lifetime**, nhập số giây tối đa một instance có thể in service.
5. Chọn **Update**.

Trên tab **Activity**, dưới **Activity history**, bạn có thể xem việc thay instance trong group qua toàn bộ lịch sử của nó.

**Để đặt maximum instance lifetime cho group (AWS CLI)**

Bạn cũng có thể dùng AWS CLI để đặt maximum instance lifetime cho Auto Scaling group mới hoặc hiện có.

Với Auto Scaling group mới, dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html).

```bash
aws autoscaling create-auto-scaling-group --cli-input-json file://~/config.json
```

Sau đây là một file `config.json` mẫu cho thấy maximum instance lifetime là `2592000` giây (30 ngày).

```json
{
    "AutoScalingGroupName": "my-asg",
    "LaunchTemplate": {
        "LaunchTemplateName": "my-launch-template",
        "Version": "$Default"
    },
    "MinSize": 1,
    "MaxSize": 5,
    "MaxInstanceLifetime": 2592000,
    "VPCZoneIdentifier": "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782",
    "Tags": []
}
```

Với Auto Scaling group hiện có, dùng lệnh [update-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/update-auto-scaling-group.html).

```bash
aws autoscaling update-auto-scaling-group --auto-scaling-group-name my-existing-asg --max-instance-lifetime 2592000
```

**Để kiểm tra maximum instance lifetime của Auto Scaling group**

Dùng lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html).

```bash
aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
```

**💡 Giải thích thêm**

| | Console | CLI |
|---|---|---|
| Group mới | Không đặt được | `create-auto-scaling-group` với `"MaxInstanceLifetime"` |
| Group hiện có | **Details** → **Advanced configurations** → **Edit** | `update-auto-scaling-group --max-instance-lifetime` |
| Kiểm tra | Tab **Activity** (lịch sử thay) | `describe-auto-scaling-groups` |

---

## 3. Giới hạn

**📘 Theo docs AWS**

- **Maximum lifetime không đảm bảo chính xác cho mọi instance**: Không đảm bảo instance chỉ bị thay đúng lúc hết thời hạn tối đa. Trong một số tình huống, Amazon EC2 Auto Scaling có thể cần bắt đầu thay instance ngay sau khi bạn cập nhật tham số maximum instance lifetime. Lý do của hành vi này là để tránh thay mọi instance cùng lúc.
- **Instance scale-in protection được tôn trọng**: Amazon EC2 Auto Scaling cung cấp instance scale-in protection để giúp bạn kiểm soát instance nào nó có thể terminate. Khi bảo vệ này được bật trên một instance, Amazon EC2 Auto Scaling sẽ không terminate instance đó ngay cả khi nó đã đạt maximum instance lifetime.
- **Instance bị terminate trước khi launch**: Khi Auto Scaling group chỉ có một instance, tính năng maximum instance lifetime có thể gây gián đoạn dịch vụ (outage) vì mặc định Amazon EC2 Auto Scaling terminate một instance rồi mới launch instance mới. Để đổi hành vi này thành launch trước khi terminate, xem [Instance maintenance policies](../07%20-%20Auto%20Scaling%20groups/07-06-00-ec2-auto-scaling-instance-maintenance-policy.md).

**💡 Giải thích thêm**

- Thay có thể bắt đầu **ngay** sau khi cập nhật tham số, không đợi đủ tuổi — để rải đều việc thay.
- Instance có scale-in protection → không bị thay dù quá tuổi.
- Group 1 instance + mặc định terminate-trước → outage; dùng instance maintenance policy để launch trước.
