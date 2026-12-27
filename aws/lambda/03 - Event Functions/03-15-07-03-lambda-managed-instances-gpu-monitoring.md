# Monitoring GPU-accelerated Event Functions

> Nguồn: **AWS Lambda Developer Guide — Monitoring GPU-accelerated Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các GPU metric có sẵn](#1-các-gpu-metric-có-sẵn)
   - [1.1. GPU metric ở mức capacity provider](#11-gpu-metric-ở-mức-capacity-provider)
   - [1.2. GPU metric ở mức execution environment](#12-gpu-metric-ở-mức-execution-environment)
2. [GPU metric trong Lambda console](#2-gpu-metric-trong-lambda-console)
3. [Dùng GPU metric để tối ưu hiệu năng](#3-dùng-gpu-metric-để-tối-ưu-hiệu-năng)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này giải thích cách giám sát các GPU metric của Event Function tăng tốc GPU và dùng chúng để tối ưu hiệu năng. Lambda publish các GPU metric cho Event Function tăng tốc GPU lên Amazon CloudWatch trong namespace `AWS/Lambda`, cùng với [các metric tiêu chuẩn của Lambda Managed Instances](03-15-08-01-lambda-managed-instances-monitoring-metrics.md), để giúp bạn giám sát mức sử dụng GPU, chọn kích thước accelerator memory và theo dõi GPU capacity còn trống.

## 1. Các GPU metric có sẵn

**📘 Theo docs AWS**

Lambda cung cấp GPU metric ở mức capacity provider và mức execution environment. Lambda thu thập GPU metric từ NVIDIA Data Center GPU Manager (DCGM). Để biết thêm thông tin, xem [tài liệu NVIDIA Data Center GPU Manager](https://docs.nvidia.com/datacenter/dcgm/latest/) trên website của NVIDIA.

### 1.1. GPU metric ở mức capacity provider

**📘 Theo docs AWS**

GPU metric ở mức capacity provider cho thấy mức sử dụng và GPU capacity trên mọi instance trong capacity provider. Các metric này dùng các dimension sau:

- **CapacityProviderName** – Tên capacity provider của bạn
- **InstanceType** – EC2 instance type

Mức capacity provider gồm các metric về mức sử dụng GPU sau:

- **GPUUtilization** – Phần trăm thời gian trong chu kỳ lấy mẫu mà có một hoặc nhiều kernel đang thực thi trên GPU, tổng hợp trên mọi instance trong capacity provider. Metric này đo GPU bận bao lâu, không phải bao nhiêu phần của GPU được dùng. Một workload chạy trên một phần nhỏ số lõi GPU trong suốt chu kỳ lấy mẫu vẫn báo 100 phần trăm.
- **GPUMemoryUtilization** – Phần trăm thời gian trong chu kỳ lấy mẫu mà bộ nhớ của GPU đang được đọc hoặc ghi, tổng hợp trên mọi instance trong capacity provider. Nó không đo bao nhiêu bộ nhớ được cấp phát hoặc bị chiếm.
- **GPUMemoryUsed** – Lượng bộ nhớ GPU đang dùng trên mọi instance trong capacity provider (tính bằng byte).
- **GPUPowerUtilization** – Công suất điện GPU tiêu thụ, tính theo phần trăm giới hạn công suất của GPU, trên mọi instance trong capacity provider

Lambda cũng phát các metric sau về GPU capacity ở mức capacity provider:

- **GPUAvailable** – Số GPU trên các instance trong capacity provider chưa được gán cho execution environment nào (tính bằng số lượng)
- **GPUAllocated** – Số GPU trên các instance trong capacity provider đã được gán cho một execution environment (tính bằng số lượng)

**💡 Giải thích thêm**

Tên metric dễ gây hiểu nhầm: muốn biết VRAM sắp đầy chưa thì xem **GPUMemoryUsed**, không phải GPUMemoryUtilization.

### 1.2. GPU metric ở mức execution environment

**📘 Theo docs AWS**

GPU metric ở mức execution environment cho thấy mức sử dụng GPU của từng execution environment của một function. Chúng dùng các dimension sau:

- **CapacityProviderName** – Tên capacity provider của bạn
- **FunctionName** – Tên Lambda Event Function của bạn
- **Resource** – Với Lambda Managed Instances, dimension `Resource` chỉ hỗ trợ phiên bản function. Định dạng là `FunctionName:Version`

Lambda báo cáo các metric sau ở mức execution environment:

- **ExecutionEnvironmentGPUUtilization** – Phần trăm thời gian trong chu kỳ lấy mẫu mà có một hoặc nhiều kernel đang thực thi trên GPU, tổng hợp trên các execution environment của function. Metric này đo GPU bận bao lâu, không phải bao nhiêu phần của GPU được dùng. Một workload chạy trên một phần nhỏ số lõi GPU trong suốt chu kỳ lấy mẫu vẫn báo 100 phần trăm.
- **ExecutionEnvironmentGPUMemoryUtilization** – Phần trăm thời gian trong chu kỳ lấy mẫu mà bộ nhớ của GPU đang được đọc hoặc ghi, tổng hợp trên các execution environment của function. Nó không đo bao nhiêu bộ nhớ được cấp phát hoặc bị chiếm.
- **ExecutionEnvironmentGPUMemoryUsed** – Lượng bộ nhớ GPU mà các execution environment của function đang dùng (tính bằng byte).
- **ExecutionEnvironmentGPUPowerUtilization** – Công suất điện GPU tiêu thụ, tính theo phần trăm giới hạn công suất của GPU, cho các execution environment của function

GPU metric được publish mỗi 1 phút và lưu giữ 15 tháng, giống các metric khác của Lambda Managed Instances. Để xem chúng trong CloudWatch console, lọc namespace `AWS/Lambda` theo `CapacityProviderName` và `InstanceType` cho metric mức capacity provider, hoặc theo `CapacityProviderName`, `FunctionName` và `Resource` cho metric mức execution environment. Để biết thêm thông tin, xem [CloudWatch metrics for Lambda Managed Instances](03-15-08-01-lambda-managed-instances-monitoring-metrics.md).

## 2. GPU metric trong Lambda console

**📘 Theo docs AWS**

Lambda console hiển thị các GPU metric dưới dạng đồ thị. Trên tab Monitor của function, console hiển thị mức sử dụng GPU, mức sử dụng bộ nhớ GPU, lượng bộ nhớ GPU đã dùng và mức sử dụng điện năng GPU cho các execution environment của function. Trên tab Monitoring của capacity provider, console hiển thị cùng bốn metric đó trên các instance của capacity provider. Để xem các metric về GPU capacity, dùng [Amazon CloudWatch](https://console.aws.amazon.com/cloudwatch/) console hoặc API.

## 3. Dùng GPU metric để tối ưu hiệu năng

**📘 Theo docs AWS**

Bắt đầu với cấu hình mặc định. Để `PerExecutionEnvironmentMaxConcurrency` ở mặc định là 4, đặt `AcceleratorMemorySize` là giá trị nhỏ nhất vừa một bản sao model hoặc dữ liệu làm việc, publish phiên bản, và gửi tới nó traffic có tính đại diện. Sau đó giám sát `ExecutionEnvironmentGPUMemoryUsed` và metric `Errors` của function.

Điều chỉnh cấu hình dựa trên những gì bạn quan sát được:

- **Bộ nhớ đã dùng luôn thấp hơn accelerator memory có sẵn và `ExecutionEnvironmentGPUUtilization` thấp khi có tải** – Điều này cho thấy workload chỉ dùng một phần GPU được cấp. Tăng `PerExecutionEnvironmentMaxConcurrency` để nhiều invocation hơn dùng chung GPU. Mỗi đơn vị tăng thêm một worker process với CUDA context riêng và bản sao riêng của mọi thứ mà worker đó cấp phát trên GPU.
- **Lượng bộ nhớ GPU dùng tiến gần accelerator memory, invocation thất bại vì lỗi hết bộ nhớ, hoặc các process CUDA bị crash** – Giảm `PerExecutionEnvironmentMaxConcurrency`, hoặc tăng `AcceleratorMemorySize` để function chạy trên GPU có nhiều bộ nhớ hơn. Nếu một bản sao model chiếm phần lớn accelerator memory, đặt `PerExecutionEnvironmentMaxConcurrency` là 1, hoặc phục vụ model từ một server process. Để biết chi tiết, xem [Run one model server for all worker processes](03-15-07-02-lambda-managed-instances-gpu-scaling.md).

Giám sát mức sử dụng GPU để hiểu hành vi scaling. Metric `GPUUtilization` ở mức capacity provider là một trong các metric mà việc scaling dựa vào. So sánh nó với mức sử dụng mục tiêu để hiểu khi nào capacity provider scale.

Giám sát các metric GPU capacity để xác định capacity đã cấp phát có đủ không. `GPUAllocated` cho thấy bao nhiêu GPU trong capacity provider đang phục vụ execution environment, và `GPUAvailable` cho thấy bao nhiêu GPU đang rảnh và có thể nhận execution environment mới mà không cần khởi chạy instance. Khi `GPUAvailable` luôn bằng 0 lúc có tải, các execution environment mới phải chờ khởi chạy instance.
