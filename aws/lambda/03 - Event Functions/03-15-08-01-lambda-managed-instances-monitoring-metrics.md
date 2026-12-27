# CloudWatch metrics for Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — CloudWatch metrics for Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-monitoring-metrics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các metric có sẵn](#1-các-metric-có-sẵn)
   - [1.1. Metric ở mức capacity provider](#11-metric-ở-mức-capacity-provider)
   - [1.2. Metric ở mức execution environment](#12-metric-ở-mức-execution-environment)
2. [Các metric về lý do throttle](#2-các-metric-về-lý-do-throttle)
3. [Tần suất và thời gian lưu giữ metric](#3-tần-suất-và-thời-gian-lưu-giữ-metric)
4. [Xem metric trong CloudWatch](#4-xem-metric-trong-cloudwatch)
5. [Dùng metric để tối ưu hiệu năng](#5-dùng-metric-để-tối-ưu-hiệu-năng)
6. [Các bước tiếp theo](#6-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể giám sát Lambda Managed Instances bằng CloudWatch metric. Lambda tự động publish metric lên CloudWatch để giúp bạn giám sát mức sử dụng tài nguyên, theo dõi chi phí và tối ưu hiệu năng.

## 1. Các metric có sẵn

**📘 Theo docs AWS**

Lambda Managed Instances cung cấp metric ở hai mức: mức capacity provider và mức execution environment.

### 1.1. Metric ở mức capacity provider

**📘 Theo docs AWS**

Metric ở mức capacity provider cho thấy mức sử dụng tài nguyên tổng thể trên các instance. Các metric này dùng các dimension sau:

- **CapacityProviderName** - Tên capacity provider của bạn
- **InstanceType** - EC2 instance type

Có các metric về mức sử dụng tài nguyên sau:

- **CPUUtilization** - Phần trăm sử dụng CPU trên các instance trong capacity provider
- **MemoryUtilization** - Phần trăm sử dụng bộ nhớ trên các instance trong capacity provider

Có các metric về capacity sau:

- **vCPUAvailable** - Lượng vCPU còn có thể cấp phát trên các instance (tính bằng số lượng)
- **MemoryAvailable** - Lượng bộ nhớ còn có thể cấp phát trên các instance (tính bằng byte)
- **vCPUAllocated** - Lượng vCPU trên các instance đã cấp phát cho execution environment (tính bằng số lượng)
- **MemoryAllocated** - Lượng bộ nhớ trên các instance đã cấp phát cho execution environment (tính bằng byte)

### 1.2. Metric ở mức execution environment

**📘 Theo docs AWS**

Metric ở mức execution environment cho thấy mức sử dụng tài nguyên và concurrency của từng function. Các metric này dùng các dimension sau:

- **CapacityProviderName** - Tên capacity provider của bạn
- **FunctionName** - Tên Lambda function của bạn
- **Resource** - Theo resource, xem metric cho một phiên bản cụ thể của function.

> **Lưu ý**
>
> Với Lambda Managed Instances (LMI), dimension `Resource` chỉ hỗ trợ phiên bản function. Định dạng là `<FunctionName>:<FunctionVersion>`.

**Các metric execution environment có sẵn:**

- **ExecutionEnvironmentConcurrency** - Concurrency tối đa trong một chu kỳ lấy mẫu 1 phút
- **ExecutionEnvironmentConcurrencyLimit** - Giới hạn concurrency tối đa cho mỗi execution environment
- **ExecutionEnvironmentCPUUtilization** - Phần trăm sử dụng CPU của các execution environment của function
- **ExecutionEnvironmentMemoryUtilization** - Phần trăm sử dụng bộ nhớ của các execution environment của function

## 2. Các metric về lý do throttle

**📘 Theo docs AWS**

Lambda Managed Instances phát các metric chi tiết về lý do throttle, xác định ràng buộc tài nguyên đã gây ra throttle. Với mỗi lần throttle, Lambda phát đúng một trong các metric con sau với giá trị 1, ba metric còn lại được phát với giá trị 0:

- **ConcurrencyThrottles** – Execution environment đã đạt giới hạn concurrency tối đa. Có thể xử lý bằng cách tăng [ExecutionEnvironmentMaxConcurrency](03-15-02-03-lambda-managed-instances-scaling.md) hoặc [scale execution environment mạnh hơn](03-15-02-03-lambda-managed-instances-scaling.md).
- **CPUThrottles** – Execution environment đã dùng hết tài nguyên CPU được cấp. Có thể xử lý bằng cách tăng [mức cấp vCPU](03-15-02-03-lambda-managed-instances-scaling.md) của function hoặc giảm [ExecutionEnvironmentMaxConcurrency](03-15-02-03-lambda-managed-instances-scaling.md) để hạ tải trên mỗi environment.
- **MemoryThrottles** – Execution environment đã dùng hết bộ nhớ được cấp. Có thể xử lý bằng cách tăng [mức cấp bộ nhớ](03-07-04-configuration-memory.md) của function hoặc giảm [ExecutionEnvironmentMaxConcurrency](03-15-02-03-lambda-managed-instances-scaling.md) để hạ tải trên mỗi environment.
- **DiskThrottles** – Execution environment đã dùng hết dung lượng đĩa được cấp. Có thể xử lý bằng cách tăng [ephemeral storage](03-07-05-configuration-ephemeral-storage.md) của function hoặc giảm [ExecutionEnvironmentMaxConcurrency](03-15-02-03-lambda-managed-instances-scaling.md) để hạ tải trên mỗi environment.

Lambda luôn phát metric `Throttles` tiêu chuẩn cùng với các metric con này. Dùng các metric này để hiểu vì sao function scale và có nên điều chỉnh concurrency tối đa, bộ nhớ, mức cấp vCPU hoặc cấu hình đĩa của function hay không. Để xem danh sách đầy đủ các metric của Lambda, xem [Types of metrics for Lambda Event Functions](03-10-01-02-monitoring-metrics-types.md).

**💡 Giải thích thêm**

Docs gọi cài đặt là `ExecutionEnvironmentMaxConcurrency`, nhưng tên thật trong cấu hình function là `PerExecutionEnvironmentMaxConcurrency`.

## 3. Tần suất và thời gian lưu giữ metric

**📘 Theo docs AWS**

Metric của Lambda Managed Instances được publish mỗi 1 phút và lưu giữ 15 tháng.

## 4. Xem metric trong CloudWatch

**📘 Theo docs AWS**

**Để xem metric của Lambda Managed Instances trong CloudWatch console, làm theo:**

1. Mở CloudWatch console tại [console.aws.amazon.com/cloudwatch/](https://console.aws.amazon.com/cloudwatch/).
2. Trong khung điều hướng, chọn **Metrics**.
3. Trong tab **All metrics**, chọn **AWS/Lambda**.
4. Chọn dimension của metric bạn muốn xem:
   - Với metric ở mức capacity provider, lọc theo **CapacityProviderName** và **InstanceType**
   - Với metric ở mức execution environment, lọc theo **CapacityProviderName**, **FunctionName** và **Resource**
5. Chọn các metric bạn muốn giám sát.

## 5. Dùng metric để tối ưu hiệu năng

**📘 Theo docs AWS**

Giám sát mức sử dụng CPU và bộ nhớ để hiểu function có kích thước phù hợp chưa. Mức sử dụng cao có thể cho thấy cần instance type lớn hơn hoặc tăng mức cấp bộ nhớ cho function. Theo dõi các metric concurrency để hiểu hành vi scaling và phát hiện khả năng bị throttle.

Giám sát các metric capacity để xác minh có đủ tài nguyên cho workload. Các metric **vCPUAvailable** và **MemoryAvailable** giúp bạn hiểu capacity còn lại trên các instance.

## 6. Các bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [scaling Lambda Managed Instances](03-15-02-03-lambda-managed-instances-scaling.md)
- Xem lại các hướng dẫn riêng theo runtime cho [Java](03-15-05-01-lambda-managed-instances-java-runtime.md), [Node.js](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-nodejs-runtime.html) và [Python](https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-python-runtime.html)
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
- Hiểu về [bảo mật và quyền cho Lambda Managed Instances](03-15-02-04-lambda-managed-instances-security.md)
