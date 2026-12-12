# Use tags to filter Auto Scaling groups

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Use tags to filter Auto Scaling groups**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/use-tag-filters-aws-cli.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Lệnh CLI, tên filter (`tag-key`, `tag-value`, `tag:<key>`) và output JSON giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-05-00-ec2-auto-scaling-tagging.md](07-05-00-ec2-auto-scaling-tagging.md)

---

## Mục lục

0. [Phần mở đầu và lưu ý khi lọc](#0-phần-mở-đầu-và-lưu-ý-khi-lọc)
1. [Lọc theo cặp tag key và value](#1-lọc-theo-cặp-tag-key-và-value)
2. [Lọc theo tag key](#2-lọc-theo-tag-key)
3. [Lọc theo tag value](#3-lọc-theo-tag-value)
4. [Kết hợp nhiều tag key và value](#4-kết-hợp-nhiều-tag-key-và-value)

---

## 0. Phần mở đầu và lưu ý khi lọc

**📘 Theo docs AWS**

Các ví dụ sau cho thấy cách dùng filter với lệnh [describe-auto-scaling-groups](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/autoscaling/describe-auto-scaling-groups.html) để describe các Auto Scaling group có tag cụ thể. Lọc theo tag chỉ làm được bằng AWS CLI hoặc SDK, **không** có trên console.

**Các lưu ý khi lọc**

- Bạn có thể chỉ định nhiều filter và nhiều filter value trong một request.
- Bạn không thể dùng wildcard trong filter value.
- Filter value phân biệt chữ hoa chữ thường.

**💡 Giải thích thêm**

- Lọc theo tag: chỉ CLI/SDK, console không có.
- Không wildcard: filter value phải ghi đúng và đủ, không dùng ký tự đại diện.
- Phân biệt hoa thường: `Production` khác `production`.

---

## 1. Lọc theo cặp tag key và value

**📘 Theo docs AWS**

**Ví dụ: Describe Auto Scaling group có cặp tag key và value cụ thể**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có cặp tag key và value **`environment=production`**.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-key,Values=environment Name=tag-value,Values=production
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
        },

    ... additional groups ...

    ]
}
```

Ngoài ra, bạn có thể chỉ định tag bằng filter `tag:<key>`. Ví dụ, lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có cặp tag key và value **`environment=production`**. Filter này có định dạng `Name=tag:<key>,Values=<value>`, với **<key>** và **<value>** là một cặp tag key và value.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag:environment,Values=production
```

Bạn cũng có thể lọc output của AWS CLI bằng tùy chọn `--query`. Ví dụ sau cho thấy cách giới hạn output của lệnh trên chỉ còn các thuộc tính tên group, minimum size, maximum size và desired capacity.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag:environment,Values=production \
  --query "AutoScalingGroups[].{AutoScalingGroupName: AutoScalingGroupName, MinSize: MinSize, MaxSize: MaxSize, DesiredCapacity: DesiredCapacity}"
```

Sau đây là một response mẫu.

```json
[
    {
        "AutoScalingGroupName": "my-asg",
        "MinSize": 0,
        "MaxSize": 10,
        "DesiredCapacity": 1
    },

    ... additional groups ...

]
```

Để biết thêm về lọc, xem [Filtering AWS CLI output](https://docs.aws.amazon.com/cli/latest/userguide/cli-usage-filter.html) trong *AWS Command Line Interface User Guide*.

**💡 Giải thích thêm**

- Có hai cách viết cho cùng điều kiện `environment=production`:
  - `Name=tag-key,Values=environment Name=tag-value,Values=production`
  - `Name=tag:environment,Values=production` (gọn hơn)
- `--filters` và `--query` làm hai việc khác nhau:

| Tùy chọn | Làm gì |
|---|---|
| `--filters` | Chọn **group nào** được trả về |
| `--query` | Chọn **trường nào** của mỗi group được in ra |

---

## 2. Lọc theo tag key

**📘 Theo docs AWS**

**Ví dụ: Describe Auto Scaling group có tag khớp với tag key được chỉ định**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có tag `environment`, bất kể tag value.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-key,Values=environment
```

**Ví dụ: Describe Auto Scaling group có tag khớp với tập tag key được chỉ định**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có tag cho `environment` **và** `project`, bất kể tag value.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-key,Values=environment Name=tag-key,Values=project
```

**Ví dụ: Describe Auto Scaling group có tag khớp với ít nhất một trong các tag key được chỉ định**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có tag cho `environment` **hoặc** `project`, bất kể tag value.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-key,Values=environment,project
```

---

## 3. Lọc theo tag value

**📘 Theo docs AWS**

**Ví dụ: Describe Auto Scaling group có tag value được chỉ định**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có tag value `production`, bất kể tag key.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-value,Values=production
```

**Ví dụ: Describe Auto Scaling group có tập tag value được chỉ định**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có tag value `production` **và** `development`, bất kể tag key.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-value,Values=production Name=tag-value,Values=development
```

**Ví dụ: Describe Auto Scaling group có tag khớp với ít nhất một trong các tag value được chỉ định**

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có tag value `production` **hoặc** `development`, bất kể tag key.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag-value,Values=production,development
```

**💡 Giải thích thêm**

Quy tắc AND/OR rút ra từ các ví dụ ở mục 2 và 3:

| Cách viết | Logic | Ví dụ |
|---|---|---|
| Nhiều filter **cách nhau bằng dấu cách** | **AND** | `Name=tag-key,Values=environment Name=tag-key,Values=project` → có cả hai key |
| Nhiều value **cách nhau bằng dấu phẩy** trong một filter | **OR** | `Name=tag-key,Values=environment,project` → có ít nhất một key |

---

## 4. Kết hợp nhiều tag key và value

**📘 Theo docs AWS**

**Ví dụ: Describe Auto Scaling group có tag khớp với nhiều tag key và value**

Bạn cũng có thể kết hợp các filter để tạo logic AND và OR tùy chỉnh nhằm lọc phức tạp hơn.

Lệnh sau cho thấy cách lọc kết quả để chỉ hiện Auto Scaling group có một tập tag cụ thể. Một tag key là `environment` **VÀ** tag value là (`production` **HOẶC** `development`) **VÀ** tag key còn lại là `costcenter` **VÀ** tag value là `cc123`.

```bash
aws autoscaling describe-auto-scaling-groups \
  --filters Name=tag:environment,Values=production,development Name=tag:costcenter,Values=cc123
```

**💡 Giải thích thêm**

Áp đúng quy tắc ở mục 3 cho lệnh này:

```
tag:environment ∈ {production, development}    ← dấu phẩy = OR
            AND                                ← dấu cách = AND
tag:costcenter = cc123
```
