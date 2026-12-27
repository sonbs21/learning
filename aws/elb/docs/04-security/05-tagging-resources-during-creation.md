# Quyền API để tag tài nguyên ELB khi tạo

> Nguồn: [Elastic Load Balancing API permissions to tag resources during creation](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/tagging-resources-during-creation.html)

- Để **tag tài nguyên ngay khi tạo**, user cần quyền dùng action tạo tài nguyên, ví dụ `elasticloadbalancing:CreateLoadBalancer` hoặc `elasticloadbalancing:CreateTargetGroup`.
- Nếu request tạo **có chỉ định tag**, ELB còn kiểm tra quyền **`elasticloadbalancing:AddTags`** → user phải được cấp **quyền tường minh** cho `AddTags`.
- Trong statement cho `AddTags`, dùng phần tử `Condition` với condition key **`elasticloadbalancing:CreateAction`** để chỉ cho phép tag **thông qua action tạo tài nguyên**.

## Ví dụ 1: target group — chỉ được tag khi tạo

User được tạo target group và gắn bất kỳ tag nào khi tạo, nhưng **không được tag tài nguyên đã tồn tại** (không gọi `AddTags` trực tiếp được).

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
         "elasticloadbalancing:CreateTargetGroup"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
         "elasticloadbalancing:AddTags"
      ],
      "Resource": "*",
      "Condition": {
         "StringEquals": {
             "elasticloadbalancing:CreateAction" : "CreateTargetGroup"
         }
      }
    }
  ]
}
```

## Ví dụ 2: load balancer — chỉ được tag khi tạo

Tương tự: user được tạo load balancer và tag khi tạo, nhưng không tag được tài nguyên đã có.

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": [
         "elasticloadbalancing:CreateLoadBalancer"
      ],
      "Resource": "*"
    },
    {
      "Effect": "Allow",
      "Action": [
         "elasticloadbalancing:AddTags"
      ],
      "Resource": "*",
      "Condition": {
         "StringEquals": {
             "elasticloadbalancing:CreateAction" : "CreateLoadBalancer"
         }
      }
    }
  ]
}
```

## Lưu ý

- Quyền `AddTags` **chỉ được kiểm tra khi có tag** trong request tạo.
- User có quyền tạo tài nguyên (không có điều kiện về tag) mà gửi request **không kèm tag** thì **không cần** quyền `AddTags`.
- Nếu user tạo tài nguyên **kèm tag** mà **không có** quyền `AddTags` → request **thất bại**.
