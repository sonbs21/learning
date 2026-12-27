# Developing Event Functions locally

> Nguồn: **AWS Lambda Developer Guide — Developing Event Functions locally**
> <https://docs.aws.amazon.com/lambda/latest/dg/foundation-iac-local-development.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Lợi ích chính của phát triển local](#1-lợi-ích-chính-của-phát-triển-local)
2. [Điều kiện cần](#2-điều-kiện-cần)
3. [Xác thực và kiểm soát truy cập](#3-xác-thực-và-kiểm-soát-truy-cập)
   - [3.1. Lấy IAM credential](#31-lấy-iam-credential)
   - [3.2. Cấu hình AWS credential bằng AWS Toolkit](#32-cấu-hình-aws-credential-bằng-aws-toolkit)
4. [Chuyển từ console sang phát triển local](#4-chuyển-từ-console-sang-phát-triển-local)
5. [Làm việc với function ở local](#5-làm-việc-với-function-ở-local)
6. [Chuyển function thành AWS SAM template và dùng công cụ IaC](#6-chuyển-function-thành-aws-sam-template-và-dùng-công-cụ-iac)
7. [Các bước tiếp theo](#7-các-bước-tiếp-theo)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể chuyển Lambda Event Function từ Lambda console sang integrated development environment (IDE) ưa dùng, vốn cung cấp một môi trường phát triển đầy đủ, nơi bạn có thể dùng các lựa chọn phát triển local khác như AWS SAM và AWS CDK. Lambda console hỗ trợ mở function trực tiếp trong Visual Studio Code, Kiro hoặc Cursor.

**💡 Giải thích thêm**

Trang này viết chủ yếu cho ngôn ngữ thông dịch như Python hay Node.js, vốn sửa được code ngay trên console. Lambda console không sửa được code Java, nên dev Java luôn làm local ngay từ đầu: viết bằng IDE, build bằng Maven hoặc Gradle, rồi test và deploy bằng AWS SAM CLI hoặc CDK. Phần hữu ích nhất cho Java là điều kiện cần (mục 2), credential (mục 3) và chuyển sang SAM template (mục 6).

## 1. Lợi ích chính của phát triển local

**📘 Theo docs AWS**

Dù Lambda console cung cấp một cách nhanh để sửa và test function, phát triển local mang lại các khả năng nâng cao hơn:

- **Tính năng IDE nâng cao**: Các công cụ debug, gợi ý code và refactor
- **Phát triển offline**: Làm việc và test thay đổi ở local trước khi deploy lên cloud
- **Tích hợp infrastructure as code**: Dùng liền mạch với AWS SAM, AWS CDK và Infrastructure Composer
- **Quản lý dependency**: Toàn quyền kiểm soát dependency của function

## 2. Điều kiện cần

**📘 Theo docs AWS**

Trước khi phát triển Lambda function ở local bằng Visual Studio Code, Kiro và Cursor, bạn phải cài chúng theo hướng dẫn dưới đây:

- **Visual Studio Code**: Để xem hướng dẫn cài đặt, xem [Download Visual Studio Code](https://code.visualstudio.com/download).
- **Kiro**: Để xem hướng dẫn cài đặt, xem [Getting started with Kiro](https://kiro.dev/docs/getting-started/installation/).
- **Cursor**: Để xem hướng dẫn cài đặt, xem [Download Cursor](https://cursor.com/download).

Bạn cũng cần những thứ sau:

- **AWS Toolkit for Visual Studio Code**: Để xem hướng dẫn cài đặt cho Visual Studio Code, xem [Setting up the AWS Toolkit for Visual Studio Code](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/setup-toolkit.html). Để xem tổng quan, xem [AWS Toolkit for Visual Studio Code](https://aws.amazon.com/visualstudiocode/).
- **AWS credential**: Để biết cách cấu hình credential, xem [Setting up your AWS credentials](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/setup-credentials.html).
- **AWS SAM CLI**: Để xem hướng dẫn cài đặt, xem [Installing the AWS SAM CLI](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-install.html).
- **Đã cài Docker (tùy chọn, nhưng bắt buộc để test local)**: Để xem hướng dẫn cài đặt, xem [Get Docker](https://docs.docker.com/get-docker/).

> **Lưu ý**
>
> Nếu bạn đã có AWS account và profile được cấu hình ở local, hãy đảm bảo managed policy AdministratorAccess được thêm vào AWS profile đã cấu hình.

## 3. Xác thực và kiểm soát truy cập

**📘 Theo docs AWS**

Để phát triển Lambda function ở local, bạn cần AWS credential để truy cập và quản lý an toàn các tài nguyên AWS thay mặt bạn, giống như trên cloud.

AWS Toolkit for Visual Studio Code hỗ trợ các phương thức xác thực sau:

- Credential dài hạn của IAM user
- Credential tạm thời từ các role được assume
- Identity federation
- Credential của AWS account root user (không khuyến nghị)

Mục này hướng dẫn bạn lấy và cấu hình các credential này bằng credential dài hạn của IAM user.

**💡 Giải thích thêm**

`AdministratorAccess` và access key dài hạn chỉ nên dùng cho account học tập. Trong account của công ty, nên dùng IAM Identity Center (`aws configure sso`) để có credential tạm thời, và xin đúng quyền cần dùng.

### 3.1. Lấy IAM credential

**📘 Theo docs AWS**

Nếu bạn đã có một IAM user có access key, hãy chuẩn bị sẵn cả access key ID và secret access key cho mục tiếp theo. Nếu chưa có các key này, làm theo các bước sau để tạo:

> **Lưu ý**
>
> Bạn phải dùng cả access key ID và secret access key cùng nhau để xác thực request.

Để tạo một IAM user và access key, làm theo:

1. Mở IAM console tại [https://console.aws.amazon.com/iam/](https://console.aws.amazon.com/iam/)
2. Trong navigation pane, chọn **Users**.
3. Chọn **Create user**.
4. Với **User name**, nhập một tên và chọn **Next**.
5. Trong **Set permissions**, chọn **Attach policies directly**.
6. Chọn **AdministratorAccess** và chọn **Next**.
7. Chọn **Create user**.
8. Trong banner báo thành công, chọn **View user**.
9. Chọn **Create access key**.
10. Với **Use case**, chọn **Local code**.
11. Chọn check box xác nhận và chọn **Next**.
12. (Tùy chọn) Nhập một giá trị description tag.
13. Chọn **Create access key**.
14. Sao chép access key và secret access key ngay lập tức. **Bạn sẽ không thể truy cập lại secret access key sau khi rời trang này.**

> **Quan trọng**
>
> Không bao giờ chia sẻ secret key hoặc commit nó vào source control. Lưu các key này an toàn và xóa chúng khi không còn cần.

> **Lưu ý**
>
> Để biết thêm thông tin, xem [Create an IAM user in your AWS account](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_users_create.html) và [Manage access keys for IAM users](https://docs.aws.amazon.com/IAM/latest/UserGuide/id_credentials_access-keys.html) trong *IAM User Guide*.

### 3.2. Cấu hình AWS credential bằng AWS Toolkit

**📘 Theo docs AWS**

Bảng sau tóm tắt quá trình thiết lập credential mà bạn hoàn thành trong quy trình tiếp theo.

| Việc cần làm | Vì sao? |
| --- | --- |
| Mở panel Sign In | Bắt đầu xác thực |
| Dùng Command Palette, tìm AWS Add a New Connection | Truy cập giao diện đăng nhập |
| Chọn IAM Credential | Dùng access key để truy cập bằng chương trình |
| Nhập tên profile, access key, secret key | Cung cấp credential cho kết nối |
| Thấy AWS Explorer cập nhật | Xác nhận bạn đã kết nối |

Hoàn thành các bước sau để xác thực với AWS account:

> **Lưu ý**
>
> Các bước sau áp dụng cho Visual Studio Code, Kiro và Cursor. Vì Kiro và Cursor được xây dựng trên Visual Studio Code, luồng xác thực giống nhau trên cả ba IDE.

1. Mở panel Sign In trong IDE:

   Để bắt đầu quá trình xác thực, chọn biểu tượng AWS trong navigation pane bên trái hoặc mở Command Palette (Cmd+Shift+P trên Mac hoặc Ctrl+Shift+P trên Windows/Linux), rồi tìm và chọn **AWS Add a New Connection**.
2. Trong panel đăng nhập, chọn **IAM Credentials** và chọn **Continue**.

> **Lưu ý**
>
> Để tiếp tục, bạn cần cho phép AWS IDE Extensions truy cập dữ liệu của bạn.

3. Nhập tên profile, access key ID và secret access key, rồi chọn **Continue**.
4. Xác minh kết nối bằng cách kiểm tra AWS Explorer trong IDE để thấy các AWS service và tài nguyên của bạn.

Để biết cách thiết lập xác thực bằng credential dài hạn, xem [Using long-term credentials to authenticate AWS SDKs and tools](https://docs.aws.amazon.com/sdkref/latest/guide/access-iam-users.html).

Để biết cách cấu hình xác thực, xem [AWS IAM credentials](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/iam-credentials.html) trong AWS Toolkit for Visual Studio Code User Guide.

## 4. Chuyển từ console sang phát triển local

**📘 Theo docs AWS**

> **Lưu ý**
>
> Nếu bạn đã thay đổi trong console, hãy đảm bảo không còn thay đổi nào chưa deploy trước khi chuyển sang phát triển local.

Để chuyển một Lambda function từ Lambda console sang IDE local, hoàn thành các bước sau:

1. Mở [Lambda console](https://console.aws.amazon.com/lambda).
2. Chọn tên function.
3. Chọn tab **Code source**.
4. Mở function trong IDE bạn chọn bằng cách chọn mũi tên dropdown cạnh nút. Các lựa chọn được hỗ trợ là **Open in Visual Studio Code**, **Open in Kiro** và **Open in Cursor**.

> **Lưu ý**
>
> Lựa chọn IDE của bạn được lưu lại. Sau khi chọn một IDE, các lần truy cập sau hiển thị IDE đó làm nút chính.

5. Khi được hỏi, cho phép trình duyệt mở IDE đã chọn.

Khi bạn mở function trong IDE, Lambda tạo một project local với code function ở một vị trí tạm thời, được thiết kế để test và deploy nhanh. Project này gồm code function, dependency và một cấu trúc project cơ bản mà bạn có thể dùng để phát triển local.

> **Lưu ý**
>
> Nút Open in IDE cần AWS Toolkit phiên bản **3.69.0** trở lên. Nếu bạn cài phiên bản AWS Toolkit cũ hơn, bạn có thể thấy thông báo `Cannot open the handler`. Để giải quyết, cập nhật AWS Toolkit lên phiên bản mới nhất.

Để biết chi tiết về cách dùng AWS trong IDE, xem *[AWS Toolkit for Visual Studio Code User Guide](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/welcome.html)*.

## 5. Làm việc với function ở local

**📘 Theo docs AWS**

Sau khi mở function trong IDE ưa dùng, làm theo các bước sau để truy cập và quản lý function. Ví dụ dưới đây dùng Visual Studio Code.

1. Chọn biểu tượng AWS ở thanh bên để mở AWS Explorer:

   ![Biểu tượng AWS Toolkit trong thanh bên của Visual Studio Code.](https://docs.aws.amazon.com/lambda/latest/dg/images/console-to-ide-awsIcon.png)
2. Trong AWS Explorer, chọn region có Lambda function của bạn:

   ![AWS Explorer hiển thị phần chọn region.](https://docs.aws.amazon.com/lambda/latest/dg/images/console-to-ide-lambdaTreeView.png)
3. Dưới region đã chọn, mở rộng mục Lambda để xem và quản lý function:

   ![Các Lambda function với biểu tượng thao tác để deploy, invoke và nhiều việc khác.](https://docs.aws.amazon.com/lambda/latest/dg/images/console-to-ide-lambdaActions.png)

Với function đã mở trong IDE, bạn có thể:

- Sửa code function với hỗ trợ ngôn ngữ đầy đủ và gợi ý code.
- Dùng [tích hợp LocalStack](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/lambda-localstack.html) để test các Lambda function có gọi API tới các AWS service khác trong lúc thực thi, như đọc từ DynamoDB table hoặc ghi vào Amazon S3 bucket. LocalStack là một trình giả lập cloud service, cung cấp một môi trường phát triển local hoàn chỉnh để test tích hợp service. Bạn cũng có thể [dùng AWS SAM CLI để test function trong một container local](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-using-invoke.html). Nếu function gọi API tới các AWS service khác, các lời gọi đó sẽ tới tài nguyên AWS thật, không phải tài nguyên giả lập.
- Debug function với breakpoint và xem biến. Để biết thêm thông tin, xem [Running and debugging Lambda functions directly from code](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/debug-direct.html) trong *AWS Toolkit for Visual Studio Code User Guide*.
- Deploy function đã cập nhật trở lại AWS bằng biểu tượng đám mây.
- Cài đặt và quản lý dependency cho function.

**💡 Giải thích thêm**

| Cách test | Code của bạn chạy ở đâu | Lời gọi tới S3, DynamoDB… |
| --- | --- | --- |
| Unit test (JUnit) | JVM trên máy bạn | Dùng mock |
| AWS SAM CLI | Container trên máy bạn | Tới AWS **thật** |
| LocalStack | Container trên máy bạn | Tới bản giả lập |

Điểm dễ nhầm: `sam local invoke` chạy function ở local, nhưng nếu function xóa dữ liệu thì dữ liệu thật trên AWS bị xóa.

## 6. Chuyển function thành AWS SAM template và dùng công cụ IaC

**📘 Theo docs AWS**

Trong mọi IDE được hỗ trợ (Visual Studio Code, Kiro và Cursor), bạn có thể chuyển Lambda function thành một AWS SAM template bằng cách chọn biểu tượng **Convert to AWS SAM Application** cạnh Lambda function. Bạn được yêu cầu chọn vị trí cho project AWS SAM. Sau khi chọn, Lambda function được chuyển thành một file `template.yaml` lưu trong project AWS SAM mới.

Với function đã chuyển thành AWS SAM template, bạn có thể:

- Kiểm soát phiên bản của hạ tầng
- Tự động hóa việc deploy
- Debug function từ xa
- Thêm các tài nguyên AWS khác vào ứng dụng
- Duy trì môi trường nhất quán trong toàn bộ vòng đời phát triển
- Dùng Infrastructure Composer để sửa AWS SAM template một cách trực quan

Để biết thêm về cách dùng công cụ IaC, tham khảo các hướng dẫn sau:

- [The AWS Serverless Application Model Developer Guide](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/what-is-sam.html)
- [The AWS Cloud Development Kit (AWS CDK) Developer Guide](https://docs.aws.amazon.com/cdk/v2/guide/home.html)
- [The Infrastructure Composer Developer Guide](https://docs.aws.amazon.com/application-composer/latest/dg/what-is-composer.html)
- [The AWS CloudFormation User Guide](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/Welcome.html)

Các công cụ này cung cấp thêm khả năng định nghĩa, test và deploy ứng dụng serverless.

## 7. Các bước tiếp theo

**📘 Theo docs AWS**

Để tìm hiểu thêm về cách làm việc với Lambda function trong Visual Studio Code, xem các tài nguyên sau:

- [Working with AWS Lambda functions](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/building-lambda.html) trong AWS Toolkit for Visual Studio Code User Guide
- [Working with serverless applications](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/serverless-apps.html) trong AWS Toolkit for Visual Studio Code User Guide
- [Infrastructure as code](03-21-03-00-foundation-iac.md) trong Lambda Developer Guide
