# AWS IP address ranges notifications

> Nguồn: **Amazon VPC User Guide — AWS IP address ranges notifications**
> <https://docs.aws.amazon.com/vpc/latest/userguide/subscribe-notifications.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS công bố các dải địa chỉ IP hiện hành của mình ở định dạng JSON. Mỗi khi dải địa chỉ IP của AWS có thay đổi, AWS gửi thông báo tới những người đăng ký Amazon SNS topic tên `AmazonIpSpaceChanged`. Để biết thêm về cú pháp của file JSON, xem [Syntax for AWS IP address range JSON](04-05-02-aws-ip-syntax.md).

Payload của thông báo chứa thông tin theo định dạng sau.

```json
{
  "create-time":"yyyy-mm-ddThh:mm:ss+00:00",
  "synctoken":"0123456789",
  "md5":"6a45316e8bc9463c9e926d5d37836d33",
  "url":"https://ip-ranges.amazonaws.com/ip-ranges.json"
}
```

**create-time**

Ngày giờ tạo.

Thông báo có thể được gửi tới không đúng thứ tự. Vì vậy, AWS khuyến nghị bạn kiểm tra timestamp để đảm bảo đúng thứ tự.

**synctoken**

Thời điểm công bố, theo định dạng Unix epoch time.

**md5**

Giá trị hash mật mã của file `ip-ranges.json`. Bạn có thể dùng giá trị này để kiểm tra file đã tải có bị hỏng hay không.

**url**

Vị trí của file `ip-ranges.json`. Để biết thêm thông tin, xem [Download the JSON file](04-05-00-aws-ip-ranges.md#aws-ip-download).

Bạn có thể đăng ký nhận thông báo như sau.

**Đăng ký nhận thông báo về dải địa chỉ IP của AWS**

1. Mở Amazon SNS console tại [https://console.aws.amazon.com/sns/v3/home](https://console.aws.amazon.com/sns/v3/home).
1. Trên thanh điều hướng, đổi Region sang **US East (N. Virginia)** nếu cần. Bạn phải chọn Region này vì các thông báo SNS bạn đang đăng ký được tạo ở Region này.
1. Trong navigation pane, chọn **Subscriptions**.
1. Chọn **Create subscription**.
1. Trong hộp thoại **Create subscription**, làm như sau:
   1. Với **Topic ARN**, sao chép Amazon Resource Name (ARN) sau:

      ```
      arn:aws:sns:us-east-1:806199016981:AmazonIpSpaceChanged
      ```

   1. Với **Protocol**, chọn giao thức sẽ dùng (ví dụ `Email`).
   1. Với **Endpoint**, nhập endpoint nhận thông báo (ví dụ địa chỉ email của bạn).
   1. Chọn **Create subscription**.
1. Bạn sẽ được liên hệ qua endpoint đã chỉ định và được yêu cầu xác nhận đăng ký. Ví dụ, nếu chỉ định một địa chỉ email, bạn sẽ nhận được email có tiêu đề `AWS Notification - Subscription Confirmation`. Làm theo hướng dẫn để xác nhận đăng ký.

Thông báo phụ thuộc vào tính sẵn sàng của endpoint. Vì vậy, bạn nên định kỳ kiểm tra file JSON để đảm bảo mình có các dải mới nhất. Để biết thêm về độ tin cậy của Amazon SNS, xem [https://aws.amazon.com/sns/faqs/#Reliability](https://aws.amazon.com/sns/faqs/#Reliability).

Nếu không muốn nhận các thông báo này nữa, dùng quy trình sau để hủy đăng ký.

**Hủy đăng ký nhận thông báo về dải địa chỉ IP của AWS**

1. Mở Amazon SNS console tại [https://console.aws.amazon.com/sns/v3/home](https://console.aws.amazon.com/sns/v3/home).
1. Trong navigation pane, chọn **Subscriptions**.
1. Tích checkbox của subscription.
1. Chọn **Actions**, **Delete subscriptions**.
1. Khi được yêu cầu xác nhận, chọn **Delete**.

Để biết thêm về Amazon SNS, xem *[Amazon Simple Notification Service Developer Guide](https://docs.aws.amazon.com/sns/latest/dg/)*.
