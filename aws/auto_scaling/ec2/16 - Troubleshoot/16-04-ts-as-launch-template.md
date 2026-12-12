# Troubleshoot Amazon EC2 Auto Scaling: Launch templates

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Troubleshoot Amazon EC2 Auto Scaling: Launch templates**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/ts-as-launch-template.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thông báo lỗi giữ nguyên tiếng Anh để bạn tìm kiếm đúng chuỗi. *Launch template*, *instance profile*, *IAM credentials*, *dry run*, tên action, tên policy và tên lệnh CLI giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [16-00-troubleshooting.md](16-00-troubleshooting.md)

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Launch template không hợp lệ (giá trị không hợp lệ)](#1-launch-template-không-hợp-lệ-giá-trị-không-hợp-lệ)
2. [Không được phép dùng launch template (thiếu quyền)](#2-không-được-phép-dùng-launch-template-thiếu-quyền)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Dùng thông tin sau để chẩn đoán và sửa các vấn đề thường gặp khi bạn cố chỉ định launch template cho Auto Scaling group.

**Không launch được instance**

Nếu bạn không launch được instance nào với một launch template đã được chỉ định, hãy kiểm tra trang sau để troubleshoot chung: [Troubleshoot Amazon EC2 Auto Scaling: EC2 instance launch failures](16-01-ts-as-instancelaunchfailure.md).

---

## 1. Launch template không hợp lệ (giá trị không hợp lệ)

**📘 Theo docs AWS**

**Vấn đề**: Khi bạn cố chỉ định launch template cho Auto Scaling group, bạn nhận lỗi `You must use a valid fully-formed launch template`. Bạn có thể gặp lỗi này vì các giá trị trong launch template chỉ được kiểm tra khi một Auto Scaling group dùng launch template đó được tạo hoặc cập nhật.

**Nguyên nhân 1**: Nếu bạn nhận lỗi `You must use a valid fully-formed launch template`, nghĩa là có vấn đề khiến Amazon EC2 Auto Scaling coi một điều gì đó trong launch template là không hợp lệ. Đây là một lỗi chung có thể do nhiều nguyên nhân khác nhau.

**Cách xử lý 1**: Thử các bước sau để troubleshoot:

1. Chú ý phần thứ hai của thông báo lỗi để có thêm thông tin. Ngay sau lỗi `You must use a valid fully-formed launch template`, hãy xem thông báo lỗi cụ thể hơn, cho biết vấn đề bạn cần xử lý.
2. Nếu không tìm ra nguyên nhân, hãy thử launch template bằng lệnh [run-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/run-instances.html). Dùng tùy chọn `--dry-run`, như ví dụ sau. Cách này cho phép bạn tái hiện vấn đề và có thể cho biết nguyên nhân.

   ```
   aws ec2 run-instances --launch-template LaunchTemplateName=my-template,Version='1' --dry-run
   ```

3. Nếu một giá trị không hợp lệ, kiểm tra rằng tài nguyên được chỉ định có tồn tại và đúng. Ví dụ, khi bạn chỉ định một Amazon EC2 key pair, tài nguyên đó phải tồn tại trong account của bạn và trong Region nơi bạn đang tạo hoặc cập nhật Auto Scaling group.
4. Nếu thiếu thông tin cần có, kiểm tra lại thiết lập và chỉnh launch template khi cần.
5. Sau khi thay đổi, chạy lại lệnh [run-instances](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/ec2/run-instances.html) với tùy chọn `--dry-run` để xác nhận launch template dùng giá trị hợp lệ.

Để biết thêm, xem [Create a launch template for an Auto Scaling group](../05%20-%20Launch%20templates/05-01-create-launch-template.md).

**💡 Giải thích thêm**

- Launch template không bị kiểm tra lúc tạo; lỗi chỉ lộ ra khi group dùng nó được tạo hoặc cập nhật. Vì vậy `run-instances --dry-run` với đúng tên template và version là cách tái hiện lỗi mà không launch instance thật.

---

## 2. Không được phép dùng launch template (thiếu quyền)

**📘 Theo docs AWS**

**Vấn đề**: Khi bạn cố chỉ định launch template cho Auto Scaling group, bạn nhận lỗi `You are not authorized to use launch template`.

**Nguyên nhân 1**: Nếu bạn cố dùng một launch template mà IAM credentials bạn đang dùng không có đủ quyền, bạn sẽ nhận lỗi rằng bạn không được phép dùng launch template.

**Cách xử lý 1**: Để xử lý, hãy thử:

- Kiểm tra rằng IAM credentials bạn dùng để gửi request có quyền gọi các EC2 API action bạn cần, bao gồm action `ec2:RunInstances`. Nếu bạn có chỉ định tag trong launch template, bạn cũng phải có quyền dùng action `ec2:CreateTags`.
- Hoặc, kiểm tra rằng IAM credentials bạn dùng để gửi request được gán policy `AmazonEC2FullAccess`. AWS managed policy này cấp toàn quyền truy cập mọi tài nguyên Amazon EC2 và các service liên quan, bao gồm Amazon EC2 Auto Scaling, CloudWatch và Elastic Load Balancing.

Để biết thêm về các quyền cần để dùng launch template, kèm IAM policy mẫu, xem [Control access to launch templates with IAM permissions](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/permissions-for-launch-templates.html) trong *Amazon EC2 User Guide*. Để xem các IAM policy mẫu khác, xem [Control Amazon EC2 launch template usage in Auto Scaling groups](../12%20-%20Security/12-04-07-ec2-auto-scaling-launch-template-permissions.md).

**Nguyên nhân 2**: Nếu bạn cố dùng một launch template có chỉ định instance profile, bạn phải có IAM permission để truyền (pass) IAM role gắn với instance profile đó.

**Cách xử lý 2**: Kiểm tra rằng IAM credentials bạn dùng để gửi request có đúng quyền `iam:PassRole` để truyền role được chỉ định cho service Amazon EC2 Auto Scaling. Để biết thêm và xem IAM policy mẫu, xem [IAM role for applications that run on Amazon EC2 instances](../12%20-%20Security/12-04-08-us-iam-role.md). Để xem thêm các chủ đề troubleshoot liên quan tới instance profile, xem [Troubleshooting Amazon EC2 and IAM](https://docs.aws.amazon.com/IAM/latest/UserGuide/troubleshoot_iam-ec2.html) trong *IAM User Guide*.

**Nguyên nhân 3**: Nếu bạn cố dùng một launch template chỉ định AMI ở AWS account khác, và AMI đó là private, không được chia sẻ với AWS account bạn đang dùng, bạn sẽ nhận lỗi rằng bạn không được phép dùng launch template.

**Cách xử lý 3**: Kiểm tra rằng permission trên AMI có bao gồm account bạn đang dùng. Để biết thêm, xem [Share an AMI with specific AWS accounts](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/sharingamis-explicit.html) trong *Amazon EC2 User Guide*.

**💡 Giải thích thêm**

| Nguyên nhân | Cần kiểm tra |
|---|---|
| Thiếu quyền EC2 | `ec2:RunInstances` (và `ec2:CreateTags` nếu template có tag), hoặc policy `AmazonEC2FullAccess` |
| Template có instance profile | `iam:PassRole` cho role trong instance profile |
| AMI private ở account khác | AMI phải được chia sẻ với account của bạn |
