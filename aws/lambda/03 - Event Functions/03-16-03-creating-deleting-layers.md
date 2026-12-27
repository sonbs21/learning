# Publishing and deleting layer versions in Lambda

> Nguồn: **AWS Lambda Developer Guide — Publishing and deleting layer versions in Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/creating-deleting-layers.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Publish một layer version](#1-publish-một-layer-version)
2. [Xóa một layer version](#2-xóa-một-layer-version)
   - [2.1. Ảnh hưởng của việc xóa layer version tới quota lưu trữ](#21-ảnh-hưởng-của-việc-xóa-layer-version-tới-quota-lưu-trữ)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda layer là một file .zip chứa code hoặc dữ liệu bổ sung. Layer thường chứa thư viện dependency, một runtime cho [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md), hoặc file cấu hình.

Mục này giải thích cách publish và xóa layer version trong Lambda. Để biết thêm về khái niệm layer và lý do nên cân nhắc dùng chúng, xem [Managing Lambda Event Function dependencies with layers](03-16-00-chapter-layers.md).

Hãy tạo layer trước. Bạn tạo layer một lần, rồi publish layer version của layer mỗi khi cập nhật nội dung layer. Để xem hướng dẫn tạo layer, xem [Create a layer](03-16-01-layers-resource.md). Sau khi tạo layer, [đóng gói nội dung layer](03-16-02-packaging-layers.md), rồi publish một layer version. Mục này chỉ hướng dẫn publish và xóa layer version bằng Lambda console hoặc Lambda API. Để dùng AWS CloudFormation, xem [Using AWS CloudFormation with layers](03-16-06-layers-cfn.md). Để dùng AWS Serverless Application Model (AWS SAM), xem [Using AWS SAM with layers](03-16-07-layers-sam.md).

## 1. Publish một layer version

**📘 Theo docs AWS**

> **Lưu ý**
>
> Nếu bạn chưa tạo layer, hãy tạo nó trước khi publish layer version đầu tiên. Để xem hướng dẫn, xem [Create a layer](03-16-01-layers-resource.md). Các layer version bạn đã publish mà không có layer tiếp tục hoạt động mà không cần thay đổi gì.

Để publish một layer version, bạn có thể upload file .zip từ máy local hoặc từ Amazon Simple Storage Service (Amazon S3). Khi upload từ Amazon S3, bạn có thể chọn để Lambda copy code vào Lambda-managed storage hoặc tham chiếu trực tiếp từ S3 bucket của bạn. Để biết thêm thông tin, xem [Self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md).

Lambda giải nén nội dung layer vào thư mục `/opt` khi thiết lập execution environment cho Lambda Event Function.

Layer có thể có một hoặc nhiều [layer version](03-16-00-chapter-layers.md). Khi bạn publish layer version đầu tiên, Lambda đặt số phiên bản là 1. Bạn có thể đổi quyền trên một layer version có sẵn bất cứ lúc nào. Tuy nhiên, để cập nhật code hoặc thay đổi cấu hình khác, bạn phải tạo một phiên bản mới của layer.

**Để publish một layer version (console), làm theo:**

1. Mở [trang Layers](https://console.aws.amazon.com/lambda/home#/layers) của Lambda console.
2. Chọn **Create layer**.
3. Trong **Layer configuration**, với **Name**, nhập tên cho layer.
4. (Tùy chọn) Với **Description**, nhập mô tả cho layer version.
5. Để upload code của layer, làm một trong các cách sau:
   - Để upload file .zip từ máy tính, chọn **Upload a .zip file**. Sau đó chọn **Upload** để chọn file .zip local.
   - Để upload file từ Amazon S3, chọn **Upload a file from Amazon S3**. Sau đó, với **Amazon S3 link URL**, nhập link tới file.
6. Nếu bạn chọn upload từ Amazon S3, trong **Code storage mode**, chọn một trong các mục sau:
   - **Copy mode (default)**
   - **Reference mode**
7. (Tùy chọn) Với **Compatible architectures**, chọn một hoặc cả hai giá trị. Để biết thêm thông tin, xem [Selecting and configuring an instruction set architecture for your Lambda function](03-07-06-foundation-arch.md).
8. (Tùy chọn) Với **Compatible runtimes**, chọn các runtime tương thích với layer.
9. (Tùy chọn) Với **License**, nhập thông tin license cần thiết.
10. Chọn **Create**.

Ngoài ra, bạn có thể chạy lệnh AWS Command Line Interface (CLI) [publish-layer-version](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/publish-layer-version.html). Khi upload từ Amazon S3, thêm `S3ObjectStorageMode=REFERENCE` để dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md), hoặc bỏ qua (mặc định là `COPY`) để dùng Lambda-managed storage. Ví dụ:

```
aws lambda publish-layer-version --layer-name my-layer --zip-file fileb://layer.zip --compatible-runtimes python3.14
```

Mỗi lần bạn chạy `publish-layer-version`, Lambda tạo một [phiên bản mới của layer](03-16-00-chapter-layers.md).

**💡 Giải thích thêm**

- Với Java, đổi thành `--compatible-runtimes java21` (hoặc runtime của bạn).
- Publish phiên bản mới **không** tự cập nhật các function đang dùng phiên bản cũ. Bạn phải cập nhật từng function sang ARN mới.

## 2. Xóa một layer version

**📘 Theo docs AWS**

Để xóa một layer version, dùng thao tác API [DeleteLayerVersion](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteLayerVersion.html). Ví dụ, chạy lệnh AWS CLI [delete-layer-version](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/delete-layer-version.html) với tên layer và layer version được chỉ định.

```
aws lambda delete-layer-version --layer-name my-layer --version-number 1
```

Để xóa một layer và mọi layer version của nó trong một thao tác, dùng thao tác API [DeleteLayer](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteLayer.html). Để xem hướng dẫn xóa layer, xem [Delete a layer](03-16-01-layers-resource.md).

Khi bạn xóa một layer version, bạn không còn cấu hình được Event Function mới dùng nó. Tuy nhiên, mọi Event Function đang tham chiếu tới layer version đã xóa tiếp tục chạy với nội dung layer đó. Điều tương tự áp dụng cho từng layer version mà [DeleteLayer](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteLayer.html) xóa.

Lambda không bao giờ dùng lại số phiên bản cho một tên layer. Ví dụ, nếu phiên bản 3 là layer version mới nhất của `my-layer` và bạn xóa nó, layer version tiếp theo bạn publish là phiên bản 4. Nếu bạn xóa layer rồi sau đó tạo một layer cùng tên, layer version tiếp theo vẫn nhận số phiên bản kế tiếp.

> **Lưu ý**
>
> Xóa một layer version không bao giờ vô hiệu hóa các Event Function tham chiếu tới nó. Event Function vẫn `Active` dù layer dùng Lambda-managed storage hay self-managed S3 storage. Trạng thái `Inactive` chỉ áp dụng khi Lambda mất quyền truy cập source code của chính Event Function được lưu trong một S3 bucket tự quản lý. Nếu một layer version dùng self-managed S3 storage và Lambda mất quyền truy cập object nguồn, các Event Function vẫn `Active`, nhưng bạn không cập nhật được cấu hình của Event Function với layer version đó. Để biết thêm thông tin, xem [Function lifecycle with self-managed storage](03-07-03-configuration-self-managed-storage.md).

### 2.1. Ảnh hưởng của việc xóa layer version tới quota lưu trữ

**📘 Theo docs AWS**

Ảnh hưởng của việc xóa một layer version tới quota lưu trữ phụ thuộc vào storage mode mà layer và các function tham chiếu tới nó sử dụng.

- **Layer dùng Lambda-managed storage (COPY):** Khi bạn xóa một layer version dùng Lambda-managed storage, code của layer được gỡ khỏi quota Lambda-managed storage của account. Tuy nhiên, mọi Event Function vẫn tham chiếu tới layer version đã xóa tiếp tục truy cập được nội dung layer. Nội dung layer tính vào quota kích thước deployment package của Event Function (250 MB khi giải nén) nhưng không còn tính vào quota Lambda-managed storage ở mức account.
- **Layer dùng self-managed S3 storage (REFERENCE):** Các layer dùng [self-managed S3 code storage](03-07-03-configuration-self-managed-storage.md) không chiếm Lambda-managed storage, nên xóa chúng không ảnh hưởng tới quota Lambda-managed storage.
