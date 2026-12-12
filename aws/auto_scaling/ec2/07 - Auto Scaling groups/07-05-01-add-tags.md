# Tag your Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tag your Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/add-tags.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tham số (`PropagateAtLaunch`…) và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-05-00-ec2-auto-scaling-tagging.md](07-05-00-ec2-auto-scaling-tagging.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Thêm hoặc sửa tag (console)](#1-thêm-hoặc-sửa-tag-console)
2. [Thêm hoặc sửa tag (AWS CLI)](#2-thêm-hoặc-sửa-tag-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi thêm tag vào Auto Scaling group, bạn có thể chỉ định tag đó có được thêm vào các instance launch trong Auto Scaling group hay không. Nếu bạn sửa một tag, phiên bản đã cập nhật của tag sẽ được thêm vào các instance launch trong Auto Scaling group **sau** thay đổi. Nếu bạn tạo hoặc sửa tag cho Auto Scaling group, các thay đổi này **không** được áp dụng cho instance đang chạy trong Auto Scaling group.

**💡 Giải thích thêm**

Thêm hay sửa tag trên group chỉ ảnh hưởng **instance launch về sau**. Instance đang chạy giữ nguyên tag cũ.

---

## 1. Thêm hoặc sửa tag (console)

**📘 Theo docs AWS**

**Để tag Auto Scaling group lúc tạo**

Khi dùng Amazon EC2 console để tạo Auto Scaling group, bạn có thể chỉ định tag key và value ở trang **Add tags** của wizard Create Auto Scaling group. Để propagate một tag sang các instance launch trong Auto Scaling group, hãy giữ tùy chọn **Tag new instances** của tag đó được chọn. Nếu không, bạn có thể bỏ chọn.

**Để thêm hoặc sửa tag cho Auto Scaling group đang có**

1. Mở Amazon EC2 console tại <https://console.aws.amazon.com/ec2/>, và chọn **Auto Scaling Groups** ở navigation pane.
2. Chọn check box cạnh Auto Scaling group.

   Một split pane mở ra ở cuối trang **Auto Scaling groups**.
3. Ở tab **Details**, chọn **Tags**, **Edit**.
4. Để sửa tag đang có, sửa **Key** và **Value**.
5. Để thêm tag mới, chọn **Add tag** và sửa **Key** và **Value**. Bạn có thể giữ **Tag new instances** được chọn để tự động thêm tag vào các instance launch trong Auto Scaling group, hoặc bỏ chọn nếu không muốn.
6. Khi đã thêm xong tag, chọn **Update**.

**💡 Giải thích thêm**

- Trên console, ô **Tag new instances** chính là công tắc propagate, đặt **riêng cho từng tag**.
- Group mới: đặt tag ở trang **Add tags** của wizard. Group có sẵn: **Details** → **Tags** → **Edit** → **Update**.

---

## 2. Thêm hoặc sửa tag (AWS CLI)

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách dùng AWS CLI để thêm tag khi tạo Auto Scaling group, và để thêm hoặc sửa tag cho Auto Scaling group đang có.

**Để tag Auto Scaling group lúc tạo**

Dùng lệnh [create-auto-scaling-group](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-auto-scaling-group.html) để tạo Auto Scaling group mới và thêm một tag, ví dụ **environment=production**, vào Auto Scaling group. Tag này cũng được thêm vào mọi instance launch trong Auto Scaling group.

```bash
aws autoscaling create-auto-scaling-group --auto-scaling-group-name my-asg \
  --launch-configuration-name my-launch-config --min-size 1 --max-size 3 \
  --vpc-zone-identifier "subnet-5ea0c127,subnet-6194ea3b,subnet-c934b782" \
  --tags Key=environment,Value=production,PropagateAtLaunch=true
```

**Để tạo hoặc sửa tag cho Auto Scaling group đang có**

Dùng lệnh [create-or-update-tags](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/create-or-update-tags.html) để tạo hoặc sửa tag. Ví dụ, lệnh sau thêm tag `Name=my-asg` và `costcenter=cc123`. Các tag này cũng được thêm vào mọi instance launch trong Auto Scaling group sau thay đổi này. Nếu đã có tag với một trong hai key đó, tag hiện có sẽ bị thay thế. Amazon EC2 console gắn tên hiển thị của mỗi instance với tên được chỉ định cho key `Name` (phân biệt hoa thường).

```bash
aws autoscaling create-or-update-tags \
  --tags ResourceId=my-asg,ResourceType=auto-scaling-group,Key=Name,Value=my-asg,PropagateAtLaunch=true \
  ResourceId=my-asg,ResourceType=auto-scaling-group,Key=costcenter,Value=cc123,PropagateAtLaunch=true
```

### 2.1 Describe tag của Auto Scaling group (AWS CLI)

**📘 Theo docs AWS**

Nếu muốn xem các tag được áp dụng cho một Auto Scaling group cụ thể, bạn có thể dùng một trong hai lệnh sau:

- [describe-tags](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-tags.html) – Bạn cung cấp tên Auto Scaling group để xem danh sách tag của group đó.

  ```bash
  aws autoscaling describe-tags --filters Name=auto-scaling-group,Values=my-asg
  ```

  Sau đây là một response mẫu.

  ```json
  {
      "Tags": [
          {
              "ResourceType": "auto-scaling-group",
              "ResourceId": "my-asg",
              "PropagateAtLaunch": true,
              "Value": "production",
              "Key": "environment"
          }
      ]
  }
  ```

- [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) – Bạn cung cấp tên Auto Scaling group để xem các thuộc tính của group đó, bao gồm mọi tag.

  ```bash
  aws autoscaling describe-auto-scaling-groups --auto-scaling-group-name my-asg
  ```

  Sau đây là một response mẫu.

  ```json
  {
      "AutoScalingGroups": [
          {
              "AutoScalingGroupName": "my-asg",
              "AutoScalingGroupARN": "arn",
              "LaunchTemplate": {
                  "LaunchTemplateId": "lt-0b97f1e282EXAMPLE",
                  "LaunchTemplateName": "my-launch-template",
                  "Version": "$Latest"
              },
              "MinSize": 1,
              "MaxSize": 5,
              "DesiredCapacity": 1,
              ...
              "Tags": [
                  {
                      "ResourceType": "auto-scaling-group",
                      "ResourceId": "my-asg",
                      "PropagateAtLaunch": true,
                      "Value": "production",
                      "Key": "environment"
                  }
              ],
              ...
          }
      ]
  }
  ```

**💡 Giải thích thêm**

| Việc | Lệnh | Ghi chú từ trang |
|---|---|---|
| Tag lúc tạo group | `create-auto-scaling-group --tags Key=…,Value=…,PropagateAtLaunch=true` | Tag cũng gắn vào instance launch trong group |
| Thêm/sửa tag group có sẵn | `create-or-update-tags --tags ResourceId=…,ResourceType=auto-scaling-group,Key=…,Value=…,PropagateAtLaunch=…` | Trùng key thì tag cũ bị **thay** |
| Chỉ xem tag | `describe-tags --filters Name=auto-scaling-group,Values=…` | Trả về mảng `Tags` |
| Xem toàn bộ group kèm tag | `describe-auto-scaling-groups --auto-scaling-group-name …` | `Tags` nằm trong object group |

- `PropagateAtLaunch=true` trên CLI tương đương ô **Tag new instances** trên console.
- Key `Name` có ý nghĩa đặc biệt: EC2 console lấy nó làm tên hiển thị của instance, và key này phân biệt hoa thường.
