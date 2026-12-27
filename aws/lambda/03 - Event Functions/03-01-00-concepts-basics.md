# How Lambda works

> Nguồn: **AWS Lambda Developer Guide — How Lambda works**
> <https://docs.aws.amazon.com/lambda/latest/dg/concepts-basics.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Lambda function là khối cơ bản dùng để xây dựng ứng dụng Lambda. Để viết function, bạn cần hiểu các khái niệm và thành phần cốt lõi tạo nên mô hình lập trình của Lambda. Phần này hướng dẫn bạn qua các yếu tố nền tảng cần biết để bắt đầu xây dựng ứng dụng serverless với Lambda.

- **[Lambda function và function handler](#1-lambda-function-và-function-handler)** - Lambda function là một khối code nhỏ chạy để phản hồi event. Function là khối cơ bản dùng để xây dựng ứng dụng. Function handler là điểm vào (entry point) cho các event object mà code của Lambda function xử lý.
- **[Execution environment và runtime](#2-execution-environment-và-runtime)** - Lambda execution environment quản lý các tài nguyên cần để chạy function. Runtime là môi trường theo từng ngôn ngữ mà function của bạn chạy trong đó.
- **[Event và trigger](#3-event-và-trigger)** - Các dịch vụ AWS khác có thể gọi function của bạn để phản hồi những event cụ thể.
- **[Permission và role của Lambda](#4-permission-và-role-của-lambda)** - Kiểm soát ai được truy cập function của bạn và function được tương tác với những dịch vụ AWS nào khác.

> **Mẹo**
>
> Nếu bạn muốn bắt đầu bằng việc hiểu phát triển serverless nói chung, xem [Understanding the difference between traditional and serverless development](https://docs.aws.amazon.com/serverless/latest/devguide/serverless-shift-mindset.html) trong *AWS Serverless Developer Guide*.

## 1. Lambda function và function handler

**📘 Theo docs AWS**

Trong Lambda, **function** là khối nền tảng dùng để tạo ứng dụng. Lambda function là một đoạn code chạy để phản hồi event, chẳng hạn khi user bấm một nút trên website hoặc khi một file được upload lên bucket Amazon Simple Storage Service (Amazon S3). Với durable functions, code của bạn có thể tạm dừng thực thi giữa các bước và tự động giữ state, nên rất phù hợp cho các workflow chạy dài như xử lý đơn hàng hoặc kiểm duyệt nội dung. Bạn có thể coi function như một chương trình khép kín có các đặc tính liệt kê bên dưới.

**Function handler** của Lambda là method trong code function dùng để xử lý event. Khi function chạy để phản hồi một event, Lambda chạy function handler. Dữ liệu về event khiến function chạy được truyền thẳng vào handler. Code trong một Lambda function có thể chứa nhiều hơn một method hoặc function, nhưng mỗi Lambda function chỉ có thể có một handler.

Để tạo Lambda function, bạn đóng gói code function cùng các dependency vào một deployment package. Lambda hỗ trợ hai loại deployment package: [file nén .zip](03-07-01-00-configuration-function-zip.md) và [container image](03-07-02-images-create.md).

- Một function có một công việc hoặc mục đích cụ thể
- Function chỉ chạy khi cần, để phản hồi các event cụ thể
- Function tự động dừng khi chạy xong

**💡 Giải thích thêm**

- **Function** là cả khối code bạn deploy. **Handler** là đúng một method trong đó mà Lambda sẽ gọi. Các method khác do handler gọi tới.
- Ở trang gốc, danh sách ba đặc tính nằm sau đoạn về deployment package, nhưng nó mô tả "chương trình khép kín có các đặc tính" ở đoạn đầu.

## 2. Execution environment và runtime

**📘 Theo docs AWS**

Lambda function chạy bên trong một *[execution environment](03-01-01-02-lambda-runtime-environment.md)* an toàn, cô lập, do Lambda quản lý cho bạn. Với [durable functions](03-12-00-durable-functions.md), execution environment có thêm các thành phần để quản lý state và điều phối workflow. Execution environment quản lý các process và tài nguyên cần để chạy function. Khi function được gọi lần đầu, Lambda tạo một execution environment mới để function chạy trong đó. Sau khi function chạy xong, Lambda không dừng execution environment ngay; nếu function được gọi lại, Lambda có thể tái sử dụng execution environment đang có.

Execution environment còn chứa một *runtime*, là môi trường theo từng ngôn ngữ, chuyển thông tin event và response qua lại giữa Lambda và function của bạn. Lambda cung cấp một số [managed runtime](03-05-00-lambda-runtimes.md) cho các ngôn ngữ lập trình phổ biến nhất. Với [customer-managed runtime](03-06-00-runtimes-customer-managed.md), bạn kiểm soát nội dung runtime, việc vá lỗi và vòng đời, và có thể triển khai bản cập nhật cho nhiều function mà không cần deploy lại chúng.

Với managed runtime, Lambda tự động áp dụng các bản cập nhật và bản vá bảo mật cho những function dùng runtime đó.

**💡 Giải thích thêm**

- **Execution environment** là "căn phòng" chứa process và tài nguyên. **Runtime** là "người phiên dịch" trong phòng đó, chuyển event và response giữa Lambda với code của bạn.
- Khác biệt giữa hai kiểu runtime nằm ở việc **ai vá lỗi**: managed runtime do Lambda tự vá, customer-managed runtime do bạn kiểm soát.

## 3. Event và trigger

**📘 Theo docs AWS**

Bạn có thể gọi Lambda function trực tiếp bằng Lambda console, [AWS CLI](https://aws.amazon.com/cli/) hoặc một trong các [AWS SDK](https://aws.amazon.com/developer/tools/). Trong ứng dụng production, thường gặp hơn là function được một dịch vụ AWS khác gọi để phản hồi một event cụ thể. Ví dụ, bạn có thể muốn function chạy mỗi khi có một item được thêm vào bảng Amazon DynamoDB.

Để function phản hồi event, bạn thiết lập một **trigger**. Trigger kết nối function với một event source, và một function có thể có nhiều trigger. Khi event xảy ra, Lambda nhận event data dưới dạng tài liệu JSON và chuyển nó thành một object mà code của bạn xử lý được. Bạn có thể định nghĩa định dạng JSON sau cho event, và Lambda runtime chuyển JSON này thành object trước khi truyền vào handler của function.

**Ví dụ: event Lambda tự định nghĩa**

```
{
  "Location": "SEA",
  "WeatherData":{
    "TemperaturesF":{
      "MinTempF": 22,
      "MaxTempF": 78
    },
    "PressuresHPa":{
      "MinPressureHPa": 1015,
      "MaxPressureHPa": 1027
    }
  }
}
```

Các dịch vụ stream và queue như Amazon Kinesis hoặc Amazon SQS dùng [event source mapping](03-08-03-00-invocation-eventsourcemapping.md) thay cho trigger thông thường. Event source mapping poll nguồn để lấy dữ liệu mới, gom các record thành batch, rồi gọi function với các event đã gom. Xem thêm [How event source mappings differ from direct triggers](03-08-03-00-invocation-eventsourcemapping.md).

Để hiểu trigger hoạt động thế nào, hãy bắt đầu bằng tutorial [Use an Amazon S3 trigger](03-11-15-01-with-s3-example.md). Để có cái nhìn tổng quan về cách dùng trigger và hướng dẫn tạo trigger bằng Lambda console, xem [Integrating other services](03-11-00-lambda-services.md).

**💡 Giải thích thêm**

- **Event** là dữ liệu mô tả chuyện đã xảy ra. **Trigger** là mối nối khiến chuyện đó gọi tới function.
- **Trigger thông thường**: event xảy ra thì dịch vụ gọi function. **Event source mapping**: có bộ phận chủ động đi hỏi (poll) nguồn, gom dữ liệu thành batch rồi mới gọi function.

## 4. Permission và role của Lambda

**📘 Theo docs AWS**

Với Lambda, có hai loại [permission](03-23-02-00-permissions-granting-access.md) chính mà bạn cần cấu hình:

- Permission mà function của bạn cần để truy cập các dịch vụ AWS khác
- Permission mà các user và dịch vụ AWS khác cần để truy cập function của bạn

Các phần sau mô tả cả hai loại permission này và bàn về best practice để áp dụng permission theo đặc quyền tối thiểu.

### Permission để function truy cập các tài nguyên AWS khác

Lambda function thường cần truy cập các tài nguyên AWS khác và thực hiện hành động trên chúng. Ví dụ, một function có thể đọc item từ bảng DynamoDB, lưu object vào S3 bucket hoặc ghi vào Amazon SQS queue. Để cấp cho function permission cần thiết cho các hành động này, bạn dùng *[execution role](03-23-01-00-lambda-intro-execution-role.md)*.

Lambda execution role là một loại [role](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_roles.html) đặc biệt của AWS Identity and Access Management (IAM). Đó là một danh tính bạn tạo trong tài khoản, gắn với các permission cụ thể được định nghĩa trong một *policy*.

Mọi Lambda function đều phải có execution role, và một role có thể được nhiều function dùng chung. Khi function được gọi, Lambda assume execution role của function và được cấp quyền thực hiện các hành động định nghĩa trong policy của role.

Khi bạn tạo function trong Lambda console, Lambda tự động tạo execution role cho function. Policy của role này cấp cho function permission cơ bản để ghi log ra Amazon CloudWatch Logs. Để function được thực hiện hành động trên các tài nguyên AWS khác, bạn cần sửa role để thêm permission.

Cách dễ nhất để thêm permission là dùng [managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#aws-managed-policies) của AWS. Managed policy do AWS tạo và quản trị, cung cấp permission cho nhiều use case phổ biến. Ví dụ, nếu function thực hiện các thao tác CRUD trên bảng DynamoDB, bạn có thể thêm policy [AmazonDynamoDBFullAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonDynamoDBFullAccess.html) vào role.

### Permission để user và tài nguyên khác truy cập function của bạn

Để cấp cho dịch vụ AWS khác quyền truy cập Lambda function, bạn dùng *[resource-based policy](03-23-02-02-00-access-control-resource-based.md)*. Trong IAM, resource-based policy được gắn vào một tài nguyên (ở đây là Lambda function của bạn) và định nghĩa ai được truy cập tài nguyên đó, cùng những hành động họ được phép thực hiện.

Để một dịch vụ AWS khác gọi function qua trigger, resource-based policy của function phải cấp cho dịch vụ đó quyền dùng action `lambda:InvokeFunction`. Nếu bạn tạo trigger bằng console, Lambda tự động thêm permission này cho bạn.

Để cấp quyền truy cập function cho các AWS user khác, bạn có thể định nghĩa trong resource-based policy của function theo đúng cách làm với dịch vụ hoặc tài nguyên AWS khác. Bạn cũng có thể dùng *[identity-based policy](03-23-02-01-00-access-control-identity-based.md)* gắn với user đó.

### Best practice cho Lambda permission

Khi thiết lập permission bằng IAM policy, [best practice về bảo mật](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) là chỉ cấp những permission cần để thực hiện tác vụ. Đây gọi là nguyên tắc *đặc quyền tối thiểu* (least privilege). Để bắt đầu cấp permission cho function, bạn có thể chọn dùng AWS managed policy. Managed policy có thể là cách nhanh và dễ nhất để cấp permission cho một tác vụ, nhưng chúng cũng có thể chứa những permission bạn không cần. Khi chuyển từ giai đoạn phát triển ban đầu sang test và production, chúng tôi khuyến nghị giảm permission xuống chỉ còn những gì cần thiết, bằng cách tự định nghĩa [customer-managed policy](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_managed-vs-inline.html#customer-managed-policies).

Nguyên tắc tương tự áp dụng khi cấp quyền truy cập function bằng resource-based policy. Ví dụ, nếu muốn cấp cho Amazon S3 quyền gọi function, best practice là giới hạn truy cập ở từng bucket riêng lẻ, hoặc các bucket trong những tài khoản AWS nhất định, thay vì cấp quyền bao trùm cho cả dịch vụ S3.

**💡 Giải thích thêm**

| Câu hỏi | Công cụ | Gắn vào đâu |
| --- | --- | --- |
| Function **được làm gì** với dịch vụ khác? (chiều đi ra) | Execution role | Function assume role này khi chạy |
| **Ai được gọi** function? (chiều đi vào) | Resource-based policy | Function |
| | hoặc identity-based policy | User |
