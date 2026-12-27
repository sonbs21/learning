# Using code signing to verify code integrity with Lambda

> Nguồn: **AWS Lambda Developer Guide — Using code signing to verify code integrity with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-codesigning.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Xác thực chữ ký](#1-xác-thực-chữ-ký)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Code signing giúp đảm bảo chỉ code đáng tin cậy được deploy vào Lambda function. Bằng AWS Signer, bạn có thể tạo các code package được ký số cho function. Khi bạn [thêm một code signing configuration vào một function](06-09-01-configuration-codesigning-create.md), Lambda xác minh rằng mọi lần deploy code mới đều được ký bởi một nguồn đáng tin cậy. Vì các bước kiểm tra code signing chạy lúc deploy, việc thực thi function không bị ảnh hưởng. Để biết thông tin về quản lý các policy code signing, xem [Configuring IAM policies for Lambda code signing configurations](06-09-02-config-codesigning-policies.md).

> **Lưu ý**
>
> Code signing áp dụng cho Lambda Event Functions được deploy dưới dạng .zip file archive. Lambda Web Functions và Lambda MicroVMs không dùng nó.

> **Quan trọng**
>
> Code signing configuration chỉ ngăn các lần deploy mới của code chưa ký. Nếu bạn thêm một code signing configuration vào một function có sẵn chứa code chưa ký, code đó tiếp tục chạy cho tới khi bạn deploy một code package mới.

Khi bạn bật code signing cho một function, mọi [layer](../03%20-%20Event%20Functions/03-16-00-chapter-layers.md) bạn thêm vào function cũng phải được ký bởi một signing profile được cho phép.

Không mất thêm phí khi dùng AWS Signer hoặc code signing cho AWS Lambda.

**Các trang con**

- [Creating code signing configurations for Lambda](06-09-01-configuration-codesigning-create.md)
- [Configuring IAM policies for Lambda code signing configurations](06-09-02-config-codesigning-policies.md)
- [Using tags on code signing configurations](06-09-03-tags-csc.md)

## 1. Xác thực chữ ký

**📘 Theo docs AWS**

Lambda thực hiện các bước kiểm tra sau khi bạn deploy một code package đã ký vào function:

1. **Integrity**: Xác thực rằng code package không bị sửa đổi kể từ khi được ký. Lambda so sánh hash của package với hash từ chữ ký.
2. **Expiry**: Xác thực rằng chữ ký của code package chưa hết hạn.
3. **Mismatch**: Xác thực rằng code package được ký bằng một signing profile được cho phép.
4. **Revocation**: Xác thực rằng chữ ký của code package chưa bị thu hồi.

Khi tạo một code signing configuration, bạn có thể dùng tham số [UntrustedArtifactOnDeployment](https://docs.aws.amazon.com/lambda/latest/api/API_CodeSigningPolicies.html#lambda-Type-CodeSigningPolicies-UntrustedArtifactOnDeployment) để chỉ định cách Lambda phản hồi nếu các bước kiểm tra expiry, mismatch hoặc revocation thất bại. Bạn có thể chọn một trong các hành động sau:

- `Warn`: Đây là cài đặt mặc định. Lambda cho phép deploy code package, nhưng đưa ra một cảnh báo. Lambda phát một Amazon CloudWatch metric mới (`SignatureValidationErrors`) và cũng lưu cảnh báo trong CloudTrail log.
- `Enforce` Lambda đưa ra một cảnh báo (giống như với hành động `Warn`) và chặn việc deploy code package.

**💡 Giải thích thêm**

| Kiểm tra | Câu hỏi | `Warn` / `Enforce` có điều khiển không |
| --- | --- | --- |
| Integrity | Gói có bị sửa sau khi ký không? | Không |
| Expiry | Chữ ký còn hạn không? | Có |
| Mismatch | Người ký có trong danh sách cho phép không? | Có |
| Revocation | Chữ ký có bị thu hồi không? | Có |

Mặc định là `Warn`, tức code không hợp lệ **vẫn được deploy**. Muốn chặn thật sự, bạn phải chọn `Enforce`.
