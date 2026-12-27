# Scaling Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Scaling Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-scaling.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Vòng đời scaling](#1-vòng-đời-scaling)
2. [Điều chỉnh hành vi scaling](#2-điều-chỉnh-hành-vi-scaling)
   - [2.1. Các điều khiển ở mức function](#21-các-điều-khiển-ở-mức-function)
   - [2.2. Các điều khiển ở mức capacity provider](#22-các-điều-khiển-ở-mức-capacity-provider)
3. [Cấu hình execution environment bằng AWS CLI](#3-cấu-hình-execution-environment-bằng-aws-cli)
4. [Scaling theo lịch](#4-scaling-theo-lịch)
   - [4.1. Ví dụ 1: Scale để xử lý traffic cao điểm đã lên kế hoạch](#41-ví-dụ-1-scale-để-xử-lý-traffic-cao-điểm-đã-lên-kế-hoạch)
   - [4.2. Ví dụ 2: Vô hiệu hóa trong giờ thấp điểm và kích hoạt lại](#42-ví-dụ-2-vô-hiệu-hóa-trong-giờ-thấp-điểm-và-kích-hoạt-lại)
   - [4.3. Ví dụ 3: Scale về 0 trong giờ thấp điểm](#43-ví-dụ-3-scale-về-0-trong-giờ-thấp-điểm)
5. [Scale về 0](#5-scale-về-0)
   - [5.1. Bật scale về 0](#51-bật-scale-về-0)
   - [5.2. Cách một phiên bản function scale về 0](#52-cách-một-phiên-bản-function-scale-về-0)
   - [5.3. Scale lên từ 0](#53-scale-lên-từ-0)
   - [5.4. So sánh scale về 0 với vô hiệu hóa](#54-so-sánh-scale-về-0-với-vô-hiệu-hóa)
6. [Bước tiếp theo](#6-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Lambda Managed Instances, function của bạn không scale khi có invocation đến. Thay vào đó, nó scale bất đồng bộ dựa trên các tín hiệu tiêu thụ tài nguyên. Managed Instances hiện scale dựa trên mức sử dụng CPU và độ bão hòa multi-concurrency.

**Các khác biệt chính:**

- **Lambda (default)** – Scale khi không có execution environment rảnh để xử lý invocation đến (cold start)
- **Lambda Managed Instances** – Scale bất đồng bộ dựa trên mức sử dụng CPU và độ bão hòa multi-concurrency của các execution environment

Nếu traffic của bạn tăng hơn gấp đôi trong vòng 5 phút, bạn có thể thấy throttle trong lúc Lambda tăng số instance và execution environment để đáp ứng nhu cầu.

## 1. Vòng đời scaling

**📘 Theo docs AWS**

Lambda Managed Instances dùng một kiến trúc phân tán để quản lý scaling.

**Các thành phần:**

- **Managed Instances** – Chạy trong account của bạn, ở các subnet bạn cung cấp
- **Router và Scaler** – Các thành phần dùng chung của Lambda, định tuyến invocation và quản lý scaling
- **Lambda Agent** – Chạy trên mỗi Managed Instance để quản lý vòng đời execution environment và giám sát việc tiêu thụ tài nguyên

**Cách hoạt động:**

1. Khi bạn publish một phiên bản function có capacity provider, Lambda khởi chạy các Managed Instance trong account của bạn. Mặc định, nó khởi chạy ba instance để chống chịu lỗi Availability Zone. Nó khởi động ba execution environment trước khi phiên bản function trở thành `Active`.
2. Mỗi Managed Instance có thể chạy execution environment của nhiều function dùng cùng capacity provider.
3. Khi traffic đi vào ứng dụng, các execution environment tiêu thụ tài nguyên. Lambda Agent thông báo cho Scaler, và Scaler quyết định có scale thêm execution environment hoặc Managed Instance mới hay không.
4. Router có thể gửi một invocation tới một execution environment đang tiêu thụ nhiều tài nguyên. Trong trường hợp đó, Lambda Agent trên instance đó bảo Router thử lại ở một execution environment khác.
5. Khi traffic giảm, Lambda Agent thông báo cho Scaler. Scaler sau đó giảm số execution environment và giảm số Managed Instance.

## 2. Điều chỉnh hành vi scaling

**📘 Theo docs AWS**

Bạn có thể tùy chỉnh hành vi scaling của Managed Instances thông qua năm điều khiển.

**💡 Giải thích thêm**

| Muốn | Điều khiển nên chỉnh |
| --- | --- |
| Mỗi environment nhận nhiều request hơn | 2. Concurrency tối đa |
| Sẵn sàng cho đợt tăng traffic | 3. Tăng số environment tối thiểu, hoặc 4. giảm mục tiêu CPU |
| Giảm chi phí | 4. Tăng mục tiêu CPU, hoặc 3. đặt tối thiểu là 0 |
| Cần phần cứng cụ thể | 5. Instance type |

### 2.1. Các điều khiển ở mức function

**📘 Theo docs AWS**

#### 1. Bộ nhớ và vCPU của function

Chọn kích thước bộ nhớ và mức cấp vCPU cho function. Kích thước function nhỏ nhất được hỗ trợ là 2 GB và 1 vCPU.

**Các điểm cần cân nhắc:**

- Chọn mức bộ nhớ và vCPU hỗ trợ được việc thực thi multi-concurrent của function.
- Bạn không thể cấu hình function với ít hơn 1 vCPU, vì function chạy trên Managed Instances cần hỗ trợ workload multi-concurrent.
- Bạn không thể chọn ít hơn 2 GB. Mức tối thiểu này khớp với tỷ lệ bộ nhớ trên vCPU 2:1 của các instance dòng c, vốn có tỷ lệ thấp nhất.
- Với ứng dụng Python, bạn có thể cần tỷ lệ bộ nhớ trên vCPU cao hơn, như 4:1 hoặc 8:1. Lý do là cách Python xử lý multi-concurrency.
- Nếu bạn chạy các thao tác nặng về CPU hoặc ít input/output (I/O), hãy chọn nhiều hơn một vCPU.

#### 2. Concurrency tối đa

Đặt concurrency tối đa cho mỗi execution environment.

**Hành vi mặc định:** Lambda chọn các giá trị mặc định cân bằng giữa việc tiêu thụ tài nguyên và thông lượng cho nhiều loại ứng dụng.

**Hướng dẫn điều chỉnh:**

- **Tăng concurrency** – Nếu các function invocation dùng rất ít CPU, bạn có thể tăng concurrency tối đa lên tới 64 cho mỗi vCPU.
- **Giảm concurrency** – Nếu ứng dụng của bạn tiêu thụ nhiều bộ nhớ và rất ít CPU, bạn có thể giảm concurrency tối đa.

**Quan trọng:** Lambda Managed Instances nhắm tới các ứng dụng multi-concurrent, nên các execution environment có concurrency rất thấp có thể gặp throttle khi scale. Khi một invocation tới một execution environment đã đạt giới hạn concurrency, Lambda định tuyến invocation sang nơi khác. Lambda cũng scale thêm các execution environment mới để xử lý tải. Để xác định ràng buộc tài nguyên nào gây throttle, hãy giám sát các metric về lý do throttle: `ConcurrencyThrottles`, `CPUThrottles`, `MemoryThrottles` và `DiskThrottles`. Để biết thêm về các metric này, xem [Types of metrics for Lambda Event Functions](03-10-01-02-monitoring-metrics-types.md).

#### 3. Số execution environment cho mỗi function

Đặt số execution environment tối thiểu và tối đa cho function.

**Hành vi mặc định:** Mức tối thiểu mặc định là 3 execution environment trải trên các Availability Zone, không có mức tối đa mặc định. Bạn có thể đổi cả hai giá trị sau khi tạo function.

**Hướng dẫn điều chỉnh:**

- **Đặt mức tối thiểu** – Cấp phát capacity cho traffic nền và giảm throttle trong các đợt tăng đột ngột. Các giá trị dưới 3 làm giảm khả năng dự phòng Availability Zone.
- **Đặt mức tối đa** – Giới hạn số execution environment để kiểm soát việc scale-out. Giới hạn này cũng ngăn vấn đề noisy neighbor khi nhiều function dùng chung một capacity provider.
- **Scale về 0** – Đặt mức tối thiểu là 0 và mức tối đa là một giá trị lớn hơn 0. Khi phiên bản function nhàn rỗi, Lambda dừng mọi execution environment của nó. Lambda khởi động lại một cái khi bạn invoke phiên bản function. Để biết thêm về scale về 0, xem [Scale về 0](#5-scale-về-0).
- **Vô hiệu hóa function** – Đặt cả mức tối thiểu và tối đa là 0 để vô hiệu hóa một function mà không xóa nó. Một phiên bản function đã vô hiệu hóa không scale lên khi bạn invoke nó.

Để đặt các giá trị này, dùng thao tác API `PutFunctionScalingConfig`. Để xem hướng dẫn, xem [Cấu hình execution environment bằng AWS CLI](#3-cấu-hình-execution-environment-bằng-aws-cli).

Hãy lưu ý các điểm sau khi cấu hình execution environment.

**Phạm vi qualifier**

Cấu hình scaling áp dụng cho một qualified Amazon Resource Name (ARN) của function. Nếu bạn đặt nó trên `$LATEST.PUBLISHED`, các phiên bản `$LATEST.PUBLISHED` về sau thừa hưởng nó. Nếu bạn đặt nó trên một phiên bản cụ thể, các phiên bản mới publish dùng giá trị mặc định.

**Cấu hình theo cặp**

Bạn phải đặt giá trị tối thiểu và tối đa cùng nhau. Lambda đặt lại về mặc định bất kỳ giá trị nào bạn không chỉ định. Giá trị hợp lệ cho cả `MinExecutionEnvironments` và `MaxExecutionEnvironments` nằm trong khoảng từ 0 tới 15000. Mức tối thiểu 0 với mức tối đa lớn hơn 0 cho phép phiên bản function scale về 0. Mức tối thiểu và tối đa đều là 0 sẽ vô hiệu hóa phiên bản function.

**Ảnh hưởng tới chi phí**

Scale về 0 và vô hiệu hóa áp dụng cho một phiên bản function. Lambda terminate một Amazon EC2 instance bên dưới khi nó không còn execution environment nào hoạt động. Phí instance tiếp tục cho tới khi việc terminate hoàn tất, thường mất vài phút.

### 2.2. Các điều khiển ở mức capacity provider

**📘 Theo docs AWS**

#### 4. Mục tiêu sử dụng tài nguyên

Tự chọn mục tiêu cho mức sử dụng CPU.

**Hành vi mặc định:** Lambda duy trì đủ phần dư để traffic của bạn có thể tăng gấp đôi trong vòng 5 phút mà không bị throttle.

**Các lựa chọn tối ưu:**

- Nếu workload của bạn rất ổn định hoặc ứng dụng không nhạy với throttle, bạn có thể đặt mục tiêu cao. Mục tiêu cao đạt mức sử dụng cao hơn và chi phí thấp hơn.
- Nếu bạn muốn duy trì phần dư cho các đợt tăng traffic, bạn có thể đặt mục tiêu thấp. Mục tiêu thấp cần nhiều capacity hơn.

#### 5. Chọn instance type

Đặt các instance type được phép hoặc bị loại trừ.

**Hành vi mặc định:** Lambda chọn các instance type tốt nhất cho workload của bạn. Chúng tôi khuyến nghị để Lambda Managed Instances chọn instance type. Nếu bạn hạn chế số instance type có thể dùng, tính sẵn sàng có thể thấp hơn.

**Cấu hình tùy chỉnh:**

- **Yêu cầu phần cứng cụ thể** – Đặt danh sách instance type được phép là các instance tương thích. Ví dụ, nếu ứng dụng của bạn cần băng thông mạng cao, bạn có thể chọn một số instance type dòng n.
- **Tối ưu chi phí** – Với môi trường test hoặc phát triển, bạn có thể chọn các instance type nhỏ hơn, như m7a.large.

## 3. Cấu hình execution environment bằng AWS CLI

**📘 Theo docs AWS**

Dùng lệnh `put-function-scaling-config` để đặt số execution environment tối thiểu và tối đa cho một phiên bản function.

**Để cấu hình execution environment cho một phiên bản function:**

- Chạy lệnh sau. Ví dụ này đặt tối thiểu 5 và tối đa 20 execution environment cho phiên bản `$LATEST.PUBLISHED`.

```bash
aws lambda put-function-scaling-config \
  --function-name my-lmi-function \
  --qualifier '$LATEST.PUBLISHED' \
  --function-scaling-config MinExecutionEnvironments=5,MaxExecutionEnvironments=20 \
  --region us-east-1
```

  Thay các giá trị sau:
  - `my-lmi-function` – Tên function của bạn.
  - `5` – Số execution environment tối thiểu. Để bật scale về 0, dùng 0.
  - `20` – Số execution environment tối đa. Để bật scale về 0, dùng một giá trị lớn hơn 0. Để vô hiệu hóa phiên bản function, dùng 0.
  - `us-east-1` – AWS Region của function.

  Để cấu hình một phiên bản đánh số thay vào đó, thay `$LATEST.PUBLISHED` bằng số phiên bản.

**💡 Giải thích thêm**

Phải đặt `'$LATEST.PUBLISHED'` trong dấu nháy đơn. Nếu dùng nháy kép hoặc bỏ nháy, shell coi `$LATEST` là một biến và thay nó bằng chuỗi rỗng.

## 4. Scaling theo lịch

**📘 Theo docs AWS**

Dùng [Amazon EventBridge Scheduler](https://docs.aws.amazon.com/scheduler/latest/UserGuide/managing-targets-universal.html) để điều chỉnh số execution environment tối thiểu và tối đa của function theo lịch định kỳ hoặc một lần. Scaling theo lịch hữu ích cho các pattern traffic dễ dự đoán, như scale lên trước giờ cao điểm và scale xuống trong giờ thấp điểm.

Scaling theo lịch điều chỉnh mức sàn và mức trần của số execution environment. Trong khoảng giữa tối thiểu và tối đa, Lambda vẫn scale dựa trên mức sử dụng CPU và độ bão hòa concurrency. Nếu traffic của bạn tăng hơn gấp đôi trong vòng 5 phút sau một lần scale lên theo lịch, bạn vẫn có thể thấy throttle trong lúc Lambda cấp phát capacity.

**Để thiết lập scaling theo lịch, làm theo:**

1. Tạo một execution role cho EventBridge Scheduler, hoặc dùng role có sẵn. Role phải cấp quyền gọi `lambda:PutFunctionScalingConfig` trên function của bạn.
2. Tạo một lịch với biểu thức cron hoặc rate. Đặt thao tác API `PutFunctionScalingConfig` làm universal target. Trong payload `Input`, chỉ định các giá trị `MinExecutionEnvironments` và `MaxExecutionEnvironments` mới.
3. Để đổi lại các giá trị sau đó, tạo một lịch khác với các giá trị mới. Ví dụ, tạo một lịch scale lên trước giờ cao điểm và một lịch khác scale xuống sau đó.

Các ví dụ sau cho thấy các lịch phổ biến. Trong mỗi ví dụ, thay các giá trị sau:

- `111122223333` – AWS account ID của bạn.
- `eventbridge-scheduler-role` – Tên execution role của EventBridge Scheduler.
- `my-lmi-function` – Tên function của bạn.

**💡 Giải thích thêm**

Giờ trong các ví dụ là **UTC**. Với giờ Việt Nam (UTC+7), 8:00 UTC là 15:00. Có thể thêm `--schedule-expression-timezone "Asia/Ho_Chi_Minh"` để viết lịch theo giờ Việt Nam.

### 4.1. Ví dụ 1: Scale để xử lý traffic cao điểm đã lên kế hoạch

**📘 Theo docs AWS**

Tạo hai lịch để scale lên trước giờ cao điểm và scale xuống sau đó.

Lệnh sau tạo một lịch đặt tối thiểu là 100 và tối đa là 1000 execution environment lúc 8:00 AM UTC.

```bash
aws scheduler create-schedule \
  --name "ScaleUpLambdaManagedInstances" \
  --schedule-expression "cron(0 8 * * ? *)" \
  --flexible-time-window '{"Mode": "OFF"}' \
  --target '{
    "Arn": "arn:aws:scheduler:::aws-sdk:lambda:putFunctionScalingConfig",
    "RoleArn": "arn:aws:iam::111122223333:role/eventbridge-scheduler-role",
    "Input": "{\"FunctionName\": \"my-lmi-function\", \"Qualifier\": \"$LATEST.PUBLISHED\", \"FunctionScalingConfig\": {\"MinExecutionEnvironments\": 100, \"MaxExecutionEnvironments\": 1000}}"
  }'
```

Lệnh sau tạo một lịch đặt tối thiểu là 5 và tối đa là 20 execution environment lúc 6:00 PM UTC.

```bash
aws scheduler create-schedule \
  --name "ScaleDownLambdaManagedInstances" \
  --schedule-expression "cron(0 18 * * ? *)" \
  --flexible-time-window '{"Mode": "OFF"}' \
  --target '{
    "Arn": "arn:aws:scheduler:::aws-sdk:lambda:putFunctionScalingConfig",
    "RoleArn": "arn:aws:iam::111122223333:role/eventbridge-scheduler-role",
    "Input": "{\"FunctionName\": \"my-lmi-function\", \"Qualifier\": \"$LATEST.PUBLISHED\", \"FunctionScalingConfig\": {\"MinExecutionEnvironments\": 5, \"MaxExecutionEnvironments\": 20}}"
  }'
```

### 4.2. Ví dụ 2: Vô hiệu hóa trong giờ thấp điểm và kích hoạt lại

**📘 Theo docs AWS**

Nếu bạn đặt cả `MinExecutionEnvironments` và `MaxExecutionEnvironments` là 0, Lambda vô hiệu hóa phiên bản function mà không xóa nó. Một function đã vô hiệu hóa không scale lên lại theo traffic. Để kích hoạt lại, bạn phải gọi `PutFunctionScalingConfig` với các giá trị khác 0, ví dụ từ một lịch khác.

Lệnh sau tạo một lịch vô hiệu hóa phiên bản function lúc 10:00 PM UTC bằng cách đặt tối thiểu và tối đa là 0.

```bash
aws scheduler create-schedule \
  --name "DeactivateLambdaManagedInstances" \
  --schedule-expression "cron(0 22 * * ? *)" \
  --flexible-time-window '{"Mode": "OFF"}' \
  --target '{
    "Arn": "arn:aws:scheduler:::aws-sdk:lambda:putFunctionScalingConfig",
    "RoleArn": "arn:aws:iam::111122223333:role/eventbridge-scheduler-role",
    "Input": "{\"FunctionName\": \"my-lmi-function\", \"Qualifier\": \"$LATEST.PUBLISHED\", \"FunctionScalingConfig\": {\"MinExecutionEnvironments\": 0, \"MaxExecutionEnvironments\": 0}}"
  }'
```

Lệnh sau tạo một lịch kích hoạt lại phiên bản function lúc 7:00 AM UTC với tối thiểu 10 và tối đa 20.

```bash
aws scheduler create-schedule \
  --name "ReactivateLambdaManagedInstances" \
  --schedule-expression "cron(0 7 * * ? *)" \
  --flexible-time-window '{"Mode": "OFF"}' \
  --target '{
    "Arn": "arn:aws:scheduler:::aws-sdk:lambda:putFunctionScalingConfig",
    "RoleArn": "arn:aws:iam::111122223333:role/eventbridge-scheduler-role",
    "Input": "{\"FunctionName\": \"my-lmi-function\", \"Qualifier\": \"$LATEST.PUBLISHED\", \"FunctionScalingConfig\": {\"MinExecutionEnvironments\": 10, \"MaxExecutionEnvironments\": 20}}"
  }'
```

### 4.3. Ví dụ 3: Scale về 0 trong giờ thấp điểm

**📘 Theo docs AWS**

Tạo hai lịch để giữ các execution environment chạy trong giờ làm việc và cho phép phiên bản function scale về 0 qua đêm. Khác với function đã vô hiệu hóa, một phiên bản function có thể scale về 0 vẫn phục vụ invocation trong giờ thấp điểm. Lambda throttle các invocation đầu tiên sau một khoảng nhàn rỗi trong lúc nó khởi động một execution environment.

Lệnh sau tạo một lịch cho phép phiên bản function scale về 0 lúc 10:00 PM UTC. Nó đặt tối thiểu là 0 và tối đa là 20.

```bash
aws scheduler create-schedule \
  --name "AllowScaleToZeroLambdaManagedInstances" \
  --schedule-expression "cron(0 22 * * ? *)" \
  --flexible-time-window '{"Mode": "OFF"}' \
  --target '{
    "Arn": "arn:aws:scheduler:::aws-sdk:lambda:putFunctionScalingConfig",
    "RoleArn": "arn:aws:iam::111122223333:role/eventbridge-scheduler-role",
    "Input": "{\"FunctionName\": \"my-lmi-function\", \"Qualifier\": \"$LATEST.PUBLISHED\", \"FunctionScalingConfig\": {\"MinExecutionEnvironments\": 0, \"MaxExecutionEnvironments\": 20}}"
  }'
```

Lệnh sau tạo một lịch nâng mức tối thiểu lên 10 lúc 7:00 AM UTC, với tối đa 20.

```bash
aws scheduler create-schedule \
  --name "RaiseMinimumLambdaManagedInstances" \
  --schedule-expression "cron(0 7 * * ? *)" \
  --flexible-time-window '{"Mode": "OFF"}' \
  --target '{
    "Arn": "arn:aws:scheduler:::aws-sdk:lambda:putFunctionScalingConfig",
    "RoleArn": "arn:aws:iam::111122223333:role/eventbridge-scheduler-role",
    "Input": "{\"FunctionName\": \"my-lmi-function\", \"Qualifier\": \"$LATEST.PUBLISHED\", \"FunctionScalingConfig\": {\"MinExecutionEnvironments\": 10, \"MaxExecutionEnvironments\": 20}}"
  }'
```

## 5. Scale về 0

**📘 Theo docs AWS**

Khi phiên bản function của bạn không có traffic, nó có thể scale về 0 execution environment để giảm chi phí instance trong các khoảng nhàn rỗi. Khi bạn invoke một phiên bản function đã scale về 0, Lambda khởi động một execution environment cho nó. Phiên bản function vẫn ở trạng thái `Active` trong lúc nó có 0 execution environment.

### 5.1. Bật scale về 0

**📘 Theo docs AWS**

Để bật scale về 0, đặt `MinExecutionEnvironments` là 0 và `MaxExecutionEnvironments` là một giá trị lớn hơn 0. Để tắt, đặt `MinExecutionEnvironments` là một giá trị lớn hơn 0. Để xem hướng dẫn, xem [Cấu hình execution environment bằng AWS CLI](#3-cấu-hình-execution-environment-bằng-aws-cli).

### 5.2. Cách một phiên bản function scale về 0

**📘 Theo docs AWS**

Một phiên bản function có mức tối thiểu là 0 trải qua các giai đoạn sau.

1. Khi phiên bản function trở nên active, Lambda khởi động một execution environment.
2. Khi traffic giảm, Lambda giảm số execution environment như bình thường, xuống còn một.
3. Sau khi phiên bản function không có invocation trong một khoảng thời gian, Lambda dừng execution environment cuối cùng của nó.
4. Lambda terminate một Managed Instance khi instance không chạy execution environment nào cho bất kỳ function nào trong capacity provider. Phí instance tiếp tục cho tới khi việc terminate hoàn tất, thường trong vài phút. Các instance đang chạy execution environment của function khác tiếp tục chạy.

Một phiên bản function không scale về 0 trong các trường hợp sau:

- **Execution environment cuối cùng vẫn đang dùng CPU** – Lambda chỉ giảm số execution environment khi mức sử dụng tài nguyên thấp. Function của bạn có thể chạy công việc nền giữa các invocation, như thread nền hoặc vòng lặp polling. Trong trường hợp đó, execution environment cuối cùng có thể không bao giờ bị giảm.
- **Đang có một lần deploy** – Trong lúc [rolling update hoặc chuyển traffic bằng weighted alias](03-15-04-lambda-managed-instances-deployments.md), Lambda giữ ít nhất một execution environment chạy cho mỗi phiên bản. Điều này cho phép traffic chuyển ngược lại mà không bị trễ. Phiên bản function có thể scale về 0 sau khi việc deploy hoàn tất.

### 5.3. Scale lên từ 0

**📘 Theo docs AWS**

Khi bạn invoke một phiên bản function đã scale về 0, Lambda throttle invocation đó với lỗi HTTP 429. Sau đó Lambda khởi động một execution environment. Nếu không có Managed Instance nào còn chỗ cho execution environment, Lambda khởi chạy một instance mới. Lambda throttle các invocation tới phiên bản function cho tới khi execution environment đầu tiên sẵn sàng. Việc này thường mất vài phút. Các function có thời gian khởi tạo dài có thể mất lâu hơn. Sau khi execution environment đầu tiên sẵn sàng, phiên bản function scale như bình thường.

**Khuyến nghị:**

- **Retry các invocation đồng bộ bị throttle** – Dùng exponential backoff với đủ số lần retry để bao trùm thời gian khởi động một execution environment. AWS SDK mặc định retry các lỗi throttling. Tuy nhiên, cài đặt retry mặc định có thể ngừng retry trước khi execution environment sẵn sàng.
- **Dùng scale về 0 cho các workload chấp nhận được độ trễ sau khoảng nhàn rỗi** – Ví dụ gồm môi trường phát triển và test, batch job và công cụ nội bộ. Với các workload nhạy với độ trễ, giữ mức tối thiểu ít nhất 1 execution environment. Để có dự phòng Availability Zone, giữ mức tối thiểu là 3.
- **Scale lên trước traffic dễ dự đoán** – Nếu bạn biết khi nào traffic sẽ đến, dùng [scaling theo lịch](#4-scaling-theo-lịch) để nâng mức tối thiểu trước thời điểm đó. Sau đó đặt lại mức tối thiểu là 0.

**💡 Giải thích thêm**

Khác biệt lớn với Lambda (default): ở Lambda (default), request đầu tiên sau khoảng nghỉ chỉ **chậm** (cold start). Ở đây, request đầu tiên **thất bại** với lỗi 429, và phải chờ vài phút mới gọi được.

### 5.4. So sánh scale về 0 với vô hiệu hóa

**📘 Theo docs AWS**

Khác với các phiên bản function đã vô hiệu hóa, các phiên bản function scale về 0 vẫn được tính vào quota số phiên bản function của mỗi capacity provider. Nếu bạn đạt quota này, chúng tôi khuyến nghị vô hiệu hóa hoặc xóa các phiên bản function cũ mà bạn không còn dùng. Để biết thêm về quota này, xem [Lambda Managed Instances quotas](03-15-09-lambda-managed-instances-quotas.md).

Bảng sau so sánh scale về 0 với vô hiệu hóa.

| Lựa chọn | Cấu hình | Khi nào execution environment dừng | Khi bạn invoke phiên bản function | Để phục vụ traffic trở lại |
| --- | --- | --- | --- | --- |
| Scale về 0 | MinExecutionEnvironments = 0, MaxExecutionEnvironments lớn hơn 0 | Sau một khoảng thời gian không có invocation | Lambda throttle invocation và khởi động một execution environment | Không cần làm gì |
| Vô hiệu hóa | MinExecutionEnvironments = 0, MaxExecutionEnvironments = 0 | Khi bạn áp dụng cấu hình | Lambda không khởi động execution environment | Gọi PutFunctionScalingConfig với mức tối đa lớn hơn 0 |

## 6. Bước tiếp theo

**📘 Theo docs AWS**

- Tìm hiểu về [capacity provider cho Lambda Managed Instances](03-15-02-01-lambda-managed-instances-capacity-providers.md)
- Xem lại các hướng dẫn riêng theo runtime để xử lý multi-concurrency
- Cấu hình [kết nối VPC cho capacity provider của bạn](03-15-06-lambda-managed-instances-networking.md)
- Giám sát các metric scaling để tối ưu hành vi scaling
