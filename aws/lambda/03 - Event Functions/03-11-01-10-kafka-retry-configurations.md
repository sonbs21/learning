# Configuring error handling controls for Kafka event sources

> Nguồn: **AWS Lambda Developer Guide — Configuring error handling controls for Kafka event sources**
> <https://docs.aws.amazon.com/lambda/latest/dg/kafka-retry-configurations.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ở phần partial batch response, trang gốc có code Python, Node.js và Java. File này chỉ giữ code **Java**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các cấu hình retry có sẵn](#1-các-cấu-hình-retry-có-sẵn)
2. [Cấu hình kiểm soát xử lý lỗi (console)](#2-cấu-hình-kiểm-soát-xử-lý-lỗi-console)
3. [Cấu hình hành vi retry (AWS CLI)](#3-cấu-hình-hành-vi-retry-aws-cli)
   - [3.1. Tạo event source mapping với cấu hình retry](#31-tạo-event-source-mapping-với-cấu-hình-retry)
   - [3.2. Cập nhật cấu hình retry](#32-cập-nhật-cấu-hình-retry)
4. [PartialBatchResponse](#4-partialbatchresponse)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể cấu hình cách Lambda xử lý lỗi và retry cho Kafka event source mapping. Các cấu hình này giúp bạn kiểm soát cách Lambda xử lý record thất bại và quản lý hành vi retry.

## 1. Các cấu hình retry có sẵn

**📘 Theo docs AWS**

Các cấu hình retry sau có sẵn cho cả Amazon MSK và self-managed Kafka event source:

- **Maximum retry attempts** – Số lần tối đa Lambda retry khi Event Function trả về lỗi. Con số này không tính lần gọi đầu tiên. Mặc định là -1 (vô hạn). Khi bạn cấu hình cả retry vô hạn và một [on-failure destination](03-11-01-12-kafka-on-failure-destination.md), Lambda tự động áp dụng tối đa 10 lần retry.
- **Maximum record age** – Tuổi tối đa của một record mà Lambda gửi tới function. Mặc định là -1 (vô hạn).
- **Split batch on error** – Khi function trả về lỗi, tách batch thành hai batch nhỏ hơn và retry riêng từng batch. Việc này giúp cô lập các record có vấn đề.
- **Partial batch response** – Cho phép function trả về thông tin về những record nào trong batch xử lý thất bại, để Lambda chỉ retry các record thất bại.

## 2. Cấu hình kiểm soát xử lý lỗi (console)

**📘 Theo docs AWS**

Bạn có thể cấu hình hành vi retry khi tạo hoặc cập nhật một Kafka event source mapping trong Lambda console.

**Để cấu hình hành vi retry cho Kafka event source (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên function của bạn.
3. Làm một trong hai cách sau:
   - Để thêm Kafka trigger mới, trong **Function overview**, chọn **Add trigger**.
   - Để sửa một Kafka trigger đã có, chọn trigger rồi chọn **Edit**.
4. Trong **Event poller configuration**, chọn provisioned mode để cấu hình kiểm soát xử lý lỗi:
   1. Với **Retry attempts**, nhập số lần retry tối đa (0-10000, hoặc -1 cho vô hạn).
   2. Với **Maximum record age**, nhập tuổi tối đa tính bằng giây (60-604800, hoặc -1 cho vô hạn).
   3. Để bật tách batch khi có lỗi, chọn **Split batch on error**.
   4. Để bật partial batch response, chọn **ReportBatchItemFailures**.
5. Chọn **Add** hoặc **Save**.

## 3. Cấu hình hành vi retry (AWS CLI)

**📘 Theo docs AWS**

Dùng các lệnh AWS CLI sau để cấu hình hành vi retry cho Kafka event source mapping.

### 3.1. Tạo event source mapping với cấu hình retry

**📘 Theo docs AWS**

Ví dụ sau tạo một self-managed Kafka event source mapping với các kiểm soát xử lý lỗi:

```
aws lambda create-event-source-mapping \
  --function-name my-kafka-function \
  --topics my-kafka-topic \
  --source-access-configuration Type=SASL_SCRAM_512_AUTH,URI=arn:aws:secretsmanager:us-east-1:111122223333:secret:MyBrokerSecretName \
  --self-managed-event-source '{"Endpoints":{"KAFKA_BOOTSTRAP_SERVERS":["abc.xyz.com:9092"]}}' \
  --starting-position LATEST \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=1 \
  --maximum-retry-attempts 3 \
  --maximum-record-age-in-seconds 3600 \
  --bisect-batch-on-function-error \
  --function-response-types "ReportBatchItemFailures"
```

Với Amazon MSK event source:

```
aws lambda create-event-source-mapping \
  --event-source-arn arn:aws:kafka:us-east-1:111122223333:cluster/my-cluster/fc2f5bdf-fd1b-45ad-85dd-15b4a5a6247e-2 \
  --topics AWSMSKKafkaTopic \
  --starting-position LATEST \
  --function-name my-kafka-function \
  --source-access-configurations '[{"Type": "SASL_SCRAM_512_AUTH","URI": "arn:aws:secretsmanager:us-east-1:111122223333:secret:my-secret"}]' \
  --provisioned-poller-config MinimumPollers=1,MaximumPollers=1 \
  --maximum-retry-attempts 3 \
  --maximum-record-age-in-seconds 3600 \
  --bisect-batch-on-function-error \
  --function-response-types "ReportBatchItemFailures"
```

### 3.2. Cập nhật cấu hình retry

**📘 Theo docs AWS**

Dùng lệnh `update-event-source-mapping` để sửa cấu hình retry cho một event source mapping đã có:

```
aws lambda update-event-source-mapping \
  --uuid 12345678-1234-1234-1234-123456789012 \
  --maximum-retry-attempts 5 \
  --maximum-record-age-in-seconds 7200 \
  --bisect-batch-on-function-error \
  --function-response-types "ReportBatchItemFailures"
```

**💡 Giải thích thêm**

| Cấu hình | Option CLI | Mặc định |
| --- | --- | --- |
| Maximum retry attempts | `--maximum-retry-attempts` | -1 (vô hạn) |
| Maximum record age | `--maximum-record-age-in-seconds` | -1 (vô hạn) |
| Split batch on error | `--bisect-batch-on-function-error` | Trang này không nêu |
| Partial batch response | `--function-response-types "ReportBatchItemFailures"` | Trang này không nêu |

Cả hai lệnh tạo mapping đều có `--provisioned-poller-config`, và ở console bạn cũng phải chọn provisioned mode mới cấu hình được phần này.

## 4. PartialBatchResponse

**📘 Theo docs AWS**

Partial batch response, còn gọi là ReportBatchItemFailures, là một tính năng then chốt để xử lý lỗi trong tích hợp của Lambda với các Kafka source. Không có tính năng này, khi một phần tử trong batch bị lỗi, mọi message trong batch đó sẽ bị xử lý lại. Khi bật và hiện thực partial batch response, handler chỉ trả về định danh của các message thất bại, cho phép Lambda chỉ retry đúng những phần tử đó. Việc này cho bạn kiểm soát tốt hơn cách xử lý các batch có chứa message thất bại.

Để báo cáo lỗi của batch, dùng JSON schema sau:

```json
{
  "batchItemFailures": [
    {
      "itemIdentifier": {
        "partition": "topic-partition_number",
        "offset": 100
      }
    },
    ...
  ]
}
```

> **Quan trọng**
>
> Nếu bạn trả về một JSON hợp lệ nhưng rỗng hoặc null, event source mapping coi batch là đã xử lý thành công. Bất kỳ topic-partition\_number hoặc offset không hợp lệ nào được trả về mà không có trong event đã gọi đều bị coi là thất bại, và cả batch bị retry.

Các ví dụ code sau cho thấy cách hiện thực partial batch response cho Lambda Event Function nhận event từ Kafka source. Function báo các phần tử thất bại của batch trong response, ra hiệu cho Lambda retry các message đó sau.

Đây là phiên bản Java:

```java
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KafkaBatchHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    @SuppressWarnings("unchecked")
    @Override
    public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
        List<Map<String, Object>> failures = new ArrayList<>();
        Map<String, List<Map<String, Object>>> records =
                (Map<String, List<Map<String, Object>>>) event.getOrDefault("records", Map.of());

        for (Map.Entry<String, List<Map<String, Object>>> entry : records.entrySet()) {
            for (Map<String, Object> record : entry.getValue()) {
                String topic = (String) record.get("topic");
                Object partition = record.get("partition");
                Object offset = record.get("offset");
                String valueBase64 = (String) record.get("value");

                try {
                    String data = new String(Base64.getDecoder().decode(valueBase64), "UTF-8");
                    processMessage(data);
                } catch (Exception e) {
                    System.err.printf("Failed to process record topic=%s partition=%s offset=%s: %s%n",
                            topic, partition, offset, e.getMessage());
                    Map<String, Object> itemIdentifier = new HashMap<>();
                    itemIdentifier.put("partition", topic + "-" + partition);
                    itemIdentifier.put("offset", offset instanceof Number ? ((Number) offset).longValue() : null);
                    Map<String, Object> failure = new HashMap<>();
                    failure.put("itemIdentifier", itemIdentifier);
                    failures.add(failure);
                }
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("batchItemFailures", failures);
        return response;
    }

    private void processMessage(String data) {
        // Your business logic for a single message
    }
}
```

**💡 Giải thích thêm**

Ba điểm mấu chốt trong code Java:

1. `try/catch` nằm **bên trong** vòng lặp từng record, nên một record lỗi không làm dừng các record còn lại.
2. `partition` trả về phải ghép dạng `topic-partition` (`topic + "-" + partition`), không phải chỉ số partition.
3. Khi không có lỗi nào, `batchItemFailures` là danh sách rỗng, tức cả batch thành công.
