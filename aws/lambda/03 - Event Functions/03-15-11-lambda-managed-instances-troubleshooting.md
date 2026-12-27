# Troubleshooting Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

1. [Vấn đề về throttle và scaling](#1-vấn-đề-về-throttle-và-scaling)
   - [1.1. Thỉnh thoảng bị throttle](#11-thỉnh-thoảng-bị-throttle)
   - [1.2. Throttle trong lúc scale lên](#12-throttle-trong-lúc-scale-lên)
   - [1.3. Scale xuống chậm](#13-scale-xuống-chậm)
   - [1.4. Function không scale quá một giới hạn](#14-function-không-scale-quá-một-giới-hạn)
2. [Vấn đề về concurrency](#2-vấn-đề-về-concurrency)
   - [2.1. Execution environment có concurrency thấp bị throttle](#21-execution-environment-có-concurrency-thấp-bị-throttle)
   - [2.2. Vấn đề thread safety (Java runtime)](#22-vấn-đề-thread-safety-java-runtime)
   - [2.3. Vấn đề cô lập trạng thái (Node.js runtime)](#23-vấn-đề-cô-lập-trạng-thái-nodejs-runtime)
   - [2.4. Xung đột file (Python runtime)](#24-xung-đột-file-python-runtime)
3. [Vấn đề về hiệu năng](#3-vấn-đề-về-hiệu-năng)
   - [3.1. Mức sử dụng bộ nhớ cao](#31-mức-sử-dụng-bộ-nhớ-cao)
   - [3.2. Hiệu năng không ổn định](#32-hiệu-năng-không-ổn-định)
4. [Vấn đề về capacity provider](#4-vấn-đề-về-capacity-provider)
   - [4.1. Phiên bản function không chuyển sang ACTIVE](#41-phiên-bản-function-không-chuyển-sang-active)
   - [4.2. Cập nhật cấu hình scaling của function thất bại](#42-cập-nhật-cấu-hình-scaling-của-function-thất-bại)
   - [4.3. Execution environment không khởi tạo được](#43-execution-environment-không-khởi-tạo-được)
   - [4.4. Instance không khởi chạy được hoặc bị thay thế](#44-instance-không-khởi-chạy-được-hoặc-bị-thay-thế)
   - [4.5. Không xóa được capacity provider](#45-không-xóa-được-capacity-provider)
   - [4.6. Thông báo lỗi chung chung khi publish function](#46-thông-báo-lỗi-chung-chung-khi-publish-function)
5. [Vấn đề về giám sát và khả năng quan sát](#5-vấn-đề-về-giám-sát-và-khả-năng-quan-sát)
   - [5.1. Thiếu CloudWatch metric](#51-thiếu-cloudwatch-metric)
   - [5.2. Không tìm thấy CloudWatch log](#52-không-tìm-thấy-cloudwatch-log)
   - [5.3. Khó liên hệ log của các request đồng thời](#53-khó-liên-hệ-log-của-các-request-đồng-thời)
6. [Nhận thêm trợ giúp](#6-nhận-thêm-trợ-giúp)
7. [Các bước tiếp theo](#7-các-bước-tiếp-theo)

---

## 1. Vấn đề về throttle và scaling

### 1.1. Thỉnh thoảng bị throttle

**📘 Theo docs AWS**

**Vấn đề:** Bạn gặp lỗi throttle (HTTP 429) trong lúc hoạt động bình thường.

**Nguyên nhân:** Lambda Managed Instances có thể từ chối các invoke mới để bảo vệ những invoke đang xử lý. Nếu các execution environment liên tục có mức sử dụng cao, các invocation mới có thể bị throttle.

**Giải pháp:**

- **Giám sát metric scaling:** Xem biểu đồ Throttle Reasons để hiểu lý do bị throttle và các vấn đề scaling capacity. Trong ví dụ sau, CPU cao đang gây ra throttle.
- **Xem lại cấu hình function:** Đảm bảo cài đặt bộ nhớ và vCPU của function hỗ trợ được việc thực thi multi-concurrent. Tăng mức cấp bộ nhớ hoặc vCPU của function nếu cần. Nếu `ExecutionEnvironmentVCPUUtilization` cao, thử thêm vCPU cho mỗi function.

```bash
aws lambda update-function \
  --function-name my-function \
  ...
  --memory-size 8192
```

  Nếu `ExecutionEnvironmentMemoryUtilization` cao, thử thêm bộ nhớ cho mỗi vCPU:

```bash
aws lambda update-function \
  --function-name my-function \
  --capacity-provider-config '{
    "LambdaManagedInstancesCapacityProviderConfig": {
      "ExecutionEnvironmentMemoryGiBPerVCpu": 4.0
    }
  }'
```

**💡 Giải thích thêm**

Các lệnh mẫu của AWS trên trang này không chạy được nguyên văn. Cần sửa:

| Trong docs | Sửa thành |
| --- | --- |
| `aws lambda update-function` | `aws lambda update-function-configuration` |
| `--capacity-provider-config` không có `CapacityProviderArn` | Thêm `"CapacityProviderArn": "<ARN>"`, vì đây là field bắt buộc |
| `create-capacity-provider --name` | `create-capacity-provider --capacity-provider-name` |
| `...` | Các tham số bạn cần, hoặc bỏ đi |

Ngoài ra:

- Trang metric ghi tên metric CPU là `ExecutionEnvironmentCPUUtilization`, không phải `ExecutionEnvironmentVCPUUtilization`.
- "Ví dụ sau" ở mục biểu đồ là một ảnh chụp màn hình, bản nguồn dạng Markdown không có ảnh này.

### 1.2. Throttle trong lúc scale lên

**📘 Theo docs AWS**

**Vấn đề:** Bạn gặp lỗi throttle (HTTP 429) khi traffic tăng nhanh.

**Nguyên nhân:** Lambda Managed Instances scale bất đồng bộ dựa trên mức sử dụng CPU và độ bão hòa multi-concurrency. Nếu traffic tăng hơn gấp đôi trong vòng 5 phút, bạn có thể thấy throttle trong lúc Lambda tăng số instance và execution environment để đáp ứng nhu cầu.

**Giải pháp:**

- **Điều chỉnh mục tiêu sử dụng tài nguyên:** Nếu workload có pattern traffic dễ dự đoán, đặt mục tiêu sử dụng tài nguyên thấp hơn để duy trì thêm phần dư cho các đợt tăng traffic.

```bash
aws lambda create-capacity-provider \
  --name my-capacity-provider \
  ...
  --capacity-provider-scaling-config '{
    "ScalingMode": "Manual",
    "ScalingPolicies": [
      {
        "PredefinedMetricType": "LambdaCapacityProviderAverageCPUUtilization",
        "TargetValue": 30.0
      }
    ]
  }'
```

- **Làm ấm capacity trước:** Với các đợt tăng traffic có kế hoạch, dùng API `PutFunctionScalingConfig` để làm ấm trước thêm capacity.

```bash
aws lambda put-function-scaling-config \
  --function-name my-function \
  --qualifier 1 \
  --function-scaling-config '{
    "MinExecutionEnvironments": 100
  }'
```

- **Kiểm tra system log `Autoscaling`:** Nếu vẫn bị throttle sau giai đoạn scale lên, kiểm tra xem Lambda đã bắt đầu scale out chưa, hay một giới hạn đã chặn nó. Để biết thêm thông tin, xem [Function không scale quá một giới hạn](#14-function-không-scale-quá-một-giới-hạn).

### 1.3. Scale xuống chậm

**📘 Theo docs AWS**

**Vấn đề:** Các instance mất nhiều thời gian để scale xuống sau khi traffic giảm.

**Nguyên nhân:** Lambda Managed Instances scale xuống từ từ để duy trì tính sẵn sàng và tránh các thay đổi capacity nhanh có thể ảnh hưởng tới hiệu năng.

**Giải pháp:**

Đây là hành vi bình thường. Lambda scale xuống các instance một cách thận trọng để đảm bảo sự ổn định. Giám sát CloudWatch metric để theo dõi số instance đang chạy.

Để xem việc scale xuống bắt đầu khi nào và mất bao lâu, kiểm tra system log của capacity provider:

- Các sự kiện `Scale-in triggered` cho thấy khi nào Lambda bắt đầu scale in.
- Các sự kiện `Terminating` và `Terminated` cho thấy khi nào từng instance bắt đầu và kết thúc việc terminate.

Để biết cách truy vấn các sự kiện này, xem [Autoscaling logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md) và [InstanceLifecycle logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md).

### 1.4. Function không scale quá một giới hạn

**📘 Theo docs AWS**

**Vấn đề:** Số execution environment của một phiên bản function ngừng tăng khi có tải, hoặc không giảm khi traffic giảm, hoặc không bao giờ đạt mức tối thiểu đã cấu hình.

**Nguyên nhân:** Một giới hạn đã cấu hình đang ngăn Lambda scale. Giới hạn có thể nằm trên phiên bản function (số execution environment tối thiểu hoặc tối đa) hoặc trên capacity provider (vCPU tối đa hoặc các instance type được phép).

**Giải pháp:**

Kiểm tra các cảnh báo `Autoscaling` trong system log của capacity provider. Mỗi cảnh báo nêu tên giới hạn đã chặn việc scale. Để biết cách tìm các sự kiện này, xem [Autoscaling logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md). Sau đó làm theo hướng dẫn cho cảnh báo bạn thấy:

- `Scale-out blocked: function's maximum execution environments reached.` Tăng số execution environment tối đa của phiên bản function. Trong ví dụ sau, thay *my-function* và qualifier bằng tên và phiên bản function của bạn, rồi đặt mức tối thiểu và tối đa bạn cần:

```bash
aws lambda put-function-scaling-config \
  --function-name my-function \
  --qualifier 1 \
  --function-scaling-config '{
    "MinExecutionEnvironments": 3,
    "MaxExecutionEnvironments": 50
  }'
```

- `Scale-in blocked: function's minimum execution environments reached.` Đây là điều bình thường khi traffic thấp. Để chạy ít execution environment hơn, hạ mức tối thiểu.
- `Scale-out blocked: capacity provider's maximum vCPU reached.` Tăng `MaxVCpuCount` trên capacity provider, hoặc chuyển một số function sang capacity provider khác. Trong ví dụ sau, thay *my-capacity-provider* bằng tên capacity provider của bạn và *800* bằng số vCPU tối đa bạn cần:

```bash
aws lambda update-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --capacity-provider-scaling-config ScalingMode=Auto,MaxVCpuCount=800
```

- `No configured instance type can satisfy function resource requirements.` Thêm một instance type lớn hơn vào danh sách instance type được phép của capacity provider, bỏ hạn chế instance type, hoặc giảm cấu hình bộ nhớ hoặc vCPU của function.

Để biết thêm về các điều khiển scaling, xem [Scaling Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md).

## 2. Vấn đề về concurrency

### 2.1. Execution environment có concurrency thấp bị throttle

**📘 Theo docs AWS**

**Vấn đề:** Function bị throttle dù vẫn còn capacity.

**Nguyên nhân:** Các execution environment có concurrency tối đa rất thấp có thể khó scale hiệu quả. Lambda Managed Instances được thiết kế cho các ứng dụng multi-concurrent.

**Giải pháp:**

- **Tăng concurrency tối đa:** Nếu các function invocation dùng rất ít CPU, tăng cài đặt concurrency tối đa lên tới 64 mỗi vCPU.

```bash
aws lambda update-function \
  --function-name ordering-api-backend \
  --capacity-provider-config '{
    "LambdaManagedInstancesCapacityProviderConfig": {
      "PerExecutionEnvironmentMaxConcurrency": 32
    }
  }'
```

- **Tối ưu code function:** Xem lại code function để giảm mức tiêu thụ CPU mỗi invocation, cho phép concurrency cao hơn.
- **Điều chỉnh bộ nhớ và vCPU của function:** Đảm bảo function có đủ tài nguyên để xử lý nhiều invocation đồng thời.

### 2.2. Vấn đề thread safety (Java runtime)

**📘 Theo docs AWS**

**Vấn đề:** Java function cho kết quả sai hoặc gặp race condition khi có tải.

**Nguyên nhân:** Nhiều thread thực thi phương thức handler cùng lúc, và trạng thái dùng chung không thread-safe.

**Giải pháp:**

- Dùng `AtomicInteger` hoặc `AtomicLong` cho bộ đếm thay vì kiểu nguyên thủy
- Thay `HashMap` bằng `ConcurrentHashMap`
- Dùng `Collections.synchronizedList()` để bọc `ArrayList`
- Dùng `ThreadLocal` cho trạng thái riêng của request
- Lấy trace ID từ đối tượng Lambda Context, không lấy từ biến môi trường

Để xem hướng dẫn chi tiết, xem tài liệu [Java runtime for Lambda Managed Instances](03-15-05-01-lambda-managed-instances-java-runtime.md).

**💡 Giải thích thêm**

`ThreadLocal` chỉ an toàn nếu bạn xóa nó khi xong request. Thread được dùng lại, nên giá trị của request trước vẫn còn đó. Ví dụ chạy được với Java 21, một thread phục vụ lần lượt request của `alice` rồi một request ẩn danh:

```java
package example;

import java.util.concurrent.Executors;

public class ThreadLocalDemo {

    private static final ThreadLocal<String> USER = new ThreadLocal<>();

    static void handleWithoutCleanup(String user) {
        if (user != null) {
            USER.set(user);
        }
        System.out.println("without cleanup: user = " + USER.get());
    }

    static void handleWithCleanup(String user) {
        try {
            if (user != null) {
                USER.set(user);
            }
            System.out.println("with cleanup:    user = " + USER.get());
        } finally {
            USER.remove();
        }
    }

    public static void main(String[] args) {
        // One worker thread serves many requests, one after another
        try (var worker = Executors.newSingleThreadExecutor()) {
            worker.submit(() -> handleWithoutCleanup("alice"));
            worker.submit(() -> handleWithoutCleanup(null)); // anonymous request
            worker.submit(USER::remove);
            worker.submit(() -> handleWithCleanup("alice"));
            worker.submit(() -> handleWithCleanup(null)); // anonymous request
        }
    }
}
```

Kết quả:

```text
without cleanup: user = alice
without cleanup: user = alice
with cleanup:    user = alice
with cleanup:    user = null
```

Dòng thứ hai là lỗi: request ẩn danh nhìn thấy dữ liệu của `alice`. Nếu được, cách đơn giản hơn là truyền dữ liệu qua tham số phương thức, không cần `ThreadLocal`.

### 2.3. Vấn đề cô lập trạng thái (Node.js runtime)

**📘 Theo docs AWS**

**Vấn đề:** Node.js function trả về dữ liệu của request khác hoặc bị hỏng dữ liệu.

**Nguyên nhân:** Biến toàn cục được dùng chung giữa các invocation đồng thời trên cùng một worker thread. Khi các thao tác async nhường quyền điều khiển, các invocation khác có thể sửa trạng thái dùng chung.

**Giải pháp:**

- Cài đặt và dùng `@aws/lambda-invoke-store` cho mọi trạng thái riêng của request
- Thay biến toàn cục bằng `InvokeStore.set()` và `InvokeStore.get()`
- Dùng tên file riêng trong `/tmp` với request ID
- Lấy trace ID bằng `InvokeStore.getXRayTraceId()` thay vì biến môi trường

Để xem hướng dẫn chi tiết, xem tài liệu [Node.js runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html).

### 2.4. Xung đột file (Python runtime)

**📘 Theo docs AWS**

**Vấn đề:** Python function đọc dữ liệu sai từ các file trong `/tmp`.

**Nguyên nhân:** Nhiều process dùng chung thư mục `/tmp`. Việc ghi đồng thời vào cùng một file có thể làm hỏng dữ liệu.

**Giải pháp:**

- Dùng tên file riêng với request ID: `/tmp/request_{context.request_id}.txt`
- Dùng khóa file với `fcntl.flock()` cho các file dùng chung
- Dọn file tạm bằng `os.remove()` sau khi dùng

Để xem hướng dẫn chi tiết, xem tài liệu [Python runtime for Lambda Managed Instances](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html).

**💡 Giải thích thêm**

Java cũng gặp vấn đề này, vì các thread đồng thời dùng chung `/tmp`. Dùng `Files.createTempFile(...)` để có tên file riêng, rồi xóa file trong `finally`.

## 3. Vấn đề về hiệu năng

### 3.1. Mức sử dụng bộ nhớ cao

**📘 Theo docs AWS**

**Vấn đề:** Function có mức sử dụng bộ nhớ cao hoặc gặp lỗi hết bộ nhớ.

**Nguyên nhân:** Mỗi request đồng thời trong Python chạy trong một process riêng với không gian bộ nhớ riêng. Tổng bộ nhớ sử dụng bằng bộ nhớ mỗi process nhân với số process đồng thời.

**Giải pháp:**

- Giám sát metric `MemoryUtilization` trong CloudWatch
- Giảm cài đặt `MaxConcurrency` nếu mức dùng bộ nhớ tiến gần giới hạn bộ nhớ của function
- Tăng mức cấp bộ nhớ của function để hỗ trợ concurrency cao hơn
- Tối ưu việc dùng bộ nhớ bằng cách load dữ liệu theo nhu cầu thay vì trong lúc khởi tạo

**💡 Giải thích thêm**

- Nguyên nhân trên là của Python. Trong Java, các request đồng thời là các thread dùng chung một heap, nên dữ liệu load lúc khởi tạo chỉ tốn bộ nhớ một lần. Phần tăng theo concurrency là các đối tượng tạo ra trong từng request.
- Tên đầy đủ của cài đặt `MaxConcurrency` là `PerExecutionEnvironmentMaxConcurrency`.

### 3.2. Hiệu năng không ổn định

**📘 Theo docs AWS**

**Vấn đề:** Hiệu năng của function thay đổi đáng kể giữa các invocation.

**Nguyên nhân:** Lambda có thể chọn các instance type khác nhau tùy theo mức sẵn có, hoặc function có thể đang chạy trên các instance có mức tài nguyên còn trống khác nhau.

**Giải pháp:**

- **Chỉ định các instance type được phép:** Nếu bạn có yêu cầu hiệu năng cụ thể, cấu hình các instance type được phép trong capacity provider để giới hạn các instance type Lambda có thể chọn.
- **Giám sát metric ở mức instance:** Theo dõi `CPUUtilization` và `MemoryUtilization` ở mức capacity provider để xác định ràng buộc tài nguyên.
- **Xem lại metric capacity:** Kiểm tra `vCPUAvailable` và `MemoryAvailable` để đảm bảo có đủ tài nguyên trên các instance.

## 4. Vấn đề về capacity provider

### 4.1. Phiên bản function không chuyển sang ACTIVE

**📘 Theo docs AWS**

**Vấn đề:** Phiên bản function vẫn ở trạng thái pending sau khi publish, hoặc trạng thái của nó thành Failed.

**Nguyên nhân:** Lambda đang khởi chạy các Managed Instance và khởi động execution environment. Quá trình này mất thời gian, đặc biệt với phiên bản function đầu tiên trên một capacity provider mới. Nếu Lambda không tạo được execution environment, việc kích hoạt thất bại.

**Giải pháp:**

Chờ Lambda hoàn tất quá trình khởi tạo. Mặc định Lambda khởi chạy ba instance để chống chịu lỗi AZ và khởi động ba execution environment trước khi đánh dấu phiên bản function là ACTIVE. Việc này thường mất vài phút.

Nếu phiên bản function vẫn pending hoặc thất bại, kiểm tra các sự kiện `FunctionLifecycle` trong system log của capacity provider. Sự kiện `Function version activation failed.` có lý do trong `stateReasonCode`. Để biết cách tìm các sự kiện này, xem [FunctionLifecycle logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md). Sau đó dùng reason code để tìm nguyên nhân:

- Nếu reason code bắt đầu bằng `FunctionError.`, các execution environment không khởi tạo được. Xem [Execution environment không khởi tạo được](#43-execution-environment-không-khởi-tạo-được).
- Nếu reason code chỉ tới một cài đặt của capacity provider, như AWS KMS key, subnet hoặc security group, sự kiện cũng chứa cài đặt đó. Sửa cài đặt, rồi cập nhật capacity provider. Để biết chi tiết, xem [Capacity provider settings in failure events](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md).
- Nếu reason code chỉ tới capacity, kiểm tra xem Lambda có khởi chạy được instance không. Xem [Instance không khởi chạy được hoặc bị thay thế](#44-instance-không-khởi-chạy-được-hoặc-bị-thay-thế) và [Function không scale quá một giới hạn](#14-function-không-scale-quá-một-giới-hạn).

### 4.2. Cập nhật cấu hình scaling của function thất bại

**📘 Theo docs AWS**

**Vấn đề:** Một bản cập nhật cấu hình scaling của phiên bản function, như số execution environment tối thiểu mới, bị thất bại.

**Nguyên nhân:** Lambda không đạt được cấu hình mới. Ví dụ, capacity provider không cho phép đủ vCPU cho mức tối thiểu mới.

**Giải pháp:**

Kiểm tra các sự kiện `FunctionLifecycle` trong system log của capacity provider. Sự kiện `Function scaling configuration update failed.` có lý do trong `lastUpdateStatusReasonCode`. Để biết cách tìm các sự kiện này, xem [FunctionLifecycle logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md). Dùng reason code giống như với các lần kích hoạt thất bại. Xem [Phiên bản function không chuyển sang ACTIVE](#41-phiên-bản-function-không-chuyển-sang-active).

Nếu reason code là `CapacityProviderScalingLimitExceeded`, mức tối thiểu mới cần nhiều vCPU hơn mức `MaxVCpuCount` của capacity provider cho phép. Tăng `MaxVCpuCount`, hoặc hạ mức tối thiểu. Để biết thêm thông tin, xem [Function không scale quá một giới hạn](#14-function-không-scale-quá-một-giới-hạn).

### 4.3. Execution environment không khởi tạo được

**📘 Theo docs AWS**

**Vấn đề:** Các execution environment thất bại hoặc bị thay liên tục, và phiên bản function không đạt số execution environment tối thiểu.

**Nguyên nhân:** Code function, một Lambda extension, container image hoặc execution role ngăn execution environment khởi tạo, hoặc việc khởi tạo lâu hơn timeout khởi tạo của function.

**Giải pháp:**

1. Kiểm tra các lỗi `ExecutionEnvironmentLifecycle` trong system log của capacity provider. Các sự kiện `Execution environment failed.` có lý do trong `reasonCode`. Để biết cách tìm các sự kiện này, xem [ExecutionEnvironmentLifecycle logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md). Để biết ý nghĩa từng reason code, xem [Execution environment failure reason codes](03-15-08-02-03-lambda-managed-instances-monitoring-system-log-events.md).
2. Mở log stream của chính function cho một execution environment thất bại. Tên log stream nằm trong field `cloudWatchLogStreamName` của sự kiện. Log của function thường chứa lỗi hoặc stack trace lúc khởi tạo.
3. Sửa nguyên nhân, rồi publish một phiên bản function mới.

### 4.4. Instance không khởi chạy được hoặc bị thay thế

**📘 Theo docs AWS**

**Vấn đề:** Lambda không khởi chạy được đủ Amazon EC2 instance cho capacity provider, hoặc Lambda terminate và thay instance ngoài dự kiến.

**Nguyên nhân:** Amazon EC2 từ chối yêu cầu khởi chạy, ví dụ vì một quota của account, thiếu capacity trong một Availability Zone, một subnet không còn địa chỉ IP trống, hoặc lỗi cấu hình mạng. Các instance trượt health check sẽ bị thay.

**Giải pháp:**

Kiểm tra các lỗi `InstanceLifecycle` trong system log của capacity provider. Mỗi sự kiện `Failed to launch` có thông báo lỗi Amazon EC2 và mã lỗi Amazon EC2 trong `errorCode`. Để biết cách tìm các sự kiện này và theo dõi một lần khởi chạy, xem [InstanceLifecycle logs](03-15-08-02-04-lambda-managed-instances-monitoring-system-logs-usage.md). Sau đó sửa nguyên nhân, dựa trên `errorCode`. Ví dụ:

- `InsufficientInstanceCapacity`: Amazon EC2 không có đủ capacity cho instance type đó trong Availability Zone đó. Lambda retry ở các Availability Zone khác và với các instance type khác. Để cho Lambda nhiều lựa chọn hơn, dùng subnet ở nhiều Availability Zone hơn. Tránh hạn chế các instance type được phép.
- `VcpuLimitExceeded`: Account của bạn đã đạt quota vCPU Amazon EC2 cho họ instance đó. Yêu cầu tăng quota. Để biết thêm thông tin, xem [Lambda Managed Instances quotas](03-15-09-lambda-managed-instances-quotas.md).
- `InsufficientFreeAddressesInSubnet`: Subnet không còn địa chỉ IP trống. Thêm các subnet có nhiều địa chỉ trống hơn vào capacity provider.
- `InvalidSubnetID.NotFound` hoặc `InvalidGroup.NotFound`: Một subnet hoặc security group trong cấu hình capacity provider không tồn tại. Cập nhật capacity provider bằng các ID hợp lệ.
- `RequestLimitExceeded`: Amazon EC2 đã throttle yêu cầu. Lambda tự động retry. Nếu lỗi vẫn tiếp diễn, kiểm tra các workload khác gọi Amazon EC2 API với tốc độ cao trong cùng account và Region.

Nếu bạn thấy `Health check failed for <instance-id>: Instance will be replaced.`, Lambda tự động thay instance đó. Nếu điều này lặp đi lặp lại, liên hệ Support.

### 4.5. Không xóa được capacity provider

**📘 Theo docs AWS**

**Vấn đề:** Bạn nhận được lỗi khi cố xóa một capacity provider.

**Nguyên nhân:** Bạn không thể xóa một capacity provider còn phiên bản function gắn với nó.

**Giải pháp:**

1. Xác định mọi phiên bản function đang dùng capacity provider bằng API `ListFunctionVersionsByCapacityProvider`.
2. Xóa hoặc cập nhật các phiên bản function đó để gỡ liên kết với capacity provider.
3. Thử xóa lại capacity provider.

### 4.6. Thông báo lỗi chung chung khi publish function

**📘 Theo docs AWS**

**Vấn đề:** Bạn gặp các thông báo lỗi chung chung như "Internal error occurred during publishing" khi publish function.

**Giải pháp:**

- **Kiểm tra quyền IAM:** Đảm bảo bạn có quyền `lambda:PassCapacityProvider` cho capacity provider bạn đang cố dùng.
- **Xác minh cấu hình capacity provider:** Xác nhận capacity provider ở trạng thái ACTIVE bằng API `GetCapacityProvider`.
- **Xem lại cấu hình VPC:** Đảm bảo các subnet và security group chỉ định trong capacity provider được cấu hình đúng và truy cập được.
- **Kiểm tra log AWS CloudTrail:** Xem log CloudTrail để có thông tin lỗi chi tiết về thao tác thất bại.
- **Kiểm tra system log của capacity provider:** Nếu phiên bản function không chuyển sang ACTIVE sau khi bạn publish, system log cho thấy lý do. Để biết thêm thông tin, xem [Phiên bản function không chuyển sang ACTIVE](#41-phiên-bản-function-không-chuyển-sang-active).

## 5. Vấn đề về giám sát và khả năng quan sát

### 5.1. Thiếu CloudWatch metric

**📘 Theo docs AWS**

**Vấn đề:** Bạn không thấy các metric mong đợi trong CloudWatch cho capacity provider hoặc function.

**Nguyên nhân:** Metric được publish mỗi 1 phút. Capacity provider hoặc function mới có thể chưa có metric ngay.

**Giải pháp:**

Chờ ít nhất 5-10 phút sau khi publish một phiên bản function rồi mới mong metric xuất hiện trong CloudWatch. Xác minh bạn đang xem đúng namespace (`AWS/Lambda`) và dimension (`CapacityProviderName`, `FunctionName` hoặc `InstanceType`).

### 5.2. Không tìm thấy CloudWatch log

**📘 Theo docs AWS**

**Vấn đề:** Function thực thi thành công, nhưng bạn không tìm thấy log trong CloudWatch Logs.

**Nguyên nhân:** Lambda Managed Instances chạy trong VPC của bạn và cần kết nối mạng để gửi log tới CloudWatch Logs. Nếu không cấu hình kết nối VPC đúng cách, function không tới được service endpoint của CloudWatch Logs.

**Giải pháp:**

Cấu hình kết nối VPC để function gửi được log tới CloudWatch Logs. Bạn có ba lựa chọn:

**Lựa chọn 1: VPC endpoint cho CloudWatch Logs (khuyến nghị cho production)**

1. Mở Amazon VPC console tại [console.aws.amazon.com/vpc/](http://console.aws.amazon.com/vpc/).
2. Trong khung điều hướng, chọn **Endpoints**.
3. Chọn **Create endpoint**.
4. Với **Service category**, chọn **AWS services**.
5. Với **Service name**, chọn `com.amazonaws.region.logs` (thay `region` bằng AWS Region của bạn).
6. Với **VPC**, chọn VPC mà capacity provider dùng.
7. Với **Subnets**, chọn các subnet nơi bạn muốn tạo endpoint network interface. Để có tính sẵn sàng cao, chọn subnet ở nhiều Availability Zone.
8. Với **Security groups**, chọn các security group cho phép traffic HTTPS đi vào (port 443) từ security group của function.
9. Bật **Private DNS** cho endpoint.
10. Chọn **Create endpoint**.

**Lựa chọn 2: Public subnet với internet gateway**

Nếu capacity provider dùng public subnet, hãy đảm bảo:

1. Một internet gateway được gắn vào VPC của bạn
2. Route table định tuyến traffic `0.0.0.0/0` tới internet gateway
3. Security group cho phép traffic HTTPS đi ra trên port 443

**Lựa chọn 3: Private subnet với NAT gateway**

Nếu capacity provider dùng private subnet, hãy đảm bảo:

1. Có một NAT gateway trong một public subnet
2. Route table của private subnet định tuyến traffic `0.0.0.0/0` tới NAT gateway
3. Route table của public subnet định tuyến traffic `0.0.0.0/0` tới một internet gateway
4. Security group cho phép traffic HTTPS đi ra trên port 443

Để xem hướng dẫn chi tiết về các lựa chọn kết nối VPC, xem [VPC connectivity for Lambda Managed Instances](03-15-06-lambda-managed-instances-networking.md).

### 5.3. Khó liên hệ log của các request đồng thời

**📘 Theo docs AWS**

**Vấn đề:** Log của các request khác nhau bị xen kẽ, khiến việc lần theo từng request khó khăn.

**Nguyên nhân:** Log xen kẽ là hành vi bình thường và tiêu chuẩn trong các hệ thống multi-concurrent.

**Giải pháp:**

- **Dùng structured logging với định dạng JSON:** Đưa request ID vào mọi câu lệnh log
- **Java:** Dùng Log4j với `ThreadContext` để tự động đưa vào request ID
- **Node.js:** Dùng `console.log()` với định dạng JSON và đưa vào `InvokeStore.getRequestId()`
- **Python:** Dùng module logging tiêu chuẩn với định dạng JSON và đưa vào `context.request_id`

Để xem hướng dẫn chi tiết, xem các trang tài liệu riêng theo runtime.

## 6. Nhận thêm trợ giúp

**📘 Theo docs AWS**

Nếu bạn vẫn gặp vấn đề sau khi thử các giải pháp này:

1. **Xem lại CloudWatch metric:** Kiểm tra metric của capacity provider và execution environment để xác định ràng buộc tài nguyên hoặc vấn đề scaling.
2. **Kiểm tra log AWS CloudTrail:** Xem log CloudTrail để có thông tin chi tiết về các lời gọi API và lỗi.
3. **Liên hệ AWS Support:** Nếu không giải quyết được vấn đề, liên hệ AWS Support kèm chi tiết về cấu hình capacity provider, cấu hình function và các thông báo lỗi cụ thể bạn gặp.

## 7. Các bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Hiểu về [scaling cho Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Giám sát Lambda Managed Instances bằng [CloudWatch metric](03-15-08-00-lambda-managed-instances-monitoring.md)
- Xem lại [best practice cho Lambda Managed Instances](03-15-10-lambda-managed-instances-best-practices.md)
