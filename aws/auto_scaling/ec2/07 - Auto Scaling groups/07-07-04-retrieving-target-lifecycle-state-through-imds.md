# Retrieve the target lifecycle state through instance metadata

> Nguồn: **Amazon EC2 Auto Scaling User Guide — Retrieve the target lifecycle state through instance metadata**
> <https://docs.aws.amazon.com/autoscaling/ec2/userguide/retrieving-target-lifecycle-state-through-imds.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Thuật ngữ *instance metadata*, *Instance Metadata Service (IMDS)*, *target lifecycle state* và tên trạng thái giữ nguyên.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.
>
> Trang cha: [07-07-00-lifecycle-hooks.md](07-07-00-lifecycle-hooks.md)

---

## Mục lục

1. [Target lifecycle state là gì, vì sao cần](#1-target-lifecycle-state-là-gì-vì-sao-cần)
2. [Lấy target lifecycle state bằng IMDS](#2-lấy-target-lifecycle-state-bằng-imds)

---

## 1. Target lifecycle state là gì, vì sao cần

**📘 Theo docs AWS**

Mỗi instance Auto Scaling bạn launch đi qua nhiều trạng thái vòng đời. Để gọi các hành động tùy chỉnh từ **bên trong** instance, phản ứng với những lần chuyển trạng thái vòng đời cụ thể, bạn phải lấy target lifecycle state qua instance metadata.

Ví dụ, bạn có thể cần một cơ chế phát hiện việc instance sắp bị terminate từ bên trong instance, để chạy một đoạn code trên instance trước khi nó bị terminate. Bạn có thể làm điều này bằng cách viết code poll trạng thái vòng đời của instance trực tiếp từ instance. Sau đó bạn có thể thêm lifecycle hook vào Auto Scaling group để giữ instance chạy cho tới khi code của bạn gửi lệnh **complete-lifecycle-action** để tiếp tục.

Vòng đời instance của Auto Scaling có hai trạng thái ổn định chính, `InService` và `Terminated`, và hai trạng thái ổn định phụ, `Detached` và `Standby`. Nếu bạn dùng warm pool, vòng đời có thêm bốn trạng thái ổn định nữa: `Warmed:Hibernated`, `Warmed:Running`, `Warmed:Stopped` và `Warmed:Terminated`.

Khi một instance chuẩn bị chuyển sang một trong các trạng thái ổn định trên, Amazon EC2 Auto Scaling cập nhật giá trị của mục instance metadata `autoscaling/target-lifecycle-state`. Để lấy target lifecycle state từ bên trong instance, bạn phải dùng Instance Metadata Service để đọc nó từ instance metadata.

> **Lưu ý**
> *Instance metadata* là dữ liệu về một Amazon EC2 instance mà ứng dụng có thể dùng để truy vấn thông tin instance. *Instance Metadata Service* là một thành phần chạy trên instance mà code cục bộ dùng để truy cập instance metadata. Code cục bộ có thể là user data script hoặc ứng dụng chạy trên instance.

**💡 Giải thích thêm**

- Vấn đề: code chạy **trong** instance cần biết instance sắp bị terminate hay chưa để chạy việc dọn dẹp.
- Cách làm theo trang: code poll mục metadata `autoscaling/target-lifecycle-state`, kết hợp lifecycle hook giữ instance lại cho tới khi code gửi `complete-lifecycle-action`.
- Mục metadata này được cập nhật khi instance chuẩn bị chuyển sang một **trạng thái ổn định**:

| Loại | Trạng thái |
|---|---|
| Chính | `InService`, `Terminated` |
| Phụ | `Detached`, `Standby` |
| Warm pool | `Warmed:Hibernated`, `Warmed:Running`, `Warmed:Stopped`, `Warmed:Terminated` |

---

## 2. Lấy target lifecycle state bằng IMDS

**📘 Theo docs AWS**

Code cục bộ có thể truy cập instance metadata từ một instance đang chạy bằng một trong hai cách: Instance Metadata Service Version 1 (IMDSv1) hoặc Instance Metadata Service Version 2 (IMDSv2). IMDSv2 dùng request theo session và giảm thiểu một số loại lỗ hổng có thể bị lợi dụng để cố truy cập instance metadata. Để biết chi tiết về hai cách này, xem [Use IMDSv2](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/configuring-instance-metadata-service.html) trong *Amazon EC2 User Guide*.

**IMDSv2**

```bash
[ec2-user ~]$ TOKEN=`curl -X PUT "http://169.254.169.254/latest/api/token" -H "X-aws-ec2-metadata-token-ttl-seconds: 21600"` \
&& curl -H "X-aws-ec2-metadata-token: $TOKEN" -v http://169.254.169.254/latest/meta-data/autoscaling/target-lifecycle-state
```

**IMDSv1**

```bash
[ec2-user ~]$ curl http://169.254.169.254/latest/meta-data/autoscaling/target-lifecycle-state
```

Sau đây là output mẫu.

```
InService
```

Target lifecycle state là trạng thái mà instance **đang chuyển tới**. Current lifecycle state là trạng thái mà instance **đang ở**. Hai giá trị này có thể giống nhau sau khi lifecycle action hoàn tất và instance chuyển xong sang target lifecycle state. Bạn **không thể** lấy current lifecycle state của instance từ instance metadata.

Amazon EC2 Auto Scaling bắt đầu tạo target lifecycle state từ ngày 10 tháng 3 năm 2022. Nếu instance của bạn chuyển sang một trong các target lifecycle state sau ngày đó, mục target lifecycle state có trong instance metadata. Nếu không, mục này không có, và bạn nhận lỗi HTTP 404.

Để biết thêm về cách lấy instance metadata, xem [Retrieve instance metadata](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/instancedata-data-retrieval.html) trong *Amazon EC2 User Guide*.

Để xem tutorial tạo lifecycle hook với hành động tùy chỉnh trong user data script dùng target lifecycle state, xem [Tutorial: Use data script and instance metadata to retrieve lifecycle state](07-07-07-tutorial-lifecycle-hook-instance-metadata.md).

> **Quan trọng**
> Để đảm bảo bạn có thể gọi hành động tùy chỉnh sớm nhất có thể, code cục bộ của bạn nên poll IMDS thường xuyên và retry khi gặp lỗi.

**💡 Giải thích thêm**

| | IMDSv2 | IMDSv1 |
|---|---|---|
| Cách gọi | Lấy token bằng `PUT /latest/api/token` trước, rồi gửi kèm header `X-aws-ec2-metadata-token` | `curl` thẳng vào đường dẫn metadata |
| Ghi chú từ trang | Theo session, giảm thiểu một số loại lỗ hổng | |

Cả hai đều đọc cùng đường dẫn: `http://169.254.169.254/latest/meta-data/autoscaling/target-lifecycle-state`.

- **Target** (đang chuyển tới) khác **current** (đang ở). Metadata **chỉ có target**.
- Gặp **HTTP 404**: instance chưa chuyển sang target lifecycle state nào sau ngày 10/03/2022.
- Code nên **poll thường xuyên** và **retry khi lỗi**.
