# Managing Lambda Event Function dependencies with layers

> Nguồn: **AWS Lambda Developer Guide — Managing Lambda Event Function dependencies with layers**
> <https://docs.aws.amazon.com/lambda/latest/dg/chapter-layers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khi nào dùng layer](#1-khi-nào-dùng-layer)
2. [Layer và layer version](#2-layer-và-layer-version)
3. [Cách dùng layer](#3-cách-dùng-layer)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda layer là một file .zip chứa code hoặc dữ liệu bổ sung. Layer thường chứa thư viện dependency, một runtime cho [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md), hoặc file cấu hình.

Sơ đồ sau minh họa sự khác biệt kiến trúc ở mức tổng quan giữa hai Event Function dùng chung dependency. Một bên dùng Lambda layer, bên kia thì không.

![So sánh hai Event Function không dùng layer với hai Event Function dùng chung một layer.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambda-layers-diagram.png)

Khi bạn thêm một layer vào Event Function, Lambda giải nén nội dung layer vào thư mục `/opt` trong [execution environment](03-01-01-02-lambda-runtime-environment.md) của Event Function. Mọi Lambda runtime được hỗ trợ sẵn đều có đường dẫn tới các thư mục cụ thể trong thư mục `/opt`. Nhờ đó Event Function truy cập được nội dung layer. Để biết thêm về các đường dẫn cụ thể này và cách đóng gói layer đúng, xem [Packaging your layer content](03-16-02-packaging-layers.md).

Bạn có thể đưa vào tối đa năm layer cho mỗi Event Function. Ngoài ra, bạn chỉ có thể dùng layer với Lambda Event Function [được deploy dưới dạng file .zip](03-07-01-00-configuration-function-zip.md). Với Event Function [được định nghĩa dưới dạng container image](03-07-02-images-create.md), hãy đóng gói runtime bạn muốn và mọi code dependency khi tạo container image. Để biết thêm thông tin, xem [Working with Lambda layers and extensions in container images](https://aws.amazon.com/blogs/compute/working-with-lambda-layers-and-extensions-in-container-images/) trên AWS Compute Blog.

**Các trang con**

- [Creating and managing a layer](03-16-01-layers-resource.md)
- [Packaging your layer content](03-16-02-packaging-layers.md)
- [Publishing and deleting layer versions in Lambda](03-16-03-creating-deleting-layers.md)
- [Adding layers to Event Functions](03-16-04-adding-layers.md)
- [Controlling access to Lambda layers](03-16-05-layers-permissions.md)
- [Using AWS CloudFormation with layers](03-16-06-layers-cfn.md)
- [Using AWS SAM with layers](03-16-07-layers-sam.md)

## 1. Khi nào dùng layer

**📘 Theo docs AWS**

Có nhiều lý do để cân nhắc dùng layer:

- **Để giảm kích thước deployment package.** Thay vì đưa mọi dependency của Event Function cùng với code vào deployment package, hãy đặt chúng trong một layer. Việc này giữ deployment package nhỏ và gọn gàng.
- **Để tách logic cốt lõi của Event Function khỏi dependency.** Với layer, bạn có thể cập nhật dependency độc lập với code của Event Function, và ngược lại. Điều này thúc đẩy việc tách biệt các mối quan tâm và giúp bạn tập trung vào logic của Event Function.
- **Để dùng chung dependency cho nhiều Event Function.** Sau khi tạo một layer, bạn có thể thêm các layer version của nó vào bao nhiêu Event Function tùy ý trong account. Không có layer, bạn phải đưa cùng các dependency đó vào từng deployment package riêng.
- **Để dùng trình soạn thảo code của Lambda console.** Trình soạn thảo code là công cụ hữu ích để thử nhanh các thay đổi nhỏ trong code Event Function. Tuy nhiên, bạn không dùng được nó nếu deployment package quá lớn. Dùng layer làm giảm kích thước package và có thể giúp bạn dùng được trình soạn thảo code.
- **Để cố định phiên bản SDK nhúng sẵn.** Các SDK nhúng sẵn có thể thay đổi mà không báo trước khi AWS phát hành service và tính năng mới. Bạn có thể cố định một phiên bản SDK bằng cách [tạo một Lambda layer](03-16-00-chapter-layers.md) với đúng phiên bản cần dùng. Khi đó Event Function luôn dùng phiên bản trong layer, ngay cả khi phiên bản nhúng trong service thay đổi.

Nếu bạn làm việc với Lambda Event Function bằng Go hoặc Rust, chúng tôi khuyến nghị không dùng layer. Với Event Function Go và Rust, bạn cung cấp code dưới dạng một file thực thi, gồm code Event Function đã biên dịch cùng mọi dependency của nó. Đặt dependency trong layer buộc Event Function phải tự nạp thêm các assembly trong giai đoạn khởi tạo, có thể làm tăng thời gian cold start. Để có hiệu năng tối ưu cho Event Function Go và Rust, hãy đưa dependency vào cùng deployment package.

**💡 Giải thích thêm**

Với Java, hai lý do về trình soạn thảo code trên console và SDK nhúng sẵn không áp dụng: console không sửa được code Java, và Java runtime không có sẵn AWS SDK. Lý do đáng dùng nhất là chia sẻ dependency cho nhiều function và upload nhanh hơn khi chỉ sửa code.

Layer **không** giúp vượt giới hạn 250 MB: tổng kích thước giải nén vẫn tính cả function và mọi layer.

## 2. Layer và layer version

**📘 Theo docs AWS**

Layer là cha của các layer version của nó. Layer có ARN riêng, không chứa số phiên bản. Layer cũng có mô tả và tag. Hãy tạo layer trước khi publish layer version.

Layer version là một snapshot bất biến của một phiên bản cụ thể của layer. Khi bạn publish layer version đầu tiên, Lambda tạo một layer version với số phiên bản 1. Mỗi lần bạn publish một bản cập nhật cho layer, Lambda tăng số phiên bản và tạo một layer version mới.

Mỗi layer version được xác định bằng một Amazon Resource Name (ARN) duy nhất. Khi thêm layer vào Event Function, bạn phải chỉ rõ layer version muốn dùng (ví dụ, `arn:aws:lambda:us-east-1:123456789012:layer:my-layer:1`).

> **Lưu ý**
>
> Trước đây, bạn publish layer version mà không cần có layer. Các layer version đó tiếp tục hoạt động mà không cần thay đổi gì. Để tạo layer cho các layer version có sẵn, hãy tạo một layer có cùng tên layer. Khi đó layer cho phép bạn thêm mô tả và tag, và dùng policy dựa trên tag cho các layer version đó.

Để biết thêm về việc tạo và quản lý layer, xem [Creating and managing a layer](03-16-01-layers-resource.md). Để biết thêm về việc kiểm soát ai có thể quản lý và dùng layer của bạn, xem [Controlling access to Lambda layers](03-16-05-layers-permissions.md).

**💡 Giải thích thêm**

| | Layer | Layer version |
| --- | --- | --- |
| Là gì | Cái tên chung, có mô tả và tag | Nội dung .zip cụ thể, không sửa được |
| ARN | `...:layer:my-layer` | `...:layer:my-layer:1` |
| Function gắn vào | Không | Có |

Gần giống Maven: layer là `groupId:artifactId`, layer version là bản phát hành `1.0.0`.

## 3. Cách dùng layer

**📘 Theo docs AWS**

Để dùng layer, bạn tạo một layer, đóng gói dependency vào một file .zip (tương tự cách bạn [tạo một deployment package thông thường](03-07-01-00-configuration-function-zip.md)), và publish layer version. Quy trình chung gồm các bước sau:

- **Đầu tiên, tạo một layer.** Bạn chỉ tạo layer một lần. Để biết thêm thông tin, xem [Create a layer](03-16-01-layers-resource.md).
- **Tiếp theo, đóng gói nội dung layer.** Nghĩa là tạo một file .zip. Để biết thêm thông tin, xem [Packaging your layer content](03-16-02-packaging-layers.md).
- **Publish một layer version của layer.** Mỗi lần cập nhật nội dung layer, hãy đóng gói và publish một layer version mới. Để biết thêm thông tin, xem [Publishing a layer version](03-16-03-creating-deleting-layers.md).
- **Thêm layer version vào Event Function.** Để biết thêm thông tin, xem [Adding layers to Event Functions](03-16-04-adding-layers.md).
