# Tutorial: Using an Amazon S3 trigger to create thumbnail images

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using an Amazon S3 trigger to create thumbnail images**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-s3-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Ghi chú:** trang gốc chỉ có code Node.js và Python, không có Java, nên file này giữ cả hai. Xem khối 💡 ở [phần 6](#6-tạo-deployment-package-cho-event-function) để biết cần đổi gì khi làm bằng Java.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
   - [1.1. Cài AWS Command Line Interface](#11-cài-aws-command-line-interface)
2. [Tạo hai Amazon S3 bucket](#2-tạo-hai-amazon-s3-bucket)
3. [Upload một ảnh test vào source bucket](#3-upload-một-ảnh-test-vào-source-bucket)
4. [Tạo permissions policy](#4-tạo-permissions-policy)
5. [Tạo execution role](#5-tạo-execution-role)
6. [Tạo deployment package cho Event Function](#6-tạo-deployment-package-cho-event-function)
7. [Tạo Lambda Event Function](#7-tạo-lambda-event-function)
8. [Cấu hình Amazon S3 để gọi Event Function](#8-cấu-hình-amazon-s3-để-gọi-event-function)
9. [Test Lambda Event Function với một dummy event](#9-test-lambda-event-function-với-một-dummy-event)
10. [Test Event Function bằng Amazon S3 trigger](#10-test-event-function-bằng-amazon-s3-trigger)
11. [Dọn dẹp resource](#11-dọn-dẹp-resource)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn tạo và cấu hình một Lambda Event Function đổi kích thước các ảnh được thêm vào một Amazon Simple Storage Service (Amazon S3) bucket. Khi bạn thêm một file ảnh vào bucket, Amazon S3 gọi Lambda Event Function. Sau đó function tạo một phiên bản thumbnail của ảnh và xuất nó ra một Amazon S3 bucket khác.

![Luồng dữ liệu giữa một S3 bucket, một Lambda Event Function và một S3 bucket khác.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_resources.png)

Để hoàn thành tutorial này, bạn thực hiện các bước sau:

1. Tạo Amazon S3 bucket nguồn và đích, và upload một ảnh mẫu.
2. Tạo một Lambda Event Function đổi kích thước ảnh và xuất thumbnail ra một Amazon S3 bucket.
3. Cấu hình một Lambda trigger gọi function khi có object được upload vào source bucket.
4. Test function, trước hết với một dummy event, rồi bằng cách upload một ảnh vào source bucket.

Khi hoàn thành các bước này, bạn sẽ biết cách dùng Lambda để thực hiện một tác vụ xử lý file trên các object được thêm vào Amazon S3 bucket. Bạn có thể hoàn thành tutorial này bằng AWS Command Line Interface (AWS CLI) hoặc AWS Management Console.

Nếu bạn tìm một ví dụ đơn giản hơn để học cách cấu hình Amazon S3 trigger cho Lambda, bạn có thể thử [Tutorial: Using an Amazon S3 trigger to invoke a Lambda function](03-11-15-01-with-s3-example.md).

## 1. Điều kiện cần

**📘 Theo docs AWS**

Nếu bạn muốn dùng AWS CLI để hoàn thành tutorial, cài phiên bản mới nhất của AWS Command Line Interface.

Với Lambda Event Function code, bạn có thể dùng Python hoặc Node.js. Cài các công cụ hỗ trợ ngôn ngữ và một package manager cho ngôn ngữ bạn muốn dùng.

### 1.1. Cài AWS Command Line Interface

**📘 Theo docs AWS**

Nếu bạn chưa cài AWS Command Line Interface, làm theo các bước trong [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) để cài.

Tutorial này cần một terminal hoặc shell dòng lệnh để chạy lệnh. Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI thường dùng với Lambda (như `zip`) không được các terminal có sẵn của hệ điều hành hỗ trợ. Để có phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10).

## 2. Tạo hai Amazon S3 bucket

**📘 Theo docs AWS**

![Bước đầu tiên: Tạo các S3 bucket.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps1.png)

Trước tiên tạo hai Amazon S3 bucket. Bucket thứ nhất là source bucket, nơi bạn upload ảnh. Bucket thứ hai được Lambda dùng để lưu thumbnail đã đổi kích thước khi bạn gọi function.

**AWS Management Console**

**Để tạo các Amazon S3 bucket (console)**

1. Mở [Amazon S3 console](https://console.aws.amazon.com/s3) và chọn trang **General purpose buckets**.
2. Chọn AWS Region gần vị trí địa lý của bạn nhất. Bạn có thể đổi region bằng danh sách thả xuống ở đầu màn hình. Ở phần sau của tutorial, bạn phải tạo Lambda Event Function trong cùng Region.

   ![Hình menu region thả xuống trong S3 console.](https://docs.aws.amazon.com/lambda/latest/dg/images/console_region_select.png)

3. Chọn **Create bucket**.
4. Trong **General configuration**, làm như sau:
   1. Với **Bucket type**, đảm bảo **General purpose** được chọn.
   2. Với **Bucket name**, nhập một tên duy nhất trên toàn cầu và đáp ứng [Bucket naming rules](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucketnamingrules.html) của Amazon S3. Tên bucket chỉ có thể chứa chữ thường, chữ số, dấu chấm (.) và dấu gạch ngang (-).
5. Để mọi tùy chọn khác ở giá trị mặc định và chọn **Create bucket**.
6. Lặp lại bước 1 tới 5 để tạo destination bucket. Với **Bucket name**, nhập `amzn-s3-demo-source-bucket-resized`, trong đó `amzn-s3-demo-source-bucket` là tên source bucket bạn vừa tạo.

**AWS CLI**

**Để tạo các Amazon S3 bucket (AWS CLI)**

1. Chạy lệnh CLI sau để tạo source bucket. Tên bạn chọn cho bucket phải duy nhất trên toàn cầu và tuân theo [Bucket naming rules](https://docs.aws.amazon.com/AmazonS3/latest/userguide/bucketnamingrules.html) của Amazon S3. Tên chỉ có thể chứa chữ thường, chữ số, dấu chấm (.) và dấu gạch ngang (-). Với `region` và `LocationConstraint`, chọn [AWS Region](https://docs.aws.amazon.com/general/latest/gr/lambda-service.html) gần vị trí địa lý của bạn nhất.

```
aws s3api create-bucket --bucket amzn-s3-demo-source-bucket --region us-east-1 \
--create-bucket-configuration LocationConstraint=us-east-1
```

   Ở phần sau của tutorial, bạn phải tạo Lambda Event Function trong cùng AWS Region với source bucket, nên hãy ghi lại region bạn đã chọn.

2. Chạy lệnh sau để tạo destination bucket. Với tên bucket, bạn phải dùng `amzn-s3-demo-source-bucket-resized`, trong đó `amzn-s3-demo-source-bucket` là tên source bucket bạn đã tạo ở bước 1. Với `region` và `LocationConstraint`, chọn cùng AWS Region bạn đã dùng để tạo source bucket.

```
aws s3api create-bucket --bucket amzn-s3-demo-source-bucket-resized --region us-east-1 \
--create-bucket-configuration LocationConstraint=us-east-1
```

**💡 Giải thích thêm**

- Đuôi `-resized` là bắt buộc, vì function code tự ghép đuôi này vào tên source bucket để biết phải ghi thumbnail vào đâu.
- Hai lệnh mẫu dùng `us-east-1`. Riêng Region này, S3 không nhận `LocationConstraint=us-east-1` và báo lỗi. Nếu tạo bucket ở `us-east-1`, bỏ hẳn dòng `--create-bucket-configuration`. Với các Region khác thì giữ lại.

## 3. Upload một ảnh test vào source bucket

**📘 Theo docs AWS**

![Bước tiếp theo: Upload một object test.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps2.png)

Ở phần sau của tutorial, bạn sẽ test Lambda Event Function bằng cách gọi nó qua AWS CLI hoặc Lambda console. Để xác nhận function hoạt động đúng, source bucket cần chứa một ảnh test. Ảnh này có thể là bất kỳ file JPG hoặc PNG nào bạn chọn.

**AWS Management Console**

**Để upload một ảnh test vào source bucket (console)**

1. Mở trang [Buckets](https://console.aws.amazon.com/s3/buckets) của Amazon S3 console.
2. Chọn source bucket bạn đã tạo ở bước trước.
3. Chọn **Upload**.
4. Chọn **Add files** và dùng trình chọn file để chọn object bạn muốn upload.
5. Chọn **Open**, rồi chọn **Upload**.

**AWS CLI**

**Để upload một ảnh test vào source bucket (AWS CLI)**

- Từ thư mục chứa ảnh bạn muốn upload, chạy lệnh CLI sau. Thay tham số `--bucket` bằng tên source bucket của bạn. Với các tham số `--key` và `--body`, dùng tên file của ảnh test.

```
aws s3api put-object --bucket amzn-s3-demo-source-bucket --key HappyFace.jpg --body ./HappyFace.jpg
```

## 4. Tạo permissions policy

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo permissions policy.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps3.png)

Bước đầu tiên khi tạo Lambda Event Function là tạo một permissions policy. Policy này cho function các permission cần thiết để truy cập các AWS resource khác. Với tutorial này, policy cho Lambda permission đọc và ghi với Amazon S3 bucket, và cho phép nó ghi vào Amazon CloudWatch Logs.

**AWS Management Console**

**Để tạo policy (console)**

1. Mở trang [Policies](https://console.aws.amazon.com/iamv2/home#policies) của AWS Identity and Access Management (IAM) console.
2. Chọn **Create policy**.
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
        },
        {
            "Effect": "Allow",
            "Action": [
                "s3:PutObject"
            ],
            "Resource": "arn:aws:s3:::*/*"
        }
    ]
}
```

4. Chọn **Next**.
5. Trong **Policy details**, với **Policy name**, nhập `LambdaS3Policy`.
6. Chọn **Create policy**.

**AWS CLI**

**Để tạo policy (AWS CLI)**

1. Lưu JSON sau vào một file tên `policy.json`.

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
        },
        {
            "Effect": "Allow",
            "Action": [
                "s3:PutObject"
            ],
            "Resource": "arn:aws:s3:::*/*"
        }
    ]
}
```

2. Từ thư mục bạn đã lưu JSON policy document, chạy lệnh CLI sau.

```
aws iam create-policy --policy-name LambdaS3Policy --policy-document file://policy.json
```

## 5. Tạo execution role

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo execution role.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps4.png)

Execution role là một IAM role cấp cho Lambda Event Function permission truy cập các AWS service và resource. Để cho function quyền đọc và ghi vào một Amazon S3 bucket, bạn gắn permissions policy đã tạo ở bước trước.

**AWS Management Console**

**Để tạo execution role và gắn permissions policy (console)**

1. Mở trang [Roles](https://console.aws.amazon.com/iamv2/home#roles) của IAM console.
2. Chọn **Create role**.
3. Với **Trusted entity type**, chọn **AWS service**, và với **Use case**, chọn **Lambda**.
4. Chọn **Next**.
5. Thêm permissions policy bạn đã tạo ở bước trước bằng cách làm như sau:
   1. Trong ô tìm kiếm policy, nhập `LambdaS3Policy`.
   2. Trong kết quả tìm kiếm, chọn checkbox của `LambdaS3Policy`.
   3. Chọn **Next**.
6. Trong **Role details**, với **Role name**, nhập `LambdaS3Role`.
7. Chọn **Create role**.

**AWS CLI**

**Để tạo execution role và gắn permissions policy (AWS CLI)**

1. Lưu JSON sau vào một file tên `trust-policy.json`. Trust policy này cho phép Lambda dùng các permission của role bằng cách cho service principal `lambda.amazonaws.com` permission gọi action `AssumeRole` của AWS Security Token Service (AWS STS).

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
```

2. Từ thư mục bạn đã lưu JSON trust policy document, chạy lệnh CLI sau để tạo execution role.

```
aws iam create-role --role-name LambdaS3Role --assume-role-policy-document file://trust-policy.json
```

3. Để gắn permissions policy bạn đã tạo ở bước trước, chạy lệnh CLI sau. Thay số AWS account trong ARN của policy bằng số account của bạn.

```
aws iam attach-role-policy --role-name LambdaS3Role --policy-arn arn:aws:iam::123456789012:policy/LambdaS3Policy
```

## 6. Tạo deployment package cho Event Function

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo deployment package.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps5.png)

Để tạo function, bạn tạo một *deployment package* chứa function code và các dependency của nó. Với function `CreateThumbnail` này, function code dùng một thư viện riêng để đổi kích thước ảnh. Làm theo hướng dẫn cho ngôn ngữ bạn chọn để tạo một deployment package chứa thư viện cần thiết.

**Node.js**

**Để tạo deployment package (Node.js)**

1. Tạo một thư mục tên `lambda-s3` cho function code và các dependency, rồi chuyển vào đó.

```
mkdir lambda-s3
cd lambda-s3
```

2. Tạo một project Node.js mới bằng `npm`. Để chấp nhận các tùy chọn mặc định trong phần hỏi đáp, nhấn `Enter`.

```
npm init
```

3. Lưu function code sau vào một file tên `index.mjs`. Nhớ thay `us-east-1` bằng AWS Region mà bạn đã tạo source bucket và destination bucket.

```JavaScript
// dependencies
import { S3Client, GetObjectCommand, PutObjectCommand } from '@aws-sdk/client-s3';

import { Readable } from 'stream';

import sharp from 'sharp';
import util from 'util';


// create S3 client
const s3 = new S3Client({region: 'us-east-1'});

// define the handler function
export const handler = async (event, context) => {

// Read options from the event parameter and get the source bucket
console.log("Reading options from event:\n", util.inspect(event, {depth: 5}));
  const srcBucket = event.Records[0].s3.bucket.name;
  
// Object key may have spaces or unicode non-ASCII characters
const srcKey    = decodeURIComponent(event.Records[0].s3.object.key.replace(/\+/g, " "));
const dstBucket = srcBucket + "-resized";
const dstKey    = "resized-" + srcKey;

// Infer the image type from the file suffix
const typeMatch = srcKey.match(/\.([^.]*)$/);
if (!typeMatch) {
  console.log("Could not determine the image type.");
  return;
}

// Check that the image type is supported
const imageType = typeMatch[1].toLowerCase();
if (imageType != "jpg" && imageType != "png") {
  console.log(`Unsupported image type: ${imageType}`);
  return;
}

// Get the image from the source bucket. GetObjectCommand returns a stream.
try {
  const params = {
    Bucket: srcBucket,
    Key: srcKey
  };
  var response = await s3.send(new GetObjectCommand(params));
  var stream = response.Body;
  
// Convert stream to buffer to pass to sharp resize function.
  if (stream instanceof Readable) {
    var content_buffer = Buffer.concat(await stream.toArray());
    
  } else {
    throw new Error('Unknown object stream type');
  }


} catch (error) {
  console.log(error);
  return;
}

  
// set thumbnail width. Resize will set the height automatically to maintain aspect ratio.
const width  = 200;

// Use the sharp module to resize the image and save in a buffer.
try {    
  var output_buffer = await sharp(content_buffer).resize(width).toBuffer();

} catch (error) {
  console.log(error);
  return;
}

// Upload the thumbnail image to the destination bucket
try {
  const destparams = {
    Bucket: dstBucket,
    Key: dstKey,
    Body: output_buffer,
    ContentType: imageType === "png" ? "image/png" : "image/jpeg"
  };

  const putResult = await s3.send(new PutObjectCommand(destparams));

  } catch (error) {
    console.log(error);
    return;
  }

  console.log('Successfully resized ' + srcBucket + '/' + srcKey +
    ' and uploaded to ' + dstBucket + '/' + dstKey);
  };
```

4. Trong thư mục `lambda-s3`, cài thư viện sharp bằng npm. sharp cài một binary dựng sẵn cho nền tảng nơi bạn cài, nên dùng các tùy chọn `--os`, `--cpu` và `--libc` của npm để lấy binary cho Lambda execution environment thay vì binary cho máy build của bạn.

```
npm install --cpu=x64 --os=linux --libc=glibc sharp
```

   - `--cpu` – kiến trúc CPU đích. Dùng `x64` cho function dùng kiến trúc `x86_64`, hoặc `arm64` cho function dùng kiến trúc `arm64`.
   - `--os` – hệ điều hành đích. Lambda execution environment chạy Linux.
   - `--libc` – thư viện C chuẩn đích. Các Lambda managed runtime dùng glibc.

   Để biết thêm thông tin, xem [Installation: cross-platform](https://sharp.pixelplumbing.com/install/#cross-platform) trên website của sharp. Để biết thêm thông tin về cách đóng gói dependency cho function Node.js, xem [Runtime dependencies in Node.js](https://docs.aws.amazon.com/lambda/latest/dg/nodejs-package.html#nodejs-package-dependencies).

   Lệnh npm `install` tạo một thư mục `node_modules` cho các module. Sau bước này, cấu trúc thư mục của bạn sẽ như sau.

```
lambda-s3
|- index.mjs
|- node_modules
|  |- base64js
|  |- bl
|  |- buffer
...
|- package-lock.json
|- package.json
```

5. Tạo một .zip deployment package chứa function code và các dependency. Trên MacOS và Linux, chạy lệnh sau.

```
zip -r function.zip .
```

   Trên Windows, dùng tiện ích zip bạn thích để tạo file .zip. Đảm bảo các file `index.mjs`, `package.json`, `package-lock.json` và thư mục `node_modules` đều nằm ở root của file .zip.

**Python**

**Để tạo deployment package (Python)**

1. Lưu code ví dụ thành một file tên `lambda_function.py`.

```
import boto3
import os
import sys
import uuid
from urllib.parse import unquote_plus
from PIL import Image
import PIL.Image
            
s3_client = boto3.client('s3')
            
def resize_image(image_path, resized_path):
  with Image.open(image_path) as image:
    image.thumbnail(tuple(x / 2 for x in image.size))
    image.save(resized_path)
            
def lambda_handler(event, context):
  for record in event['Records']:
    bucket = record['s3']['bucket']['name']
    key = unquote_plus(record['s3']['object']['key'])
    tmpkey = key.replace('/', '')
    download_path = '/tmp/{}{}'.format(uuid.uuid4(), tmpkey)
    upload_path = '/tmp/resized-{}'.format(tmpkey)
    s3_client.download_file(bucket, key, download_path)
    resize_image(download_path, upload_path)
    s3_client.upload_file(upload_path, '{}-resized'.format(bucket), 'resized-{}'.format(key))
```

2. Trong cùng thư mục bạn đã tạo file `lambda_function.py`, tạo một thư mục mới tên `package` và cài thư viện [Pillow (PIL)](https://pypi.org/project/Pillow/) cùng AWS SDK for Python (Boto3). Tuy Lambda Python runtime có sẵn một phiên bản Boto3 SDK, chúng tôi khuyến nghị bạn thêm mọi dependency của function vào deployment package, kể cả khi chúng đã có trong runtime. Để biết thêm thông tin, xem [Runtime dependencies in Python](https://docs.aws.amazon.com/lambda/latest/dg/python-package.html#python-package-dependencies).

```
mkdir package
pip install \
--platform manylinux_2_28_x86_64 \
--target=package \
--implementation cp \
--python-version 3.12 \
--only-binary=:all: --upgrade \
pillow boto3
```

   Thư viện Pillow chứa code C/C\+\+. Khi dùng các tùy chọn `--platform manylinux_2_28_x86_64` và `--only-binary=:all:`, pip tải và cài một phiên bản Pillow chứa các binary đã biên dịch sẵn, tương thích với hệ điều hành Amazon Linux 2023. Điều này đảm bảo deployment package hoạt động trong Lambda execution environment, bất kể hệ điều hành và kiến trúc của máy build.

3. Tạo một file .zip chứa code ứng dụng cùng các thư viện Pillow và Boto3. Trên Linux hoặc MacOS, chạy các lệnh sau từ giao diện dòng lệnh.

```
cd package
zip -r ../lambda_function.zip .
cd ..
zip lambda_function.zip lambda_function.py
```

   Trên Windows, dùng công cụ zip bạn thích để tạo file `lambda_function.zip`. Đảm bảo file `lambda_function.py` và các thư mục chứa dependency đều nằm ở root của file .zip.

Bạn cũng có thể tạo deployment package bằng Python virtual environment. Xem [Working with .zip file archives for Python Lambda Event Functions](https://docs.aws.amazon.com/lambda/latest/dg/python-package.html).

**💡 Giải thích thêm**

Hai mẫu làm cùng một việc: đọc bucket và key từ event, tải ảnh, thu nhỏ, rồi ghi `resized-<key>` vào bucket `<source>-resized`. Khác nhau ở cách thu nhỏ: Node.js đặt chiều rộng 200 pixel, còn Python giảm một nửa mỗi chiều.

Nếu làm bằng Java, các phần khác giữ nguyên. Bạn chỉ cần đổi:

- **Đọc event:** dùng `S3Event` như mẫu Java trong [Tutorial: Using an Amazon S3 trigger to invoke a Lambda Event Function](03-11-15-01-with-s3-example.md).
- **Đóng gói:** build ra file JAR hoặc .zip. Xem [Deploy Java Lambda Event Functions with .zip or JAR file archives](03-04-05-02-java-package.md).
- **Tạo function:** đổi `--zip-file`, `--handler` và `--runtime` ở [phần 7](#7-tạo-lambda-event-function).

## 7. Tạo Lambda Event Function

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo function.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps6.png)

Bạn có thể tạo Lambda Event Function bằng AWS CLI hoặc Lambda console. Làm theo hướng dẫn cho ngôn ngữ bạn chọn để tạo function.

**AWS Management Console**

**Để tạo Event Function (console)**

Để tạo Lambda Event Function bằng console, trước tiên bạn tạo một function cơ bản chứa một ít code 'Hello world'. Sau đó bạn thay code này bằng function code của mình bằng cách upload file .zip hoặc JAR đã tạo ở bước trước.

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Đảm bảo bạn đang làm việc trong cùng AWS Region mà bạn đã tạo Amazon S3 bucket. Bạn có thể đổi region bằng danh sách thả xuống ở đầu màn hình.

   ![Hình menu region thả xuống trong Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/console_region_select.png)

3. Chọn **Create Event Function**.
4. Chọn **Author from scratch**.
5. Trong **Basic information**, làm như sau:
   1. Với **Function name**, nhập `CreateThumbnail`.
   2. Với **Runtime**, chọn **Node.js 22.x** hoặc **Python 3.12** tùy theo ngôn ngữ bạn đã chọn cho function.
   3. Với **Architecture**, chọn **x86\_64**.
6. Trong tab **Change default execution role**, làm như sau:
   1. Mở rộng tab, rồi chọn **Use an existing role**.
   2. Chọn `LambdaS3Role` bạn đã tạo trước đó.
7. Chọn **Create Event Function**.

**Để upload Event Function code (console)**

1. Trong khung **Code source**, chọn **Upload from**.
2. Chọn **.zip file**.
3. Chọn **Upload**.
4. Trong trình chọn file, chọn file .zip của bạn và chọn **Open**.
5. Chọn **Save**.

**AWS CLI**

**Để tạo Event Function (AWS CLI)**

- Chạy lệnh CLI cho ngôn ngữ bạn đã chọn. Với tham số `role`, nhớ thay `123456789012` bằng AWS account ID của bạn. Với tham số `region`, thay `us-east-1` bằng region mà bạn đã tạo các Amazon S3 bucket.
  - Với **Node.js**, chạy lệnh sau từ thư mục chứa file `function.zip`.

```
aws lambda create-function --function-name CreateThumbnail \
--zip-file fileb://function.zip --handler index.handler --runtime nodejs24.x \
--timeout 10 --memory-size 1024 \
--role arn:aws:iam::123456789012:role/LambdaS3Role --region us-east-1
```

  - Với **Python**, chạy lệnh sau từ thư mục chứa file `lambda_function.zip`.

```
aws lambda create-function --function-name CreateThumbnail \
--zip-file fileb://lambda_function.zip --handler lambda_function.lambda_handler \
--runtime python3.14 --timeout 10 --memory-size 1024 \
--role arn:aws:iam::123456789012:role/LambdaS3Role --region us-east-1
```

**💡 Giải thích thêm**

Cẩn thận phiên bản Python. Ở [phần 6](#6-tạo-deployment-package-cho-event-function), lệnh `pip install` tải binary của Pillow cho **Python 3.12**, nhưng lệnh `create-function` ở đây lại chọn `python3.14`. Binary này gắn với đúng phiên bản Python, nên function sẽ lỗi khi import Pillow. Hãy cho hai chỗ khớp nhau: đổi `--runtime` thành `python3.12`, hoặc đổi `--python-version` khi cài.

## 8. Cấu hình Amazon S3 để gọi Event Function

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo Amazon S3 trigger.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps7.png)

Để Lambda Event Function chạy khi bạn upload một ảnh vào source bucket, bạn cần cấu hình một trigger cho function. Bạn có thể cấu hình Amazon S3 trigger bằng console hoặc AWS CLI.

> **Quan trọng**
>
> Quy trình này cấu hình Amazon S3 bucket gọi function mỗi khi có object được tạo trong bucket. Nhớ chỉ cấu hình điều này trên source bucket. Nếu Lambda Event Function tạo object trong chính bucket gọi nó, function có thể bị [gọi liên tục trong một vòng lặp](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/recursive-runaway). Điều này có thể khiến AWS account của bạn bị tính các khoản phí ngoài dự kiến.

**AWS Management Console**

**Để cấu hình Amazon S3 trigger (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn function của bạn (`CreateThumbnail`).
2. Chọn **Add trigger**.
3. Chọn **S3**.
4. Trong **Bucket**, chọn source bucket của bạn.
5. Trong **Event types**, chọn **All object create events**.
6. Trong **Recursive invocation**, chọn checkbox để xác nhận rằng không nên dùng cùng một Amazon S3 bucket cho input và output. Bạn có thể tìm hiểu thêm về các mẫu recursive invocation trong Lambda bằng cách đọc [Recursive patterns that cause run-away Lambda functions](https://serverlessland.com/content/service/lambda/guides/aws-lambda-operator-guide/recursive-runaway) trên Serverless Land.
7. Chọn **Add**.

   Khi bạn tạo trigger bằng Lambda console, Lambda tự động tạo một [resource-based policy](03-23-02-02-00-access-control-resource-based.md) để cho service bạn chọn permission gọi function.

**AWS CLI**

**Để cấu hình Amazon S3 trigger (AWS CLI)**

1. Để Amazon S3 source bucket gọi function khi bạn thêm một file ảnh, trước tiên bạn cần cấu hình permission cho function bằng một [resource-based policy](03-23-02-02-00-access-control-resource-based.md). Một resource-based policy statement cho các AWS service khác permission gọi function của bạn. Để cho Amazon S3 permission gọi function, chạy lệnh CLI sau. Nhớ thay tham số `source-account` bằng AWS account ID của bạn và dùng tên source bucket của bạn.

```
aws lambda add-permission --function-name CreateThumbnail \
--principal s3.amazonaws.com --statement-id s3invoke --action "lambda:InvokeFunction" \
--source-arn arn:aws:s3:::amzn-s3-demo-source-bucket \
--source-account 123456789012
```

   Policy bạn định nghĩa bằng lệnh này cho phép Amazon S3 gọi function chỉ khi có một action diễn ra trên source bucket.

   > **Lưu ý**
   >
   > Tuy tên Amazon S3 bucket là duy nhất trên toàn cầu, khi dùng resource-based policy, best practice là chỉ định rằng bucket phải thuộc về account của bạn. Đó là vì nếu bạn xóa một bucket, AWS account khác có thể tạo một bucket có cùng Amazon Resource Name (ARN).

2. Lưu JSON sau vào một file tên `notification.json`. Khi áp dụng cho source bucket, JSON này cấu hình bucket gửi một notification tới Lambda Event Function mỗi khi có object mới được thêm vào. Thay số AWS account và AWS Region trong ARN của Lambda Event Function bằng số account và region của bạn.

```JSON
{
"LambdaFunctionConfigurations": [
    {
      "Id": "CreateThumbnailEventConfiguration",
      "LambdaFunctionArn": "arn:aws:lambda:us-east-1:123456789012:function:CreateThumbnail",
      "Events": [ "s3:ObjectCreated:Put" ]
    }
  ]
}
```

3. Chạy lệnh CLI sau để áp dụng các thiết lập notification trong file JSON bạn đã tạo cho source bucket. Thay `amzn-s3-demo-source-bucket` bằng tên source bucket của bạn.

```
aws s3api put-bucket-notification-configuration --bucket amzn-s3-demo-source-bucket \
--notification-configuration file://notification.json
```

   Để tìm hiểu thêm về lệnh `put-bucket-notification-configuration` và tùy chọn `notification-configuration`, xem [put-bucket-notification-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/s3api/put-bucket-notification-configuration.html) trong *AWS CLI Command Reference*.

## 9. Test Lambda Event Function với một dummy event

**📘 Theo docs AWS**

![Bước tiếp theo: Tạo một dummy event.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps8.png)

Trước khi test toàn bộ thiết lập bằng cách thêm một file ảnh vào Amazon S3 source bucket, bạn test Lambda Event Function hoạt động đúng bằng cách gọi nó với một dummy event. Event trong Lambda là một document định dạng JSON chứa dữ liệu để function xử lý. Khi function được Amazon S3 gọi, event gửi tới function chứa các thông tin như tên bucket, bucket ARN và object key.

**AWS Management Console**

**Để test Lambda Event Function với một dummy event (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn function của bạn (`CreateThumbnail`).
2. Chọn tab **Test**.
3. Để tạo test event, trong khung **Test event**, làm như sau:
   1. Trong **Test event action**, chọn **Create new event**.
   2. Với **Event name**, nhập **myTestEvent**.
   3. Với **Template**, chọn **S3 Put**.
   4. Thay giá trị của các tham số sau bằng giá trị của bạn.
      - Với `awsRegion`, thay `us-east-1` bằng AWS Region mà bạn đã tạo các Amazon S3 bucket.
      - Với `name`, thay `amzn-s3-demo-bucket` bằng tên Amazon S3 source bucket của bạn.
      - Với `key`, thay `test%2Fkey` bằng tên file của object test bạn đã upload vào source bucket ở bước [Upload một ảnh test vào source bucket](#3-upload-một-ảnh-test-vào-source-bucket).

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

   5. Chọn **Save**.
4. Trong khung **Test event**, chọn **Test**.
5. Để kiểm tra function đã tạo phiên bản đổi kích thước của ảnh và lưu nó trong Amazon S3 bucket đích, làm như sau:
   1. Mở [trang Buckets](https://console.aws.amazon.com/s3/buckets) của Amazon S3 console.
   2. Chọn bucket đích và xác nhận file đã đổi kích thước có trong khung **Objects**.

**AWS CLI**

**Để test Lambda Event Function với một dummy event (AWS CLI)**

1. Lưu JSON sau vào một file tên `dummyS3Event.json`. Thay giá trị của các tham số sau bằng giá trị của bạn:
   - Với `awsRegion`, thay `us-east-1` bằng AWS Region mà bạn đã tạo các Amazon S3 bucket.
   - Với `name`, thay `amzn-s3-demo-bucket` bằng tên Amazon S3 source bucket của bạn.
   - Với `key`, thay `test%2Fkey` bằng tên file của object test bạn đã upload vào source bucket ở bước [Upload một ảnh test vào source bucket](#3-upload-một-ảnh-test-vào-source-bucket).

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

2. Từ thư mục bạn đã lưu file `dummyS3Event.json`, gọi function bằng cách chạy lệnh CLI sau. Lệnh này gọi Lambda Event Function theo kiểu đồng bộ bằng cách chỉ định `RequestResponse` làm giá trị của tham số invocation-type. Để tìm hiểu thêm về synchronous invocation và asynchronous invocation, xem [Invoking Lambda functions](03-08-00-lambda-invocation.md).

```
aws lambda invoke --function-name CreateThumbnail \
--invocation-type RequestResponse --cli-binary-format raw-in-base64-out \
--payload file://dummyS3Event.json outputfile.txt
```

   Tùy chọn cli-binary-format là bắt buộc nếu bạn dùng AWS CLI version 2. Để đặt đây làm thiết lập mặc định, chạy `aws configure set cli-binary-format raw-in-base64-out`. Để biết thêm thông tin, xem [AWS CLI supported global command line options](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-options.html#cli-configure-options-list).

3. Xác minh function đã tạo phiên bản thumbnail của ảnh và lưu nó vào Amazon S3 bucket đích. Chạy lệnh CLI sau, thay `amzn-s3-demo-source-bucket-resized` bằng tên destination bucket của bạn.

```
aws s3api list-objects-v2 --bucket amzn-s3-demo-source-bucket-resized
```

   Bạn sẽ thấy output tương tự như sau. Tham số `Key` cho biết tên file của ảnh đã đổi kích thước.

```
{
    "Contents": [
        {
            "Key": "resized-HappyFace.jpg",
            "LastModified": "2023-06-06T21:40:07+00:00",
            "ETag": "\"d8ca652ffe83ba6b721ffc20d9d7174a\"",
            "Size": 2633,
            "StorageClass": "STANDARD"
        }
    ]
}
```

## 10. Test Event Function bằng Amazon S3 trigger

**📘 Theo docs AWS**

![Bước tiếp theo: Test function.](https://docs.aws.amazon.com/lambda/latest/dg/images/services-s3-tutorial/s3thumb_tut_steps9.png)

Giờ bạn đã xác nhận Lambda Event Function hoạt động đúng, bạn sẵn sàng test toàn bộ thiết lập bằng cách thêm một file ảnh vào Amazon S3 source bucket. Khi bạn thêm ảnh vào source bucket, Lambda Event Function sẽ tự động được gọi. Function tạo một phiên bản đổi kích thước của file và lưu nó trong bucket đích.

**AWS Management Console**

**Để test Lambda Event Function bằng Amazon S3 trigger (console)**

1. Để upload một ảnh vào Amazon S3 bucket, làm như sau:
   1. Mở trang [Buckets](https://console.aws.amazon.com/s3/buckets) của Amazon S3 console và chọn source bucket của bạn.
   2. Chọn **Upload**.
   3. Chọn **Add files** và dùng trình chọn file để chọn file ảnh bạn muốn upload. Object ảnh có thể là bất kỳ file .jpg hoặc .png nào.
   4. Chọn **Open**, rồi chọn **Upload**.
2. Xác minh Lambda đã lưu phiên bản đổi kích thước của file ảnh trong bucket đích bằng cách làm như sau:
   1. Quay lại trang [Buckets](https://console.aws.amazon.com/s3/buckets) của Amazon S3 console và chọn destination bucket.
   2. Trong khung **Objects**, giờ bạn sẽ thấy hai file ảnh đã đổi kích thước, mỗi file từ một lần test Lambda Event Function. Để tải ảnh đã đổi kích thước, chọn file, rồi chọn **Download**.

**AWS CLI**

**Để test Lambda Event Function bằng Amazon S3 trigger (AWS CLI)**

1. Từ thư mục chứa ảnh bạn muốn upload, chạy lệnh CLI sau. Thay tham số `--bucket` bằng tên source bucket của bạn. Với các tham số `--key` và `--body`, dùng tên file của ảnh test. Ảnh test có thể là bất kỳ file .jpg hoặc .png nào.

```
aws s3api put-object --bucket amzn-s3-demo-source-bucket --key SmileyFace.jpg --body ./SmileyFace.jpg
```

2. Xác minh function đã tạo phiên bản thumbnail của ảnh và lưu nó vào Amazon S3 bucket đích. Chạy lệnh CLI sau, thay `amzn-s3-demo-source-bucket-resized` bằng tên destination bucket của bạn.

```
aws s3api list-objects-v2 --bucket amzn-s3-demo-source-bucket-resized
```

   Nếu function chạy thành công, bạn sẽ thấy output tương tự như sau. Bucket đích giờ sẽ chứa hai file đã đổi kích thước.

```
{
    "Contents": [
        {
            "Key": "resized-HappyFace.jpg",
            "LastModified": "2023-06-07T00:15:50+00:00",
            "ETag": "\"7781a43e765a8301713f533d70968a1e\"",
            "Size": 2763,
            "StorageClass": "STANDARD"
        },
        {
            "Key": "resized-SmileyFace.jpg",
            "LastModified": "2023-06-07T00:13:18+00:00",
            "ETag": "\"ca536e5a1b9e32b22cd549e18792cdbc\"",
            "Size": 1245,
            "StorageClass": "STANDARD"
        }
    ]
}
```

## 11. Dọn dẹp resource

**📘 Theo docs AWS**

Giờ bạn có thể xóa các resource đã tạo cho tutorial này, trừ khi muốn giữ lại. Bằng cách xóa các AWS resource không còn dùng, bạn tránh được các khoản phí không cần thiết cho AWS account.

**Để xóa Lambda Event Function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn Event Function bạn đã tạo.
3. Chọn **Actions**, **Delete**.
4. Gõ **confirm** vào ô nhập và chọn **Delete**.

**Để xóa policy bạn đã tạo**

1. Mở [trang Policies](https://console.aws.amazon.com/iam/home#/policies) của IAM console.
2. Chọn policy bạn đã tạo (**AWSLambdaS3Policy**).
3. Chọn **Policy actions**, **Delete**.
4. Chọn **Delete**.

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

**💡 Giải thích thêm**

- Tên policy thật là `LambdaS3Policy` như đã đặt ở [phần 4](#4-tạo-permissions-policy), không phải `AWSLambdaS3Policy`.
- Bạn đã tạo **hai** bucket, nên lặp lại các bước xóa cho cả bucket `-resized`. S3 chỉ cho xóa bucket rỗng, nên hãy xóa hết object bên trong trước.
