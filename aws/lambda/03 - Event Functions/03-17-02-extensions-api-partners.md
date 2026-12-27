# AWS Lambda extensions partners

> Nguồn: **AWS Lambda Developer Guide — AWS Lambda extensions partners**
> <https://docs.aws.amazon.com/lambda/latest/dg/extensions-api-partners.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các extension do AWS quản lý](#1-các-extension-do-aws-quản-lý)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda đã hợp tác với một số bên thứ ba để cung cấp các extension tích hợp với Lambda Event Function. Danh sách sau nêu chi tiết các extension của bên thứ ba sẵn sàng cho bạn dùng bất cứ lúc nào.

- [AppDynamics](https://docs.appdynamics.com/display/PRO20X/Use+the+AppDynamics+AWS+Lambda+Extension+to+Instrument+Serverless+APM+at+Runtime) – Tự động instrument các Lambda Event Function Node.js hoặc Python, cung cấp khả năng quan sát và cảnh báo về hiệu năng Event Function.
- [Axiom](https://axiom.co/docs/apps/lambda) – Cung cấp dashboard để giám sát hiệu năng Lambda Event Function và tổng hợp các metric ở mức hệ thống.
- [Datadog](https://docs.datadoghq.com/serverless/datadog_lambda_library/extension/) – Cung cấp khả năng quan sát toàn diện, theo thời gian thực cho các ứng dụng serverless bằng metric, trace và log.
- [Dynatrace](https://www.dynatrace.com/support/help/technology-support/cloud-platforms/amazon-web-services/integrations/deploy-oneagent-as-lambda-extension/) – Cung cấp khả năng quan sát trace và metric, và dùng AI để tự động phát hiện lỗi và phân tích nguyên nhân gốc trên toàn bộ application stack.
- [Elastic](https://www.elastic.co/guide/en/apm/agent/nodejs/current/lambda.html) – Cung cấp Application Performance Monitoring (APM) để xác định và giải quyết nguyên nhân gốc bằng trace, metric và log được liên hệ với nhau.
- [Epsagon](https://docs.epsagon.com/docs/environment-monitoring/lambda/intro) – Lắng nghe các sự kiện invocation, lưu trace và gửi chúng song song với việc thực thi Lambda Event Function.
- [Fastly](https://docs.fastly.com/signalsciences/install-guides/paas/aws-lambda/) – Bảo vệ Lambda Event Function khỏi hoạt động đáng ngờ, như tấn công kiểu injection, chiếm tài khoản qua credential stuffing, bot độc hại và lạm dụng API.
- [HashiCorp Vault](https://learn.hashicorp.com/tutorials/vault/aws-lambda) – Quản lý secret và cung cấp chúng cho lập trình viên dùng trong code Event Function, mà Event Function không cần biết tới Vault.
- [Honeycomb](https://docs.honeycomb.io/getting-data-in/integrations/aws/aws-lambda/) – Công cụ quan sát để debug app stack của bạn.
- [Lumigo](https://docs.lumigo.io/docs/lambda-extensions) – Profile các Lambda Event Function invocation và thu thập metric để xử lý sự cố trong môi trường serverless và microservice.
- [New Relic](https://docs.newrelic.com/docs/serverless-function-monitoring/aws-lambda-monitoring/get-started/monitoring-aws-lambda-serverless-monitoring) – Chạy bên cạnh Lambda Event Function, tự động thu thập, bổ sung và chuyển telemetry tới nền tảng quan sát hợp nhất của New Relic.
- [Sedai](https://docs.sedai.io/get-started/platform/optimization/aws/lambda) – Nền tảng quản lý cloud tự động, dùng AI/ML, cung cấp việc tối ưu liên tục cho các team vận hành cloud để tối đa hóa mức tiết kiệm chi phí, hiệu năng và tính sẵn sàng ở quy mô lớn.
- [Sentry](https://docs.sentry.io/platforms/javascript/guides/aws-lambda/) – Chẩn đoán, sửa lỗi và tối ưu hiệu năng của Lambda Event Function.
- [Site24x7](https://www.site24x7.com/help/aws/lambda-execution-logs.html) – Có khả năng quan sát theo thời gian thực vào môi trường Lambda của bạn
- [Splunk](https://github.com/signalfx/splunk-otel-lambda) – Thu thập các metric độ phân giải cao, độ trễ thấp để giám sát Lambda Event Function hiệu quả.
- [Sumo Logic](https://help.sumologic.com/03Send-Data/Collect-from-Other-Data-Sources/Collect_AWS_Lambda_Logs_using_an_Extension) – Cung cấp khả năng quan sát tình trạng và hiệu năng của các ứng dụng serverless.
- [Salt Security](https://salt.security/press-releases/salt-security-becomes-the-first-and-only-api-security-vendor-to-join-aws-lambda-ready-program?) – Đơn giản hóa việc quản trị API và bảo mật API cho Lambda Event Function qua việc thiết lập tự động và hỗ trợ nhiều runtime.

## 1. Các extension do AWS quản lý

**📘 Theo docs AWS**

AWS cung cấp các managed extension của riêng mình, gồm:

- [AWS AppConfig](https://docs.aws.amazon.com/appconfig/latest/userguide/appconfig-integration-lambda-extensions.html#appconfig-integration-lambda-extensions-enabling) – Dùng feature flag và dữ liệu động để cập nhật Lambda Event Function. Bạn cũng có thể dùng extension này để cập nhật các cấu hình động khác, như throttle và tinh chỉnh vận hành.
- [Amazon CodeGuru Profiler](https://docs.aws.amazon.com/codeguru/latest/profiler-ug/python-lambda-layers.html) – Cải thiện hiệu năng ứng dụng và giảm chi phí bằng cách chỉ ra dòng code tốn kém nhất của ứng dụng và đưa ra khuyến nghị cải thiện code.
- [CloudWatch Lambda Insights](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Lambda-Insights.html) – Giám sát, xử lý sự cố và tối ưu hiệu năng của Lambda Event Function qua các dashboard tự động.
- [AWS Distro for OpenTelemetry (ADOT)](https://aws.amazon.com/otel) – Cho phép Event Function gửi dữ liệu trace tới các service giám sát của AWS như AWS X-Ray, và tới các đích hỗ trợ OpenTelemetry như Honeycomb và Lightstep.
- [AWS Parameters and Secrets](03-11-16-with-secrets-manager.md) – Lấy an toàn các parameter từ AWS Systems Manager Parameter Store và secret từ AWS Secrets Manager trong Lambda Event Function.

Để xem thêm các extension mẫu và project demo, xem [AWS Lambda Extensions](https://github.com/aws-samples/aws-lambda-extensions).
