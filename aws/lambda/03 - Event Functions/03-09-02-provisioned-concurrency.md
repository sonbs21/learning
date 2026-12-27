# Configuring provisioned concurrency for an Event Function

> Nguồn: **AWS Lambda Developer Guide — Configuring provisioned concurrency for an Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/provisioned-concurrency.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cấu hình provisioned concurrency](#1-cấu-hình-provisioned-concurrency)
2. [Ước lượng chính xác provisioned concurrency cần cho Event Function](#2-ước-lượng-chính-xác-provisioned-concurrency-cần-cho-event-function)
3. [Tối ưu code Event Function khi dùng provisioned concurrency](#3-tối-ưu-code-event-function-khi-dùng-provisioned-concurrency)
4. [Dùng biến môi trường để xem và điều khiển hành vi provisioned concurrency](#4-dùng-biến-môi-trường-để-xem-và-điều-khiển-hành-vi-provisioned-concurrency)
5. [Hiểu hành vi logging và tính phí với provisioned concurrency](#5-hiểu-hành-vi-logging-và-tính-phí-với-provisioned-concurrency)
6. [Dùng Application Auto Scaling để tự động quản lý provisioned concurrency](#6-dùng-application-auto-scaling-để-tự-động-quản-lý-provisioned-concurrency)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong Lambda, [concurrency](03-09-00-lambda-concurrency.md) là số request in-flight mà Event Function đang xử lý. Có hai loại kiểm soát concurrency:

- Reserved concurrency – Đặt cả số concurrent instance tối đa lẫn tối thiểu cấp cho Event Function. Khi một Event Function có reserved concurrency, không Event Function nào khác dùng được phần concurrency đó. Reserved concurrency hữu ích để bảo đảm các function quan trọng nhất luôn có đủ concurrency xử lý request đến. Ngoài ra, reserved concurrency có thể dùng để giới hạn concurrency, tránh làm quá tải tài nguyên downstream, như kết nối database. Reserved concurrency đóng vai trò vừa là cận dưới vừa là cận trên: nó dành riêng capacity đã chỉ định cho function, đồng thời ngăn function scale vượt giới hạn đó. Cấu hình reserved concurrency cho function không phát sinh thêm phí.
- Provisioned concurrency – Số execution environment được khởi tạo trước, cấp cho Event Function. Các execution environment này sẵn sàng phản hồi ngay các function request đến. Provisioned concurrency hữu ích để giảm độ trễ cold start của function, và được thiết kế để function có sẵn với thời gian phản hồi ở mức hai chữ số mili giây. Nói chung, các workload tương tác hưởng lợi nhiều nhất từ tính năng này. Đó là các ứng dụng có user khởi tạo request, như web application và mobile application, và nhạy cảm nhất với độ trễ. Các workload bất đồng bộ, như pipeline xử lý dữ liệu, thường ít nhạy cảm với độ trễ hơn nên thường không cần provisioned concurrency. Cấu hình provisioned concurrency phát sinh thêm phí cho AWS account.

Chủ đề này trình bày chi tiết cách quản lý và cấu hình provisioned concurrency. Để xem tổng quan khái niệm về hai loại kiểm soát concurrency này, xem [Reserved concurrency and provisioned concurrency](03-09-00-lambda-concurrency.md). Để biết thêm về cách cấu hình reserved concurrency, xem [Configuring reserved concurrency for an Event Function](03-09-01-configuration-concurrency.md).

> **Lưu ý**
>
> Các Lambda Event Function gắn với Amazon MQ event source mapping có mức concurrency tối đa mặc định. Với Apache Active MQ, số concurrent instance tối đa là 5. Với Rabbit MQ, số concurrent instance tối đa là 1. Đặt reserved concurrency hoặc provisioned concurrency cho Event Function không thay đổi các giới hạn này. Để yêu cầu tăng mức concurrency tối đa mặc định khi dùng Amazon MQ, liên hệ Support.

## 1. Cấu hình provisioned concurrency

**📘 Theo docs AWS**

Bạn có thể cấu hình thiết lập provisioned concurrency cho Lambda Event Function bằng Lambda console hoặc Lambda API.

**Để cấp provisioned concurrency cho Event Function (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function mà bạn muốn cấp provisioned concurrency.
3. Chọn **Configuration** rồi chọn **Concurrency**.
4. Trong **Provisioned concurrency configurations**, chọn **Add configuration**.
5. Chọn loại qualifier, và alias hoặc version.

   > **Lưu ý**
   >
   > Bạn không thể dùng provisioned concurrency với version $LATEST của bất kỳ Event Function nào.
   >
   > Nếu Event Function có event source, hãy bảo đảm event source đó trỏ tới đúng Event Function alias hoặc version. Nếu không, Event Function sẽ không dùng các environment provisioned concurrency.
6. Nhập một số trong **Provisioned concurrency**.
7. Chọn **Save**.

Bạn có thể cấu hình tối đa bằng **Unreserved account concurrency** trong account, trừ 100. 100 đơn vị concurrency còn lại dành cho các Event Function không dùng reserved concurrency. Ví dụ, nếu account có giới hạn concurrency là 1.000, và bạn chưa gán reserved concurrency hay provisioned concurrency nào cho các Event Function khác, bạn có thể cấu hình tối đa 900 đơn vị provisioned concurrency cho một Event Function duy nhất.

![Lỗi xảy ra nếu bạn cố cấp quá nhiều provisioned concurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/provisioned-concurrency-over-limit.png)

Cấu hình provisioned concurrency cho một Event Function có ảnh hưởng tới pool concurrency có sẵn cho các Event Function khác. Chẳng hạn, nếu bạn cấu hình 100 đơn vị provisioned concurrency cho `function-a`, các Event Function khác trong account phải dùng chung 900 đơn vị concurrency còn lại. Điều này đúng kể cả khi `function-a` không dùng hết 100 đơn vị.

Bạn có thể cấp cả reserved concurrency lẫn provisioned concurrency cho cùng một Event Function. Khi đó, provisioned concurrency không được vượt reserved concurrency.

Giới hạn này áp dụng cả với các Event Function version. Provisioned concurrency tối đa bạn gán được cho một Event Function version cụ thể bằng reserved concurrency của Event Function trừ đi provisioned concurrency trên các Event Function version khác.

Để cấu hình provisioned concurrency bằng Lambda API, dùng các thao tác API sau.

- [PutProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_PutProvisionedConcurrencyConfig.html)
- [GetProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_GetProvisionedConcurrencyConfig.html)
- [ListProvisionedConcurrencyConfigs](https://docs.aws.amazon.com/lambda/latest/api/API_ListProvisionedConcurrencyConfigs.html)
- [DeleteProvisionedConcurrencyConfig](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteProvisionedConcurrencyConfig.html)

Ví dụ, để cấu hình provisioned concurrency bằng AWS Command Line Interface (CLI), dùng lệnh `put-provisioned-concurrency-config`. Lệnh sau cấp 100 đơn vị provisioned concurrency cho alias `BLUE` của một Event Function tên `my-function`:

```
aws lambda put-provisioned-concurrency-config --function-name my-function \
  --qualifier BLUE \
  --provisioned-concurrent-executions 100
```

Bạn sẽ thấy output tương tự như sau:

```
{
  "Requested ProvisionedConcurrentExecutions": 100,
  "Allocated ProvisionedConcurrentExecutions": 0,
  "Status": "IN_PROGRESS",
  "LastModified": "2023-01-21T11:30:00+0000"
}
```

## 2. Ước lượng chính xác provisioned concurrency cần cho Event Function

**📘 Theo docs AWS**

Bạn có thể xem concurrency metric của bất kỳ Event Function đang hoạt động nào bằng [CloudWatch metric](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/working_with_metrics.html). Cụ thể, metric `ConcurrentExecutions` cho biết số concurrent invocation của các Event Function trong account.

![Đồ thị cho thấy concurrency của một Event Function theo thời gian.](https://docs.aws.amazon.com/lambda/latest/dg/images/concurrency-concurrent-executions-metrics.png)

Đồ thị trên cho thấy Event Function này phục vụ trung bình từ 5 tới 10 request đồng thời tại bất kỳ thời điểm nào, và đạt đỉnh 20 request. Giả sử trong account còn nhiều Event Function khác. **Nếu Event Function này quan trọng với ứng dụng và bạn cần response độ trễ thấp ở mọi invocation**, cấu hình ít nhất 20 đơn vị provisioned concurrency.

Nhớ rằng bạn cũng có thể [tính concurrency](03-09-00-lambda-concurrency.md) bằng công thức sau:

```
Concurrency = (average requests per second) * (average request duration in seconds)
```

Để ước lượng bạn cần bao nhiêu concurrency, nhân số request trung bình mỗi giây với thời gian xử lý trung bình của một request tính bằng giây. Bạn có thể ước lượng số request trung bình mỗi giây bằng metric `Invocation`, và thời gian xử lý trung bình tính bằng giây bằng metric `Duration`.

Khi cấu hình provisioned concurrency, Lambda gợi ý thêm 10% dự phòng trên lượng concurrency mà Event Function thường cần. Ví dụ, nếu Event Function thường đạt đỉnh 200 request đồng thời, đặt provisioned concurrency là 220 (200 request đồng thời + 10% = 220 provisioned concurrency).

## 3. Tối ưu code Event Function khi dùng provisioned concurrency

**📘 Theo docs AWS**

Nếu bạn dùng provisioned concurrency, hãy cân nhắc sắp xếp lại code Event Function để tối ưu cho độ trễ thấp. Với Event Function dùng provisioned concurrency, Lambda chạy mọi code khởi tạo, như load thư viện và khởi tạo client, trong lúc cấp phát. Vì vậy, nên chuyển càng nhiều phần khởi tạo ra ngoài main handler của Event Function càng tốt, để tránh ảnh hưởng tới độ trễ lúc thực sự gọi Event Function. Ngược lại, khởi tạo thư viện hoặc client bên trong code main handler nghĩa là Event Function phải chạy phần này mỗi lần được gọi (điều này xảy ra bất kể bạn có dùng provisioned concurrency hay không).

Với on-demand invocation, Lambda có thể phải chạy lại code khởi tạo mỗi khi Event Function gặp cold start. Với các Event Function như vậy, bạn có thể chọn hoãn khởi tạo một khả năng cụ thể cho tới khi Event Function cần nó. Ví dụ, xét luồng điều khiển sau của một Lambda handler:

```
def handler(event, context):
    ...
    if ( some_condition ):
        // Initialize CLIENT_A to perform a task
    else:
        // Do nothing
```

Trong ví dụ trên, thay vì khởi tạo `CLIENT_A` bên ngoài main handler, lập trình viên khởi tạo nó bên trong câu lệnh `if`. Bằng cách này, Lambda chỉ chạy đoạn code đó nếu `some_condition` được thỏa. Nếu bạn khởi tạo `CLIENT_A` bên ngoài main handler, Lambda chạy đoạn code đó ở mọi cold start. Điều này có thể làm tăng tổng độ trễ.

Bạn có thể đo cold start khi Lambda scale lên bằng cách thêm giám sát X-Ray vào Event Function. Event Function dùng provisioned concurrency không có hành vi cold start, vì execution environment được chuẩn bị trước khi gọi. Tuy nhiên, provisioned concurrency phải được áp dụng cho một [version hoặc alias cụ thể](03-07-15-configuration-versions.md) của Event Function, không phải version $LATEST. Trong trường hợp bạn vẫn thấy hành vi cold start, hãy bảo đảm bạn đang gọi đúng version hoặc alias đã cấu hình provisioned concurrency.

**💡 Giải thích thêm**

| | Dùng provisioned concurrency | Chạy on-demand |
| --- | --- | --- |
| Code khởi tạo chạy lúc nào | Lúc cấp phát, trước khi có request | Lúc cold start, khi request đang chờ |
| Nên đặt phần khởi tạo ở đâu | Đưa ra ngoài handler nhiều nhất có thể | Phần hiếm khi dùng thì hoãn tới lúc cần |

## 4. Dùng biến môi trường để xem và điều khiển hành vi provisioned concurrency

**📘 Theo docs AWS**

Event Function có thể dùng hết provisioned concurrency của nó. Lambda dùng các instance on-demand để xử lý phần traffic vượt quá. Để xác định loại khởi tạo Lambda đã dùng cho một environment cụ thể, kiểm tra giá trị biến môi trường `AWS_LAMBDA_INITIALIZATION_TYPE`.

Biến này có hai giá trị có thể: `provisioned-concurrency` hoặc `on-demand`. Giá trị của `AWS_LAMBDA_INITIALIZATION_TYPE` là bất biến và giữ nguyên trong suốt vòng đời của environment. Để kiểm tra giá trị một biến môi trường trong code Event Function, xem [Retrieving Lambda environment variables](03-07-08-00-configuration-envvars.md).

Nếu bạn dùng runtime .NET 8, bạn có thể cấu hình biến môi trường `AWS_LAMBDA_DOTNET_PREJIT` để cải thiện độ trễ của Event Function, kể cả khi chúng không dùng provisioned concurrency. Runtime .NET biên dịch và khởi tạo kiểu lazy cho từng thư viện mà code gọi lần đầu. Do đó, invocation đầu tiên của Lambda Event Function có thể mất nhiều thời gian hơn các lần sau. Để giảm điều này, bạn có thể chọn một trong ba giá trị cho `AWS_LAMBDA_DOTNET_PREJIT`:

- `ProvisionedConcurrency`: Lambda thực hiện biên dịch JIT trước (ahead-of-time) cho mọi environment dùng provisioned concurrency. Đây là giá trị mặc định.
- `Always`: Lambda thực hiện biên dịch JIT trước cho mọi environment, kể cả khi Event Function không dùng provisioned concurrency.
- `Never`: Lambda tắt biên dịch JIT trước cho mọi environment.

## 5. Hiểu hành vi logging và tính phí với provisioned concurrency

**📘 Theo docs AWS**

Với các environment provisioned concurrency, code khởi tạo của Event Function chạy trong lúc cấp phát, và chạy lại định kỳ khi Lambda tái chế các instance environment. Lambda tính phí khởi tạo kể cả khi instance environment không bao giờ xử lý request nào. Provisioned concurrency chạy liên tục và được tính phí riêng, tách khỏi chi phí khởi tạo và chi phí invocation. Để biết thêm chi tiết, xem [AWS Lambda Pricing](https://aws.amazon.com/lambda/pricing/).

Khi bạn cấu hình Lambda Event Function với provisioned concurrency, Lambda khởi tạo trước execution environment đó để nó có sẵn trước các invocation request. Lambda ghi [field Init Duration](03-01-01-02-lambda-runtime-environment.md) của Event Function trong một log event [platform-initReport](03-17-04-02-telemetry-schema-reference.md) ở định dạng log JSON mỗi lần environment được khởi tạo. Để thấy log event này, cấu hình [JSON log level](03-10-02-01-monitoring-cloudwatchlogs-logformat.md) ở mức ít nhất là `INFO`. Bạn cũng có thể dùng [Telemetry API](03-17-04-01-telemetry-api-reference.md) để đọc các platform event có báo field Init Duration.

## 6. Dùng Application Auto Scaling để tự động quản lý provisioned concurrency

**📘 Theo docs AWS**

Bạn có thể dùng Application Auto Scaling để quản lý provisioned concurrency theo lịch hoặc theo mức sử dụng. Nếu Event Function nhận traffic có quy luật dự đoán được, dùng scheduled scaling. Nếu bạn muốn Event Function duy trì một tỷ lệ sử dụng cụ thể, dùng target tracking scaling policy.

> **Lưu ý**
>
> Nếu bạn dùng Application Auto Scaling để quản lý provisioned concurrency của Event Function, hãy bảo đảm bạn [cấu hình một giá trị provisioned concurrency ban đầu](#1-cấu-hình-provisioned-concurrency) trước. Nếu Event Function không có giá trị provisioned concurrency ban đầu, Application Auto Scaling có thể không xử lý đúng việc scale Event Function.

### 6.1 Scheduled scaling

**📘 Theo docs AWS**

Với Application Auto Scaling, bạn có thể tự đặt lịch scale theo những thay đổi tải dự đoán được. Để xem thêm thông tin và ví dụ, xem [Scheduled scaling for Application Auto Scaling](https://docs.aws.amazon.com/autoscaling/application/userguide/application-auto-scaling-scheduled-scaling.html) trong Application Auto Scaling User Guide, và [Scheduling AWS Lambda Provisioned Concurrency for recurring peak usage](https://aws.amazon.com/blogs/compute/scheduling-aws-lambda-provisioned-concurrency-for-recurring-peak-usage/) trên AWS Compute Blog.

### 6.2 Target tracking

**📘 Theo docs AWS**

Với target tracking, Application Auto Scaling tạo và quản lý một tập CloudWatch alarm dựa trên cách bạn định nghĩa scaling policy. Khi các alarm này kích hoạt, Application Auto Scaling tự động điều chỉnh số environment được cấp bằng provisioned concurrency. Dùng target tracking cho các ứng dụng có traffic không theo quy luật dự đoán được.

Để scale provisioned concurrency bằng target tracking, dùng các thao tác Application Auto Scaling API `RegisterScalableTarget` và `PutScalingPolicy`. Ví dụ, nếu bạn dùng AWS Command Line Interface (CLI), làm theo các bước sau:

1. Đăng ký alias của một Event Function làm scaling target. Ví dụ sau đăng ký alias BLUE của một Event Function tên `my-function`:

```
aws application-autoscaling register-scalable-target --service-namespace lambda \
    --resource-id function:my-function:BLUE --min-capacity 1 --max-capacity 100 \
    --scalable-dimension lambda:function:ProvisionedConcurrency
```

2. Áp dụng một scaling policy cho target. Ví dụ sau cấu hình Application Auto Scaling điều chỉnh cấu hình provisioned concurrency của một alias để giữ mức sử dụng gần 70 phần trăm, nhưng bạn có thể áp dụng bất kỳ giá trị nào từ 10% tới 90%.

```
aws application-autoscaling put-scaling-policy \
    --service-namespace lambda \
    --scalable-dimension lambda:function:ProvisionedConcurrency \
    --resource-id function:my-function:BLUE \
    --policy-name my-policy \
    --policy-type TargetTrackingScaling \
    --target-tracking-scaling-policy-configuration '{ "TargetValue": 0.7, "PredefinedMetricSpecification": { "PredefinedMetricType": "LambdaProvisionedConcurrencyUtilization" }}'
```

Bạn sẽ thấy output tương tự như sau:

```
{
    "PolicyARN": "arn:aws:autoscaling:us-east-2:123456789012:scalingPolicy:12266dbb-1524-xmpl-a64e-9a0a34b996fa:resource/lambda/function:my-function:BLUE:policyName/my-policy",
    "Alarms": [
        {
            "AlarmName": "TargetTracking-function:my-function:BLUE-AlarmHigh-aed0e274-xmpl-40fe-8cba-2e78f000c0a7",
            "AlarmARN": "arn:aws:cloudwatch:us-east-2:123456789012:alarm:TargetTracking-function:my-function:BLUE-AlarmHigh-aed0e274-xmpl-40fe-8cba-2e78f000c0a7"
        },
        {
            "AlarmName": "TargetTracking-function:my-function:BLUE-AlarmLow-7e1a928e-xmpl-4d2b-8c01-782321bc6f66",
            "AlarmARN": "arn:aws:cloudwatch:us-east-2:123456789012:alarm:TargetTracking-function:my-function:BLUE-AlarmLow-7e1a928e-xmpl-4d2b-8c01-782321bc6f66"
        }
    ]
}
```

Application Auto Scaling tạo hai alarm trong CloudWatch. Alarm thứ nhất kích hoạt khi mức sử dụng provisioned concurrency liên tục vượt 70%. Khi điều này xảy ra, Application Auto Scaling cấp thêm provisioned concurrency để giảm mức sử dụng. Alarm thứ hai kích hoạt khi mức sử dụng liên tục thấp hơn 63% (90 phần trăm của target 70%). Khi điều này xảy ra, Application Auto Scaling giảm provisioned concurrency của alias.

> **Lưu ý**
>
> Lambda chỉ phát ra metric `ProvisionedConcurrencyUtilization` khi Event Function đang hoạt động và nhận request. Trong những khoảng thời gian không hoạt động, không có metric nào được phát ra, và các auto-scaling alarm chuyển sang state `INSUFFICIENT_DATA`. Do đó, Application Auto Scaling sẽ không điều chỉnh được provisioned concurrency của Event Function. Điều này có thể dẫn tới khoản phí bất ngờ.

Trong ví dụ sau, một Event Function scale giữa mức provisioned concurrency tối thiểu và tối đa dựa trên mức sử dụng.

![Autoscale provisioned concurrency bằng target tracking của Application Auto Scaling.](https://docs.aws.amazon.com/lambda/latest/dg/images/features-scaling-provisioned-auto.png)

**Chú giải**

- ![Đường màu cam = các instance Event Function.](https://docs.aws.amazon.com/lambda/latest/dg/images/features-scaling-provisioned.instances.png) Các instance Event Function
- ![Đường màu xám = các request đang mở.](https://docs.aws.amazon.com/lambda/latest/dg/images/features-scaling-provisioned.open.png) Các request đang mở
- ![Sọc cam chéo = provisioned concurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/features-scaling-provisioned.provisioned.png) Provisioned concurrency
- ![Sọc cam dọc = standard concurrency.](https://docs.aws.amazon.com/lambda/latest/dg/images/features-scaling-provisioned.standard.png) Standard concurrency

Khi số request đang mở tăng, Application Auto Scaling tăng provisioned concurrency theo các bước lớn cho tới khi đạt mức tối đa đã cấu hình. Sau đó, Event Function có thể tiếp tục scale trên standard concurrency, không được reserve, nếu bạn chưa chạm giới hạn concurrency của account. Khi mức sử dụng giảm và giữ ở mức thấp, Application Auto Scaling giảm provisioned concurrency theo các bước nhỏ hơn, định kỳ.

Cả hai alarm của Application Auto Scaling mặc định dùng statistic average. Các function gặp traffic tăng vọt trong thời gian ngắn có thể không kích hoạt các alarm này. Ví dụ, giả sử Lambda Event Function chạy nhanh (tức 20-100 ms) và traffic đến theo từng đợt ngắn. Trong trường hợp này, số request vượt provisioned concurrency đã cấp trong lúc traffic tăng vọt.

Tuy nhiên, Application Auto Scaling yêu cầu tải tăng vọt kéo dài ít nhất 3 phút thì mới cấp thêm environment. Ngoài ra, cả hai CloudWatch alarm đều cần 3 điểm dữ liệu chạm mức trung bình mục tiêu thì mới kích hoạt auto scaling policy. Nếu Event Function gặp traffic tăng vọt trong thời gian ngắn, dùng statistic **Maximum** thay vì statistic **Average** có thể hiệu quả hơn trong việc scale provisioned concurrency để giảm tối đa cold start.

Để biết thêm về target tracking scaling policy, xem [Target tracking scaling policies for Application Auto Scaling](https://docs.aws.amazon.com/autoscaling/application/userguide/application-auto-scaling-target-tracking.html).

**💡 Giải thích thêm**

| | Scheduled scaling | Target tracking |
| --- | --- | --- |
| Hợp với | Traffic theo giờ, theo ngày, biết trước | Traffic khó đoán |
| Tăng khi | Tới giờ đã đặt | Mức sử dụng liên tục vượt target |
| Điểm yếu | Không phản ứng với tải ngoài lịch | Đợt tăng vọt ngắn hơn 3 phút thì không kịp |

Lưu ý về chi phí với target tracking: khi function không nhận request nào, metric ngừng phát nên alarm không hạ provisioned concurrency xuống, và bạn vẫn trả tiền cho mức đang có.
