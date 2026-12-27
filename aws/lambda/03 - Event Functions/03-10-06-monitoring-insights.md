# Monitor Event Function performance with Amazon CloudWatch Lambda Insights

> Nguồn: **AWS Lambda Developer Guide — Monitor Event Function performance with Amazon CloudWatch Lambda Insights**
> <https://docs.aws.amazon.com/lambda/latest/dg/monitoring-insights.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lambda Insights giám sát ứng dụng serverless như thế nào](#1-lambda-insights-giám-sát-ứng-dụng-serverless-như-thế-nào)
2. [Giá](#2-giá)
3. [Các runtime được hỗ trợ](#3-các-runtime-được-hỗ-trợ)
4. [Bật Lambda Insights trong Lambda console](#4-bật-lambda-insights-trong-lambda-console)
5. [Bật Lambda Insights bằng code](#5-bật-lambda-insights-bằng-code)
6. [Dùng Lambda Insights dashboard](#6-dùng-lambda-insights-dashboard)
7. [Quy trình ví dụ để phát hiện bất thường của Event Function](#7-quy-trình-ví-dụ-để-phát-hiện-bất-thường-của-event-function)
8. [Quy trình ví dụ dùng query để xử lý sự cố Event Function](#8-quy-trình-ví-dụ-dùng-query-để-xử-lý-sự-cố-event-function)
9. [Tiếp theo là gì?](#9-tiếp-theo-là-gì)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon CloudWatch Lambda Insights thu thập và tổng hợp metric hiệu năng runtime và log của Lambda Event Function cho các ứng dụng serverless. Trang này mô tả cách bật và dùng Lambda Insights để chẩn đoán vấn đề với Lambda Event Function.

## 1. Lambda Insights giám sát ứng dụng serverless như thế nào

**📘 Theo docs AWS**

CloudWatch Lambda Insights là giải pháp giám sát và xử lý sự cố cho các ứng dụng serverless chạy trên AWS Lambda. Giải pháp này thu thập, tổng hợp và tóm tắt các metric cấp hệ thống gồm thời gian CPU, memory, disk và mức dùng network. Nó cũng thu thập, tổng hợp và tóm tắt thông tin chẩn đoán như cold start và Lambda worker shutdown để giúp bạn khoanh vùng vấn đề với Lambda Event Function và giải quyết nhanh chóng.

Lambda Insights dùng một [extension](03-17-00-lambda-extensions.md) CloudWatch Lambda Insights mới, được cung cấp dưới dạng [Lambda layer](03-16-00-chapter-layers.md). Khi bạn bật extension này trên một Lambda Event Function có runtime được hỗ trợ, nó thu thập metric cấp hệ thống và phát ra một performance log event duy nhất cho mỗi lần gọi Lambda Event Function đó. CloudWatch dùng embedded metric format để trích metric từ các log event. Xem thêm [Using AWS Lambda extensions](03-17-00-lambda-extensions.md).

Lambda Insights layer mở rộng `CreateLogStream` và `PutLogEvents` cho log group `/aws/lambda-insights/`.

## 2. Giá

**📘 Theo docs AWS**

Khi bạn bật Lambda Insights cho Lambda Event Function, Lambda Insights báo cáo 8 metric cho mỗi Event Function, và mỗi Event Function invocation gửi khoảng 1KB dữ liệu log tới CloudWatch. Bạn chỉ trả tiền cho metric và log mà Lambda Insights báo cáo cho Event Function. Không có phí tối thiểu hay chính sách bắt buộc sử dụng dịch vụ. Bạn không trả tiền cho Lambda Insights nếu Event Function không được gọi. Để xem ví dụ về giá, xem [Amazon CloudWatch pricing](https://aws.amazon.com/cloudwatch/pricing/).

## 3. Các runtime được hỗ trợ

**📘 Theo docs AWS**

Bạn có thể dùng Lambda Insights với bất kỳ runtime nào hỗ trợ [Lambda extension](03-17-03-runtimes-extensions-api.md).

## 4. Bật Lambda Insights trong Lambda console

**📘 Theo docs AWS**

Bạn có thể bật enhanced monitoring của Lambda Insights trên Lambda Event Function mới và có sẵn. Khi bạn bật Lambda Insights trên một Event Function trong Lambda console với runtime được hỗ trợ, Lambda thêm [extension](03-17-00-lambda-extensions.md) Lambda Insights dưới dạng layer vào Event Function, và kiểm tra hoặc cố gắn policy [CloudWatchLambdaInsightsExecutionRolePolicy](https://console.aws.amazon.com/iam/home#/policies/arn:aws:iam::aws:policy/CloudWatchLambdaInsightsExecutionRolePolicy$jsonEditor) vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function.

**Để bật Lambda Insights trong Lambda console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function.
3. Chọn tab **Configuration**.
4. Trên menu bên trái, chọn **Monitoring and operations tools**.
5. Trên khung **Additional monitoring tools**, chọn **Edit**.
6. Trong **CloudWatch Lambda Insights**, bật **Enhanced monitoring**.
7. Chọn **Save**.

## 5. Bật Lambda Insights bằng code

**📘 Theo docs AWS**

Bạn cũng có thể bật Lambda Insights bằng AWS Command Line Interface (AWS CLI), AWS Serverless Application Model (SAM) CLI, CloudFormation hoặc AWS Cloud Development Kit (AWS CDK). Khi bạn bật Lambda Insights bằng code trên một Event Function có runtime được hỗ trợ, CloudWatch gắn policy [CloudWatchLambdaInsightsExecutionRolePolicy](https://console.aws.amazon.com/iam/home#/policies/arn:aws:iam::aws:policy/CloudWatchLambdaInsightsExecutionRolePolicy$jsonEditor) vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của Event Function.

Xem thêm [Getting started with Lambda Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Lambda-Insights-Getting-Started.html) trong *Amazon CloudWatch User Guide*.

## 6. Dùng Lambda Insights dashboard

**📘 Theo docs AWS**

Lambda Insights dashboard có hai view trong CloudWatch console: multi-function overview và single-function view. Multi-function overview tổng hợp runtime metric của các Lambda Event Function trong AWS account và Region hiện tại. Single-function view hiển thị các runtime metric có sẵn của một Lambda Event Function.

Bạn có thể dùng multi-function overview của Lambda Insights dashboard trong CloudWatch console để xác định các Lambda Event Function bị dùng quá mức hoặc dùng chưa hết công suất. Bạn có thể dùng single-function view của Lambda Insights dashboard trong CloudWatch console để xử lý sự cố từng request riêng lẻ.

**Để xem runtime metric của mọi Event Function**

1. Mở trang [Multi-function](https://console.aws.amazon.com/cloudwatch/home#lambda-insights:performance) trong CloudWatch console.
2. Chọn từ các khoảng thời gian định sẵn, hoặc chọn khoảng thời gian tùy chỉnh.
3. (Tùy chọn) Chọn **Add to dashboard** để thêm các widget vào CloudWatch dashboard.

   ![Multi-function overview trên Lambda Insights dashboard.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-multifunction-view.png)

**Để xem runtime metric của một Event Function**

1. Mở trang [Single-function](https://console.aws.amazon.com/cloudwatch/home#lambda-insights:functions) trong CloudWatch console.
2. Chọn từ các khoảng thời gian định sẵn, hoặc chọn khoảng thời gian tùy chỉnh.
3. (Tùy chọn) Chọn **Add to dashboard** để thêm các widget vào CloudWatch dashboard.

   ![Single-function view trên Lambda Insights dashboard.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambainsights-singlefunction-view.png)

Xem thêm [Creating and working with widgets on CloudWatch dashboards](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/create-and-work-with-widgets.html).

## 7. Quy trình ví dụ để phát hiện bất thường của Event Function

**📘 Theo docs AWS**

Bạn có thể dùng multi-function overview trên Lambda Insights dashboard để xác định và phát hiện bất thường về memory của Event Function. Ví dụ, nếu multi-function overview cho thấy một Event Function dùng lượng lớn memory, bạn có thể xem metric chi tiết về mức dùng memory trong khung **Memory Usage**. Sau đó bạn có thể vào Metrics dashboard để bật anomaly detection hoặc tạo alarm.

**Để bật anomaly detection cho một Event Function**

1. Mở trang [Multi-function](https://console.aws.amazon.com/cloudwatch/home#lambda-insights:performance) trong CloudWatch console.
2. Trong **Function summary**, chọn tên Event Function.

   Single-function view mở ra với runtime metric của Event Function.

   ![Khung function summary trên Lambda Insights dashboard.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-function-summary.png)
3. Trên khung **Memory Usage**, chọn dấu ba chấm dọc, rồi chọn **View in metrics** để mở dashboard **Metrics**.

   ![Menu trên khung Memory Usage.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-memory-usage.png)
4. Trên tab **Graphed metrics**, ở cột **Actions**, chọn biểu tượng đầu tiên để bật anomaly detection cho Event Function.

   ![Tab Graphed metrics của khung Memory Usage.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-graphed-metrics.png)

Xem thêm [Using CloudWatch Anomaly Detection](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/CloudWatch_Anomaly_Detection.html).

## 8. Quy trình ví dụ dùng query để xử lý sự cố Event Function

**📘 Theo docs AWS**

Bạn có thể dùng single-function view trên Lambda Insights dashboard để xác định nguyên nhân gốc khiến thời gian chạy của Event Function tăng đột biến. Ví dụ, nếu multi-function overview cho thấy thời gian chạy của Event Function tăng mạnh, bạn có thể dừng chuột trên hoặc chọn từng Event Function trong khung **Duration** để xác định Event Function nào gây ra việc tăng. Sau đó bạn có thể vào single-function view và xem **Application logs** để xác định nguyên nhân gốc.

**Để chạy query trên một Event Function**

1. Mở trang [Multi-function](https://console.aws.amazon.com/cloudwatch/home#lambda-insights:performance) trong CloudWatch console.
2. Trong khung **Duration**, chọn function để lọc các duration metric.

   ![Một function được chọn trong khung Duration.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-choose-function.png)
3. Mở trang [Single-function](https://console.aws.amazon.com/cloudwatch/home#lambda-insights:functions).
4. Chọn danh sách thả xuống **Filter metrics by function name**, rồi chọn function.
5. Để xem **Most recent 1000 application logs**, chọn tab **Application logs**.
6. Xem **Timestamp** và **Message** để xác định invocation request bạn muốn xử lý sự cố.

   ![Most recent 1000 application logs.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-application-logs.png)
7. Để hiển thị **Most recent 1000 invocations**, chọn tab **Invocations**.
8. Chọn **Timestamp** hoặc **Message** của invocation request bạn muốn xử lý sự cố.

   ![Chọn một invocation request gần đây.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-invocations-function-select.png)
9. Chọn danh sách thả xuống **View logs**, rồi chọn **View performance logs**.

   Một query tự sinh cho Event Function mở ra trong dashboard **Logs Insights**.
10. Chọn **Run query** để sinh một message **Logs** cho invocation request.

    ![Query function đã chọn trong dashboard Logs Insights.](https://docs.aws.amazon.com/lambda/latest/dg/images/lambdainsights-query.png)

## 9. Tiếp theo là gì?

**📘 Theo docs AWS**

- Tìm hiểu cách tạo CloudWatch Logs dashboard trong [Create a Dashboard](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/create_dashboard.html) của *Amazon CloudWatch User Guide*.
- Tìm hiểu cách thêm query vào CloudWatch Logs dashboard trong [Add Query to Dashboard or Export Query Results](https://docs.aws.amazon.com/AmazonCloudWatch/latest/logs/CWL_ExportQueryResults.html) của *Amazon CloudWatch User Guide*.
