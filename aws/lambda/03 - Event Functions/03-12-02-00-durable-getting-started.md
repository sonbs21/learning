# Creating Lambda durable functions

> Nguồn: **AWS Lambda Developer Guide — Creating Lambda durable functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-getting-started.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** tab Python ở mục 1. Tutorial này chạy trong code editor của console, chỉ dùng được với Node.js/Python, nên giữ Node.js; khối 💡 cuối mục 1 có bản Java tương đương.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Lambda durable function bằng console](#1-tạo-lambda-durable-function-bằng-console)
2. [Invoke durable function bằng code editor của console](#2-invoke-durable-function-bằng-code-editor-của-console)
3. [Dọn dẹp](#3-dọn-dẹp)
4. [Tài nguyên bổ sung và bước tiếp theo](#4-tài-nguyên-bổ-sung-và-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Để bắt đầu với Lambda durable functions, hãy dùng Lambda console để tạo một durable function. Chỉ trong vài phút, bạn có thể tạo và deploy một durable function dùng step và wait để minh họa cách thực thi dựa trên checkpoint.

Bạn cũng có thể tạo durable functions bằng [AWS CLI](03-12-02-01-durable-getting-started-cli.md) hoặc [infrastructure as code (IaC)](03-12-02-02-durable-getting-started-iac.md).

Khi làm theo tutorial, bạn sẽ học các khái niệm cơ bản của durable function, như cách dùng đối tượng `DurableContext`, tạo checkpoint bằng step và tạm dừng execution bằng wait. Bạn cũng sẽ học cách replay hoạt động khi function tiếp tục sau một wait.

Để đơn giản, tutorial này hướng dẫn bạn tạo function bằng runtime Python hoặc Node.js. Với các ngôn ngữ thông dịch này, bạn có thể sửa code function trực tiếp trong code editor dựng sẵn của console.

> **Lưu ý**
>
> Durable functions hiện hỗ trợ các runtime Python, Node.js (JavaScript/TypeScript) và Java, cùng với container image (OCI). Để xem danh sách đầy đủ các phiên bản runtime được hỗ trợ và các tùy chọn container image, xem [Supported runtimes for durable functions](03-12-08-01-durable-supported-runtimes.md). Để biết thêm về việc dùng container image với Lambda, xem [Creating Lambda container images](03-07-02-images-create.md) trong Lambda Developer Guide.

> **Mẹo**
>
> Để học cách xây dựng **giải pháp serverless**, xem [Serverless Developer Guide](https://docs.aws.amazon.com/serverless/latest/devguide/).

**Các trang con**

- [Deploy and invoke Lambda durable functions with the AWS CLI](03-12-02-01-durable-getting-started-cli.md)
- [Deploy Lambda durable functions with Infrastructure as Code](03-12-02-02-durable-getting-started-iac.md)

## 1. Tạo Lambda durable function bằng console

**📘 Theo docs AWS**

Trong ví dụ này, durable function của bạn xử lý một đơn hàng qua nhiều step với checkpoint tự động. Function nhận một đối tượng JSON chứa ID đơn hàng, kiểm tra đơn hàng, xử lý thanh toán và xác nhận đơn hàng. Mỗi step được checkpoint tự động, nên nếu function bị gián đoạn, nó tiếp tục từ step hoàn thành cuối cùng.

Function của bạn cũng minh họa một thao tác wait, tạm dừng execution trong một khoảng ngắn để mô phỏng việc chờ xác nhận từ bên ngoài.

**Để tạo một durable function bằng console, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn **Create Event Function**.
3. Chọn **Author from scratch**.
4. Trong khung **Basic information**, ở **Function name**, nhập `myDurableFunction`.
5. Ở **Runtime**, chọn **Node.js 24** hoặc **Python 3.14**.
6. Chọn **Enable durable execution**.

Lambda tạo durable function của bạn với một [execution role](03-23-01-00-lambda-intro-execution-role.md) có sẵn các quyền cho thao tác checkpoint (`lambda:CheckpointDurableExecution` và `lambda:GetDurableExecutionState`).

> **Lưu ý**
>
> Các Lambda runtime đã có sẵn Durable Execution SDK, nên bạn có thể thử durable functions mà không cần đóng gói dependency. Tuy nhiên, chúng tôi khuyến nghị đưa SDK vào deployment package của bạn cho production. Việc này đảm bảo nhất quán phiên bản và tránh các bản cập nhật runtime có thể ảnh hưởng tới function của bạn.

Dùng code editor dựng sẵn của console để thêm code durable function.

**Node.js**

**Để sửa code trong console, làm theo:**

1. Chọn tab **Code**.

   Trong code editor dựng sẵn của console, bạn sẽ thấy code function mà Lambda đã tạo. Nếu không thấy tab **index.mjs** trong code editor, hãy chọn **index.mjs** trong file explorer như trong hình sau.

   ![Hình cho thấy code editor của console và file index.mjs trong file explorer.](https://docs.aws.amazon.com/lambda/latest/dg/images/durable-nodejs.png)

2. Dán đoạn code sau vào tab **index.mjs**, thay cho code mà Lambda đã tạo.

```javascript
import {
  withDurableExecution,
} from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event, context) => {
    const orderId = event.orderId;
    
    // Step 1: Validate order
    const validationResult = await context.step(async (stepContext) => {
      stepContext.logger.info(`Validating order ${orderId}`);
      return { orderId, status: "validated" };
    });
    
    // Step 2: Process payment
    const paymentResult = await context.step(async (stepContext) => {
      stepContext.logger.info(`Processing payment for order ${orderId}`);
      return { orderId, status: "paid", amount: 99.99 };
    });
    
    // Wait for 10 seconds to simulate external confirmation
    await context.wait({ seconds: 10 });
    
    // Step 3: Confirm order
    const confirmationResult = await context.step(async (stepContext) => {
      stepContext.logger.info(`Confirming order ${orderId}`);
      return { orderId, status: "confirmed" };
    });
        
    return {
      orderId: orderId,
      status: "completed",
      steps: [validationResult, paymentResult, confirmationResult]
    };
  }
);
```

3. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**Hiểu code durable function của bạn**

Trước khi sang bước tiếp theo, hãy xem lại code function và hiểu các khái niệm chính của durable function.

- Wrapper `withDurableExecution`:

  Durable function của bạn được bọc bằng `withDurableExecution`. Wrapper này bật durable execution bằng cách cung cấp đối tượng `DurableContext` và quản lý các thao tác checkpoint.
- Đối tượng `DurableContext`:

  Thay cho Lambda context thông thường, function của bạn nhận một `DurableContext`. Đối tượng này cung cấp các method cho durable operation như `step()` và `wait()` để tạo checkpoint.
- Step và checkpoint:

  Mỗi lời gọi `context.step()` tạo một checkpoint trước và sau khi thực thi. Nếu function của bạn bị gián đoạn, nó tiếp tục từ checkpoint hoàn thành cuối cùng. Function không thực thi lại các step đã hoàn thành, mà dùng kết quả đã lưu của chúng.
- Thao tác wait:

  Lời gọi `context.wait()` tạm dừng execution mà không tiêu tốn tài nguyên compute. Khi wait xong, Lambda invoke lại function của bạn và replay checkpoint log, thay các step đã hoàn thành bằng giá trị đã lưu.
- Cơ chế replay:

  Khi function tiếp tục sau một wait hoặc gián đoạn, Lambda chạy code của bạn từ đầu. Tuy nhiên, các step đã hoàn thành không thực thi lại. Lambda replay kết quả của chúng từ checkpoint log. Đây là lý do code của bạn phải tất định.

**💡 Giải thích thêm**

Bản Java tương đương (đã biên dịch và chạy bằng bộ test local của SDK Java 3.1.1: lần chạy đầu dừng ở wait, lần sau trả về `completed`):

```java
package example;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableHandler;

public class OrderProcessor extends DurableHandler<Map<String, String>, Map<String, Object>> {

    @Override
    public Map<String, Object> handleRequest(Map<String, String> event, DurableContext context) {
        String orderId = event.get("orderId");

        // Step 1: Validate order
        String validation = context.step("validate-order", String.class, stepContext -> {
            stepContext.getLogger().info("Validating order {}", orderId);
            return "validated";
        });

        // Step 2: Process payment
        String payment = context.step("process-payment", String.class, stepContext -> {
            stepContext.getLogger().info("Processing payment for order {}", orderId);
            return "paid";
        });

        // Wait for 10 seconds to simulate external confirmation
        context.wait("external-confirmation", Duration.ofSeconds(10));

        // Step 3: Confirm order
        String confirmation = context.step("confirm-order", String.class, stepContext -> {
            stepContext.getLogger().info("Confirming order {}", orderId);
            return "confirmed";
        });

        return Map.of(
                "orderId", orderId,
                "status", "completed",
                "steps", List.of(validation, payment, confirmation));
    }
}
```

Dependency Maven:

```xml
<dependency>
    <groupId>software.amazon.lambda.durable</groupId>
    <artifactId>aws-durable-execution-sdk-java</artifactId>
    <version>3.1.1</version>
</dependency>
```

- Ghi chú "các Lambda runtime đã có sẵn SDK" **không áp dụng cho Java**: theo trang [Supported runtimes for durable functions](03-12-08-01-durable-supported-runtimes.md), với Java bạn phải tự đóng gói SDK vào JAR.
- Với Java, không sửa code trong console được; hãy build JAR rồi tạo function theo [trang AWS CLI](03-12-02-01-durable-getting-started-cli.md) hoặc [trang IaC](03-12-02-02-durable-getting-started-iac.md).

## 2. Invoke durable function bằng code editor của console

**📘 Theo docs AWS**

Khi không chỉ định (hoặc chưa publish) phiên bản nào, console invoke durable function bằng version qualifier `$LATEST`. Tuy nhiên, để code của bạn thực thi tất định, bạn phải luôn dùng một qualified ARN trỏ tới một phiên bản ổn định.

**Để publish một phiên bản của function, làm theo:**

1. Chọn tab **Versions**.
2. Chọn **Publish new version**.
3. Ở **Version description**, nhập **Initial version** (không bắt buộc).
4. Chọn **Publish**.
5. Lambda tạo version 1 của function. Lưu ý rằng function ARN giờ có thêm `:1` ở cuối, cho biết đây là version 1.

Bây giờ hãy tạo một test event để gửi tới function. Event là một tài liệu định dạng JSON chứa ID đơn hàng.

**Để tạo test event, làm theo:**

1. Trong phần **TEST EVENTS** của code editor trên console, chọn **Create test event**.

   ![Nút tạo test event trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/test-event.png)

2. Ở **Event Name**, nhập **myTestEvent**.
3. Trong phần **Event JSON**, thay JSON mặc định bằng nội dung sau:

```json
{
  "orderId": "order-12345"
}
```

4. Chọn **Save**.

**Để test durable function và xem execution**

Trong phần **TEST EVENTS** của code editor trên console, chọn biểu tượng chạy bên cạnh test event của bạn:

![Nút chạy test event trong code editor của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/run-test-event.png)

Durable function của bạn bắt đầu thực thi. Vì nó có một wait 10 giây, invocation đầu tiên hoàn thành nhanh chóng, và function tiếp tục sau khoảng chờ. Bạn có thể xem tiến độ execution trong tab **Durable executions**.

**Để xem execution của durable function, làm theo:**

1. Chọn tab **Durable executions**.
2. Tìm execution của bạn trong danh sách. Execution hiển thị trạng thái hiện tại (Running, Succeeded hoặc Failed).
3. Chọn execution ID để xem chi tiết, gồm:
   - Dòng thời gian của execution, cho biết mỗi step hoàn thành lúc nào
   - Lịch sử checkpoint
   - Các khoảng wait
   - Kết quả của step

Bạn cũng có thể xem log của function trong CloudWatch Logs để thấy output console của từng step.

**Để xem bản ghi các invocation của function trong CloudWatch Logs, làm theo:**

1. Mở trang [Log groups](https://console.aws.amazon.com/cloudwatch/home#logs:) của CloudWatch console.
2. Chọn log group của function (`/aws/lambda/myDurableFunction`).
3. Cuộn xuống và chọn **Log stream** của các function invocation bạn muốn xem.

   ![Danh sách các log stream của một Lambda function.](https://docs.aws.amazon.com/lambda/latest/dg/images/log-stream.png)

   Bạn sẽ thấy các log entry cho từng invocation của function, gồm lần thực thi đầu tiên và lần replay sau wait.

> **Lưu ý**
>
> Khi bạn dùng logger từ `DurableContext` (như `context.logger` hoặc `stepContext.logger`), log cũng xuất hiện trong phần xem durable execution và step trên Lambda console. Các log này có thể mất một lúc mới tải xong.

## 3. Dọn dẹp

**📘 Theo docs AWS**

Khi đã làm xong với durable function ví dụ, hãy xóa nó. Bạn cũng có thể xóa log group chứa log của function, và [execution role](03-23-01-00-lambda-intro-execution-role.md) mà console đã tạo.

**Để xóa Lambda Event Function, làm theo:**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function mà bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Nhập **confirm** vào ô nhập văn bản và chọn **Delete**.

**Để xóa log group, làm theo:**

1. Mở trang [Log groups](https://console.aws.amazon.com/cloudwatch/home#logs:) của CloudWatch console.
2. Chọn log group của function (`/aws/lambda/myDurableFunction`).
3. Chọn **Actions**, **Delete log group(s)**.
4. Trong hộp thoại **Delete log group(s)**, chọn **Delete**.

**Để xóa execution role, làm theo:**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home?#/roles) của AWS Identity and Access Management (IAM) console.
2. Chọn execution role của function (ví dụ, `myDurableFunction-role-31exxmpl`).
3. Chọn **Delete**.
4. Trong hộp thoại **Delete role**, nhập tên role, rồi chọn **Delete**.

## 4. Tài nguyên bổ sung và bước tiếp theo

**📘 Theo docs AWS**

Giờ bạn đã tạo và test một durable function đơn giản bằng console, hãy làm các bước tiếp theo sau:

- Tìm hiểu các use case phổ biến của durable functions, gồm giao dịch phân tán, xử lý đơn hàng và workflow có con người duyệt. Xem [Examples](03-12-05-durable-examples.md).
- Hiểu cách giám sát các execution của durable function bằng CloudWatch metric và lịch sử execution. Xem [Monitoring and debugging](03-12-12-durable-monitoring.md).
- Tìm hiểu cách invoke durable functions đồng bộ và bất đồng bộ, và cách quản lý các execution chạy lâu. Xem [Invoking durable functions](03-12-09-00-durable-invoking.md).
- Làm theo các best practice để viết code tất định, quản lý kích thước checkpoint và tối ưu chi phí. Xem [Best practices](03-12-13-durable-best-practices.md).
- Tìm hiểu cách test durable functions ở local và trên cloud. Xem [Testing durable functions](03-12-11-durable-testing.md).
- So sánh durable functions với Step Functions để hiểu khi nào mỗi cách hiệu quả nhất. Xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).
