# Understanding the Lambda Managed Instances execution environment

> Nguồn: **AWS Lambda Developer Guide — Understanding the Lambda Managed Instances execution environment**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-execution-environment.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách Lambda khởi động một execution environment](#1-cách-lambda-khởi-động-một-execution-environment)
2. [Vòng đời execution environment](#2-vòng-đời-execution-environment)
   - [2.1. Giai đoạn Init](#21-giai-đoạn-init)
   - [2.2. Giai đoạn Invoke](#22-giai-đoạn-invoke)
3. [Xử lý lỗi và phục hồi](#3-xử-lý-lỗi-và-phục-hồi)
   - [3.1. Invoke timeout](#31-invoke-timeout)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda Managed Instances cung cấp một mô hình deploy khác, chạy code function của bạn trên các Amazon EC2 instance thuộc sở hữu của khách hàng trong khi Lambda quản lý các khía cạnh vận hành. Execution environment của Managed Instances có một số khác biệt quan trọng so với function Lambda (default), đặc biệt ở cách nó xử lý các invocation đồng thời và quản lý vòng đời container.

**Lưu ý:** Để biết về execution environment của Lambda (default), xem [Understanding the Lambda execution environment lifecycle](03-01-01-02-lambda-runtime-environment.md).

## 1. Cách Lambda khởi động một execution environment

**📘 Theo docs AWS**

Khi bạn publish một phiên bản function, hoặc khi Lambda scale out function của bạn, Lambda thực hiện các bước sau trước khi một execution environment mới có thể xử lý invocation:

- **Cấp phát instance** – Khi bạn publish một phiên bản function, hoặc khi Lambda khởi chạy một instance mới để đáp ứng nhu cầu scaling, Lambda khởi chạy một instance từ capacity provider của bạn và chuẩn bị nó. Khi Lambda scale out lên một instance đang chạy còn chỗ cho execution environment, bước này được bỏ qua.
- **Tải code** – Với function được deploy dưới dạng container image, Lambda tải các layer của image từ Amazon ECR về instance và giải nén chúng vào storage cục bộ. Với function được deploy dưới dạng file .zip, Lambda tải deployment package. Với các container image lớn, bước này có thể mất nhiều thời gian hơn các bước khác. Việc giải nén tốn nhiều CPU và, tùy thành phần của image, có thể mất lâu hơn việc tải.
- **Khởi tạo** – Lambda khởi động runtime và chạy code khởi tạo của bạn. Giai đoạn Init mô tả ở mục sau bắt đầu tại đây.

Việc tải image lâu hoặc khởi tạo lâu làm trễ thời điểm phiên bản đạt trạng thái `Active` và làm chậm việc scale-out. Để rút ngắn chúng, hãy để các artifact lớn ngoài image và nạp chúng trong code khởi tạo, và lazy-load image bằng Seekable OCI (SOCI). Để biết thêm thông tin, xem [Lazy-load container images with SOCI](03-15-02-07-lambda-managed-instances-seekable-oci.md). Với các function tăng tốc GPU, xem [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md).

## 2. Vòng đời execution environment

**📘 Theo docs AWS**

Vòng đời execution environment của function Lambda Managed Instances khác Lambda (default) ở một số điểm chính:

### 2.1. Giai đoạn Init

**📘 Theo docs AWS**

Trong giai đoạn Init, Lambda thực hiện các bước sau:

- Khởi tạo và đăng ký mọi extension
- Khởi động entrypoint của runtime. Runtime tạo ra số runtime worker đã cấu hình (cách hiện thực tùy runtime)
- Chạy code khởi tạo của function (code ngoài handler)
- Chờ ít nhất một runtime worker báo sẵn sàng bằng cách gọi `/runtime/invocation/next`

Giai đoạn Init được coi là hoàn tất khi các extension đã khởi tạo xong và ít nhất một runtime worker đã gọi `/runtime/invocation/next`. Khi đó function sẵn sàng xử lý invocation.

> **Lưu ý**
>
> Với các function Lambda Managed Instances, việc khởi tạo có thể mất tới 15 phút. Timeout là giá trị lớn hơn giữa 130 giây và function timeout đã cấu hình (tối đa 900 giây, kể cả khi function timeout dài hơn).

### 2.2. Giai đoạn Invoke

**📘 Theo docs AWS**

Giai đoạn Invoke của function Lambda Managed Instances có một số đặc điểm riêng:

**Hoạt động liên tục.** Khác với Lambda (default), execution environment luôn hoạt động, xử lý invocation khi chúng đến mà không bị đóng băng giữa các invocation.

**Xử lý song song.** Nhiều invocation có thể thực thi đồng thời trong cùng một execution environment, mỗi invocation do một runtime worker khác nhau xử lý.

**Timeout độc lập.** Timeout đã cấu hình của function áp dụng cho từng invocation riêng. Khi một invocation timeout, Lambda đánh dấu invocation cụ thể đó là thất bại nhưng không ngắt các invocation khác đang chạy và không terminate execution environment.

**Xử lý backpressure.** Nếu mọi runtime worker đều đang bận xử lý invocation, các request invocation mới bị từ chối cho tới khi có một worker rảnh.

**💡 Giải thích thêm**

| | Lambda (default) | Managed Instances |
| --- | --- | --- |
| Giữa hai invocation | Environment bị đóng băng | Vẫn chạy, thread nền vẫn hoạt động |
| Số invocation cùng lúc | 1 | Nhiều |
| Một invocation timeout | Environment bị reset | Chỉ invocation đó bị báo lỗi, code vẫn chạy tiếp |

## 3. Xử lý lỗi và phục hồi

**📘 Theo docs AWS**

Việc xử lý lỗi trong execution environment của function Lambda Managed Instances khác Lambda (default):

**Runtime worker thất bại.** Nếu một tiến trình runtime worker bị crash, execution environment tiếp tục hoạt động với các worker khỏe mạnh còn lại.

**Extension crash.** Nếu một tiến trình extension bị crash trong lúc khởi tạo hoặc hoạt động, toàn bộ execution environment bị đánh dấu là không khỏe mạnh và bị terminate. Lambda tạo một execution environment mới để thay thế.

**Không reset/sửa chữa.** Khác với Lambda (default), Managed Instances không cố reset và khởi tạo lại execution environment sau lỗi. Thay vào đó, các container không khỏe mạnh bị terminate và thay bằng container mới.

### 3.1. Invoke timeout

**📘 Theo docs AWS**

Khi một invocation bị timeout, Lambda trả về lỗi `Task timed out after <timeout> seconds` với trạng thái function error cho bên gọi. Tuy nhiên, Lambda Managed Instances không cưỡng chế dừng code của bạn; code tiếp tục chạy trong execution environment. Là người phát triển function, bạn chịu trách nhiệm phát hiện và xử lý timeout.

Context object cho biết thời gian còn lại của invocation. Giá trị bằng 0 hoặc âm cho biết invocation đã timeout. Các invocation đồng thời khác trong execution environment tiếp tục xử lý bình thường.

#### Hành vi retry

Khi một invocation timeout:

- **Invocation đồng bộ:** Bên gọi nhận lỗi timeout và chịu trách nhiệm retry.
- **Invocation bất đồng bộ:** Lambda retry dựa trên retry policy của function (mặc định: 2 lần retry). Sau khi hết lượt retry, event được gửi tới dead-letter queue hoặc on-failure destination đã cấu hình, nếu có.
- **Event source mapping:** Hành vi retry phụ thuộc vào cấu hình event source (ví dụ, batch size, bisect on error, số lần retry tối đa). Batch có thể được retry hoặc gửi tới on-failure destination dựa trên các retry policy của bạn.

#### Điều gì xảy ra nếu bạn không xử lý timeout

Nếu code của bạn không kiểm tra thời gian còn lại và dừng thực thi:

- **Invocation đã bị đánh dấu là thất bại.** Lambda đã trả về lỗi timeout cho bên gọi; mọi việc code của bạn hoàn thành sau timeout coi như mất, theo góc nhìn của bên gọi.
- **Tài nguyên vẫn bị chiếm.** Code của bạn tiếp tục chiếm một slot runtime worker, làm giảm concurrency dành cho invocation mới trên instance đó.
- **Hành vi không tất định.** Code của bạn không dừng khi timeout xảy ra; nó tiếp tục chạy ở nền. Điều này có nghĩa là side effect vẫn có thể xảy ra sau khi Lambda đã báo cho bên gọi rằng invocation thất bại.

  Ví dụ, handler của bạn ghi một bản ghi vào DynamoDB, rồi timeout xảy ra và Lambda trả về lỗi timeout cho bên gọi, nhưng code của bạn vẫn đang chạy và tiếp tục gửi một thông báo SNS. Bên gọi retry invocation, việc này ghi lại bản ghi và gửi lại thông báo. Bây giờ bạn có dữ liệu trùng và thông báo trùng, mà không có cách dễ dàng nào để biết cái nào đến từ invocation "thất bại" vẫn còn chạy ở nền.

#### Xử lý timeout trong code

Dùng context object để kiểm tra thời gian còn lại và dừng xử lý trước khi timeout. Cấu hình một khoảng đệm dựa trên thời lượng dự kiến của đơn vị công việc kế tiếp; ví dụ, nếu mỗi phần tử mất khoảng 500 ms để xử lý, hãy đặt khoảng đệm ít nhất 500 ms cộng thêm phần dự phòng.

Để xem ví dụ xử lý timeout theo ngôn ngữ, xem mục request context ở trang của từng runtime:

- [Node.js request context](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html#lambda-managed-instances-nodejs-request-context)
- [Python request context](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html#lambda-managed-instances-python-request-context)
- [Java request context](03-15-05-01-lambda-managed-instances-java-runtime.md)
- [.NET request context](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-dotnet-runtime.html#lambda-managed-instances-dotnet-request-context)

**💡 Giải thích thêm**

Với Java, thời gian còn lại lấy bằng `context.getRemainingTimeInMillis()`. Mẫu dừng trước khi timeout (đã chạy thử trên máy với context giả):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.List;

public class TimeoutAwareHandler implements RequestHandler<List<String>, Integer> {

    // Longer than the time one item takes, plus margin
    private static final int BUFFER_MILLIS = 1_000;

    @Override
    public Integer handleRequest(List<String> items, Context context) {
        int processed = 0;
        for (String item : items) {
            if (context.getRemainingTimeInMillis() < BUFFER_MILLIS) {
                throw new IllegalStateException("Stopped before timeout, processed " + processed);
            }
            process(item);
            processed++;
        }
        return processed;
    }

    private void process(String item) {
        // One unit of work
    }
}
```

Bên gọi có thể retry từ đầu, nên việc xử lý từng phần tử vẫn cần idempotent.
