# Accessing tenant identifier in Lambda Event Function code

> Nguồn: **AWS Lambda Developer Guide — Accessing tenant identifier in Lambda Event Function code**
> <https://docs.aws.amazon.com/lambda/latest/dg/tenant-isolation-context.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab Python và Node.js ở mục 1; chỉ giữ Java. Mục 2 và 3 trong trang gốc chỉ có mẫu Python nên giữ nguyên, kèm bản Java tương đương trong khối 💡.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Truy cập tenant identifier](#1-truy-cập-tenant-identifier)
2. [Các pattern sử dụng phổ biến](#2-các-pattern-sử-dụng-phổ-biến)
3. [Giám sát và debug](#3-giám-sát-và-debug)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi Lambda Event Function của bạn đã bật tenant isolation, tenant identifier dùng để invoke Event Function có sẵn trong context object được truyền vào Event Function handler. Bạn có thể dùng identifier này để hiện thực logic riêng cho từng tenant, giám sát và debug.

## 1. Truy cập tenant identifier

**📘 Theo docs AWS**

Tenant identifier có sẵn thông qua thuộc tính `tenantId` của context object. Lưu ý rằng thuộc tính này có sẵn trong [giai đoạn invocation](03-01-01-02-lambda-runtime-environment.md), không phải trong [giai đoạn khởi tạo](03-01-01-02-lambda-runtime-environment.md).

**Java**

```java
public class TenantHandler implements RequestHandler<Map<String, Object>, String> {
    
    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        String tenantId = context.getTenantId();
        System.out.println("Processing request for tenant: " + tenantId);
        
        // Implement tenant-specific logic
        switch (tenantId) {
            case "blue":
                return processBlueTenant(event);
            case "green":
                return processGreenTenant(event);
            default:
                return processDefaultTenant(event);
        }
    }
}
```

**💡 Giải thích thêm**

- `getTenantId()` có từ `com.amazonaws:aws-lambda-java-core` **1.3.0**. Với bản 1.2.x, code trên không biên dịch được.
- Mẫu lược phần import và ba method `process...Tenant`.
- Nếu `tenantId` là `null` (vd khi test với context tự tạo), `switch` trên chuỗi `null` ném `NullPointerException`, không rơi vào `default`.

## 2. Các pattern sử dụng phổ biến

**📘 Theo docs AWS**

Dưới đây là các cách phổ biến để dùng tenant identifier trong code Event Function:

**Cấu hình riêng cho từng tenant**

Dùng tenant ID để nạp cấu hình hoặc cài đặt riêng của tenant:

```python
def lambda_handler(event, context):
    tenant_id = context.tenant_id
    
    # Load tenant-specific configuration
    config = load_tenant_config(tenant_id)
    database_url = config['database_url']
    api_key = config['api_key']
    
    # Process with tenant-specific settings
    return process_request(event, database_url, api_key)
```

**Truy cập dữ liệu riêng của tenant**

Dùng tenant ID để đảm bảo cô lập dữ liệu và kiểm soát truy cập:

```python
import boto3

def lambda_handler(event, context):
    tenant_id = context.tenant_id
    
    # Ensure data access is scoped to the tenant
    dynamodb = boto3.resource('dynamodb')
    table = dynamodb.Table('user_data')
    
    user_id = event.get('userId')
    
    response = table.get_item(
        Key={
            'tenant_id': tenant_id,
            'user_id': user_id
        }
    )
    
    return process_results(response.get('Item'), tenant_id)
```

**💡 Giải thích thêm**

Bản Java của mẫu truy cập dữ liệu (đã biên dịch, chưa chạy với DynamoDB thật):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

public class TenantDataHandler implements RequestHandler<Map<String, String>, String> {

    private static final DynamoDbClient DYNAMO_DB = DynamoDbClient.create();

    @Override
    public String handleRequest(Map<String, String> event, Context context) {
        String tenantId = context.getTenantId();

        // Ensure data access is scoped to the tenant
        Map<String, AttributeValue> key = Map.of(
                "tenant_id", AttributeValue.fromS(tenantId),
                "user_id", AttributeValue.fromS(event.get("userId")));

        return DYNAMO_DB.getItem(r -> r.tableName("user_data").key(key)).item().toString();
    }
}
```

Điểm mấu chốt: `tenant_id` lấy từ **context**, không lấy từ event. Event do bên gọi tự điền, nên nếu lấy tenant ID từ đó, một tenant có thể đọc dữ liệu của tenant khác.

## 3. Giám sát và debug

**📘 Theo docs AWS**

Tenant identifier được tự động đưa vào Lambda log khi bạn [bật JSON logging](03-10-02-01-monitoring-cloudwatchlogs-logformat.md), giúp việc giám sát và debug các vấn đề riêng của từng tenant dễ hơn. Bạn cũng có thể dùng tenant ID cho custom metric và tracing.

**Ví dụ Custom metric với tenant ID**

Ví dụ sau minh họa cách dùng tenant ID để tạo các CloudWatch metric riêng cho từng tenant, nhằm giám sát pattern sử dụng và hiệu năng theo tenant:

```python
import boto3

def lambda_handler(event, context):
    tenant_id = context.tenant_id
    cloudwatch = boto3.client('cloudwatch')
    
    # Record tenant-specific metrics
    cloudwatch.put_metric_data(
        Namespace='MyApp/TenantMetrics',
        MetricData=[
            {
                'MetricName': 'RequestCount',
                'Dimensions': [
                    {
                        'Name': 'TenantId',
                        'Value': tenant_id
                    }
                ],
                'Value': 1,
                'Unit': 'Count'
            }
        ]
    )
    
    return process_request(event, tenant_id)
```

**💡 Giải thích thêm**

Bản Java (đã biên dịch, chưa chạy với CloudWatch thật):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;
import software.amazon.awssdk.services.cloudwatch.CloudWatchClient;
import software.amazon.awssdk.services.cloudwatch.model.StandardUnit;

public class TenantMetricsHandler implements RequestHandler<Map<String, String>, String> {

    private static final CloudWatchClient CLOUD_WATCH = CloudWatchClient.create();

    @Override
    public String handleRequest(Map<String, String> event, Context context) {
        String tenantId = context.getTenantId();

        // Record tenant-specific metrics
        CLOUD_WATCH.putMetricData(r -> r
                .namespace("MyApp/TenantMetrics")
                .metricData(m -> m
                        .metricName("RequestCount")
                        .dimensions(d -> d.name("TenantId").value(tenantId))
                        .value(1.0)
                        .unit(StandardUnit.COUNT)));

        return "ok";
    }
}
```

Mỗi giá trị `TenantId` khác nhau tạo ra một custom metric riêng, nên số metric (và chi phí CloudWatch) tăng theo số tenant.
