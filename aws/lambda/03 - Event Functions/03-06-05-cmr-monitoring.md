# Monitoring customer-managed runtimes

> Nguồn: **AWS Lambda Developer Guide — Monitoring customer-managed runtimes**
> <https://docs.aws.amazon.com/lambda/latest/dg/cmr-monitoring.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Runtime metric](#1-runtime-metric)
2. [Cách dùng runtime metric](#2-cách-dùng-runtime-metric)
3. [Xem runtime metric](#3-xem-runtime-metric)
4. [Tạo alarm tỷ lệ lỗi cho runtime alias](#4-tạo-alarm-tỷ-lệ-lỗi-cho-runtime-alias)
5. [So sánh hai runtime version](#5-so-sánh-hai-runtime-version)
6. [Ghi log lời gọi API của customer-managed runtime bằng CloudTrail](#6-ghi-log-lời-gọi-api-của-customer-managed-runtime-bằng-cloudtrail)
7. [Các chủ đề liên quan](#7-các-chủ-đề-liên-quan)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với vai trò runtime publisher, bạn không có quyền truy cập các Lambda Event Function dùng runtime của bạn, vì các function đó chạy trong tài khoản của consumer. Để giúp bạn giám sát runtime, Lambda publish runtime metric lên Amazon CloudWatch trong tài khoản của bạn. [AWS CloudTrail cũng gửi event](#6-ghi-log-lời-gọi-api-của-customer-managed-runtime-bằng-cloudtrail) tới tài khoản của bạn khi các tài khoản khác cấu hình, hoặc thử cấu hình, function dùng runtime của bạn. Dùng metric để kiểm tra sức khỏe của từng runtime version và runtime alias. Bạn cũng có thể theo dõi tiến độ của một bản cập nhật runtime và xem mỗi tài nguyên runtime được dùng nhiều ít thế nào.

Chủ đề này mô tả các runtime metric và cách dùng chúng. Sau đó nó hướng dẫn cách xem metric, tạo alarm trên tỷ lệ lỗi của một runtime alias, và so sánh hai runtime version. Nó cũng mô tả các CloudTrail event mà Lambda ghi cho customer-managed runtime.

## 1. Runtime metric

**📘 Theo docs AWS**

Lambda publish các metric sau cho mỗi customer-managed runtime. Metric đếm invocation của mọi function dùng runtime.

**Runtime metric**

| Metric | Mô tả | Statistic hữu ích |
| --- | --- | --- |
| RuntimeInvocations | Số invocation của các function dùng runtime. Số này gồm invocation thành công và invocation dẫn đến lỗi. | Sum |
| RuntimeInvocationErrors | Số invocation của các function dùng runtime dẫn đến function error. | Sum |

Lambda publish runtime metric trong namespace `AWS/Lambda`.

Để tính tỷ lệ lỗi, chia `RuntimeInvocationErrors` cho `RuntimeInvocations` bằng CloudWatch metric math. Xem thêm [Using math expressions with CloudWatch metrics](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/using-metric-math.html) trong *Amazon CloudWatch User Guide*.

### 1.1 Dimension

Bạn có thể xem từng runtime metric theo các dimension sau.

**Dimension của runtime metric**

| Dimension | Mô tả |
| --- | --- |
| Runtime | Tên của runtime, ví dụ companyphp8. Dùng tên runtime, không dùng runtime ARN. Khi bạn chỉ dùng dimension này, dữ liệu gồm mọi version và alias của runtime. |
| RuntimeVersion | Tên của runtime version, ví dụ v8.3.2. Dữ liệu của dimension này gồm các invocation dùng version này, bất kể alias nào phân giải ra nó. |
| RuntimeAlias | Tên của runtime alias, ví dụ prod. Dữ liệu của dimension này gồm invocation của các function dùng alias này. Không gồm invocation của các function dùng một runtime version cụ thể ở mode Manual. |

Lambda publish mỗi runtime metric với các tổ hợp dimension sau:

- `Runtime`
- `Runtime` và `RuntimeAlias`
- `Runtime` và `RuntimeVersion`
- `Runtime`, `RuntimeAlias` và `RuntimeVersion`

Lambda không publish riêng dimension `RuntimeAlias` hoặc `RuntimeVersion`. Mọi truy vấn phải có dimension `Runtime`.

Lambda không tính invocation của các function dùng một runtime version cụ thể ở mode **Manual** vào dimension `RuntimeAlias`. Các invocation này chỉ xuất hiện khi bạn xem metric theo riêng `Runtime`, hoặc theo `Runtime` và `RuntimeVersion`.

### 1.2 Độ chi tiết

Lambda publish runtime metric với độ chi tiết 1 phút, giống như metric của function. Bạn có thể dùng metric để hành động trong lúc rollout, ví dụ dừng cập nhật alias khi tỷ lệ lỗi tăng.

### 1.3 Phạm vi và quyền riêng tư

Runtime metric xuất hiện trong tài khoản của runtime publisher, tức tài khoản sở hữu runtime. Lambda publish metric ở mỗi AWS Region riêng biệt. Với runtime bạn deploy tới nhiều Region, kiểm tra metric ở từng Region. Xem thêm [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md).

Ở mỗi Region, metric gồm invocation của mọi function dùng runtime, trên mọi tài khoản và tổ chức. Metric không tiết lộ tên function, account ID hay dữ liệu khác về runtime consumer. Bạn thấy được tác động của một thay đổi runtime trên toàn bộ consumer mà không cần quyền truy cập function của họ.

Khi một function dùng customer-managed runtime, Lambda đưa invocation của nó vào metric tổng hợp trong tài khoản của publisher. Runtime consumer vẫn thấy các metric tiêu chuẩn cho function của họ. Customer-managed runtime không thay đổi metric của function.

### 1.4 Chi phí

Lambda không tính thêm phí cho runtime metric. Áp dụng phí CloudWatch tiêu chuẩn khi bạn dùng metric, ví dụ cho alarm, dashboard và API request. Xem thêm [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/).

## 2. Cách dùng runtime metric

**📘 Theo docs AWS**

Bạn có thể dùng runtime metric cho các việc sau.

### 2.1 Kiểm tra sức khỏe của rollout

Khi bạn cập nhật runtime alias sang runtime version mới, so sánh tỷ lệ lỗi của version mới và version trước đó. Nếu version mới có tỷ lệ lỗi cao hơn với traffic tương tự, bản cập nhật có thể đã gây ra vấn đề.

Bạn cũng có thể so sánh tỷ lệ lỗi giữa các alias. Ví dụ, kiểm tra lỗi có tập trung ở alias `prod` sau khi bạn cập nhật nó không. Chúng tôi khuyến nghị tạo một CloudWatch alarm trên tỷ lệ lỗi của từng alias. Dừng rollout hoặc roll back khi alarm chuyển sang trạng thái `ALARM`. Để biết thêm về rollout và roll back, xem [Deploying runtime updates](03-06-04-cmr-deploy-updates.md).

### 2.2 Theo dõi tiến độ rollout

Function nhận bản cập nhật alias ở lần cold start tiếp theo, nên bản cập nhật runtime tới các function dần dần. Để xem rollout đã tiến tới đâu, xem metric `RuntimeInvocations` theo runtime version. Khi Lambda thay thế execution environment, invocation dịch chuyển từ version trước đó sang version mới.

### 2.3 Kiểm tra mức sử dụng trước khi xóa hoặc deprecate

Lambda không kiểm tra có function nào dùng một tài nguyên runtime trước khi bạn xóa nó. Trước khi xóa runtime version hoặc alias, hoặc deprecate runtime, kiểm tra metric `RuntimeInvocations` của nó. Metric cho biết những tài nguyên nào function vẫn dùng, và một thay đổi có thể ảnh hưởng tới bao nhiêu invocation.

Chọn khoảng thời gian đủ dài để gồm cả những function chạy không thường xuyên, ví dụ 14–30 ngày.

> **Lưu ý**
>
> Nếu metric `RuntimeInvocations` bằng 0, không có function nào gọi tài nguyên đó trong khoảng thời gian ấy. Giá trị 0 không chứng minh rằng không có function nào được cấu hình dùng tài nguyên. Một function đang nhàn rỗi có thể được gọi sau đó. Ngoài ra, metric của một alias không gồm các function dùng một runtime version cụ thể ở mode **Manual**. Invocation của chúng chỉ xuất hiện dưới runtime version. Hãy kiểm tra cả với các runtime consumer.

Xem thêm [Deleting and restoring runtimes](03-06-09-cmr-delete.md) và [Runtime lifecycle](03-06-08-cmr-lifecycle.md).

## 3. Xem runtime metric

**📘 Theo docs AWS**

Bạn có thể xem runtime metric bằng CloudWatch console hoặc AWS Command Line Interface (AWS CLI).

### 3.1 Xem bằng console

**Để xem runtime metric**

1. Mở [CloudWatch console](https://console.aws.amazon.com/cloudwatch/home).
2. Trong navigation pane, dưới **Metrics**, chọn **Classic metrics**.
3. Chọn **Lambda**.
4. Chọn **Runtime**.
5. Trên tab **Browse**, chọn runtime. Sau đó, ở **RuntimeInvocations**, chọn **Graph this metric only**.
6. Trên tab **Graphed metrics**, ở **Statistic**, chọn **Sum**. Ở **Period**, chọn **1 minute**.

Biểu đồ hiển thị tổng số invocation của các function dùng runtime. Tổng này gồm cả invocation thành công và thất bại, trên mọi runtime alias và runtime version.

Để xem invocation của một runtime alias hoặc runtime version riêng lẻ, ở bước 4, chọn nhóm dimension **Runtime, RuntimeAlias** hoặc **Runtime, RuntimeVersion** thay thế. Để xem invocation của từng tổ hợp alias và version, chọn **Runtime, RuntimeAlias, RuntimeVersion**.

### 3.2 Xem bằng AWS CLI

Để liệt kê runtime metric của runtime `companyphp8`, chạy lệnh **list-metrics** sau.

```bash
aws cloudwatch list-metrics \
  --region us-east-1 \
  --namespace AWS/Lambda \
  --dimensions Name=Runtime,Value=companyphp8
```

Output liệt kê từng tổ hợp metric và dimension có dữ liệu. Ví dụ sau cho thấy một phần của output.

```json
{
    "Metrics": [
        {
            "Namespace": "AWS/Lambda",
            "MetricName": "RuntimeInvocations",
            "Dimensions": [
                {
                    "Name": "Runtime",
                    "Value": "companyphp8"
                }
            ]
        },
        {
            "Namespace": "AWS/Lambda",
            "MetricName": "RuntimeInvocations",
            "Dimensions": [
                {
                    "Name": "Runtime",
                    "Value": "companyphp8"
                },
                {
                    "Name": "RuntimeAlias",
                    "Value": "prod"
                }
            ]
        },
        {
            "Namespace": "AWS/Lambda",
            "MetricName": "RuntimeInvocations",
            "Dimensions": [
                {
                    "Name": "Runtime",
                    "Value": "companyphp8"
                },
                {
                    "Name": "RuntimeVersion",
                    "Value": "v8.3.2"
                }
            ]
        }
    ]
}
```

**Để lấy tỷ lệ lỗi của một runtime alias**

1. Lưu các metric query sau vào file tên `queries.json`. Biểu thức `errorRate` tính phần trăm invocation của alias `prod` dẫn đến lỗi.

```json
[
    {
        "Id": "invokes",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocations",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeAlias", "Value": "prod" }
                ]
            },
            "Period": 60,
            "Stat": "Sum"
        },
        "ReturnData": false
    },
    {
        "Id": "errors",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocationErrors",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeAlias", "Value": "prod" }
                ]
            },
            "Period": 60,
            "Stat": "Sum"
        },
        "ReturnData": false
    },
    {
        "Id": "errorRate",
        "Expression": "100 * errors / invokes",
        "Label": "prod error rate (%)",
        "ReturnData": true
    }
]
```

2. Chạy lệnh **get-metric-data** sau.

```bash
aws cloudwatch get-metric-data \
  --region us-east-1 \
  --metric-data-queries file://queries.json \
  --start-time 2026-10-05T00:00:00Z \
  --end-time 2026-10-05T06:00:00Z
```

   Ví dụ sau cho thấy một phần của output. Mỗi giá trị là tỷ lệ lỗi, tính bằng phần trăm, trong một phút.

```json
{
    "MetricDataResults": [
        {
            "Id": "errorRate",
            "Label": "prod error rate (%)",
            "Timestamps": [
                "2026-10-05T05:59:00+00:00",
                "2026-10-05T05:58:00+00:00",
                "2026-10-05T05:57:00+00:00"
            ],
            "Values": [
                0.12,
                0.09,
                0.15
            ],
            "StatusCode": "Complete"
        }
    ],
    "Messages": []
}
```

Để kiểm tra mức sử dụng trong khoảng thời gian dài hơn, chỉ truy vấn metric `RuntimeInvocations` với period dài hơn, như `86400` giây (1 ngày). Để xem ví dụ, xem [Checking usage before you delete](03-06-09-cmr-delete.md).

## 4. Tạo alarm tỷ lệ lỗi cho runtime alias

**📘 Theo docs AWS**

Để phát hiện vấn đề trong lúc rollout, tạo một CloudWatch alarm trên tỷ lệ lỗi của từng runtime alias. Ví dụ sau tạo alarm cho alias `prod`. Alarm chuyển sang trạng thái `ALARM` khi tỷ lệ lỗi lớn hơn 1% trong 3 trên 5 phút. Sau đó nó gửi thông báo tới một Amazon Simple Notification Service (Amazon SNS) topic. Deployment pipeline của bạn có thể dừng hoặc roll back rollout khi alarm chuyển sang trạng thái `ALARM`.

### 4.1 Tạo alarm bằng console

Trước tiên, vẽ biểu đồ tỷ lệ lỗi của runtime alias.

**Để vẽ biểu đồ tỷ lệ lỗi của một runtime alias**

1. Mở [CloudWatch console](https://console.aws.amazon.com/cloudwatch/home).
2. Trong navigation pane, dưới **Metrics**, chọn **Classic metrics**.
3. Chọn **Lambda**, rồi chọn **Runtime, RuntimeAlias**.
4. Trên tab **Browse**, với alias `prod` của runtime, chọn các metric **RuntimeInvocations** và **RuntimeInvocationErrors**.
5. Trên tab **Graphed metrics**, với mỗi metric, chọn **Sum** ở **Statistic** và **1 minute** ở **Period**.
6. Chọn **Add math**, rồi chọn **Start with empty expression**.
7. Ở biểu thức, nhập **100 \* m2 / m1**. Trong ví dụ này, `m1` là ID của `RuntimeInvocations` và `m2` là ID của `RuntimeInvocationErrors`. Nếu các ID trong cột **Id** khác đi, dùng các ID đó thay thế.

Tiếp theo, tạo alarm trên biểu thức tỷ lệ lỗi.

**Để tạo alarm**

1. Trên tab **Graphed metrics**, bỏ chọn hộp kiểm của `m1` và `m2` để chỉ còn biểu thức được chọn.
2. Ở hàng của biểu thức, chọn biểu tượng **Create alarm**.
3. Dưới **Conditions**, chọn **Static** và **Greater**, rồi nhập **1** cho ngưỡng.
4. Dưới **Additional configuration**, ở **Datapoints to alarm**, nhập **3** trên **5**. Ở **Missing data treatment**, chọn **Treat missing data as good (not breaching threshold)**. Sau đó chọn **Next**.
5. Dưới **Notification**, với trạng thái **In alarm**, chọn Amazon SNS topic của bạn. Sau đó chọn **Next**.
6. Ở **Alarm name**, nhập tên, như **companyphp8-prod-error-rate**. Sau đó chọn **Next**.
7. Xem lại các thiết lập alarm, rồi chọn **Create alarm**.

Lặp lại các bước này cho từng alias, như `dev` và `test`. Xem thêm [Create a CloudWatch alarm based on a metric math expression](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Create-alarm-on-metric-math-expression.html) trong *Amazon CloudWatch User Guide*.

### 4.2 Tạo alarm bằng AWS CLI

**Để tạo alarm tỷ lệ lỗi cho runtime alias**

1. Lưu các metric query sau vào file tên `alarm-metrics.json`.

```json
[
    {
        "Id": "invokes",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocations",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeAlias", "Value": "prod" }
                ]
            },
            "Period": 60,
            "Stat": "Sum"
        },
        "ReturnData": false
    },
    {
        "Id": "errors",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocationErrors",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeAlias", "Value": "prod" }
                ]
            },
            "Period": 60,
            "Stat": "Sum"
        },
        "ReturnData": false
    },
    {
        "Id": "errorRate",
        "Expression": "100 * errors / invokes",
        "Label": "prod error rate (%)",
        "ReturnData": true
    }
]
```

2. Chạy lệnh **put-metric-alarm** sau. Thay topic ARN ví dụ bằng Amazon Resource Name (ARN) của Amazon SNS topic của bạn.

```bash
aws cloudwatch put-metric-alarm \
  --region us-east-1 \
  --alarm-name companyphp8-prod-error-rate \
  --alarm-description "Error rate of the companyphp8 prod runtime alias" \
  --metrics file://alarm-metrics.json \
  --comparison-operator GreaterThanThreshold \
  --threshold 1 \
  --evaluation-periods 5 \
  --datapoints-to-alarm 3 \
  --treat-missing-data notBreaching \
  --alarm-actions arn:aws:sns:us-east-1:123456789012:runtime-alarms
```

   Nếu lệnh thành công, nó không tạo output.

3. Để kiểm tra trạng thái của alarm, chạy lệnh **describe-alarms** sau.

```bash
aws cloudwatch describe-alarms \
  --region us-east-1 \
  --alarm-names companyphp8-prod-error-rate \
  --query "MetricAlarms[].[AlarmName,StateValue]"
```

Lặp lại các bước này cho từng alias, như `dev` và `test`. Xem thêm [Create a CloudWatch alarm based on a metric math expression](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Create-alarm-on-metric-math-expression.html) trong *Amazon CloudWatch User Guide*.

## 5. So sánh hai runtime version

**📘 Theo docs AWS**

Trong lúc rollout, so sánh runtime version mới với version trước đó. Các ví dụ sau so sánh runtime version `v8.3.1` và `v8.3.2`. Chúng cho thấy tỷ lệ lỗi và số invocation của từng version.

### 5.1 So sánh bằng console

**Để so sánh hai runtime version**

1. Mở [CloudWatch console](https://console.aws.amazon.com/cloudwatch/home).
2. Trong navigation pane, dưới **Metrics**, chọn **Classic metrics**.
3. Chọn **Lambda**, rồi chọn **Runtime, RuntimeVersion**.
4. Trên tab **Browse**, chọn các metric **RuntimeInvocations** và **RuntimeInvocationErrors** của runtime version `v8.3.1` và `v8.3.2`.
5. Trên tab **Graphed metrics**, với mỗi metric, chọn **Sum** ở **Statistic** và **5 minutes** ở **Period**.
6. Để thêm tỷ lệ lỗi của `v8.3.1`, chọn **Add math**, rồi chọn **Start with empty expression**. Nhập một biểu thức như **100 \* m2 / m1**. Dùng ID của metric lỗi và metric invocation của `v8.3.1` từ cột **Id**.
7. Để thêm tỷ lệ lỗi của `v8.3.2`, lặp lại bước trên với ID của các metric `v8.3.2`, ví dụ **100 \* m4 / m3**.

Trên biểu đồ, so sánh các biểu thức tỷ lệ lỗi trong cùng khoảng thời gian. Để so sánh invocation dịch chuyển sang version mới thế nào khi rollout tiến triển, so sánh hai metric `RuntimeInvocations`. Để biểu đồ dễ đọc hơn, bạn có thể bỏ chọn hộp kiểm của các metric `RuntimeInvocationErrors`. Các biểu thức vẫn dùng những metric này khi chúng bị ẩn.

### 5.2 So sánh bằng AWS CLI

**Để so sánh hai runtime version**

1. Lưu các metric query sau vào file tên `compare-versions.json`.

```json
[
    {
        "Id": "invokesOld",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocations",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeVersion", "Value": "v8.3.1" }
                ]
            },
            "Period": 300,
            "Stat": "Sum"
        },
        "Label": "v8.3.1 invokes",
        "ReturnData": true
    },
    {
        "Id": "errorsOld",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocationErrors",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeVersion", "Value": "v8.3.1" }
                ]
            },
            "Period": 300,
            "Stat": "Sum"
        },
        "ReturnData": false
    },
    {
        "Id": "invokesNew",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocations",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeVersion", "Value": "v8.3.2" }
                ]
            },
            "Period": 300,
            "Stat": "Sum"
        },
        "Label": "v8.3.2 invokes",
        "ReturnData": true
    },
    {
        "Id": "errorsNew",
        "MetricStat": {
            "Metric": {
                "Namespace": "AWS/Lambda",
                "MetricName": "RuntimeInvocationErrors",
                "Dimensions": [
                    { "Name": "Runtime", "Value": "companyphp8" },
                    { "Name": "RuntimeVersion", "Value": "v8.3.2" }
                ]
            },
            "Period": 300,
            "Stat": "Sum"
        },
        "ReturnData": false
    },
    {
        "Id": "errorRateOld",
        "Expression": "100 * errorsOld / invokesOld",
        "Label": "v8.3.1 error rate (%)",
        "ReturnData": true
    },
    {
        "Id": "errorRateNew",
        "Expression": "100 * errorsNew / invokesNew",
        "Label": "v8.3.2 error rate (%)",
        "ReturnData": true
    }
]
```

2. Chạy lệnh **get-metric-data** sau.

```bash
aws cloudwatch get-metric-data \
  --region us-east-1 \
  --metric-data-queries file://compare-versions.json \
  --start-time 2026-10-05T00:00:00Z \
  --end-time 2026-10-05T06:00:00Z
```

Trong output, so sánh các giá trị `v8.3.1 error rate (%)` và `v8.3.2 error rate (%)` trong cùng khoảng thời gian. Các giá trị `v8.3.1 invokes` và `v8.3.2 invokes` cho thấy invocation dịch chuyển sang version mới thế nào khi rollout tiến triển.

Để xem cùng phép so sánh trên một CloudWatch dashboard, bạn có thể dùng lệnh **put-dashboard**. Dashboard body sau hiển thị số invocation và tỷ lệ lỗi của từng version.

```json
{
    "widgets": [
        {
            "type": "metric",
            "x": 0,
            "y": 0,
            "width": 12,
            "height": 6,
            "properties": {
                "title": "companyphp8 invokes by runtime version",
                "region": "us-east-1",
                "view": "timeSeries",
                "stat": "Sum",
                "period": 60,
                "metrics": [
                    [ "AWS/Lambda", "RuntimeInvocations", "Runtime", "companyphp8", "RuntimeVersion", "v8.3.1" ],
                    [ "AWS/Lambda", "RuntimeInvocations", "Runtime", "companyphp8", "RuntimeVersion", "v8.3.2" ]
                ]
            }
        },
        {
            "type": "metric",
            "x": 12,
            "y": 0,
            "width": 12,
            "height": 6,
            "properties": {
                "title": "companyphp8 error rate by runtime version (%)",
                "region": "us-east-1",
                "view": "timeSeries",
                "stat": "Sum",
                "period": 60,
                "metrics": [
                    [ { "expression": "100 * e1 / i1", "label": "v8.3.1 error rate (%)", "id": "r1" } ],
                    [ { "expression": "100 * e2 / i2", "label": "v8.3.2 error rate (%)", "id": "r2" } ],
                    [ "AWS/Lambda", "RuntimeInvocations", "Runtime", "companyphp8", "RuntimeVersion", "v8.3.1", { "id": "i1", "visible": false } ],
                    [ "AWS/Lambda", "RuntimeInvocationErrors", "Runtime", "companyphp8", "RuntimeVersion", "v8.3.1", { "id": "e1", "visible": false } ],
                    [ "AWS/Lambda", "RuntimeInvocations", "Runtime", "companyphp8", "RuntimeVersion", "v8.3.2", { "id": "i2", "visible": false } ],
                    [ "AWS/Lambda", "RuntimeInvocationErrors", "Runtime", "companyphp8", "RuntimeVersion", "v8.3.2", { "id": "e2", "visible": false } ]
                ]
            }
        }
    ]
}
```

Để tạo dashboard, lưu dashboard body vào file tên `dashboard.json`, rồi chạy lệnh sau.

```bash
aws cloudwatch put-dashboard \
  --region us-east-1 \
  --dashboard-name companyphp8-rollout \
  --dashboard-body file://dashboard.json
```

Xem thêm [Creating a CloudWatch dashboard](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/create_dashboard.html) trong *Amazon CloudWatch User Guide*.

## 6. Ghi log lời gọi API của customer-managed runtime bằng CloudTrail

**📘 Theo docs AWS**

AWS CloudTrail ghi các lời gọi API cho runtime, runtime version, runtime alias, resource-based policy và tag dưới dạng management event. Event source là `lambda.amazonaws.com`. Bạn có thể dùng các event này để xem ai đã thay đổi tài nguyên runtime, và khi nào. Để biết thêm về cách Lambda hoạt động với CloudTrail, gồm Event history và trail, xem [Logging AWS Lambda API calls using AWS CloudTrail](03-10-03-logging-using-cloudtrail.md).

Bảng sau liệt kê tên CloudTrail event của các lời gọi API cho customer-managed runtime.

**Tên CloudTrail event cho customer-managed runtime**

| Tài nguyên | Tên event |
| --- | --- |
| Runtime | CreateRuntime, GetRuntime, ListRuntimes, UpdateRuntime, DeleteRuntime, RestoreRuntime |
| Runtime version | CreateRuntimeVersion, GetRuntimeVersion, ListRuntimeVersions, UpdateRuntimeVersion, DeleteRuntimeVersion |
| Runtime alias | CreateRuntimeAlias, GetRuntimeAlias, ListRuntimeAliases, UpdateRuntimeAlias, DeleteRuntimeAlias |
| Resource-based policy | PutResourcePolicy, GetResourcePolicy, DeleteResourcePolicy |
| Tag | TagResource20170331v2, UntagResource20170331v2, ListTags20170331 |

Function invocation là data event của loại tài nguyên `AWS::Lambda::Function`, giống như với các function khác. CloudTrail không có data event riêng cho customer-managed runtime. Xem thêm [Lambda data events in CloudTrail](03-10-03-logging-using-cloudtrail.md).

### 6.1 Event khi function dùng một runtime

Các action `lambda:AssociateRuntimeAlias` và `lambda:AssociateRuntimeVersion` chỉ là kiểm tra permission. CloudTrail không ghi chúng thành event riêng. Thay vào đó, CloudTrail ghi thao tác trên function có dùng runtime:

- `CreateFunction20150331` – Khi bạn tạo function dùng runtime alias.
- `UpdateFunctionConfiguration20150331v2` – Khi bạn đặt hoặc đổi runtime alias của function.
- `PutRuntimeManagementConfig` – Khi bạn đặt function về một runtime version cụ thể ở mode **Manual**.

Các event này có runtime configuration của function:

- Trong event `CreateFunction` và `UpdateFunctionConfiguration`, `requestParameters` và `responseElements` có object `runtimeConfig` với `runtimeArn` và `runtimeAlias`. `responseElements` còn có `runtimeVersionConfig`, cho biết runtime version mà alias trỏ tới.
- Trong event `PutRuntimeManagementConfig`, `requestParameters` và `responseElements` có `runtimeVersionArn`.
- Danh sách `resources` gồm function và tài nguyên runtime. Function có type `AWS::Lambda::Function`, hoặc `AWS::Lambda::Version` với version đã publish. Tài nguyên runtime có type `AWS::Lambda::RuntimeAlias` hoặc `AWS::Lambda::RuntimeVersion`.

Khi function và runtime ở hai tài khoản khác nhau, CloudTrail gửi các event này tới cả hai tài khoản, dù Lambda cho phép hay từ chối request. Với vai trò runtime publisher, bạn có thể xem các event này trong tài khoản của mình để biết tài khoản nào dùng runtime. Với các request được cho phép, bản copy của bạn còn có function ARN trong `requestParameters` và `resources`.

CloudTrail chỉ ghi một số thao tác trên function trong tài khoản của consumer. Chúng gồm các thao tác không tham chiếu runtime của bạn, như request `UpdateFunctionConfiguration` chỉ đổi timeout. Chúng cũng gồm các request `PutRuntimeManagementConfig` đặt mode **Auto** hoặc **Function update**. Request cho một runtime không tồn tại cũng chỉ được ghi trong tài khoản của consumer.

Trong bản copy của runtime publisher, trường `userIdentity` chỉ xác định bên gọi theo tài khoản. `type` là `AWSAccount`, và `accountId` là account ID của consumer. Bản copy của publisher không có IAM principal đã gửi request. Cả hai bản có cùng `requestID` và `sharedEventID`.

Nếu Lambda từ chối request, CloudTrail ghi event dưới tên event của thao tác trên function, với `errorCode` là `AccessDenied`. Ví dụ, điều này xảy ra khi resource-based policy của runtime không cho phép `lambda:AssociateRuntimeAlias`. `errorMessage` nêu tên action bị từ chối. Bản copy của runtime publisher cho một event bị từ chối không có `requestParameters`.

Khi bạn đổi runtime alias của function, event `UpdateFunctionConfiguration` ghi lại alias mới. Để tìm alias mà function dùng trước đó, xem các event trước của function.

Ví dụ sau cho thấy một event `CreateFunction` của function dùng alias `prod` của runtime `companyphp8`. Ví dụ lược bớt một số trường.

```json
{
    "eventVersion": "1.11",
    "userIdentity": {
        "type": "IAMUser",
        "principalId": "AIDAEXAMPLE",
        "arn": "arn:aws:iam::123456789012:user/my-user",
        "accountId": "123456789012",
        "userName": "my-user"
    },
    "eventTime": "2026-11-06T18:09:29Z",
    "eventSource": "lambda.amazonaws.com",
    "eventName": "CreateFunction20150331",
    "awsRegion": "us-east-1",
    "sourceIPAddress": "192.0.2.0",
    "requestParameters": {
        "functionName": "my-function",
        "runtime": "custom",
        "role": "arn:aws:iam::123456789012:role/my-lambda-role",
        "handler": "index.handler",
        "architectures": [
            "x86_64"
        ],
        "runtimeConfig": {
            "runtimeArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
            "runtimeAlias": "prod"
        }
    },
    "responseElements": {
        "functionName": "my-function",
        "functionArn": "arn:aws:lambda:us-east-1:123456789012:function:my-function",
        "runtime": "custom",
        "version": "$LATEST",
        "runtimeConfig": {
            "runtimeArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8",
            "runtimeAlias": "prod"
        },
        "runtimeVersionConfig": {
            "runtimeVersionArn": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/version/v8.3.2"
        }
    },
    "requestID": "EXAMPLE-1111-2222-3333-444444444444",
    "eventID": "EXAMPLE-5555-6666-7777-888888888888",
    "readOnly": false,
    "resources": [
        {
            "accountId": "123456789012",
            "type": "AWS::Lambda::RuntimeAlias",
            "ARN": "arn:aws:lambda:us-east-1:123456789012:runtime/companyphp8/alias/prod"
        },
        {
            "accountId": "123456789012",
            "type": "AWS::Lambda::Function",
            "ARN": "arn:aws:lambda:us-east-1:123456789012:function:my-function"
        }
    ],
    "eventType": "AwsApiCall",
    "managementEvent": true,
    "recipientAccountId": "123456789012",
    "eventCategory": "Management"
}
```

**💡 Giải thích thêm**

Bản copy event ở tài khoản publisher có gì:

| Request | Account ID của consumer | Function ARN | IAM principal |
| --- | --- | --- | --- |
| Được cho phép | Có | Có | Không |
| Bị từ chối | Có | Không | Không |

### 6.2 Theo dõi thay đổi của runtime alias

**📘 Theo docs AWS**

Khi bạn trỏ runtime alias sang runtime version khác, CloudTrail ghi một event `UpdateRuntimeAlias` trong tài khoản của bạn. `requestParameters` có tên của runtime version mới trong `runtimeVersion`. `responseElements` có ARN của version mới trong `runtimeVersionArn`.

Các function dùng alias nhận version mới ở lần cold start tiếp theo. CloudTrail không ghi event riêng cho từng function. Để biết alias trỏ tới version nào ở một thời điểm, xem các event `CreateRuntimeAlias` và `UpdateRuntimeAlias` của alias. Để xem invocation dịch chuyển sang version mới thế nào trên mọi function, dùng runtime metric. Xem thêm [mục 2.2](#22-theo-dõi-tiến-độ-rollout). Để xác nhận một function cụ thể dùng runtime version nào, xem dòng `INIT_START` trong log của function. Lambda ghi dòng này mỗi lần tạo execution environment, và dòng này có runtime version cùng runtime version ARN. Chủ function xem được các log này trong tài khoản của họ. Xem thêm [Check which runtime version your function uses](03-06-03-cmr-using.md).

## 7. Các chủ đề liên quan

**📘 Theo docs AWS**

Để biết thêm về các việc dùng runtime metric và CloudTrail event, xem các chủ đề sau:

- [Deploying runtime updates](03-06-04-cmr-deploy-updates.md)
- [Deploying runtimes in multiple Regions](03-06-07-cmr-multi-region.md)
- [Runtime lifecycle](03-06-08-cmr-lifecycle.md)
- [Deleting and restoring runtimes](03-06-09-cmr-delete.md)
- [Using a customer-managed runtime](03-06-03-cmr-using.md)
- [Logging AWS Lambda API calls using AWS CloudTrail](03-10-03-logging-using-cloudtrail.md)
