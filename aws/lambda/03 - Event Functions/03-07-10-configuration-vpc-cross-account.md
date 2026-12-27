# Giving Lambda Event Functions access to a resource in an Amazon VPC in another account

> Nguồn: **AWS Lambda Developer Guide — Giving Lambda Event Functions access to a resource in an Amazon VPC in another account**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-vpc-cross-account.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có](#1-điều-kiện-cần-có)
2. [Tạo Amazon VPC trong tài khoản của function](#2-tạo-amazon-vpc-trong-tài-khoản-của-function)
3. [Cấp permission VPC cho execution role của function](#3-cấp-permission-vpc-cho-execution-role-của-function)
4. [Tạo request VPC peering connection](#4-tạo-request-vpc-peering-connection)
5. [Chuẩn bị tài khoản của tài nguyên](#5-chuẩn-bị-tài-khoản-của-tài-nguyên)
6. [Cập nhật cấu hình VPC trong tài khoản của function](#6-cập-nhật-cấu-hình-vpc-trong-tài-khoản-của-function)
7. [Test function](#7-test-function)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cho AWS Lambda function truy cập một tài nguyên trong Amazon VPC do tài khoản khác quản lý, mà không để VPC nào phơi ra internet. Với kiểu truy cập này, bạn có thể chia sẻ dữ liệu với các tổ chức khác bằng AWS. Bạn cũng có thể chia sẻ dữ liệu giữa các VPC với mức bảo mật và hiệu năng cao hơn so với qua internet. Cấu hình Lambda function dùng một Amazon VPC peering connection để truy cập các tài nguyên này.

> **Cảnh báo**
>
> Khi bạn cho phép truy cập giữa các tài khoản hoặc VPC, kiểm tra xem kế hoạch của bạn có đáp ứng yêu cầu bảo mật của các tổ chức quản lý những tài khoản đó không. Làm theo hướng dẫn trong tài liệu này sẽ ảnh hưởng tới tình trạng bảo mật của tài nguyên.

Trong tutorial này, bạn kết nối hai tài khoản với nhau bằng một peering connection dùng IPv4. Bạn cấu hình một Lambda function chưa kết nối với Amazon VPC nào. Bạn cấu hình DNS resolution để kết nối function tới các tài nguyên không cung cấp IP tĩnh. Để điều chỉnh các hướng dẫn này cho các tình huống peering khác, tham khảo [VPC Peering Guide](https://docs.aws.amazon.com/vpc/latest/peering/what-is-vpc-peering.html).

**💡 Giải thích thêm**

| Bước | Làm ở tài khoản nào |
| --- | --- |
| Tạo VPC, cấp permission, gắn function, gửi request peering (mục 2–4) | Tài khoản của function (requester) |
| Chấp nhận peering, sửa security group, bật DNS (mục 5) | Tài khoản của tài nguyên (accepter) |
| Thêm route, sửa security group, bật DNS, test (mục 6–7) | Tài khoản của function |

## 1. Điều kiện cần có

**📘 Theo docs AWS**

Để cho Lambda function truy cập tài nguyên ở tài khoản khác, bạn phải có:

- Một Lambda function, được cấu hình để xác thực với tài nguyên rồi đọc từ đó.
- Một tài nguyên ở tài khoản khác, như một Amazon RDS cluster, truy cập được qua Amazon VPC.
- Credential cho tài khoản của Lambda function và tài khoản của tài nguyên. Nếu bạn không được phép dùng tài khoản của tài nguyên, liên hệ một user được phép để chuẩn bị tài khoản đó.
- Permission tạo và cập nhật một VPC (và các tài nguyên Amazon VPC hỗ trợ) để gắn với Lambda function.
- Permission cập nhật execution role và cấu hình VPC của Lambda function.
- Permission tạo VPC peering connection trong tài khoản của Lambda function.
- Permission chấp nhận VPC peering connection trong tài khoản của tài nguyên.
- Permission cập nhật cấu hình VPC của tài nguyên (và các tài nguyên Amazon VPC hỗ trợ).
- Permission gọi Lambda function của bạn.

## 2. Tạo Amazon VPC trong tài khoản của function

**📘 Theo docs AWS**

Tạo một Amazon VPC, các subnet, route table và một security group trong tài khoản của Lambda function.

**Để tạo VPC, subnet và các tài nguyên VPC khác bằng console**

1. Mở Amazon VPC Console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trên dashboard, chọn **Create VPC**.
3. Ở **IPv4 CIDR block**, cung cấp một private CIDR block. CIDR block của bạn không được trùng lấn với các block dùng trong VPC của tài nguyên. Đừng chọn block mà VPC của tài nguyên dùng để gán IP cho tài nguyên, hoặc block đã được định nghĩa trong route table của VPC đó. Để biết thêm về cách định nghĩa CIDR block phù hợp, xem [VPC CIDR blocks](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-cidr-blocks.html).
4. Chọn **Customize AZs**.
5. Chọn cùng AZ với tài nguyên của bạn.
6. Ở **Number of public subnets**, chọn **0**.
7. Ở **VPC endpoints**, chọn **None**.
8. Chọn **Create VPC**.

## 3. Cấp permission VPC cho execution role của function

**📘 Theo docs AWS**

Gắn [AWSLambdaVPCAccessExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaVPCAccessExecutionRole.html) vào execution role của function để cho phép nó kết nối tới VPC.

**Để cấp permission VPC cho execution role của function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function của bạn.
3. Chọn **Configuration**.
4. Chọn **Permissions**.
5. Dưới **Role name**, chọn execution role.
6. Trong mục **Permissions policies**, chọn **Add permissions**.
7. Trong danh sách thả xuống, chọn **Attach policies**.
8. Trong ô tìm kiếm, nhập `AWSLambdaVPCAccessExecutionRole`.
9. Ở bên trái tên policy, chọn checkbox.
10. Chọn **Add permissions**.

**Để gắn function vào Amazon VPC của bạn**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function của bạn.
3. Chọn tab **Configuration**, rồi chọn **VPC**.
4. Chọn **Edit**.
5. Dưới **VPC**, chọn VPC của bạn.
6. Dưới **Subnets**, chọn các subnet của bạn.
7. Dưới **Security groups**, chọn default security group của VPC.
8. Chọn **Save**.

## 4. Tạo request VPC peering connection

**📘 Theo docs AWS**

Tạo một request VPC peering connection từ VPC của function (requester VPC) tới VPC của tài nguyên (accepter VPC).

**Để yêu cầu VPC peering connection từ VPC của function**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Peering connections**.
3. Chọn **Create peering connection**.
4. Ở **VPC ID (Requester)**, chọn VPC của function.
5. Ở **Account ID**, nhập ID tài khoản của tài nguyên.
6. Ở **VPC ID (Accepter)**, nhập VPC của tài nguyên.

## 5. Chuẩn bị tài khoản của tài nguyên

**📘 Theo docs AWS**

Để tạo peering connection và chuẩn bị VPC của tài nguyên dùng kết nối này, đăng nhập vào tài khoản của tài nguyên bằng một role có các permission nêu trong phần điều kiện cần có. Các bước đăng nhập có thể khác nhau tùy cách tài khoản được bảo vệ. Để biết thêm về cách đăng nhập tài khoản AWS, xem [AWS Sign-in User Guide](https://docs.aws.amazon.com/signin/latest/userguide/what-is-sign-in.html). Trong tài khoản của tài nguyên, thực hiện các quy trình sau.

**Để chấp nhận request VPC peering connection**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Peering connections**.
3. Chọn VPC peering connection đang chờ (trạng thái là pending-acceptance).
4. Chọn **Actions**.
5. Từ danh sách thả xuống, chọn **Accept request**.
6. Khi được yêu cầu xác nhận, chọn **Accept request**.
7. Chọn **Modify my route tables now** để thêm một route vào main route table của VPC, để bạn gửi và nhận được traffic qua peering connection.

Kiểm tra các route table của VPC của tài nguyên. Route do Amazon VPC tạo có thể không thiết lập được kết nối, tùy cách VPC của tài nguyên được thiết lập. Kiểm tra xung đột giữa route mới và cấu hình hiện có của VPC. Để biết thêm về cách khắc phục sự cố, xem [Troubleshoot a VPC peering connection](https://docs.aws.amazon.com/vpc/latest/peering/troubleshoot-vpc-peering-connections.html) trong *Amazon Virtual Private Cloud VPC Peering Guide*.

**Để cập nhật security group của tài nguyên**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Security groups**.
3. Chọn security group của tài nguyên.
4. Chọn **Actions**.
5. Từ danh sách thả xuống, chọn **Edit inbound rules**.
6. Chọn **Add rule**.
7. Ở **Source**, nhập account ID và security group ID của function, cách nhau bằng dấu gạch chéo (ví dụ 111122223333/sg-1a2b3c4d).
8. Chọn **Edit outbound rules**.
9. Kiểm tra xem outbound traffic có bị hạn chế không. Thiết lập VPC mặc định cho phép mọi outbound traffic. Nếu outbound traffic bị hạn chế, tiếp tục bước sau.
10. Chọn **Add rule**.
11. Ở **Destination**, nhập account ID và security group ID của function, cách nhau bằng dấu gạch chéo (ví dụ 111122223333/sg-1a2b3c4d).
12. Chọn **Save rules**.

**Để bật DNS resolution cho peering connection**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Peering connections**.
3. Chọn peering connection của bạn.
4. Chọn **Actions**.
5. Chọn **Edit DNS settings**.
6. Bên dưới **Accepter DNS resolution**, chọn **Allow requester VPC to resolve DNS of accepter VPC hosts to private IP**.
7. Chọn **Save changes**.

## 6. Cập nhật cấu hình VPC trong tài khoản của function

**📘 Theo docs AWS**

Đăng nhập vào tài khoản của function, rồi cập nhật cấu hình VPC.

**Để thêm route cho VPC peering connection**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Route tables**.
3. Chọn check box cạnh tên route table của subnet mà bạn đã gắn với function.
4. Chọn **Actions**.
5. Chọn **Edit routes**.
6. Chọn **Add route**.
7. Ở **Destination**, nhập CIDR block của VPC của tài nguyên.
8. Ở **Target**, chọn VPC peering connection của bạn.
9. Chọn **Save changes**.

Để biết thêm về những điều bạn có thể gặp khi cập nhật route table, tham khảo [Update your route tables for a VPC peering connection](https://docs.aws.amazon.com/vpc/latest/peering/vpc-peering-routing.html).

**Để cập nhật security group của Lambda function**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Security groups**.
3. Chọn **Actions**.
4. Chọn **Edit inbound rules**.
5. Chọn **Add rule**.
6. Ở **Source**, nhập account ID và security group ID của tài nguyên, cách nhau bằng dấu gạch chéo (ví dụ 111122223333/sg-1a2b3c4d).
7. Chọn **Save rules**.

**Để bật DNS resolution cho peering connection**

1. Mở [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Peering connections**.
3. Chọn peering connection của bạn.
4. Chọn **Actions**.
5. Chọn **Edit DNS settings**.
6. Bên dưới **Requester DNS resolution**, chọn **Allow accepter VPC to resolve DNS of requester VPC hosts to private IP**.
7. Chọn **Save changes**.

## 7. Test function

**📘 Theo docs AWS**

**Để tạo test event và kiểm tra output của function**

1. Trong khung **Code source**, chọn **Test**.
2. Chọn **Create new event**.
3. Trong bảng **Event JSON**, thay các giá trị mặc định bằng input phù hợp với Lambda function của bạn.
4. Chọn **Invoke**.
5. Trong tab **Execution results**, xác nhận **Response** chứa output bạn mong đợi.

Ngoài ra, bạn có thể kiểm tra log của function để xác minh log đúng như mong đợi.

**Để xem bản ghi invocation của function trong CloudWatch Logs**

1. Chọn tab **Monitor**.
2. Chọn **View CloudWatch logs**.
3. Trong tab **Log streams**, chọn log stream của invocation của function.
4. Xác nhận log đúng như mong đợi.
