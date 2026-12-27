# Managing Lambda runtime updates

> Nguồn: **AWS Lambda Developer Guide — Managing Lambda runtime updates**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtime-management-configure-settings.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình runtime update mode](#1-cấu-hình-runtime-update-mode)
2. [Roll back một Lambda runtime version](#2-roll-back-một-lambda-runtime-version)
3. [Kiểm soát quyền cập nhật runtime cho ứng dụng có yêu cầu tuân thủ cao](#3-kiểm-soát-quyền-cập-nhật-runtime-cho-ứng-dụng-có-yêu-cầu-tuân-thủ-cao)
4. [Hiểu shared responsibility model trong quản lý Lambda runtime](#4-hiểu-shared-responsibility-model-trong-quản-lý-lambda-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Hầu hết Lambda Event Function dùng [runtime update mode](03-05-01-00-runtimes-update.md) mặc định là **Auto**, trong đó Lambda tự động áp dụng bản cập nhật runtime version. Trang này giải thích cách thay mặc định đó: chọn runtime update mode khác, roll back một runtime version, hoặc kiểm soát ai được đổi các thiết lập này. Trang cũng giải thích lựa chọn runtime update mode ảnh hưởng thế nào tới shared responsibility model. Các thiết lập này áp dụng cho function dùng Lambda-managed runtime và function dùng [customer-managed runtime](03-06-00-runtimes-customer-managed.md).

## 1. Cấu hình runtime update mode

**📘 Theo docs AWS**

Bạn có thể cấu hình các thiết lập quản lý runtime cho Lambda Event Function bằng Lambda console hoặc AWS Command Line Interface (AWS CLI). Các bước giống nhau cho function dùng Lambda-managed runtime và function dùng customer-managed runtime. Khác biệt duy nhất là định dạng của runtime version ARN mà bạn chỉ định cho mode **Manual**. Xem thêm [Identifying Lambda runtime version changes](03-05-01-00-runtimes-update.md).

> **Lưu ý**
>
> Bạn có thể cấu hình thiết lập quản lý runtime riêng cho từng [function version](03-07-15-configuration-versions.md).

**Để cấu hình cách Lambda cập nhật runtime version (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên của một Event Function.
3. Ở tab **Code**, trong **Runtime settings**, chọn **Edit runtime management configuration**.
4. Trong **Runtime management configuration**, chọn một trong các mục sau:

   - Để function tự động cập nhật lên runtime version mới nhất, chọn **Auto**.
   - Để function cập nhật lên runtime version mới nhất khi bạn thay đổi function, chọn **Function update**.
   - Để dùng một runtime version cụ thể, chọn **Manual**, rồi nhập runtime version ARN. Bạn có thể tìm runtime version ARN trong **Runtime management configuration**. Bạn cũng có thể tìm ARN trong log của function. Xem thêm [Identifying Lambda runtime version changes](03-05-01-00-runtimes-update.md).

   Để biết thêm về các tùy chọn này, xem [Runtime update modes](03-05-01-00-runtimes-update.md).

5. Chọn **Save**.

**Để cấu hình cách Lambda cập nhật runtime version (AWS CLI)**

Để cấu hình quản lý runtime cho một function, chạy lệnh AWS CLI [put-runtime-management-config](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/put-runtime-management-config.html). Khi dùng mode `Manual`, bạn còn phải cung cấp runtime version ARN. Với function dùng customer-managed runtime, hãy chỉ định runtime version ARN của runtime đó, như `arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.1`. Để đặt function dùng một version cụ thể của customer-managed runtime, bạn còn cần thêm permission. Xem thêm [Set your function to a specific runtime version](03-06-03-cmr-using.md).

```
aws lambda put-runtime-management-config \
  --function-name my-function \
  --update-runtime-on Manual \
  --runtime-version-arn arn:aws:lambda:us-east-2::runtime:8eeff65f6809a3ce81507fe733fe09b835899b99481ba22fd75b5a7338290ec1
```

Bạn sẽ thấy output tương tự như sau:

```
{
  "UpdateRuntimeOn": "Manual",
  "FunctionArn": "arn:aws:lambda:us-east-2:111122223333:function:my-function",
  "RuntimeVersionArn": "arn:aws:lambda:us-east-2::runtime:8eeff65f6809a3ce81507fe733fe09b835899b99481ba22fd75b5a7338290ec1"
}
```

## 2. Roll back một Lambda runtime version

**📘 Theo docs AWS**

Trong trường hợp hiếm khi một runtime version mới không tương thích với Event Function hiện có, bạn có thể roll back runtime version về một version trước đó. Việc này giữ cho ứng dụng tiếp tục hoạt động và giảm gián đoạn tới mức tối thiểu, cho bạn thời gian khắc phục sự không tương thích trước khi quay lại runtime version mới nhất.

Lambda không giới hạn thời gian bạn được dùng một runtime version cụ thể. Tuy nhiên, chúng tôi đặc biệt khuyến nghị cập nhật lên runtime version mới nhất càng sớm càng tốt để hưởng lợi từ các bản vá bảo mật, cải thiện hiệu năng và tính năng mới nhất. Lambda cung cấp tùy chọn roll back về runtime version trước chỉ như một biện pháp giảm thiểu tạm thời, cho trường hợp hiếm khi bản cập nhật runtime gặp vấn đề tương thích. Function dùng runtime version cũ trong thời gian dài cuối cùng có thể bị giảm hiệu năng hoặc gặp sự cố, như certificate hết hạn, khiến chúng ngừng hoạt động đúng.

Bạn có thể roll back runtime version cho function dùng Lambda-managed runtime và function dùng customer-managed runtime. Để đặt một function dùng customer-managed runtime về runtime version trước đó, bạn cần permission `lambda:AssociateRuntimeVersion` trên runtime version ARN, cùng với `lambda:PutRuntimeManagementConfig`. Xem thêm [How access to customer-managed runtimes works](03-06-06-cmr-permissions.md) và [Set your function to a specific runtime version](03-06-03-cmr-using.md). Với customer-managed runtime, runtime publisher cũng có thể roll back một runtime alias cho mọi function dùng nó. Xem thêm [Roll back a runtime update](03-06-02-02-cmr-aliases.md).

Bạn có thể roll back runtime version bằng các cách sau:

- [Dùng runtime update mode Manual](#21-roll-back-bằng-runtime-update-mode-manual)
- [Dùng các function version đã publish](#22-roll-back-bằng-function-version-đã-publish)

Xem thêm [Introducing AWS Lambda runtime management controls](https://aws.amazon.com/blogs/compute/introducing-aws-lambda-runtime-management-controls/) trên AWS Compute Blog.

### 2.1 Roll back bằng runtime update mode Manual

Nếu function version của bạn dùng runtime update mode **Auto** hoặc **Function update**, bạn có thể roll back runtime version bằng mode **Manual**. Với [function version](03-07-15-configuration-versions.md) bạn muốn roll back, đổi runtime update mode sang **Manual** và chỉ định ARN của runtime version trước đó. Để biết cách tìm ARN của runtime version trước đó, xem [View runtime version history](03-05-01-00-runtimes-update.md). Với customer-managed runtime, hãy chỉ định một runtime version của cùng runtime đó. Version này phải hỗ trợ kiến trúc của function.

> **Lưu ý**
>
> Nếu version `$LATEST` của function được cấu hình dùng mode **Manual**, bạn không thể đổi kiến trúc CPU hay runtime version mà function dùng. Để thực hiện các thay đổi này, bạn phải chuyển sang mode **Auto** hoặc **Function update**.

> **Lưu ý**
>
> Nếu function dùng [SnapStart](03-13-00-snapstart.md), bạn không thể đổi runtime update mode hay runtime version của một function version đã publish. Để roll back, dùng mode **Manual** để đặt `$LATEST` về runtime version trước đó, publish một function version mới từ `$LATEST`, rồi chuyển traffic sang version mới. Để publish một function version mới, bạn phải thay đổi code hoặc cấu hình của function (như một environment variable). Chỉ thay đổi runtime, như đổi runtime update mode hoặc runtime version, là không đủ.

### 2.2 Roll back bằng function version đã publish

[Function version](03-07-15-configuration-versions.md) đã publish là một snapshot bất biến của code và cấu hình function `$LATEST` tại thời điểm bạn tạo chúng. Ở mode **Auto**, Lambda tự động cập nhật runtime version của các function version đã publish trong giai đoạn hai của quá trình rollout runtime version. Ở mode **Function update**, Lambda không cập nhật runtime version của các function version đã publish.

Vì vậy, các function version đã publish dùng mode **Function update** tạo ra một snapshot tĩnh gồm code function, cấu hình và runtime version. Bằng cách dùng mode **Function update** cùng function version, bạn có thể đồng bộ việc cập nhật runtime với các lần deploy. Bạn cũng có thể phối hợp roll back code, cấu hình và runtime version bằng cách chuyển traffic về một function version đã publish trước đó.

Bạn có thể tích hợp cách này vào quy trình continuous integration và continuous delivery (CI/CD) để roll back hoàn toàn tự động trong trường hợp hiếm khi bản cập nhật runtime không tương thích. Khi dùng cách này, bạn phải cập nhật function thường xuyên và publish function version mới để nhận các bản cập nhật runtime mới nhất. Xem thêm [mục 4](#4-hiểu-shared-responsibility-model-trong-quản-lý-lambda-runtime).

Cách này hoạt động giống nhau cho function dùng Lambda-managed runtime và function dùng customer-managed runtime. Với customer-managed runtime, function version đã publish ở mode **Auto** đi theo runtime alias, giống như `$LATEST`. Xem thêm [Controlling runtime updates](03-06-03-cmr-using.md).

**💡 Giải thích thêm**

| | Mode Manual | Function version đã publish |
| --- | --- | --- |
| Roll back được gì | Chỉ runtime version | Code, cấu hình và runtime version cùng lúc |
| Cách làm | Nhập ARN của runtime version cũ | Chuyển traffic về function version cũ |
| Điều kiện | Biết ARN cũ | Đã dùng mode **Function update** từ trước |

## 3. Kiểm soát quyền cập nhật runtime cho ứng dụng có yêu cầu tuân thủ cao

**📘 Theo docs AWS**

Để đáp ứng yêu cầu về vá lỗi, khách hàng Lambda thường dựa vào cập nhật runtime tự động. Nếu ứng dụng của bạn chịu yêu cầu nghiêm ngặt về độ mới của bản vá, bạn có thể muốn hạn chế việc dùng các runtime version cũ. Bạn có thể giới hạn các runtime management control của Lambda bằng cách dùng AWS Identity and Access Management (IAM) để từ chối cho user trong tài khoản AWS truy cập API operation [PutRuntimeManagementConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutRuntimeManagementConfig.html). Operation này được dùng để chọn runtime update mode cho một Event Function.

Từ chối quyền truy cập operation này khiến mọi function mặc định dùng mode **Auto**. Bạn có thể áp dụng hạn chế này trên toàn tổ chức bằng [service control policies (SCP)](https://docs.aws.amazon.com/organizations/latest/userguide/orgs_manage_policies_scps.html). Nếu buộc phải roll back một function về runtime version trước đó, bạn có thể cấp ngoại lệ trong policy theo từng trường hợp.

Với function dùng customer-managed runtime, việc đặt function về một runtime version cụ thể còn cần permission `lambda:AssociateRuntimeVersion`. Bạn có thể từ chối action này để ngăn các principal đặt function về những runtime version cụ thể. Xem thêm [How access to customer-managed runtimes works](03-06-06-cmr-permissions.md).

## 4. Hiểu shared responsibility model trong quản lý Lambda runtime

**📘 Theo docs AWS**

Lambda chịu trách nhiệm tuyển chọn và publish các bản cập nhật bảo mật cho mọi managed runtime và container image được hỗ trợ. Trách nhiệm cập nhật các Event Function hiện có để dùng runtime version mới nhất thay đổi tùy theo runtime update mode bạn dùng.

Lambda chịu trách nhiệm áp dụng bản cập nhật runtime cho mọi function được cấu hình dùng runtime update mode **Auto**.

Với function được cấu hình dùng runtime update mode **Function update**, bạn chịu trách nhiệm cập nhật function thường xuyên. Lambda chịu trách nhiệm áp dụng bản cập nhật runtime khi bạn thực hiện các lần cập nhật đó. Nếu bạn không cập nhật function, Lambda không cập nhật runtime. Nếu bạn không cập nhật function thường xuyên, chúng tôi đặc biệt khuyến nghị cấu hình cập nhật runtime tự động, để function tiếp tục nhận các bản cập nhật bảo mật.

Với function được cấu hình dùng runtime update mode **Manual**, bạn chịu trách nhiệm cập nhật function để dùng runtime version mới nhất. Chúng tôi đặc biệt khuyến nghị chỉ dùng mode này để roll back runtime version, như một biện pháp giảm thiểu tạm thời trong trường hợp hiếm khi bản cập nhật runtime không tương thích. Chúng tôi cũng khuyến nghị chuyển sang mode **Auto** càng nhanh càng tốt để giảm thiểu thời gian function không được vá.

Nếu bạn [dùng container image để deploy function](03-07-02-images-create.md), Lambda chịu trách nhiệm publish các base image đã cập nhật. Trong trường hợp này, bạn chịu trách nhiệm build lại container image của function từ base image mới nhất và deploy lại container image.

Nếu function dùng [customer-managed runtime](03-06-00-runtimes-customer-managed.md), runtime publisher, chứ không phải Lambda, chịu trách nhiệm publish các runtime version có bản vá mới nhất và cập nhật runtime alias. Lambda áp dụng runtime version mà alias trỏ tới, dựa trên runtime update mode của function. Trách nhiệm của chủ function ở mỗi mode giống như với Lambda-managed runtime.

Bảng sau tóm tắt các điều trên:

| Deployment mode | Trách nhiệm của Lambda | Trách nhiệm của khách hàng |
| --- | --- | --- |
| Managed runtime, mode Auto | Publish runtime version mới chứa các bản vá mới nhất.<br />Áp dụng bản vá runtime cho function hiện có. | Roll back về runtime version trước trong trường hợp hiếm khi bản cập nhật runtime gặp vấn đề tương thích. Làm theo best practice về [tương thích ngược](03-05-01-00-runtimes-update.md). |
| Managed runtime, mode Function update | Publish runtime version mới chứa các bản vá mới nhất. | Cập nhật function thường xuyên để nhận runtime version mới nhất.<br />Chuyển function sang mode **Auto** khi bạn không cập nhật function thường xuyên.<br />Roll back về runtime version trước trong trường hợp hiếm khi bản cập nhật runtime gặp vấn đề tương thích. Làm theo best practice về [tương thích ngược](03-05-01-00-runtimes-update.md). |
| Managed runtime, mode Manual | Publish runtime version mới chứa các bản vá mới nhất. | Chỉ dùng mode này để roll back runtime tạm thời trong trường hợp hiếm khi bản cập nhật runtime gặp vấn đề tương thích.<br />Chuyển function sang mode **Auto** hoặc **Function update** và runtime version mới nhất càng sớm càng tốt. |
| Container image | Publish container image mới chứa các bản vá mới nhất. | Deploy lại function thường xuyên bằng container base image mới nhất để nhận các bản vá mới nhất. |
| Customer-managed runtime | Áp dụng runtime version mà runtime alias trỏ tới, theo runtime update mode của function. | Runtime publisher: Publish runtime version mới chứa các bản vá mới nhất, và cập nhật runtime alias. Xem thêm [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).<br />Chủ function: Chọn runtime alias phù hợp cho function. Ngoài ra, trách nhiệm giống như với Lambda-managed runtime ở runtime update mode đã chọn. |

Để biết thêm về trách nhiệm chung với AWS, xem [Shared Responsibility Model](https://aws.amazon.com/compliance/shared-responsibility-model/).

**💡 Giải thích thêm**

Với managed runtime và container image, việc **publish** bản vá luôn là của Lambda. Khác nhau ở chỗ ai **áp dụng** bản vá: mode **Auto** thì Lambda làm, còn lại thì cần bạn hành động (cập nhật function, đổi ARN, hoặc build lại image). Riêng customer-managed runtime thì việc publish cũng thuộc về runtime publisher.
