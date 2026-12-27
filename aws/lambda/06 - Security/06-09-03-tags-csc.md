# Using tags on code signing configurations

> Nguồn: **AWS Lambda Developer Guide — Using tags on code signing configurations**
> <https://docs.aws.amazon.com/lambda/latest/dg/tags-csc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quyền cần có để làm việc với tag](#1-quyền-cần-có-để-làm-việc-với-tag)
2. [Dùng tag với Lambda console](#2-dùng-tag-với-lambda-console)
3. [Dùng tag với AWS CLI](#3-dùng-tag-với-aws-cli)
   - [3.1. Cập nhật tag bằng các Lambda tag API](#31-cập-nhật-tag-bằng-các-lambda-tag-api)
   - [3.2. Thêm tag khi tạo một code signing configuration](#32-thêm-tag-khi-tạo-một-code-signing-configuration)
   - [3.3. Xem tag bằng các Lambda tag API](#33-xem-tag-bằng-các-lambda-tag-api)
   - [3.4. Lọc tài nguyên theo tag](#34-lọc-tài-nguyên-theo-tag)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể gắn tag cho code signing configuration để tổ chức và quản lý tài nguyên. Tag là các cặp key-value dạng tự do được liên kết với tài nguyên của bạn và được hỗ trợ trên các dịch vụ AWS. Để biết thêm về các use case của tag, xem [Common tagging strategies](https://docs.aws.amazon.com/tag-editor/latest/userguide/best-practices-and-strats.html#tag-strategies) trong *Tagging AWS Resources and Tag Editor Guide*.

Bạn có thể dùng AWS Lambda API để xem và cập nhật tag. Bạn cũng có thể xem và cập nhật tag khi quản lý một code signing configuration cụ thể trong Lambda console.

## 1. Quyền cần có để làm việc với tag

**📘 Theo docs AWS**

Để cho phép một identity AWS Identity and Access Management (IAM) (user, group hoặc role) đọc hoặc đặt tag trên một tài nguyên, cấp cho nó các quyền tương ứng:

- **lambda:ListTags**–Khi một tài nguyên có tag, cấp quyền này cho bất kỳ ai cần gọi `ListTags` trên nó. Với các Event Function có tag, quyền này cũng cần thiết cho `GetFunction`.
- **lambda:TagResource**–Cấp quyền này cho bất kỳ ai cần gọi `TagResource` hoặc thực hiện gắn tag khi tạo.

Tùy chọn, cân nhắc cấp thêm quyền **lambda:UntagResource** để cho phép các lời gọi `UntagResource` tới tài nguyên.

Để biết thêm thông tin, xem [Identity-based IAM policies for Lambda](../03%20-%20Event%20Functions/03-23-02-01-00-access-control-identity-based.md).

## 2. Dùng tag với Lambda console

**📘 Theo docs AWS**

Bạn có thể dùng Lambda console để tạo code signing configuration có tag, thêm tag vào code signing configuration có sẵn, và lọc code signing configuration theo tag.

Để thêm một tag khi tạo một code signing configuration, làm theo:

1. Mở [Code signing configurations](https://console.aws.amazon.com/lambda/home#/code-signing-configurations) trong Lambda console.
2. Từ phần đầu của content pane, chọn **Create configuration**.
3. Trong phần ở trên cùng của content pane, thiết lập code signing configuration. Để biết thêm về cấu hình code signing configuration, xem [Using code signing to verify code integrity with Lambda](06-09-00-configuration-codesigning.md).
4. Trong phần **Tags**, chọn **Add new tag**.
5. Trong trường **Key**, nhập tag key. Để biết thông tin về các giới hạn khi gắn tag, xem [Tag naming limits and requirements](https://docs.aws.amazon.com/tag-editor/latest/userguide/best-practices-and-strats.html#id_tags_naming_best_practices) trong *Tagging AWS Resources and Tag Editor Guide*.
6. Chọn **Create configuration**.

Để thêm một tag vào một code signing configuration có sẵn, làm theo:

1. Mở [Code signing configurations](https://console.aws.amazon.com/lambda/home#/code-signing-configurations) trong Lambda console.
2. Chọn tên của code signing configuration.
3. Trong các tab bên dưới pane **Detail**, chọn **Tags**.
4. Chọn **Manage tags**.
5. Chọn **Add new tag**.
6. Trong trường **Key**, nhập tag key. Để biết thông tin về các giới hạn khi gắn tag, xem [Tag naming limits and requirements](https://docs.aws.amazon.com/tag-editor/latest/userguide/best-practices-and-strats.html#id_tags_naming_best_practices) trong *Tagging AWS Resources and Tag Editor Guide*.
7. Chọn **Save**.

Để lọc code signing configuration theo tag, làm theo:

1. Mở [Code signing configurations](https://console.aws.amazon.com/lambda/home#/code-signing-configurations) trong Lambda console.
2. Chọn hộp tìm kiếm.
3. Từ danh sách thả xuống, chọn tag của bạn bên dưới tiêu đề phụ **Tags**.
4. Chọn **Use: "tag-name"** để xem mọi code signing configuration được gắn key này, hoặc chọn một **Operator** để lọc thêm theo giá trị.
5. Chọn giá trị tag để lọc theo tổ hợp tag key và value.

Hộp tìm kiếm cũng hỗ trợ tìm tag key. Nhập tên một key để tìm nó trong danh sách.

## 3. Dùng tag với AWS CLI

**📘 Theo docs AWS**

Bạn có thể thêm và gỡ tag trên các tài nguyên Lambda có sẵn, gồm code signing configuration, bằng Lambda API. Bạn cũng có thể thêm tag khi tạo một code signing configuration để giữ cho tài nguyên có tag trong suốt vòng đời của nó.

### 3.1. Cập nhật tag bằng các Lambda tag API

Bạn có thể thêm và gỡ tag cho các tài nguyên Lambda được hỗ trợ thông qua các thao tác API [TagResource](https://docs.aws.amazon.com/lambda/latest/api/API_TagResource.html) và [UntagResource](https://docs.aws.amazon.com/lambda/latest/api/API_UntagResource.html).

Bạn có thể gọi các thao tác này bằng AWS CLI. Để thêm tag vào một tài nguyên có sẵn, dùng lệnh `tag-resource`. Ví dụ này thêm hai tag, một có key *Department* và một có key *CostCenter*.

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

### 3.2. Thêm tag khi tạo một code signing configuration

Để tạo một Lambda code signing configuration mới có tag, dùng thao tác API [CreateCodeSigningConfig](https://docs.aws.amazon.com/lambda/latest/api/API_CreateCodeSigningConfig.html). Chỉ định tham số `Tags`. Bạn có thể gọi thao tác này bằng lệnh AWS CLI `create-code-signing-config` và tùy chọn `--tags`. Để biết thêm về lệnh CLI, xem [create-code-signing-config](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-code-signing-config.html) trong *AWS CLI Command Reference*.

Trước khi dùng tham số `Tags` với `CreateCodeSigningConfig`, hãy đảm bảo role của bạn có quyền gắn tag cho tài nguyên bên cạnh các quyền thông thường cần cho thao tác này. Để biết thêm về quyền gắn tag, xem [Quyền cần có để làm việc với tag](#1-quyền-cần-có-để-làm-việc-với-tag).

### 3.3. Xem tag bằng các Lambda tag API

Để xem các tag được áp dụng cho một tài nguyên Lambda cụ thể, dùng thao tác API `ListTags`. Để biết thêm thông tin, xem [ListTags](https://docs.aws.amazon.com/lambda/latest/api/API_ListTags.html).

Bạn có thể gọi thao tác này bằng lệnh AWS CLI `list-tags` bằng cách cung cấp một ARN (Amazon Resource Name).

```
aws lambda list-tags --resource arn:aws:lambda:us-east-1:123456789012:resource-type:resource-identifier
```

### 3.4. Lọc tài nguyên theo tag

Bạn có thể dùng thao tác API [GetResources](https://docs.aws.amazon.com/resourcegroupstagging/latest/APIReference/API_GetResources.html) của AWS Resource Groups Tagging API để lọc tài nguyên theo tag. Thao tác `GetResources` nhận tối đa 10 bộ lọc, mỗi bộ lọc chứa một tag key và tối đa 10 tag value. Bạn cung cấp cho `GetResources` một `ResourceType` để lọc theo các loại tài nguyên cụ thể.

Bạn có thể gọi thao tác này bằng lệnh AWS CLI `get-resources`. Để xem các ví dụ dùng `get-resources`, xem [get-resources](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/resourcegroupstaggingapi/get-resources.html#examples) trong *AWS CLI Command Reference*.

**💡 Giải thích thêm**

Trong các lệnh mẫu, hãy thay `resource-type:…` bằng `code-signing-config:` cùng ID thật, ví dụ `arn:aws:lambda:us-east-1:111122223333:code-signing-config:csc-0d4518bd353a0a7c6`. Cách dễ nhất là sao chép ARN từ console.
