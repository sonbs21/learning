# Deleting and restoring runtimes

> Nguồn: **AWS Lambda Developer Guide — Deleting and restoring runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-delete.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Việc xóa hoạt động như thế nào](#1-việc-xóa-hoạt-động-như-thế-nào)
2. [Quy tắc và thứ tự xóa](#2-quy-tắc-và-thứ-tự-xóa)
3. [Tài nguyên đã lên lịch xóa](#3-tài-nguyên-đã-lên-lịch-xóa)
4. [Việc xóa ảnh hưởng tới function như thế nào](#4-việc-xóa-ảnh-hưởng-tới-function-như-thế-nào)
5. [Khôi phục tài nguyên đã xóa](#5-khôi-phục-tài-nguyên-đã-xóa)
6. [Container image và chi phí](#6-container-image-và-chi-phí)
7. [Trước khi xóa](#7-trước-khi-xóa)
8. [Kiểm tra mức sử dụng trước khi xóa](#8-kiểm-tra-mức-sử-dụng-trước-khi-xóa)
9. [Xóa runtime alias](#9-xóa-runtime-alias)
10. [Xóa runtime version](#10-xóa-runtime-version)
11. [Xóa runtime](#11-xóa-runtime)
12. [Đổi lịch xóa](#12-đổi-lịch-xóa)
13. [Xem các tài nguyên đã lên lịch xóa](#13-xem-các-tài-nguyên-đã-lên-lịch-xóa)
14. [Khôi phục runtime, runtime version hoặc runtime alias](#14-khôi-phục-runtime-runtime-version-hoặc-runtime-alias)
15. [Khôi phục sau khi xóa nhầm](#15-khôi-phục-sau-khi-xóa-nhầm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với vai trò runtime publisher, bạn có thể xóa các runtime, runtime version và runtime alias không còn cần. Xóa một tài nguyên runtime có thể làm hỏng nhiều Lambda Event Function, gồm cả function ở những tài khoản AWS khác mà bạn không kiểm soát. Vì việc xóa có thể tác động rộng như vậy, thiết kế của nó ưu tiên ngăn xóa nhầm và cho phép khôi phục hơn là xóa cho dễ.

Lambda không xóa tài nguyên runtime ngay. Thay vào đó, Lambda làm cho function không dùng được tài nguyên và lên lịch xóa nó. Tài nguyên ở trạng thái đã lên lịch xóa trong một thời gian chờ do bạn chọn, từ 7 đến 30 ngày. Mặc định là 30 ngày. Cho tới khi hết thời gian chờ, bạn có thể khôi phục tài nguyên, và các function dùng nó tự động hồi phục. Sau đó, Lambda xóa vĩnh viễn tài nguyên, và bạn không khôi phục được nó.

> **Quan trọng**
>
> Lambda không kiểm tra có function nào dùng một runtime, runtime version hoặc runtime alias trước khi bạn xóa nó. Trước khi xóa tài nguyên runtime, kiểm tra usage metric của nó và thông báo cho runtime consumer. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md) và [Trước khi xóa](#7-trước-khi-xóa).

## 1. Việc xóa hoạt động như thế nào

**📘 Theo docs AWS**

Lambda bảo vệ function khỏi việc xóa nhầm bằng các quy tắc xóa và một thời gian chờ.

**Quy tắc xóa** – Lambda từ chối các request xóa sẽ để tài nguyên runtime của bạn ở trạng thái không nhất quán. Ví dụ, bạn không thể xóa một runtime version mà runtime alias đang trỏ tới, trừ khi alias đó đã được lên lịch xóa. Xem thêm [Quy tắc và thứ tự xóa](#2-quy-tắc-và-thứ-tự-xóa).

**Thời gian chờ** – Khi bạn gọi `DeleteRuntime`, `DeleteRuntimeVersion` hoặc `DeleteRuntimeAlias`, Lambda không xóa tài nguyên ngay. Thay vào đó, Lambda lên lịch xóa tài nguyên sau một thời gian chờ 7–30 ngày. Nếu bạn không chỉ định thời gian chờ, Lambda dùng 30 ngày. Lúc này tài nguyên đã được lên lịch xóa (trạng thái `PENDING_DELETION`). Trong khi tài nguyên đã lên lịch xóa, những điều sau áp dụng:

- Function không dùng được tài nguyên. Đối với function, tài nguyên giống như đã bị xóa vĩnh viễn.
- Bạn không sửa được tài nguyên.
- Bạn có thể khôi phục tài nguyên. Khi bạn khôi phục, các function dùng nó tự động hồi phục, và bạn không cần cập nhật chúng.

Khi hết thời gian chờ, Lambda xóa vĩnh viễn tài nguyên, và bạn không khôi phục được nó. Bạn không thể xóa tài nguyên ngay lập tức. Bạn không thể đổi thời gian chờ của tài nguyên đã lên lịch xóa. Nếu bạn xóa một tài nguyên đã được lên lịch xóa, request thành công, nhưng không đổi thời gian chờ của tài nguyên. Để đổi lịch xóa, khôi phục tài nguyên, rồi xóa lại. Xem thêm [Tài nguyên đã lên lịch xóa](#3-tài-nguyên-đã-lên-lịch-xóa).

Các biện pháp bảo vệ này không ngăn bạn xóa tài nguyên của mình. Bạn luôn xóa được runtime mà bạn sở hữu, dù bao nhiêu function hoặc tài khoản đang dùng nó.

## 2. Quy tắc và thứ tự xóa

**📘 Theo docs AWS**

Lambda áp dụng các quy tắc sau khi bạn xóa tài nguyên runtime:

- **Bạn không thể xóa runtime còn runtime version hoặc runtime alias chưa được lên lịch xóa.** Xóa các alias và version của runtime trước. Sau khi mọi version và alias của nó đã được lên lịch xóa, bạn có thể xóa runtime. Bạn không cần chờ tới khi Lambda xóa vĩnh viễn chúng.
- **Bạn không thể xóa runtime version mà một runtime alias đang trỏ tới, trừ khi alias đó đã được lên lịch xóa.** Alias chưa lên lịch xóa phải luôn trỏ tới một version hợp lệ. Cập nhật alias trỏ sang version khác, hoặc xóa alias trước.

Nếu một request xóa vi phạm một trong các quy tắc này, Lambda từ chối request. Bạn không thể bỏ qua các quy tắc này. Không có tùy chọn force.

Lambda không áp dụng quy tắc nào dựa trên các function dùng runtime, runtime version hoặc runtime alias. Function ở tài khoản khác không thể ngăn bạn xóa runtime mà bạn sở hữu.

Để xóa runtime và mọi thứ trong đó, xóa tài nguyên theo thứ tự sau:

1. Các runtime alias
2. Các runtime version
3. Runtime

Xem hướng dẫn ở [Xóa runtime](#11-xóa-runtime).

## 3. Tài nguyên đã lên lịch xóa

**📘 Theo docs AWS**

Runtime, runtime version và runtime alias đều có trường `State`. Khi bạn xóa một trong các tài nguyên này, Lambda đặt `State` của nó thành `PENDING_DELETION`. Trường `PendingDeletionAt` cho biết khi nào Lambda xóa vĩnh viễn tài nguyên. Trường này chỉ xuất hiện khi tài nguyên đã lên lịch xóa.

Trong khi tài nguyên đã lên lịch xóa, các quy tắc sau áp dụng:

- Bạn chỉ có thể get, list và khôi phục tài nguyên. Bạn không sửa được nó.
- Bạn không thể tạo runtime version hoặc runtime alias trong một runtime đã lên lịch xóa.
- Bạn không thể tạo hoặc cập nhật runtime alias để trỏ tới một runtime version đã lên lịch xóa.
- Tên của tài nguyên vẫn bị giữ cho tới khi Lambda xóa vĩnh viễn tài nguyên. Trước lúc đó, bạn không thể tạo runtime, runtime version hoặc runtime alias cùng tên. Sau khi Lambda xóa vĩnh viễn tài nguyên, bạn có thể tạo tài nguyên mới cùng tên.
- Các thao tác list có tài nguyên trong kết quả.
- Tài nguyên vẫn được tính vào quota của bạn. Xem thêm [Customer-managed runtimes](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md) trong [Lambda quotas](../09%20-%20Lambda%20quotas/09-gettingstarted-limits.md).
- Runtime metric vẫn gồm tài nguyên. Các invoke cần cold start thất bại, nhưng metric `RuntimeInvocations` và `RuntimeInvocationErrors` vẫn theo dõi chúng. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

Nếu bạn thử một thao tác bị chặn, Lambda từ chối request với một lỗi.

### 3.1 Thời gian chờ

Khi xóa tài nguyên, bạn có thể chỉ định thời gian chờ từ 7 đến 30 ngày. Nếu bạn không chỉ định, Lambda dùng 30 ngày. Nếu bạn chỉ định giá trị ngoài khoảng này, request thất bại. Bạn không thể xóa tài nguyên ngay lập tức.

Bạn không thể đổi thời gian chờ của tài nguyên đã lên lịch xóa. Nếu bạn xóa một tài nguyên đã được lên lịch xóa, request thành công, nhưng không đổi thời gian chờ của tài nguyên. Để đổi lịch xóa, khôi phục tài nguyên, rồi xóa lại với thời gian chờ mới. Xem hướng dẫn ở [Đổi lịch xóa](#12-đổi-lịch-xóa).

Lambda giữ thời gian chờ của các tài nguyên liên quan nhất quán với nhau:

- Thời gian chờ của runtime không thể kết thúc trước thời gian chờ của bất kỳ runtime version hoặc runtime alias nào của nó.
- Thời gian chờ của runtime version không thể kết thúc trước thời gian chờ của bất kỳ runtime alias nào tham chiếu nó.

Khi bạn xóa runtime hoặc runtime version, Lambda có thể kéo dài thời gian chờ bạn chỉ định. Với runtime, Lambda kéo dài nó bằng thời gian chờ dài nhất trong các version và alias của runtime. Với version, Lambda kéo dài nó bằng thời gian chờ dài nhất trong các alias tham chiếu version đó. Kiểm tra trường `PendingDeletionAt` để biết ngày thực tế.

### 3.2 Xóa vĩnh viễn

Khi hết thời gian chờ, Lambda xóa vĩnh viễn tài nguyên. Một alias, version của nó và runtime của nó có thể đến hạn xóa trong cùng một ngày. Trong trường hợp này, Lambda xóa alias trước, rồi version, rồi runtime.

> **Cảnh báo**
>
> Sau khi hết thời gian chờ, Lambda xóa vĩnh viễn tài nguyên. Bạn không thể khôi phục runtime, runtime version hoặc runtime alias đã bị xóa vĩnh viễn.

Sau khi Lambda xóa vĩnh viễn một runtime, runtime version hoặc runtime alias, bạn có thể tạo tài nguyên mới cùng tên. Runtime version được tạo lại có cùng version ARN với version đã xóa.

> **Quan trọng**
>
> Nếu bạn tạo lại runtime version cùng tên, các function được đặt về ARN của version đó bắt đầu dùng version mới ở lần cold start tiếp theo. Đây là các function ở mode **Manual**. Trước khi dùng lại tên version, rà soát các function được đặt về version đó.

## 4. Việc xóa ảnh hưởng tới function như thế nào

**📘 Theo docs AWS**

Function không dùng được tài nguyên runtime đã lên lịch xóa. Đối với function, tài nguyên đã lên lịch xóa hoạt động giống hệt tài nguyên đã bị xóa vĩnh viễn.

Tác động lên function phụ thuộc vào runtime update mode của nó. Để biết thêm về runtime update mode, xem [Managing Lambda runtime updates](03-05-01-01-runtime-management-configure-settings.md). Bảng sau cho thấy việc lên lịch xóa một runtime alias hoặc runtime version ảnh hưởng tới invoke thế nào.

**Tác động của việc xóa lên function invoke, theo runtime update mode**

| Runtime update mode | Nếu runtime alias của function đã lên lịch xóa | Nếu runtime version mà function dùng đã lên lịch xóa |
| --- | --- | --- |
| Auto | Các invoke cần cold start thất bại. Các execution environment hiện có tiếp tục xử lý invoke. | Không áp dụng. Bạn không thể xóa version mà một alias tham chiếu. Nếu bạn xóa alias trước, invoke thất bại như mô tả ở cột alias. |
| Function update | Không ảnh hưởng tới invoke. Lambda không phân giải alias khi gọi function. | Các invoke cần cold start thất bại. Các execution environment hiện có tiếp tục xử lý invoke. |
| Manual | Không ảnh hưởng tới invoke. Lambda không phân giải alias khi gọi function. | Các invoke cần cold start thất bại. Các execution environment hiện có tiếp tục xử lý invoke. |

Việc xóa cũng ảnh hưởng tới các thao tác tạo và cập nhật function:

- Ở mọi runtime update mode, thao tác tạo và cập nhật function thất bại nếu runtime alias của function đã lên lịch xóa hoặc đã bị xóa. Mọi cập nhật cấu hình của function đều thất bại, kể cả cập nhật không đổi thiết lập runtime.
- Bạn không thể dùng runtime update mode **Manual** để đặt function về một runtime version đã lên lịch xóa hoặc đã bị xóa. Nếu một function ở mode **Manual** đã được đặt về một runtime version đã lên lịch xóa, việc cập nhật code và cấu hình của function thất bại, kể cả cập nhật không đổi thiết lập runtime.

Một runtime version không có alias nào tham chiếu vẫn có thể đang được dùng. Function ở mode **Function update** giữ version mà alias trỏ tới khi bạn cập nhật function lần cuối. Function ở mode **Manual** tiếp tục dùng một version cụ thể. Nếu bạn xóa version đó, những invocation cần cold start của các function này thất bại.

Các function bị ảnh hưởng chuyển sang trạng thái `Inactive`, với state reason code là `InvalidRuntime`. Lambda không tạo được execution environment mới cho các function này, nên chỉ những invocation cần cold start thất bại. Xem thêm [Runtime lifecycle and function states](03-06-03-cmr-using.md). Khi bạn khôi phục runtime version hoặc runtime alias, function tự động trở lại trạng thái `Active`. Bạn không cần cập nhật hay deploy lại chúng.

## 5. Khôi phục tài nguyên đã xóa

**📘 Theo docs AWS**

Trong thời gian chờ, bạn có thể khôi phục runtime, runtime version hoặc runtime alias bằng thao tác `RestoreRuntime`. Để khôi phục version hoặc alias, chỉ định tên của nó cùng với tên runtime. Khôi phục tài nguyên đưa `State` của nó về `ACTIVE` và gỡ `PendingDeletionAt`.

Mỗi request khôi phục chỉ khôi phục tài nguyên bạn chỉ định. Các quy tắc sau áp dụng khi bạn khôi phục tài nguyên:

- Khôi phục runtime version không khôi phục runtime của nó.
- Khôi phục runtime alias không khôi phục version hoặc runtime của nó.
- Khôi phục runtime không khôi phục các runtime version hoặc runtime alias của nó.

Lambda từ chối request khôi phục nếu cha của tài nguyên đã lên lịch xóa:

- Bạn không thể khôi phục runtime version hoặc runtime alias khi runtime của nó đang lên lịch xóa.
- Bạn không thể khôi phục runtime alias khi runtime version mà nó trỏ tới đang lên lịch xóa.

Khôi phục tài nguyên cha trước. Nếu một runtime, một version và một alias trỏ tới version đó đều đã lên lịch xóa, khôi phục chúng lần lượt theo thứ tự sau:

1. Runtime
2. Runtime version
3. Runtime alias

Ví dụ, nếu bạn xóa nhầm một runtime và mọi tài nguyên của nó, khôi phục runtime trước. Tiếp theo, khôi phục các runtime version mà function dùng, gồm cả các version mà alias của chúng tham chiếu. Sau đó khôi phục các alias mà function dùng.

Request khôi phục thất bại trong các trường hợp sau:

- Runtime, version hoặc alias không tồn tại, hoặc Lambda đã xóa vĩnh viễn nó.
- Tài nguyên không ở trạng thái đã lên lịch xóa, hoặc Lambda đã bắt đầu xóa vĩnh viễn nó.
- Request chỉ định cả version và alias.

Xem hướng dẫn ở [mục 14](#14-khôi-phục-runtime-runtime-version-hoặc-runtime-alias).

**💡 Giải thích thêm**

Thứ tự xóa và thứ tự khôi phục ngược nhau:

| Việc | Thứ tự |
| --- | --- |
| Xóa | Alias → version → runtime |
| Khôi phục | Runtime → version → alias |

## 6. Container image và chi phí

**📘 Theo docs AWS**

Xóa runtime version không xóa container image của nó khỏi Amazon ECR. Amazon ECR tiếp tục tính phí lưu trữ image cho tới khi bạn xóa image.

Nếu bạn xóa image mà một runtime version dùng, các function dùng runtime version đó chuyển sang `Inactive`. Việc này có thể mất tới 24 giờ. Các execution environment hiện có tiếp tục xử lý invocation, nhưng những invocation cần cold start thất bại. Xóa repository hoặc gỡ quyền truy cập image của Lambda có tác dụng tương tự. Xem thêm [mục 4](#4-việc-xóa-ảnh-hưởng-tới-function-như-thế-nào).

Giữ image trong khi runtime version đã lên lịch xóa. Version được khôi phục cần cùng image đó, với digest giống hệt. Sau khi Lambda xóa vĩnh viễn version, bạn có thể xóa image khỏi Amazon ECR để ngừng phí lưu trữ. Xem thêm [Deleting an image in Amazon ECR](https://docs.aws.amazon.com/AmazonECR/latest/userguide/delete_image.html) trong *Amazon Elastic Container Registry User Guide*.

## 7. Trước khi xóa

**📘 Theo docs AWS**

Lambda không chặn việc xóa tài nguyên runtime mà function đang dùng. Trước khi xóa tài nguyên runtime, chúng tôi khuyến nghị hoàn thành các việc sau:

- **Kiểm tra mức sử dụng** – Kiểm tra metric `RuntimeInvocations` của runtime, runtime version hoặc runtime alias. Nếu metric cho thấy có invoke gần đây, function vẫn dùng tài nguyên. Metric gồm invoke từ mọi tài khoản dùng runtime trong Region. Chọn khoảng thời gian đủ dài để gồm cả những function chạy không thường xuyên. Xem hướng dẫn ở [mục 8](#8-kiểm-tra-mức-sử-dụng-trước-khi-xóa). Để biết thêm về runtime metric, xem [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).
- **Thông báo cho consumer** – Lambda không thông báo cho runtime consumer khi bạn xóa tài nguyên runtime. Báo trước cho consumer, và cho họ thời gian chuyển function sang runtime hoặc alias khác. Để truyền đạt việc ngừng đã lên kế hoạch, đặt các ngày vòng đời trên runtime hoặc alias. Xem thêm [Runtime lifecycle](03-06-08-cmr-lifecycle.md).
- **Chọn thời gian chờ** – Chọn khoảng thời gian bạn muốn còn khôi phục được tài nguyên, từ 7 đến 30 ngày. Khoảng dài hơn cho bạn nhiều thời gian hơn để tìm và khắc phục vấn đề. Xem thêm [Thời gian chờ](#31-thời-gian-chờ).
- **Kiểm tra permission** – Đảm bảo bạn có permission cho các thao tác xóa và khôi phục mà bạn định dùng.

Để xóa và khôi phục tài nguyên runtime, bạn cần các permission IAM sau:

- `lambda:DeleteRuntime`, `lambda:DeleteRuntimeVersion` và `lambda:DeleteRuntimeAlias`
- `lambda:RestoreRuntime`, để khôi phục runtime, runtime version hoặc runtime alias
- `lambda:GetRuntime`, `lambda:GetRuntimeVersion`, `lambda:GetRuntimeAlias`, `lambda:ListRuntimeVersions` và `lambda:ListRuntimeAliases`, để xem tài nguyên và trạng thái của chúng

Để biết thêm về permission, xem [Sharing and controlling access to customer-managed runtimes](03-06-06-cmr-permissions.md).

## 8. Kiểm tra mức sử dụng trước khi xóa

**📘 Theo docs AWS**

Để biết function có còn dùng một runtime alias hoặc runtime version không, kiểm tra metric `RuntimeInvocations` của nó trong Amazon CloudWatch.

Ở mỗi AWS Region, runtime metric gộp mức sử dụng từ mọi tài khoản và tổ chức dùng runtime. Với vai trò runtime publisher, bạn có thể dùng các metric này để kiểm tra mức sử dụng của runtime consumer ở tài khoản khác. Metric không hiển thị tên function. Runtime metric giúp bạn hiểu tác động của một lần xóa, như có bao nhiêu invoke có thể thất bại. Xem thêm [Check usage before you delete or deprecate](03-06-05-cmr-monitoring.md).

Để kiểm tra mức sử dụng trong CloudWatch console, xem [View runtime metrics](03-06-05-cmr-monitoring.md).

Để lấy tổng số invoke theo ngày của alias `dev` trong 14 ngày gần nhất, chạy lệnh **get-metric-statistics** sau.

```bash
aws cloudwatch get-metric-statistics \
  --region us-east-1 \
  --namespace AWS/Lambda \
  --metric-name RuntimeInvocations \
  --dimensions Name=Runtime,Value=companyphp8 Name=RuntimeAlias,Value=dev \
  --start-time 2026-09-21T00:00:00Z \
  --end-time 2026-10-05T00:00:00Z \
  --period 86400 \
  --statistics Sum
```

Nếu output không có điểm dữ liệu nào, hoặc mọi giá trị `Sum` là `0`, không có function nào được gọi qua alias này trong khoảng thời gian đó. Để kiểm tra một runtime version, thay dimension `RuntimeAlias` bằng dimension `RuntimeVersion`. Giữ nguyên dimension `Runtime`.

## 9. Xóa runtime alias

**📘 Theo docs AWS**

Sau khi bạn xóa một runtime alias, nó không còn ngăn bạn xóa runtime version mà nó trỏ tới. Nếu không có alias nào khác chưa lên lịch xóa trỏ tới version đó, bạn có thể xóa version.

### 9.1 Xóa alias bằng console

**Để xóa runtime alias**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Aliases**.
3. Chọn runtime alias cần xóa.
4. Chọn **Alias actions**, rồi chọn **Delete alias**.
5. Xem lại thời gian chờ của việc xóa đã lên lịch. Đây là số ngày mà bạn có thể khôi phục alias.
6. Chọn **Delete alias**.

Runtime alias chuyển sang trạng thái `PENDING_DELETION` trong thời gian chờ.

### 9.2 Xóa alias bằng AWS CLI

**Để xóa runtime alias**

1. Để xóa alias với thời gian chờ 7 ngày, chạy lệnh **delete-runtime-alias** sau.

```bash
aws lambda-core delete-runtime-alias \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --name dev \
  --recovery-window-in-days 7
```

   Nếu request thành công, Lambda trả về response HTTP `202 Accepted` với body rỗng, và lệnh không tạo output.

2. Để xác nhận alias đã được lên lịch xóa, chạy lệnh **get-runtime-alias** sau.

```bash
aws lambda-core get-runtime-alias \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --name dev
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Name": "dev",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/dev",
    "RuntimeVersion": "v8.3.2",
    "RuntimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2",
    "State": "PENDING_DELETION",
    "PendingDeletionAt": "2026-10-14T14:30:00Z",
    "Created": "2026-06-02T09:15:00Z",
    "LastModified": "2026-10-07T14:30:00Z"
}
```

## 10. Xóa runtime version

**📘 Theo docs AWS**

Bạn chỉ xóa được runtime version nếu không có runtime alias nào chưa lên lịch xóa trỏ tới nó. Trước khi xóa version, kiểm tra xem function ở mode **Function update** hoặc **Manual** có còn dùng nó không. Xem thêm [mục 4](#4-việc-xóa-ảnh-hưởng-tới-function-như-thế-nào).

### 10.1 Xóa version bằng console

**Để xóa runtime version**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime, rồi chọn tab **Versions**.
3. Chọn hộp kiểm cạnh runtime version cần xóa.
4. Chọn **Version actions**, rồi chọn **Delete version**.
5. Xem lại thời gian chờ của việc xóa đã lên lịch. Đây là số ngày mà bạn có thể khôi phục version.
6. Trong ô xác nhận, nhập **Confirm**.
7. Chọn **Delete version**.

Runtime version chuyển sang trạng thái `PENDING_DELETION` trong thời gian chờ.

### 10.2 Xóa version bằng AWS CLI

**Để xóa runtime version**

1. Để tìm các alias tham chiếu từng version, chạy lệnh **list-runtime-aliases** sau.

```bash
aws lambda-core list-runtime-aliases \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --query 'Items[].[Name,RuntimeVersion,State]' \
  --output table
```

   Nếu một alias đang active tham chiếu version, cập nhật alias trỏ sang version khác, hoặc xóa alias. Xem thêm [Runtime aliases](03-06-02-02-cmr-aliases.md).

2. Để xóa version với thời gian chờ 30 ngày, chạy lệnh **delete-runtime-version** sau.

```bash
aws lambda-core delete-runtime-version \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --name v8.3.1 \
  --recovery-window-in-days 30
```

   Nếu request thành công, lệnh không tạo output.

3. Để xác nhận version đã được lên lịch xóa, chạy lệnh **get-runtime-version** sau.

```bash
aws lambda-core get-runtime-version \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --name v8.3.1 \
  --query '{Name:Name,State:State,PendingDeletionAt:PendingDeletionAt}'
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Name": "v8.3.1",
    "State": "PENDING_DELETION",
    "PendingDeletionAt": "2026-11-06T14:30:00Z"
}
```

Nếu một alias chưa lên lịch xóa vẫn trỏ tới version, Lambda từ chối request và không xóa version.

## 11. Xóa runtime

**📘 Theo docs AWS**

Để xóa runtime, trước tiên bạn xóa mọi runtime alias và runtime version của nó.

### 11.1 Xóa runtime bằng console

Để xem hướng dẫn xóa runtime alias và runtime version trong console, xem [Xóa runtime alias](#9-xóa-runtime-alias) và [Xóa runtime version](#10-xóa-runtime-version).

**Để xóa runtime**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Chọn runtime cần xóa.
3. Chọn **Runtime actions**, rồi chọn **Delete runtime**.
4. Xem lại thời gian chờ của việc xóa đã lên lịch. Đây là số ngày mà bạn có thể khôi phục runtime.
5. Chọn **Delete runtime**.

Runtime chuyển sang trạng thái `PENDING_DELETION` trong thời gian chờ.

### 11.2 Xóa runtime bằng AWS CLI

Ví dụ sau xóa runtime `companyphp8`, các alias `dev`, `test` và `prod` của nó, và các version `v8.3.1` và `v8.3.2` của nó. Mỗi tài nguyên dùng thời gian chờ 30 ngày.

**Để xóa runtime và mọi tài nguyên của nó**

1. Để liệt kê các alias của runtime, chạy lệnh **list-runtime-aliases** sau.

```bash
aws lambda-core list-runtime-aliases \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --query 'Items[].Name' \
  --output text
```

2. Để xóa từng alias, chạy lệnh **delete-runtime-alias** cho từng tên alias.

```bash
for alias in dev test prod; do
  aws lambda-core delete-runtime-alias \
    --region us-east-1 \
    --runtime-name companyphp8 \
    --name "$alias" \
    --recovery-window-in-days 30
done
```

3. Để liệt kê các version của runtime, chạy lệnh **list-runtime-versions** sau.

```bash
aws lambda-core list-runtime-versions \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --query 'Items[].Name' \
  --output text
```

4. Để xóa từng version, chạy lệnh **delete-runtime-version** cho từng tên version.

```bash
for version in v8.3.1 v8.3.2; do
  aws lambda-core delete-runtime-version \
    --region us-east-1 \
    --runtime-name companyphp8 \
    --name "$version" \
    --recovery-window-in-days 30
done
```

5. Để xóa runtime, chạy lệnh **delete-runtime** sau. Bạn có thể chạy lệnh này ngay khi mọi alias và version của runtime đã được lên lịch xóa.

```bash
aws lambda-core delete-runtime \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --recovery-window-in-days 30
```

   Nếu request thành công, lệnh không tạo output.

6. Để xác nhận runtime đã được lên lịch xóa, chạy lệnh **get-runtime** sau.

```bash
aws lambda-core get-runtime \
  --region us-east-1 \
  --runtime-name companyphp8
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "Name": "companyphp8",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
    "Description": "PHP 8 runtime for Example Corp functions",
    "State": "PENDING_DELETION",
    "PendingDeletionAt": "2026-11-06T14:30:00Z",
    "Created": "2026-05-12T10:00:00Z",
    "LastModified": "2026-10-07T14:30:00Z"
}
```

Nếu runtime vẫn còn alias hoặc version chưa lên lịch xóa, Lambda từ chối request và không xóa runtime.

Nếu có version hoặc alias nào có `PendingDeletionAt` muộn hơn thời gian chờ bạn chỉ định cho runtime, Lambda kéo dài thời gian chờ của runtime cho khớp. Xem thêm [Thời gian chờ](#31-thời-gian-chờ).

## 12. Đổi lịch xóa

**📘 Theo docs AWS**

Bạn không thể đổi thời gian chờ của tài nguyên đã lên lịch xóa. Nếu bạn xóa một tài nguyên đã được lên lịch xóa, request thành công, nhưng không đổi thời gian chờ của tài nguyên. Để đổi lịch xóa, khôi phục tài nguyên, rồi xóa lại với thời gian chờ mới 7–30 ngày. Thời gian chờ mới bắt đầu khi bạn xóa lại tài nguyên.

Nếu runtime hoặc version cha cũng đã lên lịch xóa, khôi phục cha trước. Xem thêm [Khôi phục tài nguyên đã xóa](#5-khôi-phục-tài-nguyên-đã-xóa).

Trong console, bạn không thể đổi thời gian chờ của tài nguyên đã lên lịch xóa. Để đổi lịch trong console, khôi phục tài nguyên, rồi xóa lại. Xem hướng dẫn ở [mục 14](#14-khôi-phục-runtime-runtime-version-hoặc-runtime-alias).

**Để đổi lịch xóa của runtime alias (AWS CLI)**

1. Để khôi phục alias `dev`, chạy lệnh **restore-runtime** sau.

```bash
aws lambda-core restore-runtime \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --runtime-alias dev
```

2. Để xóa lại alias với thời gian chờ mới 30 ngày, chạy lệnh **delete-runtime-alias** sau.

```bash
aws lambda-core delete-runtime-alias \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --name dev \
  --recovery-window-in-days 30
```

3. Để xác nhận ngày mới, chạy lệnh **get-runtime-alias** sau.

```bash
aws lambda-core get-runtime-alias \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --name dev \
  --query '{State:State,PendingDeletionAt:PendingDeletionAt}'
```

   Bạn sẽ thấy output tương tự như sau:

```json
{
    "State": "PENDING_DELETION",
    "PendingDeletionAt": "2026-11-06T14:30:00Z"
}
```

Thời gian chờ của runtime không thể kết thúc trước thời gian chờ của các version và alias của nó, và thời gian chờ của version không thể kết thúc trước thời gian chờ của các alias tham chiếu nó. Xem thêm [Thời gian chờ](#31-thời-gian-chờ).

## 13. Xem các tài nguyên đã lên lịch xóa

**📘 Theo docs AWS**

Các thao tác get và list trả về cả tài nguyên đã lên lịch xóa. Kiểm tra trường `State` và `PendingDeletionAt` để biết tài nguyên nào đã lên lịch xóa và khi nào Lambda xóa vĩnh viễn chúng.

Trong Lambda console, các danh sách tài nguyên hiển thị lịch xóa của từng tài nguyên. Để xem runtime, dùng danh sách trên [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes). Để xem runtime version và runtime alias, chọn một runtime, rồi chọn tab **Versions** hoặc tab **Aliases**.

Để xem trạng thái của runtime bằng AWS CLI, chạy lệnh **get-runtime** sau.

```bash
aws lambda-core get-runtime \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --query '[State,PendingDeletionAt]'
```

Để xem trạng thái của mọi version hoặc alias trong runtime, chạy các lệnh **list-runtime-versions** và **list-runtime-aliases** sau.

```bash
aws lambda-core list-runtime-versions \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --query 'Items[].[Name,State,PendingDeletionAt]' \
  --output table

aws lambda-core list-runtime-aliases \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --query 'Items[].[Name,RuntimeVersion,State,PendingDeletionAt]' \
  --output table
```

Để xem một version hoặc alias, dùng lệnh **get-runtime-version** hoặc **get-runtime-alias**.

## 14. Khôi phục runtime, runtime version hoặc runtime alias

**📘 Theo docs AWS**

Bạn chỉ khôi phục được tài nguyên khi nó đang ở trạng thái đã lên lịch xóa. Khôi phục tài nguyên không khôi phục các tài nguyên cha của nó. Lambda từ chối request khôi phục runtime version hoặc runtime alias khi runtime của nó đang lên lịch xóa. Lambda cũng từ chối request khôi phục runtime alias khi runtime version của nó đang lên lịch xóa. Nếu một runtime, một runtime version và một runtime alias đều đã lên lịch xóa, khôi phục runtime trước, rồi version, rồi alias. Xem thêm [Khôi phục tài nguyên đã xóa](#5-khôi-phục-tài-nguyên-đã-xóa).

### 14.1 Khôi phục bằng console

**Để khôi phục runtime, runtime version hoặc runtime alias**

1. Mở [trang Runtimes](https://console.aws.amazon.com/lambda/home#/runtimes) của Lambda console.
2. Tới runtime, runtime version hoặc runtime alias ở trạng thái `PENDING_DELETION`, và chọn nó.
3. Từ menu actions (**Runtime actions**, **Version actions** hoặc **Alias actions**), chọn **Recover from deletion**.
4. Trong hộp thoại xác nhận, chọn **Recover from deletion**.

### 14.2 Khôi phục bằng AWS CLI

Để khôi phục runtime, runtime version hoặc runtime alias, dùng lệnh **restore-runtime**. Để khôi phục version hoặc alias, thêm tùy chọn `--runtime-version` hoặc `--runtime-alias`. Mỗi lệnh chỉ khôi phục tài nguyên bạn chỉ định. Nếu runtime, version và alias đều đã lên lịch xóa, chạy các lệnh sau theo thứ tự.

Để khôi phục runtime, chạy lệnh **restore-runtime** sau. Lệnh này không khôi phục các version hoặc alias của runtime.

```bash
aws lambda-core restore-runtime \
  --region us-east-1 \
  --runtime-name companyphp8
```

Để khôi phục một runtime version, chạy lệnh **restore-runtime** sau. Lệnh này không khôi phục runtime hoặc alias nào.

```bash
aws lambda-core restore-runtime \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --runtime-version v8.3.1
```

Để khôi phục alias `prod`, chạy lệnh **restore-runtime** sau. Lệnh này không khôi phục version của alias hoặc runtime.

```bash
aws lambda-core restore-runtime \
  --region us-east-1 \
  --runtime-name companyphp8 \
  --runtime-alias prod
```

Bạn sẽ thấy output tương tự như sau:

```json
{
    "RuntimeName": "companyphp8",
    "RuntimeAlias": "prod",
    "Arn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod",
    "State": "ACTIVE",
    "LastModified": "2026-10-08T09:00:00Z"
}
```

Bạn có thể chỉ định một version hoặc một alias, nhưng không phải cả hai.

## 15. Khôi phục sau khi xóa nhầm

**📘 Theo docs AWS**

Nếu bạn xóa nhầm một tài nguyên runtime, khôi phục nó sớm nhất có thể. Với các function phụ thuộc vào tài nguyên, những invocation cần cold start thất bại. Khi bạn khôi phục tài nguyên, function tự động hồi phục. Mỗi request khôi phục chỉ khôi phục tài nguyên bạn chỉ định. Bạn không thể khôi phục tài nguyên khi cha của nó đang lên lịch xóa, nên khôi phục runtime trước, rồi các runtime version, rồi các runtime alias.

**Để khôi phục sau khi xóa nhầm**

1. Xác định các tài nguyên đã lên lịch xóa. Xem hướng dẫn ở [mục 13](#13-xem-các-tài-nguyên-đã-lên-lịch-xóa).
2. Nếu runtime đã lên lịch xóa, khôi phục runtime.
3. Khôi phục từng runtime version mà function dùng, nếu nó đã lên lịch xóa. Gồm từng version mà một alias đang dùng tham chiếu. Gồm cả các version mà function ở mode **Function update** hoặc **Manual** dùng.
4. Khôi phục từng runtime alias mà function dùng, nếu nó đã lên lịch xóa.
5. Khôi phục các runtime version và runtime alias khác mà bạn muốn giữ. Khôi phục từng version trước các alias tham chiếu nó.
6. Xác nhận mỗi tài nguyên đã khôi phục có `State` là `ACTIVE`.
7. Kiểm tra metric `RuntimeInvocations` và `RuntimeInvocationErrors` để xác nhận function hồi phục. Xem thêm [Monitoring customer-managed runtimes](03-06-05-cmr-monitoring.md).

Để biết các lệnh dùng ở từng bước, xem [mục 14](#14-khôi-phục-runtime-runtime-version-hoặc-runtime-alias). Bạn không cần cập nhật function sau khi khôi phục tài nguyên. Các function đã chuyển sang trạng thái `Inactive` tự động trở lại trạng thái `Active`.

Nếu Lambda đã xóa vĩnh viễn tài nguyên, bạn không khôi phục được nó. Thay vào đó, bạn có thể tạo tài nguyên mới cùng tên. Để các function bị ảnh hưởng chạy lại, bạn có thể tạo runtime version mới từ cùng container image. Sau đó bạn có thể tạo runtime alias với tên alias ban đầu trỏ tới version mới. Xem thêm [Xóa vĩnh viễn](#32-xóa-vĩnh-viễn), [Runtime versions](03-06-02-01-cmr-versions.md) và [Runtime aliases](03-06-02-02-cmr-aliases.md).

Các function tham chiếu tên alias ban đầu sẽ dùng alias mới. Bạn không cần cập nhật chúng.
