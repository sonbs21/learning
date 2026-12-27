# Using the Lambda metadata endpoint

> Nguồn: **AWS Lambda Developer Guide — Using the Lambda metadata endpoint**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-metadata-endpoint.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ở mục 1, trang gốc có tab cho Python, TypeScript, Java, .NET và All Runtimes. Bản dịch giữ tab Java và All Runtimes.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Bắt đầu](#1-bắt-đầu)
2. [Tìm hiểu Availability Zone ID](#2-tìm-hiểu-availability-zone-id)
3. [API reference](#3-api-reference)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Lambda metadata endpoint, function có thể biết nó đang chạy ở Availability Zone (AZ) nào. Bạn có thể dùng thông tin này để tối ưu độ trễ bằng cách định tuyến tới các tài nguyên cùng AZ, như Amazon ElastiCache và Amazon RDS endpoint, và để triển khai các mẫu resilience có nhận biết AZ.

Endpoint trả về metadata ở định dạng JSON đơn giản qua một localhost HTTP API bên trong execution environment, và cả runtime lẫn extension đều truy cập được.

## 1. Bắt đầu

**📘 Theo docs AWS**

[Powertools for AWS Lambda](https://docs.aws.amazon.com/powertools/) cung cấp một tiện ích để truy cập Lambda metadata endpoint trong Python, TypeScript, Java và .NET. Tiện ích này cache response sau lời gọi đầu tiên và tự động xử lý việc vô hiệu hóa cache với SnapStart.

Dùng tiện ích metadata của Powertools for AWS Lambda hoặc gọi trực tiếp metadata endpoint.

### 1.1 Java

Thêm dependency Powertools vào file `pom.xml`:

```xml
<dependencies>
    <dependency>
        <groupId>software.amazon.lambda</groupId>
        <artifactId>powertools-lambda-metadata</artifactId>
        <version>2.10.0</version>
    </dependency>
</dependencies>
```

Dùng metadata client trong handler:

**Ví dụ: Lấy AZ ID bằng Powertools (Java)**

```java
import software.amazon.lambda.powertools.metadata.LambdaMetadata;
import software.amazon.lambda.powertools.metadata.LambdaMetadataClient;

public class App implements RequestHandler<Object, String> {

    @Override
    public String handleRequest(Object input, Context context) {
        LambdaMetadata metadata = LambdaMetadataClient.get();
        String azId = metadata.getAvailabilityZoneId(); // e.g., "use1-az1"

        return "{\"azId\": \"" + azId + "\"}";
    }
}
```

### 1.2 Mọi runtime

Mọi Lambda runtime đều hỗ trợ metadata endpoint, gồm cả custom runtime và container image. Dùng ví dụ sau để truy cập trực tiếp metadata API từ function, bằng các biến môi trường mà Lambda tự động đặt trong execution environment.

**Ví dụ: Truy cập trực tiếp metadata endpoint**

```bash
# Variables are automatically set by Lambda
METADATA_ENDPOINT="http://${AWS_LAMBDA_METADATA_API}/2026-01-15/metadata/execution-environment"

# Make the request
RESPONSE=$(curl -s -H "Authorization: Bearer ${AWS_LAMBDA_METADATA_TOKEN}" "$METADATA_ENDPOINT")

# Parse the AZ ID
AZ_ID=$(echo "$RESPONSE" | jq -r '.AvailabilityZoneID')

echo "Function is running in AZ ID: $AZ_ID"
```

## 2. Tìm hiểu Availability Zone ID

**📘 Theo docs AWS**

AZ ID (ví dụ `use1-az1`) luôn chỉ cùng một vị trí vật lý trên mọi tài khoản AWS, còn AZ name (ví dụ `us-east-1a`) có thể ánh xạ tới hạ tầng vật lý khác nhau ở mỗi tài khoản AWS trong một số Region. Xem thêm [AZ IDs for cross-account consistency](https://docs.aws.amazon.com/global-infrastructure/latest/regions/az-ids.html).

**Chuyển AZ ID thành AZ name:**

Để chuyển AZ ID thành AZ name, dùng Amazon EC2 API [DescribeAvailabilityZones](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeAvailabilityZones.html). Để dùng API này, thêm permission `ec2:DescribeAvailabilityZones` vào execution role của function.

## 3. API reference

**📘 Theo docs AWS**

### 3.1 Biến môi trường

Lambda tự động đặt các biến môi trường sau trong mọi execution environment:

- `AWS_LAMBDA_METADATA_API` – Địa chỉ metadata server theo định dạng `{ipv4_address}:{port}` (ví dụ `169.254.100.1:9001`).
- `AWS_LAMBDA_METADATA_TOKEN` – Một authentication token duy nhất cho execution environment hiện tại. Lambda tự động tạo token này lúc khởi tạo. Đưa nó vào mọi metadata API request.

### 3.2 Endpoint

`GET http://${AWS_LAMBDA_METADATA_API}/2026-01-15/metadata/execution-environment`

### 3.3 Request

**Header bắt buộc:**

- `Authorization` – Giá trị token từ biến môi trường `AWS_LAMBDA_METADATA_TOKEN` với Bearer scheme: `Bearer <token>`. Xác thực bằng token này cung cấp thêm một lớp bảo vệ theo chiều sâu chống lỗ hổng Server-Side Request Forgery (SSRF). Mỗi execution environment nhận một token duy nhất, được tạo ngẫu nhiên lúc khởi tạo.

### 3.4 Response

**Status:** `200 OK`

**Content-Type:** `application/json`

**Cache-Control:** `private, max-age=43200, immutable`

Response là bất biến trong một execution environment. Client nên cache response và tuân theo TTL trong `Cache-Control`. Với function SnapStart, TTL được giảm trong lúc khởi tạo để client làm mới metadata sau khi restore, khi execution environment có thể ở một AZ khác. Nếu bạn dùng Powertools, việc cache và vô hiệu hóa cache với SnapStart được xử lý tự động.

**Body:**

```json
{
  "AvailabilityZoneID": "use1-az1"
}
```

Trường `AvailabilityZoneID` chứa định danh duy nhất của Availability Zone nơi execution environment đang chạy.

> **Lưu ý**
>
> Các bản cập nhật sau này có thể thêm trường vào response. Client nên bỏ qua các trường không biết và không báo lỗi nếu xuất hiện trường mới.

### 3.5 Response lỗi

- **401 Unauthorized** – Header `Authorization` bị thiếu hoặc chứa token không hợp lệ. Kiểm tra bạn đang truyền `Bearer ${AWS_LAMBDA_METADATA_TOKEN}`.
- **405 Method Not Allowed** – Request method không phải `GET`.
- **500 Internal Server Error** – Lỗi xử lý phía server.
