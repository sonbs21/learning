# Retries for Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Retries for Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-execution-sdk-retries.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Retry step](#1-retry-step)
   - [1.1. Hành vi retry step](#11-hành-vi-retry-step)
   - [1.2. Cấu hình chiến lược retry step](#12-cấu-hình-chiến-lược-retry-step)
2. [Exception ngoài step](#2-exception-ngoài-step)
3. [Retry invocation](#3-retry-invocation)
4. [Backend retry](#4-backend-retry)
   - [4.1. Các tình huống backend retry](#41-các-tình-huống-backend-retry)
5. [Best practice về retry](#5-best-practice-về-retry)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Durable functions cung cấp khả năng retry tự động giúp ứng dụng của bạn chống chịu được các lỗi tạm thời. SDK xử lý retry ở hai mức: retry step cho các lỗi business logic và backend retry cho các lỗi hạ tầng.

## 1. Retry step

**📘 Theo docs AWS**

Khi một exception không được bắt xảy ra bên trong một step, SDK tự động retry step đó dựa trên chiến lược retry đã cấu hình. Các lần retry step là thao tác được checkpoint, cho phép SDK tạm ngưng execution và tiếp tục sau mà không mất tiến độ.

### 1.1. Hành vi retry step

**📘 Theo docs AWS**

Bảng sau mô tả cách SDK xử lý exception bên trong step:

| Tình huống | Điều gì xảy ra | Ảnh hưởng tới việc tính phí |
| --- | --- | --- |
| Exception trong step khi còn lượt retry | SDK tạo một checkpoint cho lần retry và tạm ngưng function. Ở invocation kế tiếp, step retry với độ trễ backoff đã cấu hình. | 1 thao tác + kích thước payload lỗi |
| Exception trong step khi không còn lượt retry | Step thất bại và ném một exception. Nếu code handler của bạn không bắt exception này, toàn bộ execution thất bại. | 1 thao tác + kích thước payload lỗi |

Khi một step cần retry, SDK checkpoint trạng thái retry và kết thúc Lambda invocation nếu không có công việc nào khác đang chạy. Việc này cho phép SDK hiện thực độ trễ backoff mà không tiêu tốn tài nguyên compute. Function tự động tiếp tục sau khoảng backoff.

### 1.2. Cấu hình chiến lược retry step

**📘 Theo docs AWS**

Cấu hình chiến lược retry để kiểm soát cách step xử lý lỗi. Bạn có thể chỉ định số lần thử tối đa, khoảng backoff và điều kiện để retry. Để xem tài liệu tham khảo đầy đủ về các helper chiến lược retry, preset và chiến lược tùy chỉnh, xem [Retries](https://docs.aws.amazon.com/durable-execution/sdk-reference/error-handling/retries/) trong tài liệu Durable Execution SDK.

**💡 Giải thích thêm**

Ví dụ Java: thử tối đa 5 lần với exponential backoff, và không retry lỗi vĩnh viễn (đã chạy thử bằng bộ test local của SDK Java 3.1.1):

```java
package example;

import java.time.Duration;
import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableHandler;
import software.amazon.lambda.durable.config.StepConfig;
import software.amazon.lambda.durable.retry.JitterStrategy;
import software.amazon.lambda.durable.retry.RetryDecision;
import software.amazon.lambda.durable.retry.RetryStrategies;
import software.amazon.lambda.durable.retry.RetryStrategy;

public class RetryExample extends DurableHandler<String, String> {

    // 5 attempts, first delay 2 seconds, maximum delay 1 minute, doubling each time
    private static final RetryStrategy BACKOFF = RetryStrategies.exponentialBackoff(
            5, Duration.ofSeconds(2), Duration.ofMinutes(1), 2.0, JitterStrategy.FULL);

    // Retry transient errors only
    private static final RetryStrategy TRANSIENT_ONLY = (error, attempt) ->
            error instanceof IllegalArgumentException
                    ? RetryDecision.fail()
                    : BACKOFF.makeRetryDecision(error, attempt);

    @Override
    public String handleRequest(String input, DurableContext context) {
        return context.step("call-payment-api", String.class,
                stepContext -> callPaymentApi(input),
                StepConfig.builder().retryStrategy(TRANSIENT_ONLY).build());
    }

    private String callPaymentApi(String input) {
        // Call the external API here
        return "ok";
    }
}
```

## 2. Exception ngoài step

**📘 Theo docs AWS**

Khi một exception không được bắt xảy ra trong code handler nhưng nằm ngoài mọi step, SDK đánh dấu execution là thất bại. Điều này đảm bảo các lỗi trong logic ứng dụng của bạn được ghi nhận và báo cáo đúng.

| Tình huống | Điều gì xảy ra | Ảnh hưởng tới việc tính phí |
| --- | --- | --- |
| Exception trong code handler ngoài mọi step | SDK đánh dấu execution là FAILED và trả về lỗi. Exception không được retry tự động. | Kích thước payload lỗi |

Để bật retry tự động cho code dễ lỗi, hãy bọc nó trong một step có chiến lược retry. Step cung cấp retry tự động với backoff cấu hình được, còn code ngoài step thất bại ngay lập tức.

## 3. Retry invocation

**📘 Theo docs AWS**

Retry ở mức invocation được xử lý khác nhau tùy cách Lambda durable function được invoke. Bảng sau mô tả các kiểu invocation có thể ảnh hưởng thế nào tới retry ở mức invocation.

| Kiểu invocation | Điều gì xảy ra |
| --- | --- |
| Invocation đồng bộ | Lambda không tự động retry invocation khi có lỗi trong lúc thực thi durable function. Việc retry khi invocation thất bại phụ thuộc vào nguồn của invocation đồng bộ. Ví dụ, khi dùng AWS SDK, InternalFailure và ThrottlingException mặc định được retry tự động. |
| Invocation bất đồng bộ | Nếu một durable function execution thất bại (ví dụ, chuyển sang trạng thái FAILED, STOPPED hoặc TIMED_OUT), Lambda không retry execution đó. Điều này khác với các function không có durable execution, khi Lambda retry function lúc invocation bất đồng bộ thất bại. Cài đặt MaximumRetryAttempts cho invocation bất đồng bộ không áp dụng cho durable execution. Nếu bạn cấu hình dead-letter queue (DLQ) cho function, Lambda gửi event kích hoạt tới DLQ. |
| ESM (Event Source Mapping) | Lambda mặc định retry toàn bộ batch cho tới khi thành công. Với các nguồn dạng stream (DynamoDB và Kinesis), bạn có thể cấu hình số lần tối đa Lambda retry khi function trả về lỗi. Xem [event source mappings batching](03-08-03-00-invocation-eventsourcemapping.md). Với Amazon SQS ESM, bạn có thể cấu hình số lần retry tối đa thông qua một DLQ trên Amazon SQS queue gốc. Xem [configure Amazon SQS ESM](03-11-17-01-services-sqs-configure.md). Best practice là cân nhắc một DLQ ở mức function, khi đó Lambda gửi event kích hoạt bị lỗi tới DLQ. Xem [function DLQ](03-08-02-03-invocation-async-retain-records.md). |
| Trigger trực tiếp | Điều này phụ thuộc vào "Trigger". Ví dụ, Lambda xử lý bất đồng bộ các function được kích hoạt bởi Amazon S3 event notification. Xem [Process Amazon SQS event notifications with Lambda](03-11-17-00-with-sqs.md). Lambda xử lý bất đồng bộ các function được kích hoạt bởi Amazon SNS event notification. Xem [Invoking Lambda functions with Amazon SNS notifications](03-11-20-00-with-sns.md). Hành vi retry của invocation bất đồng bộ nằm ở dòng "Invocation bất đồng bộ" phía trên. Nếu Amazon SNS không kết nối được tới Lambda hoặc message bị từ chối, Amazon SNS retry với khoảng cách tăng dần trong vài giờ. Để biết chi tiết, xem [Reliability](https://aws.amazon.com/sns/faqs/#Reliability) trong Amazon SNS FAQs. API Gateway invoke Lambda đồng bộ và trả lại nguyên response lỗi cho bên yêu cầu. Xem [invocation retries](03-08-07-invocation-retries.md). Hành vi retry của invocation đồng bộ nằm ở dòng "Invocation đồng bộ" phía trên. Xem [each direct trigger](03-08-03-00-invocation-eventsourcemapping.md) để biết thêm chi tiết. |

**💡 Giải thích thêm**

- Ở dòng "Trigger trực tiếp", câu nói về Amazon **S3** lại dẫn tới trang của Amazon **SQS**; đây là link nhầm của trang gốc. Trang đúng là [Process Amazon S3 event notifications with Lambda](03-11-15-00-with-s3.md).
- Điểm dễ quên nhất: với invocation bất đồng bộ, function thường được Lambda retry, còn durable execution thất bại thì **không**. Muốn giữ lại event thì phải có DLQ.

## 4. Backend retry

**📘 Theo docs AWS**

Backend retry xảy ra khi Lambda gặp lỗi hạ tầng, lỗi runtime, hoặc khi SDK không thể liên lạc với durable execution service. Lambda tự động retry các lỗi này để giúp durable functions của bạn phục hồi sau các vấn đề hạ tầng tạm thời.

### 4.1. Các tình huống backend retry

**📘 Theo docs AWS**

Lambda tự động retry function của bạn khi gặp các tình huống sau:

- **Lỗi nội bộ của service** - Khi Lambda hoặc durable execution service trả về lỗi 5xx, cho thấy một vấn đề tạm thời của service.
- **Throttling** - Khi function của bạn bị throttle do giới hạn concurrency hoặc quota của service.
- **Timeout** - Khi SDK không kết nối được tới durable execution service trong khoảng timeout.
- **Lỗi khởi tạo sandbox** - Khi Lambda không khởi tạo được execution environment.
- **Lỗi runtime** - Khi Lambda runtime gặp lỗi ngoài code function của bạn, như lỗi hết bộ nhớ hoặc tiến trình bị crash.
- **Lỗi checkpoint token không hợp lệ** - Khi checkpoint token không còn hợp lệ, thường do thay đổi trạng thái phía service.

Bảng sau mô tả cách SDK xử lý các tình huống này:

| Tình huống | Điều gì xảy ra | Ảnh hưởng tới việc tính phí |
| --- | --- | --- |
| Lỗi runtime ngoài durable handler (OOM, timeout, crash) | Lambda tự động retry invocation. SDK replay từ checkpoint cuối cùng, bỏ qua các step đã hoàn thành. | Kích thước payload lỗi + 1 thao tác mỗi lần retry |
| Lỗi service (5xx) hoặc timeout khi gọi API CheckpointDurableExecution / GetDurableExecutionState | Lambda tự động retry invocation. SDK replay từ checkpoint cuối cùng. | Kích thước payload lỗi + 1 thao tác mỗi lần retry |
| Throttling (429) hoặc checkpoint token không hợp lệ khi gọi API CheckpointDurableExecution / GetDurableExecutionState | Lambda tự động retry invocation với exponential backoff. SDK replay từ checkpoint cuối cùng. | Kích thước payload lỗi + 1 thao tác mỗi lần retry |
| Lỗi client (4xx, trừ 429 và token không hợp lệ) khi gọi API CheckpointDurableExecution / GetDurableExecutionState | SDK đánh dấu execution là FAILED. Không có retry tự động vì lỗi này cho thấy một vấn đề vĩnh viễn. | Kích thước payload lỗi |

Backend retry dùng exponential backoff và tiếp tục cho tới khi function thành công hoặc hết execution timeout. Trong lúc replay, SDK bỏ qua các checkpoint đã hoàn thành và tiếp tục thực thi từ thao tác thành công cuối cùng, đảm bảo function của bạn không thực thi lại phần việc đã xong.

## 5. Best practice về retry

**📘 Theo docs AWS**

Làm theo các best practice sau khi cấu hình chiến lược retry:

- **Cấu hình chiến lược retry tường minh** - Đừng dựa vào hành vi retry mặc định ở production. Hãy cấu hình chiến lược retry tường minh với số lần thử tối đa và khoảng backoff phù hợp cho use case của bạn.
- **Dùng retry có điều kiện** - Hiện thực logic `shouldRetry` để chỉ retry các lỗi tạm thời (rate limit, timeout) và thất bại nhanh với các lỗi vĩnh viễn (dữ liệu không hợp lệ, không tìm thấy).
- **Đặt số lần thử tối đa phù hợp** - Cân bằng giữa khả năng chống chịu và thời gian thực thi. Quá nhiều lần retry có thể làm chậm việc phát hiện lỗi, còn quá ít có thể gây ra các thất bại không cần thiết.
- **Dùng exponential backoff** - Exponential backoff giảm tải cho các service downstream và tăng khả năng phục hồi sau lỗi tạm thời.
- **Bọc code dễ lỗi trong step** - Code ngoài step không thể được retry tự động. Hãy bọc các lời gọi API bên ngoài, truy vấn database và các thao tác dễ lỗi khác trong step có chiến lược retry.
- **Giám sát metric retry** - Theo dõi các thao tác retry step và các execution thất bại trong Amazon CloudWatch để nhận ra quy luật và tối ưu chiến lược retry.
