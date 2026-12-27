# Tag Auto Scaling groups and instances

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Tag Auto Scaling groups and instances**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ec2-auto-scaling-tagging.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *tag*, *tag key*, *tag value* giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-00-auto-scaling-groups.md](07-00-auto-scaling-groups.md)

---

## Mục lục

0. [Phần mở đầu: tag là gì](#0-phần-mở-đầu-tag-là-gì)
1. [Giới hạn đặt tên và sử dụng tag](#1-giới-hạn-đặt-tên-và-sử-dụng-tag)
2. [Vòng đời tag của EC2 instance](#2-vòng-đời-tag-của-ec2-instance)
3. [Các trang con](#3-các-trang-con)

---

## 0. Phần mở đầu: tag là gì

**📘 Theo docs AWS**

Một *tag* là một nhãn thuộc tính tùy chỉnh mà bạn gán, hoặc AWS gán, cho một tài nguyên AWS. Mỗi tag có hai phần:

- Một tag key (ví dụ `costcenter`, `environment` hoặc `project`)
- Một trường tùy chọn gọi là tag value (ví dụ `111122223333` hoặc `production`)

Tag giúp bạn làm những việc sau:

- Theo dõi chi phí AWS. Bạn kích hoạt các tag này trên dashboard AWS Billing and Cost Management. AWS dùng tag để phân loại chi phí và gửi cho bạn báo cáo cost allocation hằng tháng. Để biết thêm, xem [Using cost allocation tags](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/cost-alloc-tags.html) trong *AWS Billing User Guide*.
- Kiểm soát quyền truy cập Auto Scaling group dựa trên tag. Bạn có thể dùng condition trong IAM policy để kiểm soát quyền truy cập Auto Scaling group dựa trên tag trên group đó. Để biết thêm, xem [Tags for security](07-05-03-tag-security.md).
- Lọc và tìm kiếm Auto Scaling group dựa trên tag bạn thêm vào. Để biết thêm, xem [Use tags to filter Auto Scaling groups](07-05-05-use-tag-filters-aws-cli.md).
- Nhận diện và tổ chức tài nguyên AWS. Nhiều dịch vụ AWS hỗ trợ tag, nên bạn có thể gán cùng một tag cho tài nguyên của các dịch vụ khác nhau để thể hiện rằng các tài nguyên đó liên quan đến nhau.

Bạn có thể tag Auto Scaling group mới hoặc đang có. Bạn cũng có thể **propagate** (lan truyền) tag từ Auto Scaling group sang các EC2 instance mà nó launch.

Tag **không** được propagate sang Amazon EBS volume. Để thêm tag cho Amazon EBS volume, hãy chỉ định tag trong launch template. Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

Bạn có thể tạo và quản lý tag qua AWS Management Console, AWS CLI hoặc SDK.

**💡 Giải thích thêm**

- Tag = cặp **key** (bắt buộc) + **value** (tùy chọn), ví dụ `environment=production`.
- Bốn công dụng trang nêu: **chi phí** (cost allocation report), **phân quyền** (IAM condition), **lọc** group, **tổ chức** tài nguyên giữa nhiều dịch vụ.
- Đường đi của tag:

| Tag đặt ở | Đến EC2 instance? | Đến EBS volume? |
|---|---|---|
| Auto Scaling group | Có, nếu bật propagate | **Không** |
| Launch template | Có | Có (đây là cách duy nhất trang nêu để tag EBS volume) |

---

## 1. Giới hạn đặt tên và sử dụng tag

**📘 Theo docs AWS**

Các giới hạn cơ bản sau áp dụng cho tag:

- Số tag tối đa trên mỗi tài nguyên là **50**.
- Số tag tối đa bạn có thể thêm hoặc xóa trong một lần gọi là **25**.
- Độ dài key tối đa là **128** ký tự Unicode.
- Độ dài value tối đa là **256** ký tự Unicode.
- Tag key và value **phân biệt chữ hoa chữ thường**. Một best practice là quyết định một chiến lược viết hoa cho tag, và áp dụng nhất quán chiến lược đó cho mọi loại tài nguyên.
- Không dùng tiền tố `aws:` trong tên hoặc value của tag, vì nó được dành riêng cho AWS. Bạn không thể sửa hoặc xóa tên hoặc value của tag có tiền tố này, và chúng không tính vào quota số tag trên mỗi tài nguyên.

**💡 Giải thích thêm**

| Giới hạn | Giá trị |
|---|---|
| Tag / tài nguyên | 50 (tag `aws:` không tính) |
| Tag / một lần gọi thêm hoặc xóa | 25 |
| Độ dài key | 128 ký tự Unicode |
| Độ dài value | 256 ký tự Unicode |
| Phân biệt hoa thường | Có, cả key lẫn value |
| Tiền tố `aws:` | Dành cho AWS, bạn không dùng, không sửa, không xóa được |

Vì phân biệt hoa thường, `Environment` và `environment` là **hai** key khác nhau. Đó là lý do trang khuyên chọn một quy ước viết hoa và giữ nhất quán.

---

## 2. Vòng đời tag của EC2 instance

**📘 Theo docs AWS**

Nếu bạn đã chọn propagate tag sang EC2 instance, tag được quản lý như sau:

- Khi Auto Scaling group launch instance, nó thêm tag vào instance **trong lúc tạo tài nguyên** chứ không phải sau khi tài nguyên đã được tạo.
- Auto Scaling group tự động thêm vào instance một tag có key là `aws:autoscaling:groupName` và value là tên của Auto Scaling group.
- Nếu bạn chỉ định instance tag trong launch template **và** đã chọn propagate tag của group sang instance, mọi tag được gộp lại. Nếu cùng một tag key được chỉ định cho một tag trong launch template và một tag trong Auto Scaling group, thì tag value của **group** được ưu tiên.
- Khi bạn attach instance đang có, Auto Scaling group thêm tag vào instance, ghi đè mọi tag có sẵn trùng tag key. Nó cũng thêm một tag có key là `aws:autoscaling:groupName` và value là tên Auto Scaling group.
- Khi bạn detach một instance khỏi Auto Scaling group, nó chỉ xóa tag `aws:autoscaling:groupName`.

**💡 Giải thích thêm**

| Sự kiện | Tag của group | Tag `aws:autoscaling:groupName` |
|---|---|---|
| Group launch instance | Gắn ngay lúc tạo instance; trùng key với launch template thì **group thắng** | Được thêm |
| Attach instance đang có | Gắn vào, **ghi đè** tag trùng key trên instance | Được thêm |
| Detach instance | **Giữ lại** trên instance | **Bị xóa** (chỉ tag này) |

---

## 3. Các trang con

**📘 Theo docs AWS**

- [Tag your Auto Scaling groups](07-05-01-add-tags.md)
- [Delete tags](07-05-02-delete-tag.md)
- [Tags for security](07-05-03-tag-security.md)
- [Control access to tags](07-05-04-tag-permissions.md)
- [Use tags to filter Auto Scaling groups](07-05-05-use-tag-filters-aws-cli.md)
