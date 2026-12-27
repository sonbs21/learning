# Tutorial: Using AWS Lambda with Amazon Simple Notification Service

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using AWS Lambda with Amazon Simple Notification Service**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-sns-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có function code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby và Rust. File này giữ code **Java**, và giữ code **JavaScript** vì các lệnh đóng gói và tạo function của tutorial viết cho Node.js.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
   - [1.1. Cài AWS Command Line Interface](#11-cài-aws-command-line-interface)
2. [Tạo Amazon SNS topic (account A)](#2-tạo-amazon-sns-topic-account-a)
3. [Tạo function execution role (account B)](#3-tạo-function-execution-role-account-b)
4. [Tạo Lambda Event Function (account B)](#4-tạo-lambda-event-function-account-b)
5. [Thêm permission vào Event Function (account B)](#5-thêm-permission-vào-event-function-account-b)
6. [Cấp cross-account permission cho Amazon SNS subscription (account A)](#6-cấp-cross-account-permission-cho-amazon-sns-subscription-account-a)
7. [Tạo subscription (account B)](#7-tạo-subscription-account-b)
8. [Publish message tới topic (account A và account B)](#8-publish-message-tới-topic-account-a-và-account-b)
9. [Dọn dẹp resource](#9-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn dùng một Lambda Event Function trong một AWS account để subscribe vào một Amazon Simple Notification Service (Amazon SNS) topic ở một AWS account khác. Khi bạn publish message tới Amazon SNS topic, Lambda Event Function đọc nội dung message và ghi ra Amazon CloudWatch Logs. Để hoàn thành tutorial này, bạn dùng AWS Command Line Interface (AWS CLI).

![Một Amazon SNS topic nối với một Lambda Event Function, function này nối với một CloudWatch Logs log group.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_resources.png)

Để hoàn thành tutorial này, bạn thực hiện các bước sau:

- Trong **account A**, tạo một Amazon SNS topic.
- Trong **account B**, tạo một Lambda Event Function đọc message từ topic.
- Trong **account B**, tạo một subscription tới topic.
- Publish message tới Amazon SNS topic trong **account A** và xác nhận Lambda Event Function trong **account B** ghi chúng ra CloudWatch Logs.

Qua các bước này, bạn học cách cấu hình một Amazon SNS topic để gọi một Lambda Event Function. Bạn cũng học cách tạo một AWS Identity and Access Management (IAM) policy cho phép một resource ở AWS account khác gọi Lambda.

Trong tutorial, bạn dùng hai AWS account riêng biệt. Các lệnh AWS CLI minh họa điều này bằng hai named profile tên `accountA` và `accountB`, mỗi profile được cấu hình cho một AWS account khác nhau. Để tìm hiểu cách cấu hình AWS CLI dùng các profile khác nhau, xem [Configuration and credential file settings](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-files.html) trong *AWS Command Line Interface User Guide for Version 2*. Hãy đảm bảo cấu hình cùng một AWS Region mặc định cho cả hai profile.

Nếu các AWS CLI profile bạn tạo cho hai AWS account dùng tên khác, hoặc nếu bạn dùng default profile và một named profile, hãy sửa các lệnh AWS CLI trong các bước sau cho phù hợp.

## 1. Điều kiện cần

### 1.1. Cài AWS Command Line Interface

**📘 Theo docs AWS**

Nếu bạn chưa cài AWS Command Line Interface, làm theo các bước trong [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) để cài.

Tutorial này cần một terminal hoặc shell dòng lệnh để chạy lệnh. Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI thường dùng với Lambda (như `zip`) không được các terminal có sẵn của hệ điều hành hỗ trợ. Để có phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10).

## 2. Tạo Amazon SNS topic (account A)

**📘 Theo docs AWS**

![Bước đầu tiên: tạo Amazon SNS topic.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_1.png)

**Để tạo topic**

- Trong **account A**, tạo một Amazon SNS standard topic bằng lệnh AWS CLI sau.

```
aws sns create-topic --name sns-topic-for-lambda --profile accountA
```

   Bạn sẽ thấy output tương tự như sau.

```
{
    "TopicArn": "arn:aws:sns:us-west-2:123456789012:sns-topic-for-lambda"
}
```

   Ghi lại Amazon Resource Name (ARN) của topic. Bạn sẽ cần nó ở phần sau của tutorial, khi thêm permission để Lambda Event Function subscribe vào topic.

## 3. Tạo function execution role (account B)

**📘 Theo docs AWS**

![Bước tiếp theo: tạo execution role.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_2.png)

Execution role là một IAM role cấp cho Lambda Event Function permission truy cập các AWS service và resource. Trước khi tạo function trong **account B**, bạn tạo một role cho function các permission cơ bản để ghi log vào CloudWatch Logs. Chúng ta sẽ thêm permission đọc từ Amazon SNS topic ở một bước sau.

**Để tạo execution role**

1. Trong **account B**, mở [trang roles](https://console.aws.amazon.com/iam/home#/roles) trong IAM console.
2. Chọn **Create role**.
3. Với **Trusted entity type**, chọn **AWS service**.
4. Với **Use case**, chọn **Lambda**.
5. Chọn **Next**.
6. Thêm một permissions policy cơ bản vào role bằng cách làm như sau:
   1. Trong ô tìm kiếm **Permissions policies**, nhập **AWSLambdaBasicExecutionRole**.
   2. Chọn **Next**.
7. Hoàn tất việc tạo role bằng cách làm như sau:
   1. Dưới **Role details**, nhập **lambda-sns-role** cho **Role name**.
   2. Chọn **Create role**.

**💡 Giải thích thêm**

Khi làm bước 6, nhớ đánh dấu chọn policy **AWSLambdaBasicExecutionRole** trong kết quả tìm kiếm trước khi chọn **Next**. Trang gốc không ghi thao tác này.

## 4. Tạo Lambda Event Function (account B)

**📘 Theo docs AWS**

![Bước tiếp theo: tạo function.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_3.png)

Tạo một Lambda Event Function xử lý các Amazon SNS message. Function code ghi nội dung message của từng record vào Amazon CloudWatch Logs.

Tutorial này dùng runtime Node.js 24, nhưng chúng tôi cũng cung cấp code ví dụ bằng các ngôn ngữ runtime khác. Bạn có thể chọn tab trong ô sau để xem code cho runtime bạn quan tâm. Code JavaScript bạn sẽ dùng ở bước này nằm trong ví dụ đầu tiên của tab **JavaScript**.

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-sns-to-lambda).

Tiêu thụ một SNS event với Lambda bằng Java.

```java
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNSRecord;


import java.util.Iterator;
import java.util.List;

public class SNSEventHandler implements RequestHandler<SNSEvent, Boolean> {
    LambdaLogger logger;

    @Override
    public Boolean handleRequest(SNSEvent event, Context context) {
        logger = context.getLogger();
        List<SNSRecord> records = event.getRecords();
        if (!records.isEmpty()) {
            Iterator<SNSRecord> recordsIter = records.iterator();
            while (recordsIter.hasNext()) {
                processRecord(recordsIter.next());
            }
        }
        return Boolean.TRUE;
    }

    public void processRecord(SNSRecord record) {
        try {
            String message = record.getSNS().getMessage();
            logger.log("message: " + message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
```

**JavaScript — SDK for JavaScript (v3)**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/blob/main/integration-sns-to-lambda).

Tiêu thụ một SNS event với Lambda bằng JavaScript.

```javascript
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
exports.handler = async (event, context) => {
  for (const record of event.Records) {
    await processMessageAsync(record);
  }
  console.info("done");
};

async function processMessageAsync(record) {
  try {
    const message = JSON.stringify(record.Sns.Message);
    console.log(`Processed message ${message}`);
    await Promise.resolve(1); //Placeholder for actual async work
  } catch (err) {
    console.error("An error occurred");
    throw err;
  }
}
```

**Để tạo Event Function**

1. Tạo một thư mục cho project, rồi chuyển vào thư mục đó.

```
mkdir sns-tutorial
cd sns-tutorial
```

2. Sao chép code JavaScript mẫu vào một file mới tên `index.js`.
3. Tạo một deployment package bằng lệnh `zip` sau.

```
zip function.zip index.js
```

4. Chạy lệnh AWS CLI sau để tạo Lambda Event Function trong **account B**.

```
aws lambda create-function --function-name Function-With-SNS \
    --zip-file fileb://function.zip --handler index.handler --runtime nodejs24.x \
    --role arn:aws:iam::<AccountB_ID>:role/lambda-sns-role  \
    --timeout 60 --profile accountB
```

   Bạn sẽ thấy output tương tự như sau.

```
{
    "FunctionName": "Function-With-SNS",
    "FunctionArn": "arn:aws:lambda:us-west-2:123456789012:function:Function-With-SNS",
    "Runtime": "nodejs24.x",
    "Role": "arn:aws:iam::123456789012:role/lambda_basic_role",
    "Handler": "index.handler",
    ...
    "RuntimeVersionConfig": {
        "RuntimeVersionArn": "arn:aws:lambda:us-west-2::runtime:7d5f06b69c951da8a48b926ce280a9daf2e8bb1a74fc4a2672580c787d608206"
    }
}
```

5. Ghi lại Amazon Resource Name (ARN) của function. Bạn sẽ cần nó ở phần sau của tutorial, khi thêm permission để cho phép Amazon SNS gọi function.

**💡 Giải thích thêm**

Các bước 2–4 chỉ đúng cho code JavaScript. Nếu dùng code Java:

- Thay bước 2 và 3 bằng việc build một file JAR hoặc .zip chứa class và các dependency. Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
- Ở bước 4, đổi `--zip-file` sang file bạn build ra, `--runtime` sang một runtime Java, và `--handler` thành `example.SNSEventHandler::handleRequest` (package `example`, class `SNSEventHandler`).

Khi thay các giá trị trong lệnh, bỏ luôn cả dấu `<` và `>`, ví dụ `<AccountB_ID>` thành `111122223333`.

Các output mẫu trên trang này không khớp nhau: chỗ thì `us-west-2`, chỗ thì `us-east-1`, và role trong output là `lambda_basic_role` thay vì `lambda-sns-role`. Hãy dùng ARN mà lệnh của bạn trả về, và dùng cùng một Region cho mọi bước.

## 5. Thêm permission vào Event Function (account B)

**📘 Theo docs AWS**

![Bước tiếp theo: thêm permission vào function.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_4.png)

Để Amazon SNS gọi được function, bạn cần cấp permission cho nó trong một statement của [resource-based policy](03-23-02-02-00-access-control-resource-based.md). Bạn thêm statement này bằng lệnh AWS CLI `add-permission`.

**Để cấp cho Amazon SNS permission gọi Event Function**

- Trong **account B**, chạy lệnh AWS CLI sau, dùng ARN của Amazon SNS topic bạn đã ghi lại trước đó.

```
aws lambda add-permission --function-name Function-With-SNS \
    --source-arn arn:aws:sns:us-east-1:<AccountA_ID>:sns-topic-for-lambda \
    --statement-id function-with-sns --action "lambda:InvokeFunction" \
    --principal sns.amazonaws.com --profile accountB
```

   Bạn sẽ thấy output tương tự như sau.

```
{
    "Statement": "{\"Condition\":{\"ArnLike\":{\"AWS:SourceArn\":
      \"arn:aws:sns:us-east-1:<AccountA_ID>:sns-topic-for-lambda\"}},
      \"Action\":[\"lambda:InvokeFunction\"],
      \"Resource\":\"arn:aws:lambda:us-east-1:<AccountB_ID>:function:Function-With-SNS\",
      \"Effect\":\"Allow\",\"Principal\":{\"Service\":\"sns.amazonaws.com\"},
      \"Sid\":\"function-with-sns\"}"
}
```

> **Lưu ý**
>
> Nếu account có Amazon SNS topic nằm ở một [AWS Region opt-in](https://docs.aws.amazon.com/accounts/latest/reference/manage-acct-regions.html), bạn cần chỉ định region trong principal. Ví dụ, nếu bạn làm việc với một Amazon SNS topic ở region Asia Pacific (Hong Kong), bạn cần chỉ định `sns.ap-east-1.amazonaws.com` thay vì `sns.amazonaws.com` cho principal.

## 6. Cấp cross-account permission cho Amazon SNS subscription (account A)

**📘 Theo docs AWS**

![Bước tiếp theo: cấp cross-account permission.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_5.png)

Để Lambda Event Function trong **account B** subscribe vào Amazon SNS topic bạn đã tạo trong **account A**, bạn cần cấp permission cho **account B** subscribe vào topic. Bạn cấp permission này bằng lệnh AWS CLI `add-permission`.

**Để cấp permission cho account B subscribe vào topic**

- Trong **account A**, chạy lệnh AWS CLI sau. Dùng ARN của Amazon SNS topic bạn đã ghi lại trước đó.

```
aws sns add-permission --label lambda-access --aws-account-id <AccountB_ID> \
    --topic-arn arn:aws:sns:us-east-1:<AccountA_ID>:sns-topic-for-lambda \
    --action-name Subscribe ListSubscriptionsByTopic --profile accountA
```

**💡 Giải thích thêm**

Tutorial có hai lệnh cùng tên `add-permission` nhưng khác service và khác chiều:

| Lệnh | Chạy ở | Cho phép |
| --- | --- | --- |
| `aws lambda add-permission` | Account B | SNS topic của account A gọi function |
| `aws sns add-permission` | Account A | Account B subscribe vào topic |

## 7. Tạo subscription (account B)

**📘 Theo docs AWS**

![Bước tiếp theo: tạo subscription.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_6.png)

Trong **account B**, giờ bạn subscribe Lambda Event Function vào Amazon SNS topic đã tạo ở đầu tutorial trong **account A**. Khi một message được gửi tới topic này (`sns-topic-for-lambda`), Amazon SNS gọi Lambda Event Function `Function-With-SNS` trong **account B**.

**Để tạo subscription**

- Trong **account B**, chạy lệnh AWS CLI sau. Dùng region mặc định nơi bạn đã tạo topic, và ARN của topic và Lambda Event Function.

```
aws sns subscribe --protocol lambda \
    --region us-east-1 \
    --topic-arn arn:aws:sns:us-east-1:<AccountA_ID>:sns-topic-for-lambda \
    --notification-endpoint arn:aws:lambda:us-east-1:<AccountB_ID>:function:Function-With-SNS \
    --profile accountB
```

   Bạn sẽ thấy output tương tự như sau.

```
{
    "SubscriptionArn": "arn:aws:sns:us-east-1:<AccountA_ID>:sns-topic-for-lambda:5d906xxxx-7c8x-45dx-a9dx-0484e31c98xx"
}
```

## 8. Publish message tới topic (account A và account B)

**📘 Theo docs AWS**

![Bước tiếp theo: publish message.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-sns-tutorial/sns_tut_steps_7.png)

Giờ Lambda Event Function trong **account B** đã subscribe vào Amazon SNS topic trong **account A**, đã tới lúc test thiết lập bằng cách publish message tới topic. Để xác nhận Amazon SNS đã gọi Lambda Event Function, bạn dùng CloudWatch Logs để xem output của function.

**Để publish một message tới topic và xem output của Event Function**

1. Nhập `Hello World` vào một file text và lưu thành `message.txt`.
2. Từ cùng thư mục bạn đã lưu file text, chạy lệnh AWS CLI sau trong **account A**. Dùng ARN của topic của bạn.

```
aws sns publish --message file://message.txt --subject Test \
    --topic-arn arn:aws:sns:us-east-1:<AccountA_ID>:sns-topic-for-lambda \
    --profile accountA
```

   Lệnh này trả về một message ID có định danh duy nhất, cho biết Amazon SNS đã chấp nhận message. Sau đó Amazon SNS cố chuyển message tới các subscriber của topic. Để xác nhận Amazon SNS đã gọi Lambda Event Function, dùng CloudWatch Logs để xem output của function:

3. Trong **account B**, mở trang [Log groups](https://console.aws.amazon.com/cloudwatch/home#logsV2:log-groups) của Amazon CloudWatch console.
4. Chọn log group của function (`/aws/lambda/Function-With-SNS`).
5. Chọn log stream mới nhất.
6. Nếu function được gọi đúng, bạn sẽ thấy output tương tự như sau, cho thấy nội dung message bạn đã publish tới topic.

```
2023-07-31T21:42:51.250Z c1cba6b8-ade9-4380-aa32-d1a225da0e48 INFO Processed message Hello World
2023-07-31T21:42:51.250Z c1cba6b8-ade9-4380-aa32-d1a225da0e48 INFO done
```

**💡 Giải thích thêm**

Log mẫu là của code JavaScript. Code Java ghi `message: Hello World`, và không ghi dòng `done`.

## 9. Dọn dẹp resource

**📘 Theo docs AWS**

Giờ bạn có thể xóa các resource đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các AWS resource không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

Trong **Account A**, dọn dẹp Amazon SNS topic.

**Để xóa Amazon SNS topic**

1. Mở [trang Topics](https://console.aws.amazon.com/sns/home#topics:) của Amazon SNS console.
2. Chọn topic bạn đã tạo.
3. Chọn **Delete**.
4. Nhập **delete me** vào ô nhập.
5. Chọn **Delete**.

Trong **Account B**, dọn dẹp execution role, Lambda Event Function và Amazon SNS subscription.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên của role vào ô nhập và chọn **Delete**.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

**Để xóa Amazon SNS subscription**

1. Mở [trang Subscriptions](https://console.aws.amazon.com/sns/home#subscriptions:) của Amazon SNS console.
2. Chọn subscription bạn đã tạo.
3. Chọn **Delete**, **Delete**.
