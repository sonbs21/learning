# Modifying the runtime environment

> Nguồn: **AWS Lambda Developer Guide — Modifying the runtime environment**
> <https://docs.aws.amazon.com/lambda/latest/dg/runtimes-modify.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng [internal extension](03-17-00-lambda-extensions.md) để thay đổi runtime process. Internal extension không phải là process riêng: chúng chạy như một phần của runtime process.

Lambda cung cấp các [environment variable](03-07-08-00-configuration-envvars.md) dành riêng cho từng ngôn ngữ, bạn có thể đặt chúng để thêm tùy chọn và công cụ cho runtime. Lambda cũng cung cấp [wrapper script](#2-wrapper-script), cho phép Lambda giao việc khởi động runtime cho script của bạn. Bạn có thể tạo wrapper script để tùy chỉnh hành vi khởi động của runtime.

## 1. Environment variable dành riêng cho từng ngôn ngữ

**📘 Theo docs AWS**

Lambda hỗ trợ các cách chỉ cần cấu hình để code được nạp trước trong lúc khởi tạo function, qua các environment variable dành riêng cho từng ngôn ngữ sau:

- `JAVA_TOOL_OPTIONS` – Với Java, Lambda hỗ trợ environment variable này để đặt thêm các biến dòng lệnh trong Lambda. Environment variable này cho phép bạn chỉ định việc khởi tạo các công cụ, cụ thể là khởi chạy các agent viết bằng native hoặc ngôn ngữ Java, bằng tùy chọn `agentlib` hoặc `javaagent`. Xem thêm [Understanding the `JAVA_TOOL_OPTIONS` environment variable](03-04-05-06-java-customization.md).
- `AWS_LAMBDA_JAVA_TOOL_OPTIONS` – Chỉ có ở runtime Java 25. Lambda truyền giá trị của `AWS_LAMBDA_JAVA_TOOL_OPTIONS` cho JVM dưới tên `JAVA_TOOL_OPTIONS` và không thêm các JVM option tinh chỉnh mặc định của nó. Lambda bỏ qua `JAVA_TOOL_OPTIONS` khi `AWS_LAMBDA_JAVA_TOOL_OPTIONS` được đặt. Xem thêm [Replace the default JVM options with `AWS_LAMBDA_JAVA_TOOL_OPTIONS`](03-04-05-06-java-customization.md).
- `NODE_OPTIONS` – Có ở các [Node.js runtime](https://docs.aws.amazon.com/lambda/latest/dg/lambda-nodejs.html).
- `DOTNET_STARTUP_HOOKS` – Ở các .NET runtime, environment variable này chỉ định đường dẫn tới một assembly (dll) mà Lambda có thể dùng.

Dùng environment variable dành riêng cho từng ngôn ngữ là cách được ưu tiên để đặt các thuộc tính khởi động.

## 2. Wrapper script

**📘 Theo docs AWS**

Bạn có thể tạo một *wrapper script* để tùy chỉnh hành vi khởi động runtime của Lambda Event Function. Với wrapper script, bạn có thể đặt các tham số cấu hình không đặt được qua environment variable dành riêng cho từng ngôn ngữ.

> **Lưu ý**
>
> Invocation có thể thất bại nếu wrapper script không khởi động được runtime process.

Wrapper script được hỗ trợ ở mọi [Lambda-managed language runtime](03-05-00-lambda-runtimes.md). Wrapper script không được hỗ trợ ở [OS-only runtime](03-05-00-lambda-runtimes.md) (họ runtime `provided`). [Customer-managed runtime](03-06-00-runtimes-customer-managed.md) có thể hỗ trợ wrapper script. Runtime publisher quyết định có hỗ trợ hay không, vì bootstrap script của runtime chịu trách nhiệm chạy wrapper script. Để biết một customer-managed runtime có hỗ trợ wrapper script không, hãy xem tài liệu của runtime publisher. Để thêm hỗ trợ wrapper script vào runtime do bạn publish, xem [Writing the bootstrap](03-06-01-02-cmr-images-from-scratch.md).

Khi bạn dùng wrapper script cho function, Lambda khởi động runtime bằng script của bạn. Lambda gửi cho script đường dẫn tới interpreter và mọi tham số gốc của quá trình khởi động runtime tiêu chuẩn. Script của bạn có thể mở rộng hoặc biến đổi hành vi khởi động của chương trình. Ví dụ, script có thể chèn và sửa tham số, đặt environment variable, hoặc thu thập metric, lỗi và thông tin chẩn đoán khác.

Bạn chỉ định script bằng cách đặt giá trị của environment variable `AWS_LAMBDA_EXEC_WRAPPER` thành đường dẫn trong file system của một file binary hoặc script thực thi được.

**💡 Giải thích thêm**

Thứ tự nên chọn: thử environment variable trước (docs gọi là "cách được ưu tiên"), chỉ dùng wrapper script khi environment variable không đặt được thứ bạn cần.

### 2.1 Ví dụ: Tạo và dùng wrapper script dưới dạng Lambda layer

**📘 Theo docs AWS**

Trong ví dụ sau, bạn tạo một wrapper script để khởi động Python interpreter với tùy chọn `-X importtime`. Khi bạn chạy function, Lambda sinh một log entry cho thấy thời gian import của từng lệnh import.

**Để tạo và dùng wrapper script dưới dạng layer**

1. Tạo thư mục cho layer:

```bash
mkdir -p python-wrapper-layer/bin
cd python-wrapper-layer/bin
```

2. Trong thư mục `bin`, dán code sau vào một file mới tên `importtime_wrapper`. Đây là wrapper script.

```bash
#!/bin/bash

# the path to the interpreter and all of the originally intended arguments
args=("$@")

# the extra options to pass to the interpreter
extra_args=("-X" "importtime")

# insert the extra options
args=("${args[@]:0:$#-1}" "${extra_args[@]}" "${args[@]: -1}")

# start the runtime with the extra options
exec "${args[@]}"
```

3. Cấp quyền thực thi cho script:

```bash
chmod +x importtime_wrapper
```

4. Tạo file .zip cho layer:

```bash
cd ..
zip -r ../python-wrapper-layer.zip .
```

5. Xác nhận file .zip có cấu trúc thư mục sau:

```
python-wrapper-layer.zip
└ bin
    └ importtime_wrapper
```

6. [Tạo một layer](03-16-03-creating-deleting-layers.md) bằng package .zip.

7. Tạo một Event Function bằng Lambda console.

   1. Mở [Lambda console](https://console.aws.amazon.com/lambda).
   2. Chọn **Create Event Function**.
   3. Nhập **Function name**.
   4. Ở **Runtime**, chọn Python runtime **Latest supported**.
   5. Chọn **Create Event Function**.

8. Thêm layer vào function.

   1. Chọn function của bạn, rồi chọn tab **Code** nếu nó chưa được chọn.
   2. Cuộn xuống phần **Layers**, rồi chọn **Add a layer**.
   3. Ở **Layer source**, chọn **Custom layers**, rồi chọn layer của bạn từ danh sách thả xuống **Custom layers**.
   4. Ở **Version**, chọn **1**.
   5. Chọn **Add**.

9. Thêm environment variable cho wrapper.

   1. Chọn tab **Configuration**, rồi chọn **Environment variables**.
   2. Trong **Environment variables**, chọn **Edit**.
   3. Chọn **Add environment variable**.
   4. Ở **Key**, nhập `AWS_LAMBDA_EXEC_WRAPPER`.
   5. Ở **Value**, nhập `/opt/bin/importtime_wrapper` (`/opt/` + cấu trúc thư mục của layer .zip).
   6. Chọn **Save**.

10. Test wrapper script.

    1. Chọn tab **Test**.
    2. Trong **Test event**, chọn **Test**. Bạn không cần tạo test event, event mặc định là đủ.
    3. Cuộn xuống **Log output**. Vì wrapper script đã khởi động Python interpreter với tùy chọn `-X importtime`, log cho thấy thời gian cần cho mỗi lần import. Ví dụ:

```
532 |           collections
import time:        63 |         63 |           _functools
import time:      1053 |       3646 |         functools
import time:      2163 |       7499 |       enum
import time:       100 |        100 |         _sre
import time:       446 |        446 |           re._constants
import time:       691 |       1136 |         re._parser
import time:       378 |        378 |         re._casefix
import time:       670 |       2283 |       re._compiler
import time:       416 |        416 |       copyreg
```

**💡 Giải thích thêm**

Docs chỉ có ví dụ Python cho mục này, nhưng cơ chế không phụ thuộc ngôn ngữ: script nhận đủ tham số gốc trong `"$@"`, sửa chúng, rồi gọi `exec` để khởi động runtime. Riêng phần `-X importtime` là tùy chọn của Python, không dùng được cho Java.
