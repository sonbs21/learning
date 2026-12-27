# Customer-managed runtimes

> Nguồn: **AWS Lambda Developer Guide — Customer-managed runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-customer-managed.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vì sao dùng customer-managed runtime](#1-vì-sao-dùng-customer-managed-runtime)
2. [Runtime publisher và runtime consumer](#2-runtime-publisher-và-runtime-consumer)
3. [Mô hình tài nguyên](#3-mô-hình-tài-nguyên)
4. [So sánh customer-managed runtime với các mô hình deploy khác](#4-so-sánh-customer-managed-runtime-với-các-mô-hình-deploy-khác)
5. [Tính năng và Region được hỗ trợ](#5-tính-năng-và-region-được-hỗ-trợ)
6. [Giá](#6-giá)
7. [Bước tiếp theo](#7-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Customer-managed runtime là một Lambda runtime do bạn tạo và quản lý như một tài nguyên độc lập. Lambda Event Function có thể dùng customer-managed runtime của bạn thay cho một trong các Lambda-managed runtime có sẵn. Customer-managed runtime không dùng được cho Lambda Web Function. Bạn build runtime một lần, chia sẻ nó giữa các function và tài khoản, và rollout bản cập nhật tới mọi function dùng nó mà không phải deploy lại các function đó.

## 1. Vì sao dùng customer-managed runtime

**📘 Theo docs AWS**

Lambda cung cấp managed runtime cho các ngôn ngữ lập trình phổ biến, tự động xử lý các bản vá để bạn tập trung vào code. Với các Lambda-managed runtime này, Lambda kiểm soát mỗi runtime chứa gì, khi nào được cập nhật và khi nào bị deprecated. Ngược lại, customer-managed runtime cho bạn toàn quyền kiểm soát nội dung, việc cập nhật và vòng đời của runtime. Bạn có thể đưa vào bất kỳ ngôn ngữ hay phiên bản ngôn ngữ nào, SDK của tổ chức, công cụ bảo mật và giám sát, cùng các thành phần dùng chung khác. Developer dùng runtime của bạn cho function vẫn giữ trải nghiệm phát triển bằng file .zip và cập nhật runtime tự động quen thuộc như với Lambda-managed runtime.

Các cách tùy chỉnh execution environment khác kéo theo chi phí vận hành cho từng function. Khi dùng [container image](03-07-02-images-create.md) hoặc [Lambda layer](03-16-00-chapter-layers.md), mọi thay đổi ở thành phần dùng chung đều buộc bạn deploy lại từng function bị ảnh hưởng. Ngoài ra, với container image, bạn phải build lại và deploy lại image để áp dụng bản vá bảo mật hoặc cập nhật khác cho runtime. Customer-managed runtime tách việc quản lý runtime khỏi việc quản lý function. Publisher cập nhật runtime một lần, và các function tự động nhận bản cập nhật, không cần deploy lại. Bạn có thể rollout bản cập nhật, gồm cả bản vá bảo mật, tới số lượng lớn function, và roll back theo cùng cách. Để xem so sánh chi tiết, xem [mục 4](#4-so-sánh-customer-managed-runtime-với-các-mô-hình-deploy-khác).

Bạn cũng có thể chia sẻ một runtime giữa các team, giữa các tài khoản, hoặc công khai, để các team thống nhất dùng những thành phần đã được phê duyệt. Việc kiểm soát tập trung này khiến customer-managed runtime phù hợp với các use case sau:

- **Team platform của doanh nghiệp** – Cung cấp cho mọi team trong tổ chức một runtime có sẵn các công cụ bảo mật và giám sát đã phê duyệt, và cập nhật các công cụ đó tập trung.
- **Nhà cung cấp SaaS và PaaS** – Kiểm soát các SDK và thư viện chạy trong function của khách hàng, và giữ chúng luôn mới.
- **Runtime publisher bên thứ ba** – Publish runtime cho các ngôn ngữ mà Lambda không cung cấp managed runtime, như PHP.
- **Kiểm soát việc vá runtime** – Tự kiểm soát việc vá runtime để đáp ứng chính sách kiểm soát thay đổi hoặc ràng buộc tuân thủ của tổ chức. Kéo dài tuổi thọ runtime vượt quá lịch hết vòng đời đã công bố.

> **Lưu ý**
>
> Trước đây, Lambda hỗ trợ "custom runtime" bằng cách đưa runtime vào deployment package của function hoặc vào một layer. Để rõ ràng, giờ chúng tôi gọi cách này là bring your own language (BYOL). Lambda vẫn hỗ trợ [BYOL](03-06-01-03-00-runtimes-custom.md). Tuy nhiên, customer-managed runtime có những ưu điểm đáng kể. Chúng cho bạn toàn quyền kiểm soát nội dung runtime, và tách việc quản lý runtime khỏi việc quản lý function. Chúng cũng cho phép bạn quản lý runtime trên quy mô lớn với số lượng lớn function. Vì những lý do này, chúng tôi khuyến nghị dùng customer-managed runtime thay cho BYOL trong hầu hết ứng dụng.

**💡 Giải thích thêm**

Điểm mấu chốt là **sửa một chỗ, mọi function nhận**. Với layer hay container image, có 100 function thì phải deploy lại cả 100. Với customer-managed runtime, publisher cập nhật runtime một lần.

## 2. Runtime publisher và runtime consumer

**📘 Theo docs AWS**

Customer-managed runtime chia việc quản lý runtime và quản lý function thành hai vai trò riêng: *runtime publisher* và *runtime consumer*. Ví dụ, một team cloud platform trung tâm có thể publish runtime, và các team ứng dụng có thể dùng nó cho function của họ. Điều này tạo sự tách biệt rõ ràng giữa quản lý runtime và phát triển ứng dụng. Runtime publisher có quyền kiểm soát và tự chủ với nội dung runtime. Runtime consumer có thể tập trung vào ứng dụng, thay vì vào các thành phần dùng chung hay việc tùy chỉnh runtime. Một team cũng có thể đảm nhận cả hai vai trò, và các vai trò có thể trải trên nhiều tài khoản AWS.

Với vai trò **runtime publisher**, bạn sở hữu tài nguyên runtime cùng nội dung, việc cập nhật, kiểm soát truy cập và vòng đời của nó. Bạn chịu trách nhiệm về các việc sau:

- **Nội dung runtime** – Nội dung runtime thường gồm các thư viện hệ điều hành, language runtime và mọi thành phần dùng chung. Runtime cũng cần một *runtime interface client* (RIC), đóng vai trò cầu nối giữa dịch vụ Lambda và function handler. Bạn định nghĩa nội dung runtime dưới dạng container image trong Amazon Elastic Container Registry (Amazon ECR). Bạn có thể bắt đầu từ một [Lambda runtime base container image](03-06-01-01-cmr-base-images.md), hoặc [tự build runtime image từ đầu](03-06-01-02-cmr-images-from-scratch.md). Xem thêm [Creating a runtime](03-06-02-00-cmr-create.md).
- **Cập nhật runtime, gồm cả cập nhật bảo mật** – Bạn chịu trách nhiệm cho mọi bản cập nhật runtime, gồm bản vá bảo mật cho mọi thành phần trong runtime. Nếu bắt đầu từ một Lambda base container image, bạn phải build lại và deploy lại runtime để nhận bản cập nhật. Bạn phải giữ các bản cập nhật tương thích ngược với function hiện có. Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).
- **Rollout bản cập nhật** – Bạn quyết định khi nào và bằng cách nào bản cập nhật tới được function. Để rollout một runtime version mới, bạn cập nhật một runtime alias. Theo mặc định, sau đó Lambda tự động áp dụng runtime version mới cho function, giống như với function dùng Lambda-managed runtime. Bạn có thể chọn cách chia giai đoạn rollout, ví dụ theo môi trường. Bạn giám sát rollout và roll back nếu cần. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md), [Deploying runtime updates](03-06-04-cmr-deploy-updates.md) và [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).
- **Kiểm soát truy cập** – Bạn kiểm soát ai được dùng runtime bằng resource-based policy. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).
- **Vòng đời và thông báo cho consumer** – Bạn quản lý vòng đời của các runtime version, gồm cả deprecation. Bạn cũng xóa các runtime, runtime version và runtime alias không còn cần. Việc thông báo cho consumer về cập nhật, deprecation và xóa là trách nhiệm của bạn. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md) và [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

Với vai trò **runtime consumer**, bạn cấu hình function dùng đúng customer-managed runtime và runtime alias, thay cho một Lambda-managed runtime identifier như `python3.14`. Bạn vẫn deploy function dưới dạng file nén .zip, và không nhìn thấy các container image mà runtime publisher dùng. Hãy đọc mọi hướng dẫn từ runtime publisher. Ví dụ, xem mô tả và thông tin license của runtime, và dùng mô tả của alias để chọn đúng alias. Nếu publisher đã định nghĩa một [vòng đời deprecation](03-06-08-cmr-lifecycle.md), hãy lên kế hoạch cập nhật function theo các ngày trong đó. Ngoài ra, trải nghiệm phát triển function của bạn giống như với Lambda-managed runtime. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).

Các ngày chặn (block date) dừng việc tạo và cập nhật function, nhưng không bao giờ dừng invocation. Nếu publisher xóa một runtime alias hoặc runtime version mà function của bạn phụ thuộc, function chuyển sang trạng thái `Inactive`. Các execution environment hiện có tiếp tục xử lý invocation, nhưng những invocation cần cold start sẽ thất bại. Xem thêm [Runtime lifecycle and function states](03-06-03-cmr-using.md), [Runtime lifecycle](03-06-08-cmr-lifecycle.md) và [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

> **Quan trọng**
>
> Runtime publisher có thể đẩy bản cập nhật vào runtime để áp dụng bản vá bảo mật, sửa lỗi hoặc cập nhật khác. Điều này nghĩa là họ cũng có thể đẩy code của họ vào execution environment của các function dùng runtime đó. Code này chạy với permission của execution role của từng function. Chỉ dùng customer-managed runtime từ những publisher bạn tin tưởng. Với runtime bên thứ ba hoặc ứng dụng quan trọng, publisher có thể cung cấp runtime image của họ. Nếu có, bạn có thể copy chúng vào Amazon ECR repository của mình và tạo customer-managed runtime của riêng bạn từ chúng. Để kiểm soát khi nào function nhận bản cập nhật runtime, dùng runtime update mode **Function update** hoặc **Manual**. Xem thêm [Controlling runtime updates](03-06-03-cmr-using.md). Để phát hiện thay đổi runtime, kiểm tra runtime version trong dòng log `INIT_START`. Xem thêm [Check which runtime version your function uses](03-06-03-cmr-using.md).

**💡 Giải thích thêm**

| | Publisher | Consumer |
| --- | --- | --- |
| Quản lý | Runtime | Function |
| Làm việc với | Container image trong ECR | File .zip |
| Vá runtime | Có | Không, nhận tự động |
| Rủi ro chính | Bản cập nhật làm hỏng function của người khác | Code của publisher chạy với quyền của function bạn |

## 3. Mô hình tài nguyên

**📘 Theo docs AWS**

Customer-managed runtime dùng ba loại tài nguyên: runtime, runtime version và runtime alias.

- **Runtime** – Tài nguyên cấp cao nhất, đại diện cho toàn bộ runtime, như runtime PHP 8 của tổ chức bạn. Tài nguyên runtime là cha của các runtime version và runtime alias của nó. Mỗi runtime có tên, Amazon Resource Name (ARN) và mô tả. Xem thêm [Creating a runtime](03-06-02-00-cmr-create.md).

  Bạn kiểm soát truy cập ở cấp runtime bằng resource-based policy. Theo mặc định, chỉ tài khoản sở hữu runtime mới dùng được nó. Bạn có thể chia sẻ runtime với các tài khoản AWS cụ thể, với một tổ chức hoặc organizational unit (OU) trong AWS Organizations, hoặc công khai. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

- **Runtime version** – Đại diện cho nội dung của runtime. Nghĩa là file system của execution environment, nơi Lambda nạp và gọi code function. Bạn đóng gói mỗi runtime version dưới dạng container image trong Amazon ECR.

  Runtime version là bất biến. Để cập nhật runtime, bạn tạo một runtime version mới, rồi chuyển function sang version đó bằng cách cập nhật runtime alias. Mỗi runtime version trỏ tới một container image riêng. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).

- **Runtime alias** – Một con trỏ có tên trỏ tới một runtime version. Function dùng runtime thông qua alias. Khi bạn cập nhật alias, các function dùng nó chuyển sang runtime version mới ở lần cold start tiếp theo, trừ khi bạn đã [tắt cập nhật runtime tự động](03-05-01-01-runtime-management-configure-settings.md). Các execution environment đang chạy giữ runtime version cũ cho tới khi Lambda thay thế chúng, nên trong lúc rollout, invocation có thể chạy trên cả hai version. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md), [Check which runtime version your function uses](03-06-03-cmr-using.md) và [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

Runtime là tài nguyên theo Region. Bạn phải tạo runtime ở từng AWS Region mà bạn muốn dùng nó. Để biết chi tiết cách deploy runtime trên nhiều AWS Region, xem [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).

Bạn quản lý runtime, runtime version và runtime alias bằng Lambda Core API (`aws lambda-core` trong AWS CLI). Với function, tag và resource-based policy, bạn dùng Lambda API (`aws lambda`).

**💡 Giải thích thêm**

```text
Function ──dùng──▶ Runtime alias (prod) ──trỏ tới──▶ Runtime version (v1) ──▶ Container image trong ECR
```

Cập nhật runtime = tạo version `v2` rồi cho alias `prod` trỏ sang `v2`. Function không phải sửa gì.

## 4. So sánh customer-managed runtime với các mô hình deploy khác

**📘 Theo docs AWS**

Bảng sau so sánh customer-managed runtime với Lambda-managed runtime, [container image](03-07-02-images-create.md) và [bring your own language (BYOL)](03-06-01-03-00-runtimes-custom.md). Với BYOL, bạn đưa runtime vào function package hoặc vào một layer, và dùng một [OS-only runtime](03-05-00-lambda-runtimes.md).

Giống customer-managed runtime, container image cho bạn toàn quyền kiểm soát file system của execution environment. Tuy nhiên, với container image, bạn phải build lại và deploy lại từng function để áp dụng bản cập nhật.

**So sánh các mô hình deploy của Lambda**

| Đặc điểm | Lambda-managed runtime | Customer-managed runtime | Container image | BYOL |
| --- | --- | --- | --- | --- |
| Ngôn ngữ | Chỉ các ngôn ngữ Lambda hỗ trợ | Bất kỳ ngôn ngữ nào | Bất kỳ ngôn ngữ nào | Bất kỳ ngôn ngữ nào |
| Chia sẻ giữa các tài khoản | Không áp dụng | Chia sẻ runtime bằng resource-based policy | Chia sẻ image giữa các tài khoản trong Amazon ECR | Chia sẻ runtime layer giữa các tài khoản |
| Ai kiểm soát runtime | AWS | Runtime publisher | Function developer | Function developer |
| Định dạng deploy function | File .zip | File .zip | Container image | File .zip gồm language runtime và file bootstrap, hoặc layer |
| Cơ chế cập nhật | Lambda tự động áp dụng bản cập nhật | Runtime publisher tạo runtime version mới và cập nhật một hoặc nhiều runtime alias; function nhận bản cập nhật ở lần cold start tiếp theo | Build lại image và deploy lại function | Cập nhật runtime layer và deploy lại từng function |
| Trách nhiệm vá OS | AWS | Runtime publisher | Function developer, bằng cách build lại từ base image đã cập nhật | AWS, với OS-only runtime; function developer, với language runtime hoặc layer |
| Quy mô cập nhật | Rollout dần dần do Lambda kiểm soát | Theo từng alias (rollout có mục tiêu) | Theo từng function | Theo từng function |
| Quản lý deprecation | AWS | Runtime publisher | Function developer | AWS, với OS-only runtime; function developer, với language runtime hoặc layer |

## 5. Tính năng và Region được hỗ trợ

**📘 Theo docs AWS**

Customer-managed runtime chỉ hoạt động với Lambda Event Function. Bạn không thể dùng customer-managed runtime với Lambda Web Function. Để biết về runtime cho Web Function, xem [Lambda Web Function runtimes](../04%20-%20Web%20Functions/04-08-00-web-functions-runtimes.md).

Function dùng customer-managed runtime có thể dùng mọi tính năng của Lambda, trừ các ngoại lệ sau:

- **[Lambda SnapStart](03-13-00-snapstart.md)** – Function dùng customer-managed runtime không dùng được SnapStart.
- **[Lambda@Edge](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/lambda-at-the-edge.html)** – Bạn không thể dùng function có customer-managed runtime với Lambda@Edge.

Một số tính năng Lambda, như [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) và [response streaming](03-07-17-00-configuration-response-streaming.md), chỉ hoạt động nếu runtime có triển khai chúng. Để biết một runtime hỗ trợ tính năng nào, xem tài liệu của runtime publisher. Để biết runtime hỗ trợ các tính năng này thế nào, xem [Architectures and feature compatibility](03-06-01-00-cmr-building-images.md).

Nếu bạn là runtime publisher, lưu ý các giới hạn sau:

- Bạn không thể mã hóa tài nguyên runtime bằng AWS KMS customer managed key.
- Bạn không thể dùng [code signing](../06%20-%20Security/06-09-00-configuration-codesigning.md) để ký runtime image.
- Bạn không thể publish hoặc cập nhật customer-managed runtime bằng [AWS Serverless Application Model (AWS SAM)](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/what-is-sam.html).

Nếu bạn là runtime consumer, các giới hạn của publisher này không áp dụng cho function của bạn. Function dùng customer-managed runtime vẫn giữ hỗ trợ hiện có cho AWS KMS customer managed key và code signing.

Để biết cách định nghĩa function dùng customer-managed runtime bằng công cụ infrastructure as code, xem [Infrastructure as code](03-06-03-cmr-using.md).

Customer-managed runtime có ở mọi AWS Region thương mại.

Về quota, xem [Customer-managed runtimes](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).

**💡 Giải thích thêm**

Với Java, việc mất SnapStart là điểm cần cân nhắc: đổi sang customer-managed runtime thì không còn dùng tính năng này được nữa.

## 6. Giá

**📘 Theo docs AWS**

Không có phí bổ sung cho customer-managed runtime. Function dùng customer-managed runtime có chi phí giống function dùng Lambda-managed runtime. Không tính phí cho từng runtime version.

Publisher phải giữ container image của mỗi runtime version trong Amazon ECR chừng nào runtime version đó còn tồn tại. Áp dụng giá lưu trữ Amazon ECR tiêu chuẩn. Xem thêm [Amazon ECR pricing](https://aws.amazon.com/ecr/pricing/).

## 7. Bước tiếp theo

**📘 Theo docs AWS**

Để bắt đầu với customer-managed runtime, xem các chủ đề sau:

- Runtime publisher: Để build runtime image, xem [Building runtime images](03-06-01-00-cmr-building-images.md). Để tạo runtime, xem [Creating a runtime](03-06-02-00-cmr-create.md).
- Runtime consumer: Để cấu hình function dùng một runtime, xem [Using a customer-managed runtime](03-06-03-cmr-using.md).
- Để xem ví dụ từ đầu đến cuối, xem [Tutorial: Creating and using a customer-managed runtime](03-06-10-cmr-tutorial.md).
