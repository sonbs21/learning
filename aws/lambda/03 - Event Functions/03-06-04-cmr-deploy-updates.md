# Deploying runtime updates

> Nguồn: **AWS Lambda Developer Guide — Deploying runtime updates**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-deploy-updates.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Trách nhiệm của bạn với vai trò runtime publisher](#1-trách-nhiệm-của-bạn-với-vai-trò-runtime-publisher)
2. [Quy trình cập nhật runtime](#2-quy-trình-cập-nhật-runtime)
3. [Các cơ chế rollout an toàn](#3-các-cơ-chế-rollout-an-toàn)
4. [Giám sát sức khỏe function trong lúc rollout](#4-giám-sát-sức-khỏe-function-trong-lúc-rollout)
5. [Roll back một bản cập nhật runtime](#5-roll-back-một-bản-cập-nhật-runtime)
6. [Ràng buộc tương thích khi cập nhật](#6-ràng-buộc-tương-thích-khi-cập-nhật)
7. [Xây dựng pipeline cập nhật runtime](#7-xây-dựng-pipeline-cập-nhật-runtime)
8. [Deploy bản cập nhật runtime theo giai đoạn](#8-deploy-bản-cập-nhật-runtime-theo-giai-đoạn)
9. [Các bước roll back bản cập nhật runtime](#9-các-bước-roll-back-bản-cập-nhật-runtime)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với vai trò runtime publisher, bạn phát hành mỗi bản cập nhật runtime dưới dạng một runtime version mới. Sau đó bạn rollout nó bằng cách cập nhật các runtime alias. Một bản cập nhật runtime thay đổi code chạy trong Lambda Event Function của consumer. Chủ đề này giải thích cách rollout bản cập nhật an toàn, giám sát chúng, và roll back nếu có vấn đề.

Để xem tổng quan về cách cập nhật runtime hoạt động, xem [Customer-managed runtimes](03-06-00-runtimes-customer-managed.md).

## 1. Trách nhiệm của bạn với vai trò runtime publisher

**📘 Theo docs AWS**

Khi publish runtime, bạn chịu trách nhiệm về các bản cập nhật của nó. Lambda không vá hay test customer-managed runtime thay bạn. Trách nhiệm của bạn gồm:

- **Tương thích ngược** – Mỗi bản cập nhật phải tiếp tục hoạt động với các function đang dùng alias. Tránh các thay đổi làm hỏng code hoặc cấu hình của function hiện có.
- **Test** – Test từng runtime version mới trước khi trỏ alias tới nó.
- **Vá bảo mật** – Áp dụng bản vá cho mọi thành phần của runtime. Gồm hệ điều hành, language runtime, runtime interface client và mọi thư viện bạn đưa vào. Nếu bạn build trên Lambda base image, build lại image để nhận các bản vá mới của base image. Xem thêm [Building a runtime image from a Lambda base image](03-06-01-01-cmr-base-images.md).
- **Thông báo** – Cho consumer biết mỗi bản cập nhật thay đổi những gì. Thêm release notes vào mỗi runtime version. Xem thêm [Update release notes](03-06-02-01-cmr-versions.md). Runtime metric không cho biết consumer là ai, còn CloudTrail event trong tài khoản của bạn cho biết tài khoản nào dùng runtime, nhưng không cho biết cần liên hệ ai. Chúng tôi khuyến nghị bạn duy trì một cách để liên hệ consumer, như một danh sách tài khoản consumer, một mailing list hoặc một kênh chat.

Vá runtime bao lâu một lần là quyết định kinh doanh. Hãy dựa trên yêu cầu bảo mật của bạn và của consumer. Để việc cập nhật thường xuyên trở nên khả thi, chúng tôi khuyến nghị tự động hóa bằng một pipeline cập nhật runtime. Xem thêm [mục 7](#7-xây-dựng-pipeline-cập-nhật-runtime).

## 2. Quy trình cập nhật runtime

**📘 Theo docs AWS**

Một bản cập nhật runtime thường theo các bước sau:

1. **Build** – Build một runtime image mới. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md).
2. **Push** – Push image lên một Amazon Elastic Container Registry (Amazon ECR) repository trong cùng AWS Region với runtime.
3. **Tạo version** – Tạo một runtime version từ image. Không function nào dùng version mới cho tới khi bạn trỏ alias tới nó. Xem thêm [Runtime versions](03-06-02-01-cmr-versions.md).
4. **Test** – Test version mới. Ví dụ, đặt một function test về version mới bằng runtime update mode **Manual**. Bạn cũng có thể cập nhật một alias phát triển mà chỉ các function test của bạn dùng.
5. **Rollout theo giai đoạn** – Cập nhật từng alias một, với một bake period giữa mỗi lần cập nhật. Xem thêm [mục 3](#3-các-cơ-chế-rollout-an-toàn).
6. **Giám sát** – Theo dõi runtime metric của version mới và alias đã cập nhật. Xem thêm [mục 4](#4-giám-sát-sức-khỏe-function-trong-lúc-rollout).
7. **Tiếp tục hoặc roll back** – Nếu version mới khỏe mạnh, cập nhật alias tiếp theo. Nếu phát hiện vấn đề, trỏ alias về version trước đó. Xem thêm [mục 5](#5-roll-back-một-bản-cập-nhật-runtime).

**💡 Giải thích thêm**

**Bake period** là khoảng thời gian chờ và theo dõi sau khi cập nhật một alias, trước khi chuyển sang alias tiếp theo.

## 3. Các cơ chế rollout an toàn

**📘 Theo docs AWS**

Một bản cập nhật runtime lỗi có thể ảnh hưởng tới mọi function dùng một alias. Để giới hạn tác động, kết hợp các cơ chế sau:

- **Chia giai đoạn theo alias** – Tạo một alias cho mỗi giai đoạn trong quy trình phát hành, như `dev`, `test` và `prod`. Đề nghị consumer dùng alias khớp với từng môi trường của họ. Sau đó cập nhật lần lượt từng alias, với một bake period giữa các lần cập nhật. Vấn đề xuất hiện ở `dev` sẽ không tới các function dùng `prod`. Xem thêm [Alias strategies](03-06-02-02-cmr-aliases.md).
- **Giãn cách theo từng Region** – Runtime là tài nguyên theo Region, nên bạn cập nhật alias ở mỗi Region riêng biệt. Cập nhật từng Region một, và kiểm tra sức khỏe của runtime trước khi chuyển sang Region tiếp theo. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).
- **Kiểm soát theo cold start** – Bản cập nhật alias không tới mọi function cùng lúc. Function ở mode **Auto** nhận version mới ở lần cold start tiếp theo. Lambda thường xuyên thay thế execution environment, nên bản cập nhật rollout dần dần. Các environment đang chạy giữ version trước đó cho tới khi Lambda thay thế chúng.

  Function ở mode **Function update** chỉ nhận version mới khi chủ của chúng deploy lần tiếp theo. Function ở mode **Manual** không đổi. Xem thêm [How alias updates reach functions](03-06-02-02-cmr-aliases.md).

Customer-managed runtime không dùng [rollout hai giai đoạn](03-05-01-00-runtimes-update.md) mà Lambda dùng cho Lambda-managed runtime. Bạn kiểm soát nhịp độ rollout bằng cách chọn thời điểm cập nhật từng alias ở từng Region.

Chọn bake period đủ dài để nhiều function khởi động execution environment mới với version mới. Function ở mode **Function update** có thể chuyển sang version mới sau nhiều ngày hoặc nhiều tuần kể từ khi bạn cập nhật alias.

## 4. Giám sát sức khỏe function trong lúc rollout

**📘 Theo docs AWS**

Lambda publish runtime metric lên Amazon CloudWatch trong tài khoản sở hữu runtime. Metric `RuntimeInvocations` và `RuntimeInvocationErrors` đếm invocation của mọi function dùng runtime. Bạn có thể xem chúng theo tên runtime, runtime version và runtime alias. Để xem tham chiếu metric và hướng dẫn xem metric, tạo alarm, xem [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

`RuntimeInvocationErrors` đếm các invocation thất bại vì bất kỳ lý do nào sau đây:

- Một exception không được xử lý (function error)
- Timeout
- Process của runtime hoặc function bị crash
- Khởi tạo (init) thất bại

Lambda không tính một invocation chạy xong là lỗi, kể cả khi function trả về lỗi ở mức ứng dụng trong response. Ví dụ, response body có HTTP status code 500 không được tính là lỗi. Vì metric này gồm cả lỗi trong code function của chính consumer, hãy so sánh tỷ lệ lỗi của runtime version hoặc alias cũ và mới. Đừng đặt alarm theo giá trị tuyệt đối. Xem thêm [Runtime metrics](03-06-05-cmr-monitoring.md).

Dimension runtime version và runtime alias giúp bạn đánh giá rollout theo các cách sau:

- **So sánh version** – So sánh tỷ lệ lỗi (`RuntimeInvocationErrors` chia cho `RuntimeInvocations`) của version mới với tỷ lệ lỗi của version trước đó. So sánh trong cùng khoảng thời gian, khi traffic tương tự nhau. Tỷ lệ lỗi cao hơn ở version mới gợi ý bản cập nhật có vấn đề.
- **So sánh alias** – Kiểm tra lỗi có tập trung ở alias bạn vừa cập nhật không. Ví dụ, nếu tỷ lệ lỗi tăng ở `dev` nhưng không tăng ở `prod`, version mới nhiều khả năng là nguyên nhân.
- **Thấy tác động trên mọi consumer** – Ở mỗi Region, metric gồm invocation từ mọi tài khoản dùng runtime. Bạn thấy được tác động của bản cập nhật trên toàn bộ consumer mà không cần quyền truy cập function của họ. Metric không hiển thị tên function hay account ID.
- **Theo dõi tiến độ rollout** – Khi Lambda thay thế execution environment, `RuntimeInvocations` của version mới tăng và `RuntimeInvocations` của version trước đó giảm. Điều này cho biết bao nhiêu traffic đang dùng version mới.

Chúng tôi khuyến nghị tạo một CloudWatch alarm trên tỷ lệ lỗi của từng alias. Cấu hình pipeline cập nhật dừng rollout khi một alarm chuyển sang trạng thái `ALARM`. Để xem hướng dẫn tạo alarm, xem [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

## 5. Roll back một bản cập nhật runtime

**📘 Theo docs AWS**

Để roll back bản cập nhật, trỏ alias về runtime version trước đó. Function ở mode **Auto** nhận version trước đó ở lần cold start tiếp theo. Bạn không cần thay đổi function. Nếu nhiều alias trỏ tới version lỗi, roll back từng alias. Xem hướng dẫn ở [mục 9](#9-các-bước-roll-back-bản-cập-nhật-runtime).

Function ở mode **Function update** không đổi khi bạn roll back alias. Chúng giữ runtime version có lúc deploy cho tới khi chủ của chúng deploy lại. Đây chưa hẳn là vấn đề. Lỗi trong version đó có thể không ảnh hưởng tới các function này, và chúng có thể đang hoạt động như mong đợi. Hãy cho consumer biết về việc roll back để họ quyết định có deploy lại hay không.

Sau khi roll back, sửa vấn đề và roll forward bằng một runtime version mới. Runtime version là bất biến, nên bạn không thể sửa version tại chỗ.

Runtime consumer cũng có thể tự roll back. Consumer có thể đặt function về một runtime version trước đó bằng mode **Manual**. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).

Đừng xóa version lỗi ngay. Function ở mode **Function update** hoặc **Manual** có thể vẫn dùng nó. Kiểm tra metric `RuntimeInvocations` của version trước khi xóa. Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md).

**💡 Giải thích thêm**

Khi publisher trỏ alias về version cũ:

| Mode của function | Có tự quay về không |
| --- | --- |
| Auto | Có, ở lần cold start tiếp theo |
| Function update | Không, chỉ khi chủ function deploy lại |
| Manual | Không, dùng version đã chỉ định |

## 6. Ràng buộc tương thích khi cập nhật

**📘 Theo docs AWS**

Mỗi alias khai báo các capability và kiến trúc mà nó hỗ trợ. Runtime version mới phải hỗ trợ ít nhất các capability và kiến trúc đó. Nếu không, việc cập nhật alias thất bại. Kiểm tra này ngăn bản cập nhật làm hỏng các function dựa vào những gì alias khai báo.

Version mới có thể thêm capability hoặc kiến trúc. Ví dụ, bạn có thể publish một version đa kiến trúc để thêm hỗ trợ arm64. Sau khi bạn trỏ alias tới version đó, alias có thêm kiến trúc. Xem thêm [Add a capability or architecture to an alias](03-06-02-02-cmr-aliases.md).

Bạn không thể gỡ capability hoặc kiến trúc khỏi alias bằng cách trỏ nó tới một version bỏ capability đó. Lambda chặn việc cập nhật đó để bảo vệ các function dựa vào alias. Để ngừng cung cấp một capability, tạo alias mới cho các version không có nó, và chuyển consumer sang alias đó. Xem thêm [Stop offering a capability](03-06-02-02-cmr-aliases.md).

Để biết thêm về tính tương thích của alias, xem [Alias compatibility](03-06-02-02-cmr-aliases.md).

## 7. Xây dựng pipeline cập nhật runtime

**📘 Theo docs AWS**

Chúng tôi khuyến nghị tự động hóa việc cập nhật runtime bằng một pipeline, ví dụ với AWS CodePipeline và AWS CodeBuild. Pipeline khiến việc vá bảo mật thường xuyên trở nên khả thi và áp dụng cùng các kiểm tra cho mọi bản cập nhật. Một pipeline điển hình có các giai đoạn sau:

1. **Build** – Build runtime image với các bản vá mới nhất, và chạy unit test.
2. **Publish** – Push image lên Amazon ECR, và replicate nó tới từng Region mà bạn publish runtime. Sau đó tạo một runtime version ở mỗi Region. Để kiểm tra request trước, dùng tùy chọn `--dry-run`.
3. **Test** – Đặt các function test về version mới, và chạy integration test. Nếu version hỗ trợ cả hai kiến trúc, test một function trên từng kiến trúc.
4. **Cập nhật alias theo giai đoạn** – Cập nhật lần lượt từng alias, như `dev`, `test`, rồi `prod`. Cập nhật alias `prod` từng Region một.
5. **Bake và giám sát** – Sau mỗi lần cập nhật alias, chờ một bake period. Dừng pipeline nếu alarm tỷ lệ lỗi chuyển sang trạng thái `ALARM`.
6. **Đi tiếp hoặc roll back** – Nếu các alarm vẫn khỏe mạnh, tiếp tục sang giai đoạn tiếp theo. Nếu không, trỏ các alias đã cập nhật về version trước đó.

Để biết thêm về tự động hóa cập nhật trên nhiều Region, xem [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).

## 8. Deploy bản cập nhật runtime theo giai đoạn

**📘 Theo docs AWS**

Ví dụ sau rollout version `v8.3.2` của runtime `companyphp8`. Trước tiên, bạn tạo version và test nó bằng một function ở mode **Manual**. Sau đó bạn cập nhật lần lượt các alias `dev`, `test` và `prod`.

Trước khi bắt đầu, đảm bảo bạn có:

- Một runtime tên `companyphp8` ở Region `us-east-1`, trong tài khoản `123456789012`. Các alias `dev`, `test` và `prod` của nó trỏ tới version `v8.3.1`.
- Một runtime image mới, gắn tag `v8.3.2`, trong Amazon ECR repository `companyphp8`. Xem thêm [Building runtime images](03-06-01-00-cmr-building-images.md).
- Một function test tên `cmr-test-fn` dùng runtime `companyphp8`. Xem thêm [Using a customer-managed runtime](03-06-03-cmr-using.md).
- Các permission `lambda:CreateRuntimeVersion`, `lambda:GetRuntimeVersion`, `lambda:UpdateRuntimeAlias`, `lambda:GetRuntimeAlias`, `lambda:PutRuntimeManagementConfig`, `lambda:AssociateRuntimeVersion` và `lambda:InvokeFunction`. Để tạo runtime version, bạn còn cần `ecr:BatchGetImage` và `ecr:GetDownloadUrlForLayer` trên Amazon ECR repository chứa image. Xem thêm [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

### 8.1 Deploy bản cập nhật runtime theo giai đoạn (AWS CLI)

Trước tiên, tạo runtime version mới và test nó bằng một function ở mode **Manual**.

**Để tạo và test runtime version mới (AWS CLI)**

1. Để tạo runtime version, chạy lệnh `create-runtime-version`:

```bash
aws lambda-core create-runtime-version \
  --runtime-name companyphp8 \
  --name v8.3.2 \
  --image-uri 123456789012.dkr.ecr.us-east-1.amazonaws.com/companyphp8:v8.3.2 \
  --release-notes "Updates PHP to 8.3.2 and applies the latest OS security patches." \
  --region us-east-1
```

2. Để chờ tới khi version `ACTIVE`, chạy lệnh sau:

```bash
aws lambda-core wait runtime-version-active \
  --runtime-name companyphp8 \
  --name v8.3.2 \
  --region us-east-1
```

3. Để đặt function test về version mới, chạy lệnh `put-runtime-management-config`:

```bash
aws lambda put-runtime-management-config \
  --function-name cmr-test-fn \
  --update-runtime-on Manual \
  --runtime-version-arn arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2 \
  --region us-east-1
```

   Thay đổi có hiệu lực ngay. Lambda cập nhật function, và các invocation mới dùng version bạn đã chỉ định.

4. Để test function, gọi nó:

```bash
aws lambda invoke \
  --function-name cmr-test-fn \
  --region us-east-1 \
  response.json
```

   Kiểm tra rằng response trong `response.json` đúng như bạn mong đợi. Chạy toàn bộ bộ test của bạn trên function.

5. Để xác nhận function đã dùng version mới, tìm dòng `INIT_START` trong log của nó:

```bash
aws logs filter-log-events \
  --log-group-name /aws/lambda/cmr-test-fn \
  --filter-pattern INIT_START
```

   Dòng `INIT_START` mới nhất hiển thị runtime version, tương tự như sau:

```text
INIT_START Runtime Version: companyphp8:v8.3.2 Runtime Version ARN: arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2
```

Nếu version hỗ trợ cả x86\_64 và arm64, test một function trên từng kiến trúc. Khi test xong, bạn có thể đưa function test về mode **Auto**. Để làm vậy, chạy `put-runtime-management-config` với `--update-runtime-on Auto`.

Tiếp theo, rollout version qua các alias.

**Để rollout runtime version qua các alias (AWS CLI)**

1. Để cập nhật alias `dev`, chạy lệnh `update-runtime-alias`:

```bash
aws lambda-core update-runtime-alias \
  --runtime-name companyphp8 \
  --name dev \
  --runtime-version v8.3.2 \
  --region us-east-1
```

   Nếu version mới không hỗ trợ mọi capability và kiến trúc mà alias khai báo, lệnh thất bại. Xem thêm [mục 6](#6-ràng-buộc-tương-thích-khi-cập-nhật).

   Nếu alias có vòng đời riêng, đưa tùy chọn `--release-lifecycle` với vòng đời đầy đủ vào mỗi lệnh `update-runtime-alias`. Nếu không, việc cập nhật xóa trắng vòng đời của alias. Xem thêm [Rules for release states and dates](03-06-08-cmr-lifecycle.md).

2. Để kiểm tra việc cập nhật, chạy lệnh `get-runtime-alias`:

```bash
aws lambda-core get-runtime-alias \
  --runtime-name companyphp8 \
  --name dev \
  --query "[State,RuntimeVersion]" \
  --region us-east-1
```

   Bạn sẽ thấy output sau:

```json
[
    "ACTIVE",
    "v8.3.2"
]
```

3. Giám sát alias `dev` trong bake period của bạn. So sánh tỷ lệ lỗi của `v8.3.2` với tỷ lệ lỗi của `v8.3.1`. Xem hướng dẫn tại [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).
4. Nếu alias `dev` khỏe mạnh, cập nhật alias `test`:

```bash
aws lambda-core update-runtime-alias \
  --runtime-name companyphp8 \
  --name test \
  --runtime-version v8.3.2 \
  --region us-east-1
```

5. Giám sát alias `test` trong bake period của bạn.
6. Nếu alias `test` khỏe mạnh, cập nhật alias `prod`:

```bash
aws lambda-core update-runtime-alias \
  --runtime-name companyphp8 \
  --name prod \
  --runtime-version v8.3.2 \
  --region us-east-1
```

7. Giám sát alias `prod`. Theo dõi `RuntimeInvocations` của `v8.3.2` tăng lên khi các function chuyển sang version mới.

Nếu bạn phát hiện vấn đề ở bất kỳ giai đoạn nào, roll back alias đó, và không cập nhật các alias sau. Xem hướng dẫn ở [mục 9](#9-các-bước-roll-back-bản-cập-nhật-runtime). Nếu bạn publish runtime ở nhiều Region, lặp lại việc cập nhật alias ở từng Region. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).

## 9. Các bước roll back bản cập nhật runtime

**📘 Theo docs AWS**

Ví dụ sau roll back alias `prod` của runtime `companyphp8` từ `v8.3.2` về `v8.3.1`. Trước khi bắt đầu, dừng pipeline để nó không cập nhật thêm alias nào. Bạn cần các permission `lambda:UpdateRuntimeAlias` và `lambda:GetRuntimeAlias`.

### 9.1 Roll back bản cập nhật runtime (console)

Để roll back trong Lambda console, cập nhật alias trỏ tới runtime version trước đó. Làm theo các bước trong [To update a runtime alias (console)](03-06-02-02-cmr-aliases.md), và chọn runtime version trước đó.

### 9.2 Roll back bản cập nhật runtime (AWS CLI)

**Để roll back bản cập nhật runtime (AWS CLI)**

1. Để trỏ alias về version trước đó, chạy lệnh `update-runtime-alias`:

```bash
aws lambda-core update-runtime-alias \
  --runtime-name companyphp8 \
  --name prod \
  --runtime-version v8.3.1 \
  --region us-east-1
```

2. Để kiểm tra việc roll back, chạy lệnh `get-runtime-alias`:

```bash
aws lambda-core get-runtime-alias \
  --runtime-name companyphp8 \
  --name prod \
  --query "[State,RuntimeVersion]" \
  --region us-east-1
```

   Bạn sẽ thấy output sau:

```json
[
    "ACTIVE",
    "v8.3.1"
]
```

3. Lặp lại các bước trên cho từng alias khác trỏ tới `v8.3.2`, như `dev` và `test`.
4. Giám sát `RuntimeInvocations` của từng version. Khi các function khởi động execution environment mới, `RuntimeInvocations` của `v8.3.1` tăng và `RuntimeInvocations` của `v8.3.2` giảm. Xem hướng dẫn tại [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

Để cho consumer biết về vấn đề, bạn có thể cập nhật release notes của `v8.3.2`. Xem thêm [Update release notes](03-06-02-01-cmr-versions.md). Sau khi sửa vấn đề, tạo version mới, như `v8.3.3`, và rollout nó. Xem hướng dẫn ở [mục 8](#8-deploy-bản-cập-nhật-runtime-theo-giai-đoạn).
