# Basic concepts

> Nguồn: **AWS Lambda Developer Guide — Basic concepts**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-basic-concepts.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** tab Python ở mục 2. Trang gốc không có tab Java nên giữ TypeScript; khối 💡 ngay sau đó có bản Java tương đương (đã biên dịch và chạy với SDK Java 3.1.1).

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Durable execution](#1-durable-execution)
2. [DurableContext](#2-durablecontext)
3. [Cấu hình durable function](#3-cấu-hình-durable-function)
   - [3.1. Execution timeout](#31-execution-timeout)
   - [3.2. Retention period](#32-retention-period)
4. [Xem thêm](#4-xem-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Durable Execution SDK là nền tảng để xây dựng durable functions, cung cấp các primitive bạn cần để checkpoint tiến độ, xử lý retry và quản lý luồng thực thi. SDK có sẵn cho JavaScript, TypeScript, Python, Java, Go, Rust và C# (.NET). Để xem tài liệu SDK đầy đủ gồm tham khảo API, tutorial khởi đầu nhanh và hướng dẫn riêng cho từng ngôn ngữ, xem [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/).

## 1. Durable execution

**📘 Theo docs AWS**

Một **durable execution** đại diện cho toàn bộ vòng đời của một Lambda durable function, dùng cơ chế checkpoint và replay để theo dõi tiến độ của business logic, tạm ngưng execution và phục hồi sau lỗi. Khi function tiếp tục sau khi tạm ngưng hoặc bị gián đoạn, các checkpoint đã hoàn thành trước đó được replay và function tiếp tục thực thi.

Vòng đời này có thể gồm nhiều invocation của một Lambda function để hoàn tất execution, nhất là sau các lần tạm ngưng hoặc phục hồi sau lỗi. Cách làm này cho phép function của bạn chạy trong thời gian dài (tới một năm) mà vẫn giữ tiến độ đáng tin cậy bất chấp các gián đoạn.

**Replay hoạt động như thế nào**

Lambda giữ một log liên tục của mọi durable operation (step, wait và các thao tác khác) trong khi function của bạn thực thi. Khi function cần chờ hoặc gặp gián đoạn, Lambda lưu checkpoint log này và dừng execution. Khi tới lúc tiếp tục, Lambda invoke lại function từ đầu và replay checkpoint log, thay các thao tác đã hoàn thành bằng giá trị đã lưu. Nghĩa là code của bạn chạy lại, nhưng các step đã hoàn thành trước đó không thực thi lại. Kết quả đã lưu của chúng được dùng thay thế.

Cơ chế replay này là nền tảng để hiểu durable functions. Code của bạn phải tất định (deterministic) trong lúc replay, nghĩa là cho ra cùng kết quả với cùng đầu vào. Hãy tránh các thao tác có side effect (như sinh số ngẫu nhiên hoặc lấy thời gian hiện tại) bên ngoài step, vì chúng có thể cho giá trị khác nhau trong lúc replay và gây ra hành vi không tất định.

**💡 Giải thích thêm**

| Code | Đặt ngoài step | Đặt trong step |
| --- | --- | --- |
| Sinh số ngẫu nhiên, lấy giờ hiện tại | Mỗi lần replay ra một giá trị khác | Chỉ chạy một lần, replay dùng lại giá trị đã lưu |
| Tính toán thuần từ đầu vào | Được, luôn ra cùng kết quả | Được, nhưng không bắt buộc |

## 2. DurableContext

**📘 Theo docs AWS**

**DurableContext** là đối tượng context mà durable function của bạn nhận được. Nó cung cấp các method cho durable operation như step và wait, để tạo checkpoint và quản lý luồng thực thi.

Durable function của bạn nhận một `DurableContext` thay cho Lambda context mặc định:

**TypeScript**

```typescript
import {
  DurableContext,
  withDurableExecution,
} from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const result = await context.step(async () => {
      return "step completed";
    });
    return result;
  },
);
```

Thông qua `DurableContext`, function của bạn có thể dùng các durable operation để checkpoint tiến độ và phối hợp công việc:

- **Step** chạy business logic với retry dựng sẵn và checkpoint tự động. Mỗi step lưu lại kết quả của nó, nên function của bạn tiếp tục từ step hoàn thành cuối cùng sau khi bị gián đoạn.
- **Wait** là những lần tạm dừng có chủ đích, trong đó function ngừng chạy và ngừng tính phí cho tới khi đến lúc tiếp tục. Dùng chúng cho các khoảng thời gian, callback từ bên ngoài, hoặc polling một điều kiện.
- **Invoke** gọi các Lambda function khác, kể cả durable function, và checkpoint kết quả. Không hỗ trợ invocation chéo account.

Để xem tài liệu tham khảo đầy đủ theo ngôn ngữ của mọi durable operation, xem [SDK Reference](https://docs.aws.amazon.com/durable-execution/sdk-reference/) trong AWS Durable Execution SDK Developer Guide.

**💡 Giải thích thêm**

Với Java, class handler kế thừa `DurableHandler<I, O>` thay vì được bọc bằng `withDurableExecution`:

```java
package example;

import java.util.Map;
import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableHandler;

public class MyDurableHandler extends DurableHandler<Map<String, String>, String> {

    @Override
    public String handleRequest(Map<String, String> event, DurableContext context) {
        // tên step, kiểu kết quả, việc cần làm
        return context.step("my-step", String.class, stepContext -> {
            stepContext.getLogger().info("Processing");
            return "processed " + event.get("data");
        });
    }
}
```

Khác với bản TypeScript: phải truyền kiểu kết quả (`String.class`) để SDK đọc lại giá trị từ checkpoint, và không có `await`.

## 3. Cấu hình durable function

**📘 Theo docs AWS**

Durable functions thêm các cài đặt cấu hình kiểm soát hành vi thực thi và việc lưu giữ dữ liệu. Các cài đặt này bổ sung cho cấu hình hiện có của function, như bộ nhớ và function timeout. Chúng áp dụng cho toàn bộ durable execution chứ không phải cho từng invocation.

Đối tượng **DurableConfig** định nghĩa cấu hình cho durable functions:

```json
{
  "ExecutionTimeout": Integer,
  "RetentionPeriodInDays": Integer
}
```

### 3.1. Execution timeout

**📘 Theo docs AWS**

**Execution timeout** kiểm soát một durable execution có thể chạy bao lâu từ lúc bắt đầu tới khi hoàn thành. Nó khác với Lambda function timeout, thứ kiểm soát một invocation đơn lẻ của function có thể chạy bao lâu.

Một durable execution có thể trải qua nhiều Lambda function invocation khi nó đi qua các checkpoint, wait và replay. Execution timeout áp dụng cho tổng thời gian trôi qua của durable execution, không phải cho từng function invocation.

**Hiểu sự khác nhau**

Function timeout giới hạn từng invocation riêng lẻ của function. Giá trị này có thể tới 30 phút với event function. Với event function chạy trên Lambda Managed Instances và được invoke bất đồng bộ hoặc qua event source mapping, nó có thể kéo dài tới 90 phút. Durable execution timeout (tối đa 1 năm) giới hạn tổng thời gian từ lúc execution bắt đầu tới khi nó hoàn thành, thất bại hoặc timeout. Trong khoảng này, function của bạn có thể được invoke nhiều lần khi xử lý các step, wait và phục hồi sau lỗi.

Ví dụ, nếu bạn đặt durable execution timeout là 24 giờ và Lambda function timeout là 5 phút:

- Mỗi function invocation phải hoàn thành trong 5 phút
- Toàn bộ durable execution có thể chạy tới 24 giờ
- Function của bạn có thể được invoke nhiều lần trong 24 giờ đó
- Các thao tác wait không tính vào Lambda function timeout nhưng có tính vào execution timeout

Nếu bạn pause một execution, bạn có thể chọn execution timeout có tiếp tục chạy trong lúc execution bị pause hay không. Để biết thêm về execution timeout của các execution bị pause, xem [Execution timeout while paused](03-12-10-02-durable-pause-resume.md).

Bạn có thể cấu hình execution timeout khi tạo durable function bằng Lambda console, AWS CLI hoặc AWS SAM. Trong Lambda console, chọn function của bạn, rồi Configuration, Durable execution. Đặt giá trị Execution timeout tính bằng giây (mặc định: 86400 giây / 24 giờ, tối thiểu: 1 giây, tối đa: 31622400 giây / 366 ngày).

> **Lưu ý**
>
> Execution timeout và function timeout là hai cài đặt khác nhau. Function timeout giới hạn từng invocation. Giá trị này có thể tới 30 phút với event function. Với event function chạy trên Lambda Managed Instances và được invoke bất đồng bộ hoặc qua event source mapping, nó có thể kéo dài tới 90 phút. Execution timeout giới hạn tổng thời gian của durable execution qua tất cả các invocation của nó (tối đa 1 năm).

**💡 Giải thích thêm**

| | Function timeout | Execution timeout |
| --- | --- | --- |
| Giới hạn cái gì | Một invocation | Toàn bộ durable execution |
| Tối đa | 30 phút (90 phút trên Lambda Managed Instances, với bất đồng bộ và event source mapping) | 366 ngày |
| Thời gian wait có tính không | Không | Có |

Giá trị mặc định 86400 giây là của **console**. Theo trang [Configure Lambda durable functions](03-12-03-durable-configuration.md), khi tự truyền `DurableConfig` (CLI, CloudFormation...) thì `ExecutionTimeout` là bắt buộc.

### 3.2. Retention period

**📘 Theo docs AWS**

**Retention period** kiểm soát Lambda giữ lịch sử execution và dữ liệu checkpoint bao lâu sau khi một durable execution hoàn thành. Dữ liệu này gồm kết quả của step, trạng thái execution và toàn bộ checkpoint log.

Sau khi hết retention period, Lambda xóa lịch sử execution và dữ liệu checkpoint. Bạn không thể lấy chi tiết execution hoặc replay execution được nữa. Retention period bắt đầu khi execution đạt trạng thái kết thúc (SUCCEEDED, FAILED, STOPPED hoặc TIMED_OUT).

Để gỡ dữ liệu của một execution trước khi hết retention period, hãy xóa execution đó. Để biết thêm thông tin, xem [Deleting durable executions](03-12-10-03-durable-delete.md).

Bạn có thể cấu hình retention period khi tạo durable function bằng Lambda console, AWS CLI hoặc AWS SAM. Trong Lambda console, chọn function của bạn, rồi Configuration, Durable execution. Đặt giá trị Retention period tính bằng ngày (mặc định: 14 ngày, tối thiểu: 1 ngày, tối đa: 90 ngày).

Hãy chọn retention period dựa trên yêu cầu tuân thủ, nhu cầu debug và cân nhắc chi phí. Retention period dài hơn cho bạn nhiều thời gian hơn để debug và kiểm toán nhưng làm tăng chi phí lưu trữ.

## 4. Xem thêm

**📘 Theo docs AWS**

- [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/) – Tài liệu tham khảo SDK đầy đủ, tutorial khởi đầu nhanh, framework test và hướng dẫn riêng cho từng ngôn ngữ.
- [Durable functions or Step Functions](03-12-04-durable-step-functions.md) – So sánh durable functions với Step Functions để hiểu khi nào mỗi cách hiệu quả nhất.
