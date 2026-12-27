# Generate infrastructure-as-code from your VPC console actions with Console-to-Code

> Nguồn: **Amazon VPC User Guide — Generate infrastructure-as-code from your VPC console actions with Console-to-Code**
> <https://docs.aws.amazon.com/vpc/latest/userguide/vpcs-automate-c2c.html>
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

Console cung cấp lộ trình có hướng dẫn để tạo tài nguyên và thử nghiệm prototype. Nếu muốn tạo cùng các tài nguyên đó ở quy mô lớn, bạn sẽ cần code tự động hóa. Console-to-Code là một tính năng của Amazon Q Developer giúp bạn bắt đầu với code tự động hóa. Console-to-Code ghi lại các hành động của bạn trên console, gồm cả giá trị mặc định và các tham số tương thích. Sau đó nó dùng generative AI để gợi ý code theo định dạng infrastructure-as-code (IaC) bạn muốn, cho các hành động bạn cần. Vì workflow trên console đảm bảo các giá trị tham số bạn chỉ định hợp lệ khi đi cùng nhau, code bạn tạo bằng Console-to-Code có các giá trị tham số tương thích. Bạn có thể dùng code này làm điểm khởi đầu, rồi tùy chỉnh để sẵn sàng cho production theo use case cụ thể của mình.

Ví dụ, với Console-to-Code, bạn có thể ghi lại việc mình dùng VPC console để tạo subnet, security group, NACL, route table tùy chỉnh và internet gateway, rồi sinh code ở định dạng CloudFormation JSON. Sau đó, bạn có thể sao chép code đó và tùy chỉnh để dùng trong CloudFormation template của mình.

Console-to-Code hiện có thể sinh infrastructure-as-code (IaC) bằng các ngôn ngữ và định dạng sau:

- CDK Java
- CDK Python
- CDK TypeScript
- CloudFormation JSON
- CloudFormation YAML

Để biết thêm thông tin và hướng dẫn cách dùng Console-to-Code, xem [Automating AWS services with Amazon Q Developer Console-to-Code](https://docs.aws.amazon.com/amazonq/latest/qdeveloper-ug/console-to-code.html) trong *Amazon Q Developer User Guide*.
