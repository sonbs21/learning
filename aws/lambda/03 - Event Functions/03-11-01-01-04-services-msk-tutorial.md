# Tutorial: Using an Amazon MSK event source mapping to invoke a Lambda Event Function

> Nguồn: **AWS Lambda Developer Guide — Tutorial: Using an Amazon MSK event source mapping to invoke a Lambda Event Function**
> <https://docs.aws.amazon.com/lambda/latest/dg/services-msk-tutorial.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** ở bước cập nhật code function, trang gốc có tab cho .NET, Go, Java, JavaScript/TypeScript, PHP, Python, Ruby và Rust. File này chỉ giữ tab **Java**.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần](#1-điều-kiện-cần)
   - [1.1. Cài AWS Command Line Interface](#11-cài-aws-command-line-interface)
2. [Cấu hình kết nối mạng để Lambda giao tiếp với Amazon MSK](#2-cấu-hình-kết-nối-mạng-để-lambda-giao-tiếp-với-amazon-msk)
3. [Tạo IAM role để Lambda đọc từ Amazon MSK topic](#3-tạo-iam-role-để-lambda-đọc-từ-amazon-msk-topic)
4. [Tạo Lambda Event Function để đọc từ Amazon MSK topic](#4-tạo-lambda-event-function-để-đọc-từ-amazon-msk-topic)
5. [Tạo event source mapping tới Lambda Event Function](#5-tạo-event-source-mapping-tới-lambda-event-function)
6. [Cập nhật Lambda Event Function để đọc dữ liệu streaming](#6-cập-nhật-lambda-event-function-để-đọc-dữ-liệu-streaming)
7. [Kiểm tra Lambda Event Function đã kết nối với Amazon MSK topic](#7-kiểm-tra-lambda-event-function-đã-kết-nối-với-amazon-msk-topic)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trong tutorial này, bạn thực hiện:

- Tạo một Lambda Event Function trong cùng AWS account với một Amazon MSK cluster đã có.
- Cấu hình mạng và authentication để Lambda giao tiếp với Amazon MSK.
- Thiết lập một Lambda Amazon MSK event source mapping, chạy function của bạn khi có event xuất hiện trong topic.

Sau khi hoàn thành các bước này, khi có event được gửi tới Amazon MSK, bạn có thể thiết lập một function để tự động xử lý các event đó bằng code Lambda của riêng bạn.

**Bạn có thể làm gì với tính năng này?**

**Giải pháp ví dụ: Dùng MSK event source mapping để gửi tỉ số trực tiếp tới khách hàng.**

Hãy xem kịch bản sau: Công ty bạn host một ứng dụng web để khách hàng xem thông tin về các sự kiện trực tiếp, như các trận đấu thể thao. Thông tin cập nhật từ trận đấu được cung cấp cho nhóm của bạn qua một Kafka topic trên Amazon MSK. Bạn muốn thiết kế một giải pháp đọc các cập nhật từ MSK topic để cung cấp cho khách hàng góc nhìn mới nhất về sự kiện trực tiếp, bên trong một ứng dụng bạn phát triển. Bạn đã quyết định cách thiết kế như sau: các ứng dụng client giao tiếp với một serverless backend host trên AWS. Client kết nối qua websocket session bằng Amazon API Gateway WebSocket API.

Trong giải pháp này, bạn cần một thành phần đọc MSK event, thực hiện logic tùy chỉnh để chuẩn bị các event đó cho tầng ứng dụng rồi chuyển tiếp thông tin tới API Gateway API. Bạn có thể hiện thực thành phần này bằng AWS Lambda, bằng cách đặt logic tùy chỉnh trong một function, rồi gọi nó bằng một AWS Lambda Amazon MSK event source mapping.

Để biết thêm về cách hiện thực giải pháp dùng Amazon API Gateway WebSocket API, xem [WebSocket API tutorials](https://docs.aws.amazon.com/apigateway/latest/developerguide/websocket-api-chat-app.html) trong tài liệu API Gateway.

## 1. Điều kiện cần

**📘 Theo docs AWS**

Một AWS account có các resource sau đã được cấu hình sẵn:

**Để đáp ứng các điều kiện này, chúng tôi khuyến nghị làm theo [Getting started using Amazon MSK](https://docs.aws.amazon.com/msk/latest/developerguide/getting-started.html) trong tài liệu Amazon MSK.**

- Một Amazon MSK cluster. Xem [Create an Amazon MSK cluster](https://docs.aws.amazon.com/msk/latest/developerguide/create-cluster.html) trong *Getting started using Amazon MSK*.
- Cấu hình sau:
  - Đảm bảo **IAM role-based authentication** ở trạng thái **Enabled** trong phần cài đặt bảo mật của cluster. Việc này cải thiện bảo mật bằng cách giới hạn Lambda Event Function chỉ truy cập các Amazon MSK resource cần thiết. Tùy chọn này được bật mặc định trên các Amazon MSK cluster mới.
  - Đảm bảo **Public access** đang tắt trong phần cài đặt mạng của cluster. Hạn chế Amazon MSK cluster truy cập internet sẽ cải thiện bảo mật bằng cách giới hạn số bên trung gian xử lý dữ liệu của bạn. Tùy chọn này được bật mặc định trên các Amazon MSK cluster mới.
- Một Kafka topic trong Amazon MSK cluster để dùng cho giải pháp này. Xem [Create a topic](https://docs.aws.amazon.com/msk/latest/developerguide/create-topic.html) trong *Getting started using Amazon MSK*.
- Một Kafka admin host được thiết lập để lấy thông tin từ Kafka cluster và gửi Kafka event tới topic để kiểm thử, chẳng hạn một Amazon EC2 instance có cài Kafka admin CLI và Amazon MSK IAM library. Xem [Create a client machine](https://docs.aws.amazon.com/msk/latest/developerguide/create-client-machine.html) trong *Getting started using Amazon MSK*.

Khi đã thiết lập xong các resource này, hãy thu thập các thông tin sau từ AWS account để xác nhận bạn đã sẵn sàng tiếp tục.

- Tên Amazon MSK cluster. Bạn tìm thấy thông tin này trong Amazon MSK console.
- UUID của cluster, là một phần của ARN của Amazon MSK cluster, tìm thấy trong Amazon MSK console. Làm theo quy trình trong [Listing clusters](https://docs.aws.amazon.com/msk/latest/developerguide/msk-list-clusters.html) của tài liệu Amazon MSK để tìm thông tin này.
- Các security group gắn với Amazon MSK cluster. Bạn tìm thấy thông tin này trong Amazon MSK console. Trong các bước sau, gọi chúng là *clusterSecurityGroups*.
- ID của Amazon VPC chứa Amazon MSK cluster. Bạn tìm thông tin này bằng cách xác định các subnet gắn với Amazon MSK cluster trong Amazon MSK console, rồi xác định Amazon VPC gắn với subnet đó trong Amazon VPC Console.
- Tên Kafka topic dùng trong giải pháp. Bạn tìm thông tin này bằng cách gọi Amazon MSK cluster với Kafka CLI `topics` từ Kafka admin host. Để biết thêm về topics CLI, xem [Adding and removing topics](https://kafka.apache.org/documentation/#basic_ops_add_topic) trong tài liệu Kafka.
- Tên một consumer group cho Kafka topic, phù hợp để Lambda Event Function dùng. Group này có thể được Lambda tự động tạo, nên bạn không cần tạo bằng Kafka CLI. Nếu bạn cần quản lý consumer group, để tìm hiểu thêm về consumer-groups CLI, xem [Managing Consumer Groups](https://kafka.apache.org/documentation/#basic_ops_consumer_group) trong tài liệu Kafka.

Các permission sau trong AWS account:

- Permission tạo và quản lý một function.
- Permission tạo IAM policy và gắn chúng với function.
- Permission tạo Amazon VPC endpoint và thay đổi cấu hình mạng trong Amazon VPC chứa Amazon MSK cluster.

### 1.1. Cài AWS Command Line Interface

**📘 Theo docs AWS**

Nếu chưa cài AWS Command Line Interface, làm theo các bước tại [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) để cài đặt.

Tutorial này cần một command line terminal hoặc shell để chạy lệnh. Trên Linux và macOS, dùng shell và package manager bạn thích.

> **Lưu ý**
>
> Trên Windows, một số lệnh Bash CLI bạn thường dùng với Lambda (như `zip`) không được terminal tích hợp của hệ điều hành hỗ trợ. Để có phiên bản Ubuntu và Bash tích hợp với Windows, [cài Windows Subsystem for Linux](https://docs.microsoft.com/en-us/windows/wsl/install-win10).

## 2. Cấu hình kết nối mạng để Lambda giao tiếp với Amazon MSK

**📘 Theo docs AWS**

Dùng AWS PrivateLink để kết nối Lambda và Amazon MSK. Bạn làm việc này bằng cách tạo các interface Amazon VPC endpoint trong Amazon VPC console. Để biết thêm về cấu hình mạng, xem [Configuring your Amazon MSK cluster and Amazon VPC network for Lambda](03-11-01-01-01-with-msk-cluster-network.md).

Khi một Amazon MSK event source mapping chạy thay mặt cho một Lambda Event Function, nó assume execution role của function. IAM role này cho phép mapping truy cập các resource được bảo vệ bằng IAM, như Amazon MSK cluster. Dù hai thành phần dùng chung một execution role, Amazon MSK mapping và function của bạn có yêu cầu kết nối riêng cho công việc của mình, như trong sơ đồ sau.

![Một Lambda Event Function poll cluster và giao tiếp với Lambda bằng AWS STS.](https://docs.aws.amazon.com/lambda/latest/dg/images/msk_tut_network.png)

Event source mapping thuộc security group của Amazon MSK cluster. Ở bước cấu hình mạng này, bạn tạo Amazon VPC endpoint từ VPC của Amazon MSK cluster để kết nối event source mapping với Lambda service và STS service. Bảo vệ các endpoint này để chúng chấp nhận traffic từ security group của Amazon MSK cluster. Sau đó, điều chỉnh các security group của Amazon MSK cluster để event source mapping giao tiếp được với Amazon MSK cluster.

Bạn có thể cấu hình các bước sau bằng AWS Management Console.

**Để cấu hình interface Amazon VPC endpoint kết nối Lambda và Amazon MSK**

1. Tạo một security group cho các interface Amazon VPC endpoint, *endpointSecurityGroup*, cho phép inbound TCP traffic trên port 443 từ *clusterSecurityGroups*. Làm theo quy trình trong [Create a security group](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/working-with-security-groups.html#creating-security-group) của tài liệu Amazon EC2 để tạo security group. Sau đó, làm theo quy trình trong [Add rules to a security group](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/working-with-security-groups.html#adding-security-group-rule) của tài liệu Amazon EC2 để thêm các rule phù hợp.

   **Tạo security group với thông tin sau:**

   Khi thêm inbound rule, tạo một rule cho mỗi security group trong *clusterSecurityGroups*. Với mỗi rule:

   - Với **Type**, chọn **HTTPS**.
   - Với **Source**, chọn một trong các *clusterSecurityGroups*.
2. Tạo một endpoint kết nối Lambda service với Amazon VPC chứa Amazon MSK cluster. Làm theo quy trình trong [Create an interface endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html).

   **Tạo interface endpoint với thông tin sau:**

   - Với **Service name**, chọn `com.amazonaws.regionName.lambda`, trong đó *regionName* là Region chứa function của bạn.
   - Với **VPC**, chọn Amazon VPC chứa Amazon MSK cluster.
   - Với **Security groups**, chọn *endpointSecurityGroup* bạn đã tạo trước đó.
   - Với **Subnets**, chọn các subnet chứa Amazon MSK cluster.
   - Với **Policy**, cung cấp policy document bên dưới, để bảo vệ endpoint cho Lambda service principal dùng với action `lambda:InvokeFunction`.
   - Đảm bảo **Enable DNS name** vẫn được chọn.

   Policy document cho Lambda endpoint:

```
{
    "Statement": [
        {
            "Action": "lambda:InvokeFunction",
            "Effect": "Allow",
            "Principal": {
                "Service": [
                    "lambda.amazonaws.com"
                ]
            },
            "Resource": "*"
        }
    ]
}
```

3. Tạo một endpoint kết nối AWS STS service với Amazon VPC chứa Amazon MSK cluster. Làm theo quy trình trong [Create an interface endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html).

   **Tạo interface endpoint với thông tin sau:**

   - Với **Service name**, chọn AWS STS.
   - Với **VPC**, chọn Amazon VPC chứa Amazon MSK cluster.
   - Với **Security groups**, chọn *endpointSecurityGroup*.
   - Với **Subnets**, chọn các subnet chứa Amazon MSK cluster.
   - Với **Policy**, cung cấp policy document bên dưới, để bảo vệ endpoint cho Lambda service principal dùng với action `sts:AssumeRole`.
   - Đảm bảo **Enable DNS name** vẫn được chọn.

   Policy document cho AWS STS endpoint:

```
{
    "Statement": [
        {
            "Action": "sts:AssumeRole",
            "Effect": "Allow",
            "Principal": {
                "Service": [
                    "lambda.amazonaws.com"
                ]
            },
            "Resource": "*"
        }
    ]
}
```

4. Với mỗi security group gắn với Amazon MSK cluster, tức là trong *clusterSecurityGroups*, cho phép:
   - Mọi inbound và outbound TCP traffic trên port 9098 tới tất cả *clusterSecurityGroups*, gồm cả chính nó.
   - Mọi outbound TCP traffic trên port 443.

   Một phần traffic này đã được các security group rule mặc định cho phép, nên nếu cluster chỉ gắn với một security group và group đó có các rule mặc định thì không cần thêm rule. Để điều chỉnh security group rule, làm theo quy trình trong [Add rules to a security group](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/working-with-security-groups.html#adding-security-group-rule) của tài liệu Amazon EC2.

   **Thêm rule vào các security group với thông tin sau:**

   - Với mỗi inbound rule hoặc outbound rule cho port 9098, cung cấp:
     - Với **Type**, chọn **Custom TCP**.
     - Với **Port range**, nhập 9098.
     - Với **Source**, cung cấp một trong các *clusterSecurityGroups*.
   - Với mỗi inbound rule cho port 443, ở **Type**, chọn **HTTPS**.

**💡 Giải thích thêm**

| Security group | Cho phép |
| --- | --- |
| *endpointSecurityGroup* | Inbound 443 từ *clusterSecurityGroups* |
| *clusterSecurityGroups* | Inbound và outbound 9098 giữa chính chúng với nhau; outbound 443 |

Port 9098 ở đây là vì cluster của tutorial dùng IAM authentication.

## 3. Tạo IAM role để Lambda đọc từ Amazon MSK topic

**📘 Theo docs AWS**

Xác định các yêu cầu auth để Lambda đọc từ Amazon MSK topic, rồi định nghĩa chúng trong một policy. Tạo một role, *lambdaAuthRole*, cho phép Lambda dùng các permission đó. Cấp quyền cho các action trên Amazon MSK cluster bằng các IAM action `kafka-cluster`. Sau đó, cho phép Lambda thực hiện các action `kafka` của Amazon MSK và các action của Amazon EC2 cần để tìm và kết nối tới Amazon MSK cluster, cùng các action của CloudWatch để Lambda ghi log những gì nó đã làm.

**Để mô tả yêu cầu auth cho Lambda đọc từ Amazon MSK**

1. Viết một IAM policy document (một tài liệu JSON), *clusterAuthPolicy*, cho phép Lambda đọc từ Kafka topic trong Amazon MSK cluster bằng Kafka consumer group của bạn. Lambda yêu cầu phải đặt một Kafka consumer group khi đọc.

   Sửa template sau cho khớp với các điều kiện cần của bạn:

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "kafka-cluster:Connect",
                "kafka-cluster:DescribeGroup",
                "kafka-cluster:AlterGroup",
                "kafka-cluster:DescribeTopic",
                "kafka-cluster:ReadData",
                "kafka-cluster:DescribeClusterDynamicConfiguration"
            ],
            "Resource": [
                "arn:aws:kafka:us-east-1:111122223333:cluster/mskClusterName/cluster-uuid",
                "arn:aws:kafka:us-east-1:111122223333:topic/mskClusterName/cluster-uuid/mskTopicName",
                "arn:aws:kafka:us-east-1:111122223333:group/mskClusterName/cluster-uuid/mskGroupName"
            ]
        }
    ]
}
```

   Để biết thêm thông tin, xem [Configuring Lambda permissions for Amazon MSK event source mappings](03-11-01-01-02-with-msk-permissions.md). Khi viết policy:

   - Thay *us-east-1* và *111122223333* bằng AWS Region và AWS account của Amazon MSK cluster.
   - Với *mskClusterName*, cung cấp tên Amazon MSK cluster.
   - Với *cluster-uuid*, cung cấp UUID trong ARN của Amazon MSK cluster.
   - Với *mskTopicName*, cung cấp tên Kafka topic.
   - Với *mskGroupName*, cung cấp tên Kafka consumer group.
2. Xác định các permission của Amazon MSK, Amazon EC2 và CloudWatch cần để Lambda tìm và kết nối tới Amazon MSK cluster, và ghi log các event đó.

   Managed policy `AWSLambdaMSKExecutionRole` định nghĩa các permission cần thiết theo hướng rộng rãi. Dùng nó trong các bước sau.

   Trong môi trường production, hãy đánh giá `AWSLambdaMSKExecutionRole` để hạn chế execution role policy theo nguyên tắc đặc quyền tối thiểu, rồi viết một policy cho role để thay thế managed policy này.

Để biết chi tiết về ngôn ngữ IAM policy, xem [tài liệu IAM](https://docs.aws.amazon.com/iam/).

Giờ bạn đã viết xong policy document, hãy tạo một IAM policy để có thể gắn nó vào role. Bạn có thể làm việc này bằng console theo quy trình sau.

**Để tạo IAM policy từ policy document**

1. Đăng nhập AWS Management Console và mở IAM console tại [https://console.aws.amazon.com/iam/](https://console.aws.amazon.com/iam/).
2. Ở khung điều hướng bên trái, chọn **Policies**.
3. Chọn **Create policy**.
4. Trong phần **Policy editor**, chọn tùy chọn **JSON**.
5. Dán *clusterAuthPolicy*.
6. Khi thêm xong permission vào policy, chọn **Next**.
7. Trên trang **Review and create**, nhập **Policy Name** và **Description** (tùy chọn) cho policy bạn đang tạo. Xem lại **Permissions defined in this policy** để biết các permission mà policy cấp.
8. Chọn **Create policy** để lưu policy mới.

Để biết thêm thông tin, xem [Creating IAM policies](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_create.html) trong tài liệu IAM.

Giờ bạn đã có các IAM policy phù hợp, hãy tạo một role và gắn chúng vào. Bạn có thể làm việc này bằng console theo quy trình sau.

**Để tạo execution role trong IAM console**

1. Mở [trang Roles](https://console.aws.amazon.com/iam/home#/roles) trong IAM console.
2. Chọn **Create role**.
3. Trong **Trusted entity type**, chọn **AWS service**.
4. Trong **Use case**, chọn **Lambda**.
5. Chọn **Next**.
6. Chọn các policy sau:
   - *clusterAuthPolicy*
   - `AWSLambdaMSKExecutionRole`
7. Chọn **Next**.
8. Với **Role name**, nhập *lambdaAuthRole* rồi chọn **Create role**.

Để biết thêm thông tin, xem [Defining Lambda Event Function permissions with an execution role](03-23-01-00-lambda-intro-execution-role.md).

## 4. Tạo Lambda Event Function để đọc từ Amazon MSK topic

**📘 Theo docs AWS**

Tạo một Lambda Event Function được cấu hình để dùng IAM role của bạn. Bạn có thể tạo function bằng console.

**Để tạo function dùng cấu hình auth của bạn**

1. Mở Lambda console và chọn **Create Event Function** từ phần header.
2. Chọn **Author from scratch**.
3. Với **Function name**, cung cấp một tên phù hợp do bạn chọn.
4. Với **Runtime**, chọn phiên bản **Latest supported** của `Node.js` để dùng code được cung cấp trong tutorial này.
5. Chọn **Change default execution role**.
6. Chọn **Use an existing role**.
7. Với **Existing role**, chọn *lambdaAuthRole*.

Trong môi trường production, bạn thường cần thêm các policy khác vào execution role của Lambda Event Function để xử lý các Amazon MSK event một cách có ý nghĩa. Để biết thêm về cách thêm policy vào role, xem [Add or remove identity permissions](https://docs.aws.amazon.com/IAM/latest/UserGuide/access_policies_manage-attach-detach.html#add-policies-console) trong tài liệu IAM.

**💡 Giải thích thêm**

Bước 4 chọn `Node.js` vì tutorial dán code Node.js vào console. Nếu dùng code Java ở mục 6, bạn phải chọn runtime Java thay cho `Node.js`.

## 5. Tạo event source mapping tới Lambda Event Function

**📘 Theo docs AWS**

Amazon MSK event source mapping cung cấp cho Lambda service thông tin cần thiết để gọi Lambda của bạn khi có Amazon MSK event phù hợp. Bạn có thể tạo Amazon MSK mapping bằng console. Tạo một Lambda trigger, khi đó event source mapping được tự động thiết lập.

**Để tạo Lambda trigger (và event source mapping)**

1. Đi tới trang tổng quan của Lambda Event Function.
2. Trong phần Event Function overview, chọn **Add trigger** ở góc dưới bên trái.
3. Trong danh sách thả xuống **Select a source**, chọn **Amazon MSK**.
4. Không đặt **authentication**.
5. Với **MSK cluster**, chọn tên cluster của bạn.
6. Với **Batch size**, nhập 1. Bước này giúp dễ kiểm thử tính năng hơn, và không phải giá trị lý tưởng cho production.
7. Với **Topic name**, cung cấp tên Kafka topic.
8. Với **Consumer group ID**, cung cấp ID của Kafka consumer group.

## 6. Cập nhật Lambda Event Function để đọc dữ liệu streaming

**📘 Theo docs AWS**

Lambda cung cấp thông tin về Kafka event qua tham số event của method. Để xem cấu trúc ví dụ của một Amazon MSK event, xem [Example event](03-11-01-01-00-with-msk.md). Sau khi hiểu cách đọc các Amazon MSK event mà Lambda chuyển tiếp, bạn có thể sửa code của Lambda Event Function để dùng thông tin chúng cung cấp.

Cung cấp code sau cho Lambda Event Function để ghi log nội dung một Lambda Amazon MSK event nhằm mục đích kiểm thử:

**SDK for Java 2.x**

Có thêm nội dung trên GitHub. Tìm ví dụ đầy đủ và tìm hiểu cách thiết lập và chạy trong repository [Serverless examples](https://github.com/aws-samples/serverless-snippets/tree/main/integration-msk-to-lambda).

Đọc một Amazon MSK event với Lambda bằng Java.

```java
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.KafkaEvent;
import com.amazonaws.services.lambda.runtime.events.KafkaEvent.KafkaEventRecord;

import java.util.Base64;
import java.util.Map;

public class Example implements RequestHandler<KafkaEvent, Void> {

    @Override
    public Void handleRequest(KafkaEvent event, Context context) {
        for (Map.Entry<String, java.util.List<KafkaEventRecord>> entry : event.getRecords().entrySet()) {
            String key = entry.getKey();
            System.out.println("Key: " + key);

            for (KafkaEventRecord record : entry.getValue()) {
                System.out.println("Record: " + record);

                byte[] value = Base64.getDecoder().decode(record.getValue());
                String message = new String(value);
                System.out.println("Message: " + message);
            }
        }

        return null;
    }
}
```

Bạn có thể cung cấp function code cho Lambda bằng console.

**Để cập nhật function code bằng code editor trên console**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn function của bạn.
2. Chọn tab **Code**.
3. Trong khung **Code source**, chọn file source code và sửa nó trong code editor tích hợp.
4. Trong phần **DEPLOY**, chọn **Deploy** để cập nhật code của function:

   ![Nút Deploy trong code editor của Lambda console](https://docs.aws.amazon.com/lambda/latest/dg/images/getting-started-tutorial/deploy-console.png)

**💡 Giải thích thêm**

Code Java làm đúng ba việc: duyệt từng key `topic-partition` trong `records`, duyệt từng record trong danh sách của key đó, rồi decode base64 phần `value` và ghi ra log.

## 7. Kiểm tra Lambda Event Function đã kết nối với Amazon MSK topic

**📘 Theo docs AWS**

Giờ bạn có thể xác minh Lambda có đang được event source gọi hay không bằng cách kiểm tra các log event trong CloudWatch.

**Để xác minh Lambda Event Function có đang được gọi hay không**

1. Dùng Kafka admin host để tạo Kafka event bằng CLI `kafka-console-producer`. Để biết thêm thông tin, xem [Write some events into the topic](https://kafka.apache.org/documentation/#quickstart_send) trong tài liệu Kafka. Gửi đủ event để lấp đầy batch theo batch size đã định nghĩa cho event source mapping ở bước trước, nếu không Lambda sẽ chờ thêm thông tin rồi mới gọi.
2. Nếu function chạy, Lambda ghi những gì đã xảy ra vào CloudWatch. Trong console, đi tới trang chi tiết của Lambda Event Function.
3. Chọn tab **Configuration**.
4. Ở thanh bên, chọn **Monitoring and operations tools**.
5. Xác định **CloudWatch log group** trong **Logging configuration**. Log group phải bắt đầu bằng `/aws/lambda`. Chọn link tới log group.
6. Trong CloudWatch console, kiểm tra **Log events** để tìm các log event mà Lambda đã gửi tới log stream. Xác định xem có log event nào chứa message từ Kafka event của bạn hay không, như trong hình sau. Nếu có, bạn đã kết nối thành công một Lambda Event Function với Amazon MSK bằng Lambda event source mapping.

   ![Một log event trong CloudWatch cho thấy thông tin event được code đã cung cấp trích xuất ra.](https://docs.aws.amazon.com/lambda/latest/dg/images/msk_tut_log.png)
