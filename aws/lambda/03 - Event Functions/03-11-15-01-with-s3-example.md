# Tutorial: Using an Amazon S3 trigger to invoke a Lambda Event Function

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using an Amazon S3 trigger to invoke a Lambda Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-s3-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** trang gốc có function code cho .NET, Go, Java, JavaScript, TypeScript, PHP, Python, Ruby và Rust. File này giữ code **Java**, và giữ code **Python** vì các bước trong console của tutorial viết cho Python.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tạo Amazon S3 bucket](#1-tạo-amazon-s3-bucket)
2. [Upload một object test vào bucket](#2-upload-một-object-test-vào-bucket)
3. [Tạo permissions policy](#3-tạo-permissions-policy)
4. [Tạo execution role](#4-tạo-execution-role)
5. [Tạo Lambda Event Function](#5-tạo-lambda-event-function)
6. [Deploy Event Function code](#6-deploy-event-function-code)
7. [Tạo Amazon S3 trigger](#7-tạo-amazon-s3-trigger)
8. [Test Lambda Event Function với một dummy event](#8-test-lambda-event-function-với-một-dummy-event)
   - [8.1. Test Lambda Event Function với Amazon S3 trigger](#81-test-lambda-event-function-với-amazon-s3-trigger)
9. [Dọn dẹp resource](#9-dọn-dẹp-resource)
10. [Bước tiếp theo](#10-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn dùng console để tạo một Lambda Event Function và cấu hình trigger cho một Amazon Simple Storage Service (Amazon S3) bucket. Mỗi khi bạn thêm một object vào Amazon S3 bucket, function chạy và ghi loại object ra Amazon CloudWatch Logs.

![Luồng dữ liệu giữa một S3 bucket, một Lambda Event Function và CloudWatch Logs.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3_tut_config.png)

Tutorial này trình bày cách:

1. Tạo một Amazon S3 bucket.
2. Tạo một Lambda Event Function trả về loại của các object trong một Amazon S3 bucket.
3. Cấu hình một Lambda trigger gọi function khi có object được upload vào bucket.
4. Test function, trước hết với một dummy event, rồi dùng trigger.

Khi hoàn thành các bước này, bạn sẽ biết cách cấu hình một Lambda Event Function chạy mỗi khi object được thêm vào hoặc xóa khỏi một Amazon S3 bucket. Bạn có thể hoàn thành tutorial này chỉ bằng AWS Management Console.

## 1. Tạo Amazon S3 bucket

**📘 Theo docs AWS**

![Bước đầu tiên: Tạo Amazon S3 bucket.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps1.png)

**Để tạo Amazon S3 bucket**

1. Mở [Amazon S3 console](https://console.aws.amazon.com/s3) và chọn trang **General purpose buckets**.
2. Chọn AWS Region gần vị trí địa lý của bạn nhất. Bạn có thể đổi region bằng danh sách thả xuống ở đầu màn hình. Ở phần sau của tutorial, bạn phải tạo Lambda Event Function trong cùng Region.

   ![Hình menu region thả xuống trong S3 console.](https://docs.aws.amazon.com/lambda/latest/dg/images/console_region_select.png)

3. Chọn **Create bucket**.
4. Trong **General configuration**, làm như sau:
   1. Với **Bucket type**, đảm bảo **General purpose** được chọn.
   2. Với **Bucket name**, nhập một tên duy nhất trên toàn cầu và đáp ứng [Bucket naming rules](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucketnamingrules.html) của Amazon S3. Tên bucket chỉ có thể chứa chữ thường, chữ số, dấu chấm (.) và dấu gạch ngang (-).
5. Để mọi tùy chọn khác ở giá trị mặc định và chọn **Create bucket**.

## 2. Upload một object test vào bucket

**📘 Theo docs AWS**

![Bước tiếp theo: Upload một object test.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps2.png)

**Để upload một object test**

1. Mở trang [Buckets](https://console.aws.amazon.com/s3/buckets) của Amazon S3 console và chọn bucket bạn đã tạo ở bước trước.
2. Chọn **Upload**.
3. Chọn **Add files** và chọn object bạn muốn upload. Bạn có thể chọn bất kỳ file nào (ví dụ `HappyFace.jpg`).
4. Chọn **Open**, rồi chọn **Upload**.

Ở phần sau của tutorial, bạn sẽ test Lambda Event Function bằng object này.

## 3. Tạo permissions policy

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo permissions policy cho Lambda.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps3.png)

Tạo một permissions policy cho phép Lambda lấy object từ một Amazon S3 bucket và ghi vào Amazon CloudWatch Logs.

**Để tạo policy**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home#/policies) của IAM console.
2. Chọn **Create Policy**.
3. Chọn tab **JSON**, rồi dán custom policy sau vào JSON editor.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "logs:PutLogEvents",
                "logs:CreateLogGroup",
                "logs:CreateLogStream"
            ],
            "Resource": "arn:aws:logs:*:*:*"
        },
        {
            "Effect": "Allow",
            "Action": [
                "s3:GetObject"
            ],
            "Resource": "arn:aws:s3:::*/*"
        }
    ]
}
```

4. Chọn **Next: Tags**.
5. Chọn **Next: Review**.
6. Trong **Review policy**, với **Name** của policy, nhập **s3-trigger-tutorial**.
7. Chọn **Create policy**.

## 4. Tạo execution role

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo execution role.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps4.png)

Một [execution role](03-23-01-00-lambda-intro-execution-role.md) là một AWS Identity and Access Management (IAM) role cấp cho Lambda Event Function permission truy cập các AWS service và resource. Ở bước này, tạo một execution role dùng permissions policy bạn đã tạo ở bước trước.

**Để tạo execution role và gắn custom permissions policy**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn **Create role**.
3. Với loại trusted entity, chọn **AWS service**, rồi với use case, chọn **Lambda**.
4. Chọn **Next**.
5. Trong ô tìm kiếm policy, nhập **s3-trigger-tutorial**.
6. Trong kết quả tìm kiếm, chọn policy bạn đã tạo (`s3-trigger-tutorial`), rồi chọn **Next**.
7. Trong **Role details**, với **Role name**, nhập **lambda-s3-trigger-role**, rồi chọn **Create role**.

## 5. Tạo Lambda Event Function

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo Lambda Event Function.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps5.png)

Tạo một Lambda Event Function trong console dùng runtime Python 3.14.

**Để tạo Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Đảm bảo bạn đang làm việc trong cùng AWS Region mà bạn đã tạo Amazon S3 bucket. Bạn có thể đổi Region bằng danh sách thả xuống ở đầu màn hình.

   ![Hình menu region thả xuống trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/console_region_select.png)

3. Chọn **Create Event Function**.
4. Chọn **Author from scratch**.
5. Trong **Basic information**, làm như sau:
   1. Với **Function name**, nhập `s3-trigger-tutorial`.
   2. Với **Runtime**, chọn **Python 3.14**.
   3. Với **Architecture**, chọn **x86\_64**.
6. Trong tab **Change default execution role**, làm như sau:
   1. Mở rộng tab, rồi chọn **Use an existing role**.
   2. Chọn `lambda-s3-trigger-role` bạn đã tạo trước đó.
7. Chọn **Create Event Function**.

## 6. Deploy Event Function code

**📘 Theo docs AWS**

![Bước tiếp theo: Deploy function code.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps6.png)

Tutorial này dùng runtime Python 3.14, nhưng chúng tôi cũng cung cấp các file code ví dụ cho các runtime khác. Bạn có thể chọn tab trong ô sau để xem code cho runtime bạn quan tâm.

Lambda Event Function lấy tên key của object đã upload và tên bucket từ tham số `event` nhận từ Amazon S3. Sau đó function dùng method [get\_object](https://boto3.amazonaws.com/v1/documentation/api/latest/reference/services/s3/client/get_object.html) từ AWS SDK for Python (Boto3) để lấy metadata của object, gồm cả content type (MIME type) của object đã upload.

**Để deploy Event Function code**

1. Chọn tab **Python** trong ô sau và copy code.

**Java — SDK for Java 2.x**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-s3-to-lambda).

Tiêu thụ một S3 event với Lambda bằng Java.

```java
// Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0
package example;

import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.S3Client;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.S3Event;
import com.amazonaws.services.lambda.runtime.events.models.s3.S3EventNotification.S3EventNotificationRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Handler implements RequestHandler<S3Event, String> {
    private static final Logger logger = LoggerFactory.getLogger(Handler.class);
    @Override
    public String handleRequest(S3Event s3event, Context context) {
        try {
          S3EventNotificationRecord record = s3event.getRecords().get(0);
          String srcBucket = record.getS3().getBucket().getName();
          String srcKey = record.getS3().getObject().getUrlDecodedKey();

          S3Client s3Client = S3Client.builder().build();
          HeadObjectResponse headObject = getHeadObject(s3Client, srcBucket, srcKey);

          logger.info("Successfully retrieved " + srcBucket + "/" + srcKey + " of type " + headObject.contentType());

          return "Ok";
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
    }

    private HeadObjectResponse getHeadObject(S3Client s3Client, String bucket, String key) {
        HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();
        return s3Client.headObject(headObjectRequest);
    }
}
```

**Python — SDK for Python (Boto3)**

Có nhiều hơn trên GitHub. Tìm ví dụ hoàn chỉnh và cách thiết lập, chạy nó trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-s3-to-lambda).

Tiêu thụ một S3 event với Lambda bằng Python.

```python
# Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
# SPDX-License-Identifier: Apache-2.0
import json
import urllib.parse
import boto3

print('Loading function')

s3 = boto3.client('s3')


def lambda_handler(event, context):
    #print("Received event: " + json.dumps(event, indent=2))

    # Get the object from the event and show its content type
    bucket = event['Records'][0]['s3']['bucket']['name']
    key = urllib.parse.unquote_plus(event['Records'][0]['s3']['object']['key'], encoding='utf-8')
    try:
        response = s3.get_object(Bucket=bucket, Key=key)
        print("CONTENT TYPE: " + response['ContentType'])
        return response['ContentType']
    except Exception as e:
        print(e)
        print('Error getting object {} from bucket {}. Make sure they exist and your bucket is in the same region as this function.'.format(key, bucket))
        raise e
```

2. Trong khung **Code source** của Lambda console, dán code vào code editor, thay thế code mà Lambda đã tạo.
3. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**💡 Giải thích thêm**

Nếu dùng code Java thay cho Python:

- Ở [phần 5](#5-tạo-lambda-event-function), chọn một runtime Java.
- Bạn không dán code vào code editor được, mà phải build ra file JAR hoặc .zip rồi upload. Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
- Đặt handler là `example.Handler::handleRequest`.

Khác biệt giữa hai mẫu:

| | Java | Python |
| --- | --- | --- |
| Lệnh gọi S3 | `headObject`, chỉ lấy metadata | `get_object`, mở cả nội dung object |
| Lấy key | `getUrlDecodedKey()` | `unquote_plus(…)` |
| Trả về | `"Ok"`, content type nằm trong log | Content type |

Cả hai đều giải mã key trước khi dùng, vì key trong S3 event đã được URL-encode (ví dụ `/` thành `%2F`).

## 7. Tạo Amazon S3 trigger

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo S3 trigger.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps7.png)

**Để tạo Amazon S3 trigger**

1. Trong khung **Function overview**, chọn **Add trigger**.

   ![Phần Function overview của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/overview-trigger.png)

2. Chọn **S3**.
3. Trong **Bucket**, chọn bucket bạn đã tạo trước đó trong tutorial.
4. Trong **Event types**, đảm bảo **All object create events** được chọn.
5. Trong **Recursive invocation**, chọn checkbox để xác nhận rằng không nên dùng cùng một Amazon S3 bucket cho input và output.
6. Chọn **Add**.

> **Lưu ý**
>
> Khi bạn tạo một Amazon S3 trigger cho Lambda Event Function bằng Lambda console, Amazon S3 cấu hình một [event notification](https://docs.aws.amazon.com/AmazonS3/latest/userguide/EventNotifications.html) trên bucket bạn chỉ định. Trước khi cấu hình event notification này, Amazon S3 thực hiện một loạt kiểm tra để xác nhận event destination tồn tại và có các IAM policy cần thiết. Amazon S3 cũng thực hiện các kiểm tra này trên mọi event notification khác đã cấu hình cho bucket đó.
>
> Vì vậy, nếu bucket đã có các event destination được cấu hình trước đó cho những resource không còn tồn tại, hoặc cho những resource không có permissions policy cần thiết, Amazon S3 sẽ không thể tạo event notification mới. Bạn sẽ thấy thông báo lỗi sau, cho biết không tạo được trigger:

```
An error occurred when creating the trigger: Unable to validate the following destination configurations.
```

Bạn có thể gặp lỗi này nếu trước đó đã cấu hình trigger cho một Lambda Event Function khác dùng cùng bucket, và sau đó đã xóa function hoặc sửa permissions policy của nó.

## 8. Test Lambda Event Function với một dummy event

**📘 Theo docs AWS**

![Sơ đồ quy trình tutorial, đang ở bước test với dummy event.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps8.png)

**Để test Lambda Event Function với một dummy event**

1. Trong trang Lambda console của function, chọn tab **Test**.

   ![Tab Test của Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/test-tab.png)

2. Với **Event name**, nhập `MyTestEvent`.
3. Trong **Event JSON**, dán test event sau. Nhớ thay các giá trị sau:
   - Thay `us-east-1` bằng region mà bạn đã tạo Amazon S3 bucket.
   - Thay cả hai chỗ `amzn-s3-demo-bucket` bằng tên Amazon S3 bucket của bạn.
   - Thay `test%2FKey` bằng tên của object test bạn đã upload vào bucket trước đó (ví dụ `HappyFace.jpg`).

```JSON
{
  "Records": [
    {
      "eventVersion": "2.0",
      "eventSource": "aws:s3",
      "awsRegion": "us-east-1",
      "eventTime": "1970-01-01T00:00:00.000Z",
      "eventName": "ObjectCreated:Put",
      "userIdentity": {
        "principalId": "EXAMPLE"
      },
      "requestParameters": {
        "sourceIPAddress": "127.0.0.1"
      },
      "responseElements": {
        "x-amz-request-id": "EXAMPLE123456789",
        "x-amz-id-2": "EXAMPLE123/5678abcdefghijklambdaisawesome/mnopqrstuvwxyzABCDEFGH"
      },
      "s3": {
        "s3SchemaVersion": "1.0",
        "configurationId": "testConfigRule",
        "bucket": {
          "name": "amzn-s3-demo-bucket",
          "ownerIdentity": {
            "principalId": "EXAMPLE"
          },
          "arn": "arn:aws:s3:::amzn-s3-demo-bucket"
        },
        "object": {
          "key": "test%2Fkey",
          "size": 1024,
          "eTag": "0123456789abcdef0123456789abcdef",
          "sequencer": "0A1B2C3D4E5F678901"
        }
      }
    }
  ]
}
```

4. Chọn **Save**.
5. Chọn **Test**.
6. Nếu function chạy thành công, bạn sẽ thấy output tương tự như sau trong tab **Execution results**.

```
Response
"image/jpeg"

Function Logs
START RequestId: 12b3cae7-5f4e-415e-93e6-416b8f8b66e6 Version: $LATEST
2021-02-18T21:40:59.280Z    12b3cae7-5f4e-415e-93e6-416b8f8b66e6    INFO    INPUT BUCKET AND KEY:  { Bucket: 'amzn-s3-demo-bucket', Key: 'HappyFace.jpg' }
2021-02-18T21:41:00.215Z    12b3cae7-5f4e-415e-93e6-416b8f8b66e6    INFO    CONTENT TYPE: image/jpeg
END RequestId: 12b3cae7-5f4e-415e-93e6-416b8f8b66e6
REPORT RequestId: 12b3cae7-5f4e-415e-93e6-416b8f8b66e6    Duration: 976.25 ms    Billed Duration: 977 ms    Memory Size: 128 MB    Max Memory Used: 90 MB    Init Duration: 430.47 ms        

Request ID
12b3cae7-5f4e-415e-93e6-416b8f8b66e6
```

**💡 Giải thích thêm**

- Output mẫu ở trên không khớp với hai đoạn code trong file này. Ví dụ, không đoạn nào in dòng `INPUT BUCKET AND KEY`. Với code Python, hãy tìm dòng `CONTENT TYPE: image/jpeg`. Với code Java, hãy tìm dòng `Successfully retrieved … of type image/jpeg`.
- Dummy event chỉ là dữ liệu giả, nhưng function vẫn đọc object thật từ S3. Vì vậy bucket và key phải tồn tại.

### 8.1. Test Lambda Event Function với Amazon S3 trigger

**📘 Theo docs AWS**

![Sơ đồ quy trình tutorial, đang ở bước test bằng S3 trigger.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-example/s3trigger_tut_steps9.png)

Để test function với trigger đã cấu hình, upload một object vào Amazon S3 bucket bằng console. Để xác minh Lambda Event Function chạy như mong đợi, dùng CloudWatch Logs để xem output của function.

**Để upload một object vào Amazon S3 bucket**

1. Mở trang [Buckets](https://console.aws.amazon.com/s3/buckets) của Amazon S3 console và chọn bucket bạn đã tạo trước đó.
2. Chọn **Upload**.
3. Chọn **Add files** và dùng trình chọn file để chọn object bạn muốn upload. Object này có thể là bất kỳ file nào bạn chọn.
4. Chọn **Open**, rồi chọn **Upload**.

**Để xác minh Event Function được gọi bằng CloudWatch Logs**

1. Mở [CloudWatch](https://console.aws.amazon.com/cloudwatch/home) console.
2. Đảm bảo bạn đang làm việc trong cùng AWS Region mà bạn đã tạo Lambda Event Function. Bạn có thể đổi Region bằng danh sách thả xuống ở đầu màn hình.

   ![Hình menu region thả xuống trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/console_region_select.png)

3. Chọn **Logs**, rồi chọn **Log groups**.
4. Chọn log group của function (`/aws/lambda/s3-trigger-tutorial`).
5. Trong **Log streams**, chọn log stream mới nhất.
6. Nếu function được gọi đúng khi có Amazon S3 trigger, bạn sẽ thấy output tương tự như sau. `CONTENT TYPE` bạn thấy phụ thuộc vào loại file bạn đã upload vào bucket.

```
2022-05-09T23:17:28.702Z	0cae7f5a-b0af-4c73-8563-a3430333cc10	INFO	CONTENT TYPE: image/jpeg
```

## 9. Dọn dẹp resource

**📘 Theo docs AWS**

Giờ bạn có thể xóa các resource đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các AWS resource không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

**Để xóa execution role**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) của IAM console.
2. Chọn execution role bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên của role vào ô nhập và chọn **Delete**.

**Để xóa S3 bucket**

1. Mở [Amazon S3 console](https://console.aws.amazon.com/s3/home#).
2. Chọn bucket bạn đã tạo.
3. Chọn **Delete**.
4. Nhập tên của bucket vào ô nhập.
5. Chọn **Delete bucket**.

## 10. Bước tiếp theo

**📘 Theo docs AWS**

Trong [Tutorial: Using an Amazon S3 trigger to create thumbnail images](03-11-15-02-with-s3-tutorial.md), Amazon S3 trigger gọi một function tạo thumbnail cho mỗi file ảnh được upload vào bucket. Tutorial đó cần kiến thức ở mức trung bình về AWS và Lambda. Nó trình bày cách tạo resource bằng AWS Command Line Interface (AWS CLI) và cách tạo một deployment package dạng .zip file archive cho function và các dependency của nó.
