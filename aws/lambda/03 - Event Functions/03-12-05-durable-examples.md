# Examples and use cases

> Nguồn: **AWS Lambda Developer Guide — Examples and use cases**
> <https://docs.aws.amazon.com/lambda/latest/dg/durable-examples.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab Python. Trang gốc không có tab Java nên giữ TypeScript; ở các mục 2.1, 3.1, 3.2 và 3.3 khối 💡 có bản Java rút gọn (đã biên dịch và chạy bằng bộ test local của SDK Java 3.1.1).

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Quy trình ngắn, chịu được lỗi](#1-quy-trình-ngắn-chịu-được-lỗi)
   - [1.1. Giao dịch phân tán qua nhiều microservice](#11-giao-dịch-phân-tán-qua-nhiều-microservice)
   - [1.2. Xử lý đơn hàng với nhiều step](#12-xử-lý-đơn-hàng-với-nhiều-step)
2. [Quy trình chạy lâu](#2-quy-trình-chạy-lâu)
   - [2.1. Phê duyệt có con người tham gia](#21-phê-duyệt-có-con-người-tham-gia)
   - [2.2. Data pipeline nhiều giai đoạn](#22-data-pipeline-nhiều-giai-đoạn)
3. [Các pattern nâng cao](#3-các-pattern-nâng-cao)
   - [3.1. Quy trình tiếp nhận người dùng](#31-quy-trình-tiếp-nhận-người-dùng)
   - [3.2. Chained invocation giữa các function](#32-chained-invocation-giữa-các-function)
   - [3.3. Xử lý theo batch với checkpoint](#33-xử-lý-theo-batch-với-checkpoint)
4. [Bước tiếp theo](#4-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda durable functions cho phép bạn xây dựng các ứng dụng nhiều bước, chịu được lỗi bằng các durable operation như step và wait. Với checkpoint tự động và mô hình checkpoint-replay, trong đó execution bắt đầu lại từ đầu sau lỗi nhưng bỏ qua các checkpoint đã hoàn thành, function của bạn có thể phục hồi sau lỗi và tiếp tục thực thi mà không mất tiến độ.

> **Lưu ý**
>
> Để xem tài liệu tham khảo API của SDK, tutorial khởi đầu nhanh, hướng dẫn riêng cho từng ngôn ngữ và các workflow pattern khác, xem [AWS Durable Execution SDK Developer Guide](https://docs.aws.amazon.com/durable-execution/).

## 1. Quy trình ngắn, chịu được lỗi

**📘 Theo docs AWS**

Dùng durable functions để xây dựng các thao tác đáng tin cậy thường hoàn thành trong vài phút. Dù ngắn hơn các workflow chạy lâu, những quy trình này vẫn hưởng lợi từ checkpoint tự động và khả năng chịu lỗi qua các hệ thống phân tán. Durable functions giúp đảm bảo các quy trình nhiều bước của bạn hoàn thành thành công ngay cả khi từng lời gọi service thất bại, mà không cần code xử lý lỗi hay quản lý trạng thái phức tạp.

Các tình huống phổ biến gồm hệ thống đặt phòng khách sạn, nền tảng đặt bàn nhà hàng, yêu cầu chuyến đi chung xe, mua vé sự kiện và nâng cấp gói thuê bao SaaS. Các tình huống này có chung đặc điểm: nhiều lời gọi service phải hoàn thành cùng nhau, cần retry tự động khi có lỗi tạm thời, và yêu cầu giữ trạng thái nhất quán qua các hệ thống phân tán.

### 1.1. Giao dịch phân tán qua nhiều microservice

**📘 Theo docs AWS**

Phối hợp thanh toán, tồn kho và vận chuyển qua nhiều service với rollback tự động khi có lỗi. Mỗi thao tác service được bọc trong một step, đảm bảo giao dịch có thể phục hồi từ bất kỳ điểm nào nếu một service lỗi.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { orderId, amount, items } = event;
    
    // Reserve inventory across multiple warehouses
    const inventory = await context.step("reserve-inventory", async () => {
      return await inventoryService.reserve(items);
    });
    
    // Process payment
    const payment = await context.step("process-payment", async () => {
      return await paymentService.charge(amount);
    });
    
    // Create shipment
    const shipment = await context.step("create-shipment", async () => {
      return await shippingService.createShipment(orderId, inventory);
    });
    
    return { orderId, status: 'completed', shipment };
  }
);
```

Nếu bất kỳ step nào thất bại, function tự động retry từ checkpoint thành công cuối cùng. Việc giữ hàng tồn kho vẫn được duy trì ngay cả khi xử lý thanh toán tạm thời thất bại. Khi function retry, nó bỏ qua step tồn kho đã hoàn thành và đi thẳng tới việc xử lý thanh toán. Điều này loại bỏ việc giữ hàng trùng lặp và đảm bảo trạng thái nhất quán trong toàn hệ thống phân tán của bạn.

**💡 Giải thích thêm**

Lời dẫn có nói "rollback tự động", nhưng code mẫu không có step nào hoàn tác (vd hủy giữ hàng khi thanh toán hỏng hẳn). Mẫu này chỉ minh họa phần retry và bỏ qua step đã xong.

### 1.2. Xử lý đơn hàng với nhiều step

**📘 Theo docs AWS**

Xử lý đơn hàng qua các bước kiểm tra, ủy quyền thanh toán, phân bổ tồn kho và hoàn tất đơn hàng với retry và phục hồi tự động. Mỗi step được checkpoint, đảm bảo đơn hàng tiến triển ngay cả khi từng step thất bại và retry.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { orderId, customerId, items } = event;
    
    // Validate order details
    const validation = await context.step("validate-order", async () => {
      const customer = await customerService.validate(customerId);
      const itemsValid = await inventoryService.validateItems(items);
      return { customer, itemsValid };
    });
    
    if (!validation.itemsValid) {
      return { orderId, status: 'rejected', reason: 'invalid_items' };
    }
    
    // Authorize payment
    const authorization = await context.step("authorize-payment", async () => {
      return await paymentService.authorize(
        validation.customer.paymentMethod,
        calculateTotal(items)
      );
    });
    
    // Allocate inventory
    const allocation = await context.step("allocate-inventory", async () => {
      return await inventoryService.allocate(items);
    });
    
    // Fulfill order
    const fulfillment = await context.step("fulfill-order", async () => {
      return await fulfillmentService.createShipment({
        orderId,
        items: allocation.allocatedItems,
        address: validation.customer.shippingAddress
      });
    });
    
    return {
      orderId,
      status: 'completed',
      trackingNumber: fulfillment.trackingNumber
    };
  }
);
```

Pattern này đảm bảo đơn hàng không bao giờ bị kẹt ở trạng thái trung gian. Nếu kiểm tra thất bại, đơn hàng bị từ chối trước khi ủy quyền thanh toán. Nếu ủy quyền thanh toán thất bại, tồn kho không được phân bổ. Mỗi step dựa trên step trước đó, với retry và phục hồi tự động.

> **Lưu ý**
>
> Phép kiểm tra điều kiện `if (!validation.itemsValid)` nằm ngoài step và thực thi lại trong lúc replay. Điều này an toàn vì nó tất định: nó luôn cho cùng kết quả với cùng một đối tượng validation.

## 2. Quy trình chạy lâu

**📘 Theo docs AWS**

Dùng durable functions cho các quy trình kéo dài nhiều giờ, nhiều ngày hoặc nhiều tuần. Thao tác wait tạm ngưng execution mà không phát sinh phí compute, giúp các quy trình chạy lâu tiết kiệm chi phí. Trong các khoảng wait, function của bạn ngừng chạy và Lambda thu hồi execution environment. Khi tới lúc tiếp tục, Lambda invoke lại function và replay từ checkpoint cuối cùng.

Mô hình thực thi này khiến durable functions lý tưởng cho các quy trình cần tạm dừng trong thời gian dài, dù là chờ quyết định của con người, phản hồi từ hệ thống bên ngoài, khung giờ xử lý theo lịch hay các khoảng trễ theo thời gian. Bạn chỉ trả tiền cho thời gian compute thực tế, không trả cho việc chờ.

Các tình huống phổ biến gồm quy trình phê duyệt tài liệu, xử lý batch theo lịch, quy trình tiếp nhận kéo dài nhiều ngày, quy trình dùng thử thuê bao và hệ thống thông báo trễ. Các tình huống này có chung đặc điểm: khoảng chờ dài tính bằng giờ hoặc ngày, cần giữ trạng thái execution qua các khoảng chờ đó, và yêu cầu nhạy về chi phí khi việc trả tiền cho thời gian compute nhàn rỗi là quá đắt.

### 2.1. Phê duyệt có con người tham gia

**📘 Theo docs AWS**

Tạm dừng execution để duyệt tài liệu, phê duyệt hoặc ra quyết định trong khi vẫn giữ trạng thái execution. Function chờ callback từ bên ngoài mà không tiêu tốn tài nguyên, và tự động tiếp tục khi nhận được phê duyệt.

Pattern này thiết yếu cho các quy trình cần phán đoán của con người hoặc xác nhận từ bên ngoài. Function tạm ngưng tại điểm callback, không phát sinh phí compute trong lúc chờ. Khi ai đó gửi quyết định qua API, Lambda invoke lại function và replay từ checkpoint, tiếp tục với kết quả phê duyệt.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { documentId, reviewers } = event;
    
    // Step 1: Prepare document for review
    const prepared = await context.step("prepare-document", async () => {
      return await documentService.prepare(documentId);
    });
    
    // Step 2: Request approval with callback
    const approval = await context.waitForCallback(
      "approval-callback",
      async (callbackId) => {
        await notificationService.sendApprovalRequest({
          documentId,
          reviewers,
          callbackId,
          expiresIn: 86400
        });
      },
      {
        timeout: { seconds: 86400 }
      }
    );
    
    // Function resumes here when approval is received
    if (approval?.approved) {
      const finalized = await context.step("finalize-document", async () => {
        return await documentService.finalize(documentId, approval.comments);
      });
      
      return {
        status: 'approved',
        documentId,
        finalizedAt: finalized.timestamp
      };
    }
    
    // Handle rejection
    await context.step("archive-rejected", async () => {
      await documentService.archive(documentId, approval?.reason);
    });
    
    return {
      status: 'rejected',
      documentId,
      reason: approval?.reason
    };
  }
);
```

Khi nhận được callback và function tiếp tục, nó replay từ đầu. Step prepare-document trả về ngay kết quả đã checkpoint. Thao tác waitForCallback cũng trả về ngay kết quả phê duyệt đã lưu thay vì chờ lại. Sau đó execution tiếp tục tới các step finalize hoặc archive.

**💡 Giải thích thêm**

Bản Java rút gọn. Khi hết 24 giờ mà chưa có callback, `waitForCallback` ném `CallbackTimeoutException`, nên nhánh hết hạn được bắt bằng `catch`:

```java
package example;

import java.time.Duration;
import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableHandler;
import software.amazon.lambda.durable.config.CallbackConfig;
import software.amazon.lambda.durable.config.WaitForCallbackConfig;
import software.amazon.lambda.durable.exception.CallbackTimeoutException;

public class DocumentApproval extends DurableHandler<DocumentApproval.Request, String> {

    public record Request(String documentId) {}
    public record Approval(boolean approved, String comments) {}

    @Override
    public String handleRequest(Request request, DurableContext context) {
        context.step("prepare-document", String.class, stepContext -> "prepared");

        WaitForCallbackConfig config = WaitForCallbackConfig.builder()
                .callbackConfig(CallbackConfig.builder().timeout(Duration.ofHours(24)).build())
                .build();

        Approval approval;
        try {
            approval = context.waitForCallback("approval-callback", Approval.class,
                    (callbackId, stepContext) -> {
                        // Send callbackId to the reviewers
                        stepContext.getLogger().info("Callback ID: {}", callbackId);
                    }, config);
        } catch (CallbackTimeoutException e) {
            return "expired";
        }

        if (!approval.approved()) {
            context.step("archive-rejected", String.class, stepContext -> "archived");
            return "rejected";
        }
        context.step("finalize-document", String.class, stepContext -> "finalized");
        return "approved";
    }
}
```

### 2.2. Data pipeline nhiều giai đoạn

**📘 Theo docs AWS**

Xử lý các dataset lớn qua các giai đoạn trích xuất, biến đổi và nạp dữ liệu, với checkpoint giữa các giai đoạn. Mỗi giai đoạn có thể mất nhiều giờ để hoàn thành, và checkpoint cho phép pipeline tiếp tục từ bất kỳ giai đoạn nào nếu bị gián đoạn.

Pattern này lý tưởng cho workflow ETL, chuyển đổi dữ liệu hoặc các job xử lý batch, khi bạn cần xử lý dữ liệu theo từng giai đoạn với điểm phục hồi ở giữa. Nếu một giai đoạn thất bại, pipeline tiếp tục từ giai đoạn hoàn thành cuối cùng thay vì bắt đầu lại từ đầu. Bạn cũng có thể dùng thao tác wait để tạm dừng giữa các giai đoạn: tôn trọng rate limit, chờ hệ thống downstream sẵn sàng, hoặc lên lịch xử lý vào giờ thấp điểm.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { datasetId, batchSize } = event;
    
    // Stage 1: Extract data from source
    const extracted = await context.step("extract-data", async () => {
      const records = await sourceDatabase.extractRecords(datasetId);
      return { recordCount: records.length, records };
    });
    
    // Wait 5 minutes to respect source system rate limits
    await context.wait({ seconds: 300 });
    
    // Stage 2: Transform data in batches
    const transformed = await context.step("transform-data", async () => {
      const batches = chunkArray(extracted.records, batchSize);
      const results = [];
      
      for (const batch of batches) {
        const transformed = await transformService.processBatch(batch);
        results.push(transformed);
      }
      
      return { batchCount: batches.length, results };
    });
    
    // Wait until off-peak hours (e.g., 2 AM)
    const now = new Date();
    const targetHour = 2;
    const msUntilTarget = calculateMsUntilHour(now, targetHour);
    await context.wait({ seconds: Math.floor(msUntilTarget / 1000) });
    
    // Stage 3: Load data to destination
    const loaded = await context.step("load-data", async () => {
      let loadedCount = 0;
      
      for (const result of transformed.results) {
        await destinationDatabase.loadBatch(result);
        loadedCount += result.length;
      }
      
      return { loadedCount };
    });
    
    // Stage 4: Verify and finalize
    const verified = await context.step("verify-pipeline", async () => {
      const verification = await destinationDatabase.verifyRecords(datasetId);
      await pipelineService.markComplete(datasetId, verification);
      return verification;
    });
    
    return {
      datasetId,
      recordsProcessed: extracted.recordCount,
      batchesProcessed: transformed.batchCount,
      recordsLoaded: loaded.loadedCount,
      verified: verified.success
    };
  }
);
```

Mỗi giai đoạn được bọc trong một step, tạo checkpoint cho phép pipeline tiếp tục từ bất kỳ giai đoạn nào nếu bị gián đoạn. Khoảng wait 5 phút giữa trích xuất và biến đổi tôn trọng rate limit của hệ thống nguồn mà không tiêu tốn tài nguyên compute, còn khoảng wait tới 2 giờ sáng lên lịch cho thao tác nạp tốn kém vào giờ thấp điểm.

> **Lưu ý**
>
> Lời gọi `new Date()` và hàm `calculateMsUntilHour()` nằm ngoài step và thực thi lại trong lúc replay. Với các thao tác dựa trên thời gian cần nhất quán giữa các lần replay, hãy tính timestamp bên trong một step, hoặc chỉ dùng nó cho thời lượng wait (vốn được checkpoint).

**💡 Giải thích thêm**

- Mỗi "giai đoạn" ở đây là **một** step, nên phải chạy xong trong một invocation. Theo trang [Basic concepts](03-12-01-durable-basic-concepts.md), một invocation bị giới hạn bởi function timeout (tới 30 phút), nên giai đoạn dài nhiều giờ phải chia thành nhiều step nhỏ, như mẫu batch ở mục 3.3.
- Step đầu trả về toàn bộ `records`, nên cả dataset nằm trong checkpoint. Trang [Configure Lambda durable functions](03-12-03-durable-configuration.md) khuyên giữ trạng thái ở mức tối thiểu và để dữ liệu lớn ở nơi lưu trữ bên ngoài.

## 3. Các pattern nâng cao

**📘 Theo docs AWS**

Dùng durable functions để xây dựng các ứng dụng nhiều bước phức tạp, kết hợp nhiều durable operation, thực thi song song, xử lý mảng, logic điều kiện và polling. Các pattern này cho phép bạn xây dựng ứng dụng tinh vi phối hợp nhiều task mà vẫn giữ khả năng chịu lỗi và phục hồi tự động.

Các pattern nâng cao vượt ra ngoài những step tuần tự đơn giản. Bạn có thể chạy các thao tác đồng thời bằng `parallel()`, xử lý mảng bằng `map()`, chờ điều kiện bên ngoài bằng `waitForCondition()`, và kết hợp các primitive này để xây dựng ứng dụng đáng tin cậy. Mỗi durable operation tạo checkpoint riêng, nên ứng dụng của bạn có thể phục hồi từ bất kỳ điểm nào nếu bị gián đoạn.

### 3.1. Quy trình tiếp nhận người dùng

**📘 Theo docs AWS**

Hướng dẫn người dùng qua đăng ký, xác minh email, thiết lập hồ sơ và cấu hình ban đầu, có xử lý retry. Ví dụ này kết hợp các step tuần tự, callback và logic điều kiện để tạo một quy trình tiếp nhận hoàn chỉnh.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { userId, email } = event;
    
    // Step 1: Create user account
    const user = await context.step("create-account", async () => {
      return await userService.createAccount(userId, email);
    });
    
    // Step 2: Send verification email
    await context.step("send-verification", async () => {
      return await emailService.sendVerification(email);
    });
    
    // Step 3: Wait for email verification (up to 48 hours)
    const verified = await context.waitForCallback(
      "email-verification",
      async (callbackId) => {
        await notificationService.sendVerificationLink({
          email,
          callbackId,
          expiresIn: 172800
        });
      },
      {
        timeout: { seconds: 172800 }
      }
    );
    
    if (!verified) {
      await context.step("send-reminder", async () => {
        await emailService.sendReminder(email);
      });
      
      return {
        status: "verification_timeout",
        userId,
        message: "Email verification not completed within 48 hours"
      };
    }
    
    // Step 4: Initialize user profile in parallel
    const setupResults = await context.parallel("profile-setup", [
      async (ctx: DurableContext) => {
        return await ctx.step("create-preferences", async () => {
          return await preferencesService.createDefaults(userId);
        });
      },
      
      async (ctx: DurableContext) => {
        return await ctx.step("setup-notifications", async () => {
          return await notificationService.setupDefaults(userId);
        });
      },
      
      async (ctx: DurableContext) => {
        return await ctx.step("create-welcome-content", async () => {
          return await contentService.createWelcome(userId);
        });
      }
    ]);
    
    // Step 5: Send welcome email
    await context.step("send-welcome", async () => {
      const [preferences, notifications, content] = setupResults.getResults();
      return await emailService.sendWelcome({
        email,
        preferences,
        notifications,
        content
      });
    });
    
    return {
      status: "onboarding_complete",
      userId,
      completedAt: new Date().toISOString()
    };
  }
);
```

Quy trình kết hợp các step tuần tự có checkpoint để tạo tài khoản và gửi email, rồi tạm dừng tới 48 giờ để chờ xác minh email mà không tiêu tốn tài nguyên. Logic điều kiện xử lý các nhánh khác nhau tùy việc xác minh hoàn thành hay timeout. Các task thiết lập hồ sơ chạy đồng thời bằng thao tác parallel để giảm tổng thời gian thực thi, và mỗi step tự động retry khi có lỗi tạm thời để giúp đảm bảo việc tiếp nhận hoàn thành một cách đáng tin cậy.

**💡 Giải thích thêm**

Phần `parallel` viết bằng Java. Mỗi nhánh trả về một `DurableFuture`; đóng khối `try` là chờ mọi nhánh xong:

```java
package example;

import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableFuture;
import software.amazon.lambda.durable.DurableHandler;

public class ProfileSetup extends DurableHandler<String, String> {

    @Override
    public String handleRequest(String userId, DurableContext context) {
        DurableFuture<String> preferences;
        DurableFuture<String> notifications;

        try (var parallel = context.parallel("profile-setup")) {
            preferences = parallel.branch("preferences", String.class,
                    ctx -> ctx.step("create-preferences", String.class, stepContext -> "preferences"));
            notifications = parallel.branch("notifications", String.class,
                    ctx -> ctx.step("setup-notifications", String.class, stepContext -> "notifications"));
        } // Closing the block waits for all branches

        return preferences.get() + "," + notifications.get();
    }
}
```

Bản TypeScript xét timeout bằng `if (!verified)`. Ở bản Java, timeout của callback là một exception (xem mục 2.1), nên nhánh gửi email nhắc phải đặt trong `catch (CallbackTimeoutException e)`.

### 3.2. Chained invocation giữa các function

**📘 Theo docs AWS**

Invoke các Lambda function khác từ bên trong một durable function bằng `context.invoke()`. Function gọi tạm ngưng trong lúc chờ function được gọi hoàn thành, và tạo một checkpoint giữ lại kết quả. Nếu function gọi bị gián đoạn sau khi function được gọi đã hoàn thành, nó tiếp tục với kết quả đã lưu mà không invoke lại function kia.

Dùng pattern này khi bạn có các function chuyên biệt xử lý những domain cụ thể (kiểm tra khách hàng, xử lý thanh toán, quản lý tồn kho) và cần phối hợp chúng trong một workflow. Mỗi function giữ logic riêng của nó và có thể được nhiều orchestrator function invoke, tránh trùng lặp code.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

// Main orchestrator function
export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { orderId, customerId } = event;
    
    // Step 1: Validate customer by invoking customer service function
    const customer = await context.invoke(
      "validate-customer",
      "arn:aws:lambda:us-east-1:123456789012:function:customer-service:1",
      { customerId }
    );
    
    if (!customer.isValid) {
      return { orderId, status: "rejected", reason: "invalid_customer" };
    }
    
    // Step 2: Check inventory by invoking inventory service function
    const inventory = await context.invoke(
      "check-inventory",
      "arn:aws:lambda:us-east-1:123456789012:function:inventory-service:1",
      { orderId, items: event.items }
    );
    
    if (!inventory.available) {
      return { orderId, status: "rejected", reason: "insufficient_inventory" };
    }
    
    // Step 3: Process payment by invoking payment service function
    const payment = await context.invoke(
      "process-payment",
      "arn:aws:lambda:us-east-1:123456789012:function:payment-service:1",
      {
        customerId,
        amount: inventory.totalAmount,
        paymentMethod: customer.paymentMethod
      }
    );
    
    // Step 4: Create shipment by invoking fulfillment service function
    const shipment = await context.invoke(
      "create-shipment",
      "arn:aws:lambda:us-east-1:123456789012:function:fulfillment-service:1",
      {
        orderId,
        items: inventory.allocatedItems,
        address: customer.shippingAddress
      }
    );
    
    return {
      orderId,
      status: "completed",
      trackingNumber: shipment.trackingNumber,
      estimatedDelivery: shipment.estimatedDelivery
    };
  }
);
```

Mỗi invocation tạo một checkpoint trong orchestrator function. Nếu orchestrator bị gián đoạn sau khi việc kiểm tra khách hàng hoàn thành, nó tiếp tục từ checkpoint đó với dữ liệu khách hàng đã lưu, bỏ qua invocation kiểm tra. Điều này ngăn các lời gọi trùng lặp tới service downstream và đảm bảo thực thi nhất quán qua các gián đoạn.

Function được gọi có thể là bất kỳ Lambda function nào, kể cả một durable function có workflow nhiều bước, wait và checkpoint riêng. Function gọi chờ durable execution kết thúc rồi nhận kết quả cuối cùng.

> **Lưu ý**
>
> Không hỗ trợ invocation chéo account. Mọi function được gọi phải nằm trong cùng AWS account với function gọi.

**💡 Giải thích thêm**

Bản Java rút gọn (tên thao tác, ARN có phiên bản, payload, kiểu kết quả):

```java
package example;

import java.util.Map;
import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableHandler;

public class OrderOrchestrator extends DurableHandler<Map<String, String>, String> {

    private static final String CUSTOMER_SERVICE =
            "arn:aws:lambda:us-east-1:123456789012:function:customer-service:1";

    public record Customer(boolean valid) {}

    @Override
    public String handleRequest(Map<String, String> event, DurableContext context) {
        Customer customer = context.invoke("validate-customer", CUSTOMER_SERVICE,
                Map.of("customerId", event.get("customerId")), Customer.class);

        return customer.valid() ? "completed" : "rejected";
    }
}
```

### 3.3. Xử lý theo batch với checkpoint

**📘 Theo docs AWS**

Xử lý hàng triệu bản ghi với khả năng phục hồi tự động từ checkpoint thành công cuối cùng sau lỗi. Ví dụ này minh họa cách durable functions kết hợp thao tác `map()` với việc chia khối và giới hạn tốc độ để xử lý dữ liệu quy mô lớn.

**TypeScript**

```typescript
import { DurableContext, withDurableExecution } from "@aws/durable-execution-sdk-js";

interface Batch {
  batchIndex: number;
  recordIds: string[];
}

export const handler = withDurableExecution(
  async (event: any, context: DurableContext) => {
    const { datasetId, batchSize = 1000 } = event;
    
    // Step 1: Get all record IDs to process
    const recordIds = await context.step("fetch-record-ids", async () => {
      return await dataService.getRecordIds(datasetId);
    });
    
    // Step 2: Split into batches
    const batches: Batch[] = [];
    for (let i = 0; i < recordIds.length; i += batchSize) {
      batches.push({
        batchIndex: Math.floor(i / batchSize),
        recordIds: recordIds.slice(i, i + batchSize)
      });
    }
    
    // Step 3: Process batches with controlled concurrency
    const batchResults = await context.map(
      "process-batches",
      batches,
      async (ctx: DurableContext, batch: Batch, index: number) => {
        const processed = await ctx.step(`batch-${batch.batchIndex}`, async () => {
          const results = [];
          for (const recordId of batch.recordIds) {
            const result = await recordService.process(recordId);
            results.push(result);
          }
          return results;
        });
        
        const validated = await ctx.step(`validate-${batch.batchIndex}`, async () => {
          return await validationService.validateBatch(processed);
        });
        
        return {
          batchIndex: batch.batchIndex,
          recordCount: batch.recordIds.length,
          successCount: validated.successCount,
          failureCount: validated.failureCount
        };
      },
      {
        maxConcurrency: 5
      }
    );
    
    // Step 4: Aggregate results
    const summary = await context.step("aggregate-results", async () => {
      const results = batchResults.getResults();
      const totalSuccess = results.reduce((sum, r) => sum + r.successCount, 0);
      const totalFailure = results.reduce((sum, r) => sum + r.failureCount, 0);
      
      return {
        datasetId,
        totalRecords: recordIds.length,
        batchesProcessed: batches.length,
        successCount: totalSuccess,
        failureCount: totalFailure,
        completedAt: new Date().toISOString()
      };
    });
    
    return summary;
  }
);
```

Các bản ghi được chia thành những batch vừa phải để tránh làm quá tải bộ nhớ hoặc các service downstream, rồi nhiều batch được xử lý đồng thời với `maxConcurrency` kiểm soát mức song song. Mỗi batch có checkpoint riêng, nên khi có lỗi chỉ batch thất bại được retry thay vì xử lý lại mọi bản ghi. Pattern này lý tưởng cho các job ETL, chuyển đổi dữ liệu hoặc thao tác hàng loạt mà việc xử lý có thể mất nhiều giờ.

**💡 Giải thích thêm**

Phần `map` viết bằng Java, mỗi batch là một `List<String>`:

```java
package example;

import java.util.List;
import software.amazon.lambda.durable.DurableContext;
import software.amazon.lambda.durable.DurableHandler;
import software.amazon.lambda.durable.config.MapConfig;
import software.amazon.lambda.durable.model.MapResult;

public class BatchProcessor extends DurableHandler<List<List<String>>, Integer> {

    @Override
    public Integer handleRequest(List<List<String>> batches, DurableContext context) {
        MapResult<Integer> results = context.map("process-batches", batches, Integer.class,
                (batch, index, ctx) -> ctx.step("batch-" + index, Integer.class, stepContext -> batch.size()),
                MapConfig.builder().maxConcurrency(5).build());

        if (!results.allSucceeded()) {
            throw new IllegalStateException("Failed batches: " + results.failed().size());
        }
        return results.succeeded().stream().mapToInt(Integer::intValue).sum();
    }
}
```

## 4. Bước tiếp theo

**📘 Theo docs AWS**

- Khám phá [các khái niệm cơ bản](03-12-01-durable-basic-concepts.md) để hiểu DurableContext, step và wait
- Xem lại [các best practice](03-12-13-durable-best-practices.md) để viết code tất định và tối ưu hiệu năng
- Tìm hiểu về [việc test durable functions](03-12-11-durable-testing.md) ở local và trên cloud
- So sánh durable functions với Step Functions để hiểu khi nào mỗi cách hiệu quả nhất. Xem [Durable functions or Step Functions](03-12-04-durable-step-functions.md).
