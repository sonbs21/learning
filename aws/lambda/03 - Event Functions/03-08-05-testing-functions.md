# Testing Lambda Event Functions in the console

> Nguồn: **AWS Lambda Developer Guide — Testing Lambda Event Functions in the console**
> <https://docs.aws.amazon.com/lambda/latest/dg/testing-functions.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Gọi Event Function bằng test event](#1-gọi-event-function-bằng-test-event)
2. [Tạo private test event](#2-tạo-private-test-event)
3. [Tạo shareable test event](#3-tạo-shareable-test-event)
4. [Xóa schema của shareable test event](#4-xóa-schema-của-shareable-test-event)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể test Lambda Event Function trong console bằng cách gọi function với một test event. *Test event* là một JSON input cho Event Function. Nếu function không cần input, event có thể là một tài liệu rỗng `({})`.

Khi bạn chạy test trong console, Lambda gọi function đồng bộ với test event. Runtime của function chuyển event JSON thành một object và truyền nó vào handler method trong code để xử lý.

**Tạo test event**

Trước khi test được trong console, bạn cần tạo một private test event hoặc shareable test event.

## 1. Gọi Event Function bằng test event

**📘 Theo docs AWS**

**Để test một Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function mà bạn muốn test.
3. Chọn tab **Test**.
4. Trong **Test event**, chọn **Create new event** hoặc **Edit saved event** rồi chọn event đã lưu mà bạn muốn dùng.
5. Tùy chọn: chọn một **Template** cho event JSON.
6. Chọn **Test**.
7. Để xem lại kết quả test, trong **Execution result**, mở rộng **Details**.

Để gọi Event Function mà không lưu test event, chọn **Test** trước khi lưu. Thao tác này tạo một test event chưa lưu mà Lambda chỉ giữ trong thời gian của session.

Với các runtime Node.js, Python và Ruby, bạn cũng có thể truy cập các test event đã lưu và chưa lưu của mình ở tab **Code**. Dùng mục **TEST EVENTS** để tạo, sửa và chạy test.

**💡 Giải thích thêm**

Java không có trong danh sách runtime dùng được mục **TEST EVENTS** ở tab **Code**. Với function Java, bạn test ở tab **Test**.

## 2. Tạo private test event

**📘 Theo docs AWS**

Private test event chỉ dùng được bởi người tạo event, và không cần thêm permission nào để dùng. Bạn có thể tạo và lưu tối đa 10 private test event cho mỗi Event Function.

**Để tạo private test event**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function mà bạn muốn test.
3. Chọn tab **Test**.
4. Trong **Test event**, làm như sau:
   1. Chọn một **Template**.
   2. Nhập **Name** cho test.
   3. Trong ô nhập văn bản, nhập JSON test event.
   4. Trong **Event sharing settings**, chọn **Private**.
5. Chọn **Save changes**.

Với các runtime Node.js, Python và Ruby, bạn cũng có thể tạo test event ở tab **Code**. Dùng mục **TEST EVENTS** để tạo, sửa và chạy test.

## 3. Tạo shareable test event

**📘 Theo docs AWS**

Shareable test event là test event mà bạn có thể chia sẻ với các user khác trong cùng AWS account. Bạn có thể sửa shareable test event của user khác và gọi Event Function bằng chúng.

Lambda lưu shareable test event dưới dạng schema trong một [Amazon EventBridge (CloudWatch Events) schema registry](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-schema-registry.html) tên `lambda-testevent-schemas`. Vì Lambda dùng registry này để lưu và gọi các shareable test event bạn tạo, chúng tôi khuyến nghị bạn không sửa registry này, và không tạo registry nào dùng tên `lambda-testevent-schemas`.

Để xem, chia sẻ và sửa shareable test event, bạn phải có permission cho tất cả [thao tác EventBridge (CloudWatch Events) schema registry API](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/operations.html) sau:

- [schemas.CreateRegistry](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname.html#CreateRegistry)
- [schemas.CreateSchema](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname-schemas-name-schemaname.html#CreateSchema)
- [schemas.DeleteSchema](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname-schemas-name-schemaname.html#DeleteSchema)
- [schemas.DeleteSchemaVersion](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname-schemas-name-schemaname-version-schemaversion.html#DeleteSchemaVersion)
- [schemas.DescribeRegistry](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname.html#DescribeRegistry)
- [schemas.DescribeSchema](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname-schemas-name-schemaname.html#DescribeSchema)
- [schemas.GetDiscoveredSchema](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-discover.html#GetDiscoveredSchema)
- [schemas.ListSchemaVersions](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname-schemas-name-schemaname-versions.html#ListSchemaVersions)
- [schemas.UpdateSchema](https://docs.aws.amazon.com/eventbridge/latest/schema-reference/v1-registries-name-registryname-schemas-name-schemaname.html#UpdateSchema)

Lưu ý rằng việc lưu các chỉnh sửa trên một shareable test event sẽ ghi đè event đó.

Nếu bạn không tạo, sửa hoặc xem được shareable test event, hãy kiểm tra account của bạn có đủ permission bắt buộc cho các thao tác này hay không. Nếu đã có đủ permission mà vẫn không truy cập được shareable test event, hãy kiểm tra xem có [resource-based policy](03-23-02-02-00-access-control-resource-based.md) nào giới hạn quyền truy cập EventBridge (CloudWatch Events) registry hay không.

**Để tạo shareable test event**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên Event Function mà bạn muốn test.
3. Chọn tab **Test**.
4. Trong **Test event**, làm như sau:
   1. Chọn một **Template**.
   2. Nhập **Name** cho test.
   3. Trong ô nhập văn bản, nhập JSON test event.
   4. Trong **Event sharing settings**, chọn **Shareable**.
5. Chọn **Save changes**.

**Dùng shareable test event với AWS Serverless Application Model.**

Bạn có thể dùng AWS SAM để gọi shareable test event. Xem [sam remote test-event](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/using-sam-cli-remote-test-event.html) trong [AWS Serverless Application Model Developer Guide](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/using-sam-cli-remote-test-event.html)

**💡 Giải thích thêm**

| | Private | Shareable |
| --- | --- | --- |
| Ai dùng được | Chỉ người tạo | Các user khác trong cùng AWS account có đủ permission |
| Permission bổ sung | Không cần | Cần permission cho EventBridge schema registry API |
| Bạn sửa rồi lưu | Chỉ ảnh hưởng bạn | Ghi đè event mà người khác cũng dùng |

## 4. Xóa schema của shareable test event

**📘 Theo docs AWS**

Khi bạn xóa shareable test event, Lambda gỡ chúng khỏi registry `lambda-testevent-schemas`. Nếu bạn gỡ shareable test event cuối cùng khỏi registry, Lambda xóa registry đó.

Nếu bạn xóa Event Function, Lambda không xóa các schema shareable test event đi kèm. Bạn phải dọn các tài nguyên này thủ công từ [EventBridge (CloudWatch Events) console](https://console.aws.amazon.com/events).
