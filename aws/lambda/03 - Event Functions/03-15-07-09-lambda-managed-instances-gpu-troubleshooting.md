# Troubleshooting GPU-accelerated functions on Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Troubleshooting GPU-accelerated functions on Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-gpu-troubleshooting.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vấn đề về cấu hình function](#1-vấn-đề-về-cấu-hình-function)
   - [1.1. Tạo function thất bại với InvalidParameterValueException](#11-tạo-function-thất-bại-với-invalidparametervalueexception)
   - [1.2. Publish phiên bản thất bại với IncompatibleAcceleratorInstanceTypes](#12-publish-phiên-bản-thất-bại-với-incompatibleacceleratorinstancetypes)
2. [Vấn đề về capacity provider](#2-vấn-đề-về-capacity-provider)
   - [2.1. Không đủ GPU capacity](#21-không-đủ-gpu-capacity)
3. [Vấn đề về khởi tạo](#3-vấn-đề-về-khởi-tạo)
   - [3.1. Kích hoạt thất bại với InitResourceExhausted](#31-kích-hoạt-thất-bại-với-initresourceexhausted)
   - [3.2. Khởi tạo vượt quá 15 phút](#32-khởi-tạo-vượt-quá-15-phút)
   - [3.3. Nạp model thất bại](#33-nạp-model-thất-bại)
4. [Vấn đề về concurrency](#4-vấn-đề-về-concurrency)
   - [4.1. Lỗi hết bộ nhớ trên GPU](#41-lỗi-hết-bộ-nhớ-trên-gpu)
5. [Vấn đề về hiệu năng](#5-vấn-đề-về-hiệu-năng)
   - [5.1. Thông lượng không tăng theo concurrency với workload media](#51-thông-lượng-không-tăng-theo-concurrency-với-workload-media)
   - [5.2. Hiệu năng không đồng đều giữa các execution environment](#52-hiệu-năng-không-đồng-đều-giữa-các-execution-environment)
   - [5.3. Scale-out chậm](#53-scale-out-chậm)
6. [Vấn đề về giám sát và khả năng quan sát](#6-vấn-đề-về-giám-sát-và-khả-năng-quan-sát)
   - [6.1. Mức sử dụng GPU bằng 0 trong khi function đang bận](#61-mức-sử-dụng-gpu-bằng-0-trong-khi-function-đang-bận)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này mô tả các vấn đề riêng của function tăng tốc GPU. Với các vấn đề không có ở đây, xem [Troubleshooting Lambda Managed Instances](03-15-11-lambda-managed-instances-troubleshooting.md).

Các vấn đề do cấu hình không hợp lệ của function tăng tốc GPU được báo khi bạn publish một phiên bản function. State reason của phiên bản đó cho biết nguyên nhân. Để xem state và state reason của một phiên bản, dùng lệnh sau:

```bash
aws lambda get-function-configuration \
  --function-name my-gpu-function:1 \
  --query '[State,StateReasonCode,StateReason]'
```

**💡 Giải thích thêm**

| Thấy lỗi | Xem mục |
| --- | --- |
| `InvalidParameterValueException` khi tạo function | 1.1 |
| `IncompatibleAcceleratorInstanceTypes` | 1.2 |
| `InsufficientCapacityException` | 2.1 |
| `FunctionError.InitResourceExhausted` | 3.1 |
| `CUDA out of memory` | 4.1 |

## 1. Vấn đề về cấu hình function

### 1.1. Tạo function thất bại với `InvalidParameterValueException`

**📘 Theo docs AWS**

**Vấn đề:** Bạn nhận `InvalidParameterValueException` khi tạo hoặc cập nhật một function, và lỗi yêu cầu bạn dùng capacity provider có GPU instance lớn hơn hoặc giảm accelerator memory.

**Nguyên nhân:** Không instance type nào trong capacity provider có GPU với ít nhất `AcceleratorMemorySize` bạn yêu cầu. Ví dụ, một capacity provider chỉ có các instance type G4dn, có 16 GB mỗi GPU, không thể đáp ứng yêu cầu 24 GB.

**Giải pháp:**

- **Giảm accelerator memory:** Đặt `AcceleratorMemorySize` là giá trị mà một instance type trong capacity provider cung cấp. Các giá trị được hỗ trợ là 3, 6, 12, 16, 24 và 48 GB, và bộ nhớ GPU của từng họ instance được liệt kê trong [Supported GPU instances](03-15-07-00-lambda-managed-instances-gpu.md).
- **Thêm một instance type có GPU lớn hơn:** Thêm nó vào danh sách `AllowedInstanceTypes` của capacity provider.

### 1.2. Publish phiên bản thất bại với `IncompatibleAcceleratorInstanceTypes`

**📘 Theo docs AWS**

**Vấn đề:** Publish một phiên bản thất bại với state reason code `IncompatibleAcceleratorInstanceTypes`, và thông báo nói rằng yêu cầu accelerator memory vượt quá các instance type được phép dù capacity provider có liệt kê một instance type đủ bộ nhớ GPU.

**Nguyên nhân:** Accelerator memory đủ, nhưng số vCPU thì không. Một execution environment phải vừa cả hai trên một instance type trong capacity provider. Số vCPU là `MemorySize` chia cho `ExecutionEnvironmentMemoryGiBPerVCpu`, mặc định 2 GiB mỗi vCPU, nên một function 16.384 MB cần 8 vCPU, tức mọi vCPU của `g6.2xlarge`, và không instance type nào trong danh sách đủ điều kiện.

**Giải pháp:**

- **Tăng tỷ lệ bộ nhớ trên vCPU:** Tăng `ExecutionEnvironmentMemoryGiBPerVCpu` để cùng `MemorySize` cần ít vCPU hơn. Ở 4 GiB mỗi vCPU, 16.384 MB cần 4 vCPU và vừa trên `g6.2xlarge`.

```bash
aws lambda update-function-configuration \
  --function-name my-gpu-function \
  --capacity-provider-config '{
    "LambdaManagedInstancesCapacityProviderConfig": {
      "CapacityProviderArn": "arn:aws:lambda:us-east-2:111122223333:capacity-provider:my-gpu-capacity-provider",
      "ExecutionEnvironmentMemoryGiBPerVCpu": 4.0
    }
  }'
```

- **Giảm MemorySize:** Giảm bộ nhớ của function để nó cần ít vCPU hơn.
- **Chỉ định kích thước instance lớn hơn:** Thêm các instance kích thước lớn hơn thuộc cùng họ vào danh sách `AllowedInstanceTypes` của capacity provider.

**💡 Giải thích thêm**

Công thức: số vCPU cần = `MemorySize` (GB) ÷ tỷ lệ GiB mỗi vCPU. Với 16 GB: tỷ lệ 2 → 8 vCPU (không vừa `g6.2xlarge`, vì Lambda cần chừa phần cho quản lý), tỷ lệ 4 → 4 vCPU (vừa).

## 2. Vấn đề về capacity provider

### 2.1. Không đủ GPU capacity

**📘 Theo docs AWS**

**Vấn đề:** Phiên bản thất bại với state reason báo `InsufficientCapacityException`, hoặc capacity provider ngừng scale out khi có tải.

**Nguyên nhân:** Không GPU instance type nào trong `AllowedInstanceTypes` có sẵn trong các Availability Zone của capacity provider tại thời điểm đó. Lambda thử thế hệ mới nhất trước và chuyển sang các thế hệ cũ hơn trong danh sách, và khi mọi instance type đều không có sẵn thì việc khởi chạy thất bại. GPU instance type khan hiếm hơn CPU instance type, nên điều này có thể xảy ra thường xuyên hơn với function tăng tốc GPU. Để biết thêm về việc chọn instance type, xem [Instance Type Selection](03-15-07-02-lambda-managed-instances-gpu-scaling.md).

**Giải pháp:**

- **Chỉ định nhiều instance type và Availability Zone hơn:** Thêm instance type từ nhiều thế hệ hơn, như các kích thước G6, G5 và G4dn cùng nhau, và chỉ định subnet ở nhiều Availability Zone hơn.
- **Đặt trước capacity:** Với workload production, mua một Amazon EC2 On-Demand Capacity Reservation (ODCR) cho instance type và Availability Zone khớp với capacity provider, và Lambda tự động dùng nó. Tạo reservation với instance eligibility là open. Lambda khởi chạy instance mà không nhắm tới một reservation cụ thể, nên targeted reservation không được dùng. Để biết thêm thông tin, xem [Reserve compute capacity with Amazon EC2 On-Demand Capacity Reservations](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-capacity-reservations.html).
- **Chọn Region có nhiều GPU capacity hơn:** Deploy ở một Region có đủ capacity cho các họ instance bạn cần.

## 3. Vấn đề về khởi tạo

### 3.1. Kích hoạt thất bại với `InitResourceExhausted`

**📘 Theo docs AWS**

**Vấn đề:** Phiên bản thất bại với `FunctionError.InitResourceExhausted` và một thông báo về mức tiêu thụ tài nguyên cao trong lúc khởi tạo, dù log khởi tạo của mọi worker process đều báo thành công.

**Nguyên nhân:** `MemorySize` được dùng chung giữa mọi worker process trong execution environment, và `PerExecutionEnvironmentMaxConcurrency` quyết định có bao nhiêu worker process. Mỗi worker process chạy code khởi tạo của bạn, nên lượng bộ nhớ dùng khi khởi tạo xấp xỉ bằng bộ nhớ một worker cần nhân với concurrency. Vì vậy, một function kích hoạt được ở concurrency thấp có thể vượt `MemorySize` ở concurrency cao hơn, dù log khởi tạo của từng worker báo thành công.

**Giải pháp:**

- **Tăng MemorySize:** Cho execution environment đủ bộ nhớ để mọi worker process khởi tạo cùng lúc.

```bash
aws lambda update-function-configuration \
  --function-name my-gpu-function \
  --memory-size 16384
```

- **Giảm concurrency:** Giảm `PerExecutionEnvironmentMaxConcurrency` nếu bạn không thể tăng `MemorySize`. Ít worker process khởi tạo hơn, nên tổng bộ nhớ dùng khi khởi tạo giảm.

### 3.2. Khởi tạo vượt quá 15 phút

**📘 Theo docs AWS**

**Vấn đề:** Phiên bản không trở thành `Active`, hoặc scale-out bị đình trệ, và log khởi tạo cho thấy function vẫn đang tải hoặc nạp artifact, như trọng số model, khi việc khởi tạo dừng lại.

**Nguyên nhân:** Việc khởi tạo bị giới hạn ở 15 phút, và function timeout dài hơn không kéo dài nó. Tải các artifact lớn từ internet, ví dụ một model từ repository bên thứ ba như Hugging Face Hub, hoặc pull một image rất lớn, có thể vượt giới hạn 15 phút.

**Giải pháp:**

- **Nạp artifact lớn từ Amazon S3:** Lưu trọng số model, asset để render và các artifact lớn khác trong một S3 bucket cùng Region với function. Với image vLLM của Lambda, stream trọng số vào bộ nhớ bằng cách đặt biến môi trường `VLLM_LOAD_FORMAT` là `runai_streamer`. Với image PyTorch của Lambda, đọc chúng bằng Amazon S3 Connector for PyTorch trong code khởi tạo. Để biết thêm thông tin, xem [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md).
- **Thu nhỏ image và dùng SOCI:** Để artifact lớn ngoài image và dùng SOCI để execution environment khởi động trước khi toàn bộ image được tải về. Để biết thêm về tối ưu thời gian khởi động, xem [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md).
- **Nạp artifact ở invocation đầu tiên:** Nếu việc nạp không thể xong trong giới hạn khởi tạo 15 phút, hãy nạp artifact trong handler ở invocation đầu tiên. Invocation bị giới hạn bởi function timeout, không phải giới hạn khởi tạo, nên hãy đặt function timeout đủ bao trùm việc nạp.

### 3.3. Nạp model thất bại

**📘 Theo docs AWS**

**Vấn đề:** Việc khởi tạo thất bại hoặc đình trệ khi nạp model, với `MODEL_ID` đặt là một model ID trên repository bên thứ ba, như Hugging Face Hub, hoặc là một S3 prefix.

**Nguyên nhân:** Đường mạng tới nguồn model bị chặn, hoặc ephemeral storage quá nhỏ. Tải từ repository bên thứ ba cần truy cập internet đi ra từ các subnet của capacity provider và đủ ephemeral storage để chứa model trong `/tmp`. Nạp từ S3 cần một đường đi từ VPC của capacity provider tới Amazon S3 và một execution role có `s3:GetObject` trên các object và `s3:ListBucket` trên bucket, vì Run:ai Model Streamer và Amazon S3 Connector for PyTorch đọc mọi object dưới prefix bằng credential của function.

**Giải pháp:**

- **Nạp model từ Amazon S3:** Với function production, copy model vào một S3 bucket trong Region của function một lần và đặt `MODEL_ID` là S3 prefix. Để biết thêm về chạy workload inference, xem [Run inference workloads on GPU-accelerated functions](03-15-07-06-lambda-managed-instances-gpu-inference.md).
- **Kiểm tra execution role:** Với model trong Amazon S3, cấp cho role `s3:GetObject` và `s3:ListBucket` trên prefix. Việc tải từ repository bên thứ ba không dùng execution role.
- **Xem lại cấu hình VPC:** Cho các subnet của capacity provider một đường đi tới Amazon S3 hoặc tới internet, tùy nguồn bạn nạp model. Để biết thêm thông tin, xem [Networking for Lambda Managed Instances](03-15-06-lambda-managed-instances-networking.md).

## 4. Vấn đề về concurrency

### 4.1. Lỗi hết bộ nhớ trên GPU

**📘 Theo docs AWS**

**Vấn đề:** Framework của ứng dụng báo lỗi hết bộ nhớ, hoặc function xử lý ít invocation đồng thời hơn mức `PerExecutionEnvironmentMaxConcurrency` cho phép, và `ExecutionEnvironmentGPUMemoryUsed` gần bằng accelerator memory bạn yêu cầu. Lambda không báo lỗi hết bộ nhớ GPU; framework của bạn báo, nên nội dung lỗi phụ thuộc vào framework. Ví dụ, PyTorch ném `torch.OutOfMemoryError: CUDA out of memory`, CuPy ném `cupy.cuda.memory.OutOfMemoryError`, và trạng thái CUDA bên dưới là `CUDA_ERROR_OUT_OF_MEMORY`. Để tìm chúng, tìm trong log của function các chuỗi `out of memory` và `OutOfMemoryError`.

**Nguyên nhân:** Mỗi worker process giữ CUDA context riêng và bản sao riêng của dữ liệu mà nó cấp phát trên GPU, như một model. Vì vậy lượng bộ nhớ GPU dùng tăng tỷ lệ với `PerExecutionEnvironmentMaxConcurrency`. Một model vừa trong accelerator memory một lần sẽ không vừa khi mỗi worker process nạp bản sao riêng.

**Giải pháp:**

- **Giảm concurrency:** Giảm `PerExecutionEnvironmentMaxConcurrency`, hoặc đặt nó là 1 nếu hai bản sao của những gì một invocation cấp phát không vừa trong accelerator memory.
- **Tăng accelerator memory:** Tăng `AcceleratorMemorySize` để function chạy trên GPU có nhiều bộ nhớ hơn.
- **Dùng chung một bản sao model:** Phục vụ model từ một inference server process để mọi worker process dùng cùng một bản sao. Các image vLLM và SGLang hoạt động theo cách này để tránh nạp mỗi worker một bản sao: server giữ model và các worker process chuyển tiếp request tới nó. Để biết thêm thông tin, xem [Scaling and concurrency](03-15-07-02-lambda-managed-instances-gpu-scaling.md).

## 5. Vấn đề về hiệu năng

### 5.1. Thông lượng không tăng theo concurrency với workload media

**📘 Theo docs AWS**

**Vấn đề:** Tăng `PerExecutionEnvironmentMaxConcurrency` trên một function transcode hoặc render làm thời lượng mỗi invocation tăng gần như tỷ lệ với số file được xử lý cùng lúc, nên một lô file không xong sớm hơn.

**Nguyên nhân:** Các engine encoder, decoder và đồ họa xử lý từng session một từ hàng đợi phần cứng, nên các invocation đồng thời tranh nhau cùng một engine. Concurrency vẫn có ích nhờ cho việc tải về, upload và phần việc CPU của một invocation chạy chồng lên việc GPU của invocation khác, nhưng nó không nhân thông lượng của engine lên.

**Giải pháp:**

- **Đặt concurrency để tối ưu thời gian xử lý cả lô:** Đo tổng thời gian cho một lô file thay vì thời lượng của một invocation, và chọn mức concurrency mà tại đó thời gian của lô ngừng cải thiện.
- **Scale ngang ra nhiều execution environment hơn:** Để xử lý nhiều file song song hơn, hãy để capacity provider scale out ra nhiều execution environment thay vì tăng concurrency thêm nữa.

### 5.2. Hiệu năng không đồng đều giữa các execution environment

**📘 Theo docs AWS**

**Vấn đề:** Cùng một invocation chạy nhanh hơn rõ rệt ở một số execution environment so với những cái khác.

**Nguyên nhân:** Khi thế hệ mới nhất trong `AllowedInstanceTypes` không có sẵn, Lambda chuyển sang các thế hệ cũ hơn, nên các execution environment của cùng một phiên bản function có thể chạy trên các GPU khác nhau, ví dụ L4 trên G6 và T4 trên G4dn. Trên các instance G6f và Gr6f, các engine encoder, decoder và đồ họa của GPU vật lý được dùng chung với các EC2 instance khác, nên thông lượng cũng thay đổi theo tải của chúng.

**Giải pháp:**

- **Hạn chế instance type:** Nếu hiệu năng đồng đều quan trọng hơn tính sẵn sàng, giới hạn `AllowedInstanceTypes` ở một thế hệ và đặt trước capacity cho nó bằng Amazon EC2 On-Demand Capacity Reservation.
- **Không dùng instance type có GPU một phần:** Với workload encoder, decoder và đồ họa, loại các instance type G6f và Gr6f khỏi `AllowedInstanceTypes` để execution environment chạy trên GPU nguyên.
- **Giám sát theo instance type:** Dùng dimension `InstanceType` của các GPU metric ở mức capacity provider để xem những instance type nào đang được dùng.

### 5.3. Scale-out chậm

**📘 Theo docs AWS**

**Vấn đề:** Khi traffic tăng vọt, các execution environment mới mất vài phút mới bắt đầu phục vụ invocation, và trong lúc đó invocation bị throttle.

**Nguyên nhân:** Một execution environment mới trên một instance mới phải chờ instance khởi chạy, chờ image được pull và chờ code khởi tạo chạy. GPU image lớn, và việc khởi tạo thường nạp các artifact lớn như model. Vì vậy function tăng tốc GPU scale out chậm hơn các Event Function khác trên Lambda Managed Instances.

**Giải pháp:**

- **Rút ngắn việc khởi tạo:** Để artifact lớn ngoài image, stream trọng số model từ Amazon S3 cùng Region, và dùng SOCI. Để biết thêm về tối ưu thời gian khởi động, xem [Optimizing startup time for GPU-accelerated functions](03-15-07-05-lambda-managed-instances-gpu-startup.md).
- **Giảm mục tiêu sử dụng GPU:** Mục tiêu thấp hơn khiến Lambda scale out sớm hơn. Để biết thêm thông tin, xem [How GPU scaling works](03-15-07-02-lambda-managed-instances-gpu-scaling.md).
- **Làm nóng trước capacity:** Với các đợt tăng traffic đã lên kế hoạch, tăng trước `MinExecutionEnvironments` cho phiên bản bằng API `PutFunctionScalingConfig`, để Lambda khởi động các execution environment trước khi traffic đến. Để biết thêm thông tin, xem [Troubleshooting Lambda Managed Instances](03-15-11-lambda-managed-instances-troubleshooting.md).

## 6. Vấn đề về giám sát và khả năng quan sát

### 6.1. Mức sử dụng GPU bằng 0 trong khi function đang bận

**📘 Theo docs AWS**

**Vấn đề:** `GPUUtilization` và `ExecutionEnvironmentGPUUtilization` luôn gần bằng 0 trong khi một function transcode hoặc render đang xử lý invocation.

**Nguyên nhân:** Các metric này đo thời gian các lõi tính toán của GPU bận. Encoder và decoder video và pipeline đồ họa là các engine riêng trên GPU, và hoạt động của chúng không được tính vào mức sử dụng tính toán, nên các metric này ở mức thấp trong khi các engine đó đang được dùng hết.

**Giải pháp:** Đây là hành vi bình thường. Dùng metric `Duration` của function để hiểu thông lượng cho workload encoder, decoder và đồ họa.
