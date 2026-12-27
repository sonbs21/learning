# Automate security assessments for Lambda with Amazon Inspector

> Nguồn: **AWS Lambda Developer Guide — Automate security assessments for Lambda with Amazon Inspector**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-code-scanning.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

[Amazon Inspector](https://aws.amazon.com/inspector/) là một dịch vụ quản lý lỗ hổng, liên tục quét các workload để tìm các lỗ hổng phần mềm đã biết và việc phơi lộ mạng ngoài ý muốn. Amazon Inspector tạo một finding mô tả lỗ hổng, nhận diện tài nguyên bị ảnh hưởng, đánh giá mức độ nghiêm trọng của lỗ hổng, và cung cấp hướng dẫn khắc phục.

Hỗ trợ của Amazon Inspector cung cấp các đánh giá lỗ hổng bảo mật liên tục, tự động cho Lambda function và layer. Amazon Inspector cung cấp hai loại quét cho Lambda:

- **Lambda standard scanning (mặc định):** Quét các dependency của ứng dụng trong một Lambda function và các layer của nó để tìm [lỗ hổng package](https://docs.aws.amazon.com/inspector/latest/user/findings-types.html#findings-types-package).
- **Lambda code scanning**: Quét code ứng dụng tùy chỉnh trong function và layer để tìm [lỗ hổng code](https://docs.aws.amazon.com/inspector/latest/user/findings-types.html#findings-types-code). Bạn có thể kích hoạt riêng Lambda standard scanning, hoặc kích hoạt Lambda standard scanning cùng với Lambda code scanning.

Để bật Amazon Inspector, vào [Amazon Inspector console](https://console.aws.amazon.com/inspector/), mở rộng phần **Settings**, và chọn **Account Management**. Trên tab **Accounts**, chọn **Activate**, rồi chọn một trong các tùy chọn quét.

Bạn có thể bật Amazon Inspector cho nhiều account và ủy quyền quản lý Amazon Inspector cho tổ chức tới các account cụ thể khi thiết lập Amazon Inspector. Khi bật, bạn cần cấp quyền cho Amazon Inspector bằng cách tạo role: `AWSServiceRoleForAmazonInspector2`. Trong Amazon Inspector console, bạn có thể tạo role này bằng một tùy chọn một bước.

Với Lambda standard scanning, Amazon Inspector bắt đầu quét lỗ hổng Lambda function trong các tình huống sau:

- Ngay khi Amazon Inspector phát hiện một Lambda function có sẵn.
- Khi bạn deploy một Lambda function mới.
- Khi bạn deploy một bản cập nhật cho code ứng dụng hoặc dependency của một Lambda function có sẵn hoặc các layer của nó.
- Bất cứ khi nào Amazon Inspector thêm một mục common vulnerabilities and exposures (CVE) mới vào cơ sở dữ liệu của mình, và CVE đó liên quan tới function của bạn.

Với Lambda code scanning, Amazon Inspector đánh giá code ứng dụng của Lambda function bằng automated reasoning và machine learning, phân tích code ứng dụng về mức độ tuân thủ bảo mật tổng thể. Nếu Amazon Inspector phát hiện một lỗ hổng trong code ứng dụng của Lambda function, Amazon Inspector tạo một finding **Code Vulnerability** chi tiết. Để xem danh sách các phát hiện có thể có, xem [Amazon CodeGuru Detector Library](https://docs.aws.amazon.com/codeguru/detector-library/).

Để xem các finding, vào [Amazon Inspector console](https://console.aws.amazon.com/inspector/). Trong menu **Findings**, chọn **By Lambda function** để hiển thị kết quả quét bảo mật đã được thực hiện trên các Lambda function.

Để loại một Lambda function khỏi standard scanning, gắn cho function cặp key-value sau:

- `Key:InspectorExclusion`
- `Value:LambdaStandardScanning`

Để loại một Lambda function khỏi code scan, gắn cho function cặp key-value sau:

- `Key:InspectorCodeExclusion`
- `Value:LambdaCodeScanning`

Ví dụ, như trong hình sau, Amazon Inspector tự động phát hiện lỗ hổng và phân loại các finding thuộc loại **Code Vulnerability**, cho biết lỗ hổng nằm trong code của function, chứ không phải trong một trong các thư viện mà code phụ thuộc. Bạn có thể kiểm tra các chi tiết này cho một function cụ thể hoặc nhiều function cùng lúc.

![Amazon Inspector tìm thấy lỗ hổng trong code Lambda.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-code-scanning-1.png)

Bạn có thể đi sâu hơn vào từng finding và tìm hiểu cách khắc phục vấn đề.

![Amazon Inspector console hiển thị chi tiết lỗ hổng code.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-code-scanning-2.png)

Khi làm việc với Lambda function, hãy đảm bảo bạn tuân thủ quy ước đặt tên cho Lambda function. Để biết thêm thông tin, xem [Working with Lambda environment variables](../03%20-%20Event%20Functions/03-07-08-00-configuration-envvars.md).

Bạn chịu trách nhiệm về các đề xuất khắc phục mà bạn chấp nhận. Luôn xem xét các đề xuất khắc phục trước khi chấp nhận chúng. Bạn có thể cần chỉnh sửa các đề xuất khắc phục để đảm bảo code làm đúng điều bạn dự định.

**💡 Giải thích thêm**

| | Standard scanning | Code scanning |
| --- | --- | --- |
| Quét gì | Thư viện bạn dùng, ví dụ các dependency trong `pom.xml` | Code bạn tự viết |
| Tìm gì | Phiên bản thư viện có CVE đã biết | Lỗi bảo mật trong code |
| Bật riêng được không | Được | Không, phải đi kèm standard scanning |

Điểm hữu ích của standard scanning: function không đổi gì vẫn được quét lại khi có CVE mới.
