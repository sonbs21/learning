# Using tags on Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Using tags on Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-tags.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Permission cần có để làm việc với tag](#1-permission-cần-có-để-làm-việc-với-tag)
2. [Dùng tag với Lambda console](#2-dùng-tag-với-lambda-console)
3. [Dùng tag với AWS CLI](#3-dùng-tag-với-aws-cli)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể gắn tag cho function để sắp xếp và quản lý tài nguyên. Tag là các cặp key-value dạng tự do gắn với tài nguyên, được hỗ trợ trên nhiều dịch vụ AWS. Để biết thêm về các trường hợp dùng tag, xem [Common tagging strategies](https://docs.aws.amazon.com/tag-editor/latest/userguide/best-practices-and-strats.html#tag-strategies) trong *Tagging AWS Resources and Tag Editor Guide*.

Tag áp dụng ở cấp function, không áp dụng cho version hoặc alias. Tag không thuộc cấu hình riêng theo version mà AWS Lambda tạo snapshot khi bạn publish một version. Bạn có thể dùng Lambda API để xem và cập nhật tag. Bạn cũng có thể xem và cập nhật tag khi quản lý một function cụ thể trong Lambda console.

Bạn cũng có thể dùng tag để kiểm soát truy cập function bằng attribute-based access control (ABAC). Xem thêm [Using attribute-based access control in Lambda](03-23-02-03-00-attribute-based-access-control.md).

Bạn cũng có thể gắn tag cho layer. Để biết thêm về gắn tag cho layer, xem [Layer tags](03-16-01-layers-resource.md).

## 1. Permission cần có để làm việc với tag

**📘 Theo docs AWS**

Để cho phép một AWS Identity and Access Management (IAM) identity (user, group hoặc role) đọc hoặc đặt tag trên một tài nguyên, cấp cho nó các permission tương ứng:

- **lambda:ListTags** – Khi tài nguyên có tag, cấp permission này cho bất kỳ ai cần gọi `ListTags` trên nó. Với Event Function có tag, permission này cũng cần cho `GetFunction`.
- **lambda:TagResource** – Cấp permission này cho bất kỳ ai cần gọi `TagResource` hoặc gắn tag khi tạo.

Tùy chọn, cân nhắc cấp thêm permission **lambda:UntagResource** để cho phép các lời gọi `UntagResource` tới tài nguyên.

Xem thêm [Identity-based IAM policies for Lambda](03-23-02-01-00-access-control-identity-based.md).

## 2. Dùng tag với Lambda console

**📘 Theo docs AWS**

Bạn có thể dùng Lambda console để tạo function có tag, thêm tag vào function hiện có, và lọc function theo tag bạn đã thêm.

**Để thêm tag khi tạo function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch** hoặc **Container image**.
4. Dưới **Basic information**, thiết lập function. Để biết thêm về cấu hình function, xem [Configuring AWS Lambda Event Functions](03-07-00-lambda-functions.md).
5. Mở rộng **Advanced settings**, rồi chọn **Enable tags**.
6. Chọn **Add new tag**, rồi nhập **Key** và **Value** tùy chọn. Để thêm nhiều tag, lặp lại bước này.
7. Chọn **Create Event Function**.

**Để thêm tag vào function hiện có**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên của một function.
3. Chọn **Configuration**, rồi chọn **Tags**.
4. Dưới **Tags**, chọn **Manage tags**.
5. Chọn **Add new tag**, rồi nhập **Key** và **Value** tùy chọn. Để thêm nhiều tag, lặp lại bước này.
6. Chọn **Save**.

**Để lọc function theo tag**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn ô tìm kiếm để xem danh sách thuộc tính function và tag key.
3. Chọn một tag key để xem danh sách value đang được dùng trong AWS Region hiện tại.
4. Chọn **Use: "tag-name"** để xem mọi function gắn tag với key này, hoặc chọn một **Operator** để lọc thêm theo value.
5. Chọn tag value để lọc theo tổ hợp tag key và value.

Thanh tìm kiếm cũng hỗ trợ tìm tag key. Nhập `tag` để chỉ xem danh sách tag key, hoặc nhập tên một key để tìm nó trong danh sách.

## 3. Dùng tag với AWS CLI

**📘 Theo docs AWS**

Bạn có thể thêm và gỡ tag trên các tài nguyên Lambda hiện có, gồm cả function, bằng Lambda API. Bạn cũng có thể thêm tag khi tạo function, để giữ tài nguyên có tag trong toàn bộ vòng đời.

### 3.1 Cập nhật tag bằng Lambda tag API

Bạn có thể thêm và gỡ tag cho các tài nguyên Lambda được hỗ trợ qua các thao tác API [TagResource](https://docs.aws.amazon.com/lambda/latest/api/API_TagResource.html) và [UntagResource](https://docs.aws.amazon.com/lambda/latest/api/API_UntagResource.html).

Bạn có thể gọi các thao tác này bằng AWS CLI. Để thêm tag vào tài nguyên hiện có, dùng lệnh `tag-resource`. Ví dụ này thêm hai tag, một với key *Department* và một với key *CostCenter*.

```
aws lambda tag-resource \
--resource arn:aws:lambda:us-east-2:123456789012:resource-type:my-resource \
--tags Department=Marketing,CostCenter=1234ABCD
```

Để gỡ tag, dùng lệnh `untag-resource`. Ví dụ này gỡ tag có key *Department*.

```
aws lambda untag-resource --resource arn:aws:lambda:us-east-1:123456789012:resource-type:resource-identifier \
--tag-keys Department
```

### 3.2 Thêm tag khi tạo function

Để tạo Lambda function mới có tag, dùng thao tác API [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html). Chỉ định tham số `Tags`. Bạn có thể gọi thao tác này bằng lệnh CLI `create-function` với tùy chọn --tags.

Trước khi dùng tham số tags với `CreateFunction`, đảm bảo role của bạn có permission gắn tag cho tài nguyên bên cạnh các permission thông thường cần cho thao tác này. Để biết thêm về permission gắn tag, xem [mục 1](#1-permission-cần-có-để-làm-việc-với-tag). Ví dụ này thêm hai tag, một với key *Department* và một với key *CostCenter*.

```bash
aws lambda create-function --function-name my-function
--handler index.js --runtime nodejs24.x \
--role arn:aws:iam::123456789012:role/lambda-role \
--tags Department=Marketing,CostCenter=1234ABCD
```

**💡 Giải thích thêm**

Lệnh trên chép nguyên từ docs gốc và thiếu dấu `\` ở cuối dòng đầu. Thêm `\` vào đó trước khi chạy.

### 3.3 Xem tag trên function

**📘 Theo docs AWS**

Để xem các tag áp dụng cho một tài nguyên Lambda cụ thể, dùng thao tác API `ListTags`. Xem thêm [ListTags](https://docs.aws.amazon.com/lambda/latest/api/API_ListTags.html).

Bạn có thể gọi thao tác này bằng lệnh AWS CLI `list-tags` với một ARN (Amazon Resource Name).

```
aws lambda list-tags --resource arn:aws:lambda:us-east-1:123456789012:resource-type:resource-identifier
```

Bạn có thể xem các tag áp dụng cho một tài nguyên cụ thể bằng thao tác API [GetFunction](https://docs.aws.amazon.com/lambda/latest/api/API_GetFunction.html). Các loại tài nguyên khác không có chức năng tương đương.

Bạn có thể gọi thao tác này bằng lệnh CLI `get-function`:

```bash
aws lambda get-function --function-name my-function
```

### 3.4 Lọc tài nguyên theo tag

Bạn có thể dùng thao tác API [GetResources](https://docs.aws.amazon.com/resourcegroupstagging/latest/APIReference/API_GetResources.html) của AWS Resource Groups Tagging API để lọc tài nguyên theo tag. Thao tác `GetResources` nhận tối đa 10 bộ lọc, mỗi bộ lọc chứa một tag key và tối đa 10 tag value. Bạn cung cấp `ResourceType` cho `GetResources` để lọc theo loại tài nguyên cụ thể.

Bạn có thể gọi thao tác này bằng lệnh AWS CLI `get-resources`. Để xem ví dụ dùng `get-resources`, xem [get-resources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/resourcegroupstaggingapi/get-resources.html#examples) trong *AWS CLI Command Reference*.
