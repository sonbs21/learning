# Process Amazon DocumentDB events with Lambda

> Nguồn: **AWS Lambda Developer Guide — Process Amazon DocumentDB events with Lambda**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-documentdb.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Amazon DocumentDB event ví dụ](#1-amazon-documentdb-event-ví-dụ)
2. [Điều kiện cần và permission](#2-điều-kiện-cần-và-permission)
3. [Cấu hình bảo mật mạng](#3-cấu-hình-bảo-mật-mạng)
4. [Tạo Amazon DocumentDB event source mapping (console)](#4-tạo-amazon-documentdb-event-source-mapping-console)
5. [Tạo Amazon DocumentDB event source mapping (SDK hoặc CLI)](#5-tạo-amazon-documentdb-event-source-mapping-sdk-hoặc-cli)
6. [Polling và vị trí bắt đầu của stream](#6-polling-và-vị-trí-bắt-đầu-của-stream)
7. [Theo dõi Amazon DocumentDB event source](#7-theo-dõi-amazon-documentdb-event-source)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng Lambda Event Function để xử lý event trong một [Amazon DocumentDB (with MongoDB compatibility) change stream](https://docs.aws.amazon.com/documentdb/latest/developerguide/change_streams.html) bằng cách cấu hình một Amazon DocumentDB cluster làm event source. Sau đó, bạn có thể tự động hóa các workload event-driven bằng cách gọi Lambda Event Function mỗi khi dữ liệu trong Amazon DocumentDB cluster thay đổi.

> **Lưu ý**
>
> Lambda chỉ hỗ trợ Amazon DocumentDB version 4.0 và 5.0. Lambda không hỗ trợ version 3.6.
>
> Ngoài ra, với event source mapping, Lambda chỉ hỗ trợ instance-based cluster và regional cluster. Lambda không hỗ trợ [elastic cluster](https://docs.aws.amazon.com/documentdb/latest/developerguide/docdb-using-elastic-clusters.html) hay [global cluster](https://docs.aws.amazon.com/documentdb/latest/developerguide/global-clusters.html). Giới hạn này không áp dụng khi dùng Lambda làm client kết nối tới Amazon DocumentDB. Lambda có thể kết nối tới mọi loại cluster để thực hiện các thao tác CRUD.

Lambda xử lý event từ Amazon DocumentDB change stream tuần tự theo thứ tự chúng đến. Vì vậy, function của bạn chỉ có thể xử lý một concurrent invocation từ Amazon DocumentDB tại một thời điểm. Để theo dõi function, bạn có thể theo dõi các [concurrency metric](03-09-04-monitoring-concurrency.md) của nó.

> **Cảnh báo**
>
> Lambda event source mapping xử lý mỗi event ít nhất một lần, và có thể xảy ra việc xử lý trùng record. Để tránh các vấn đề tiềm ẩn do event trùng, chúng tôi đặc biệt khuyến nghị bạn làm cho function code có tính idempotent. Để tìm hiểu thêm, xem [How do I make my Lambda function idempotent](https://repost.aws/knowledge-center/lambda-function-idempotent) trong AWS Knowledge Center.

**Các trang con**

- [Tutorial: Using AWS Lambda with Amazon DocumentDB Streams](03-11-05-01-with-documentdb-tutorial.md)

## 1. Amazon DocumentDB event ví dụ

**📘 Theo docs AWS**

```
{
    "eventSourceArn": "arn:aws:rds:us-east-1:123456789012:cluster:canaryclusterb2a659a2-qo5tcmqkcl03",
    "events": [
        {
            "event": {
                "_id": {
                    "_data": "0163eeb6e7000000090100000009000041e1"
                },
                "clusterTime": {
                    "$timestamp": {
                        "t": 1676588775,
                        "i": 9
                    }
                },
                "documentKey": {
                    "_id": {
                        "$oid": "63eeb6e7d418cd98afb1c1d7"
                    }
                },
                "fullDocument": {
                    "_id": {
                        "$oid": "63eeb6e7d418cd98afb1c1d7"
                    },
                    "anyField": "sampleValue"
                },
                "ns": {
                    "db": "test_database",
                    "coll": "test_collection"
                },
                "operationType": "insert"
            }
        }
    ],
    "eventSource": "aws:docdb"
}
```

Để biết thêm thông tin về các event trong ví dụ này và cấu trúc của chúng, xem [Change Events](https://www.mongodb.com/docs/manual/reference/change-events/) trên website MongoDB Documentation.

**💡 Giải thích thêm**

| Field | Cho biết |
| --- | --- |
| `operationType` | Thao tác nào đã xảy ra (ở đây là `insert`) |
| `ns.db`, `ns.coll` | Database và collection nào |
| `documentKey` | `_id` của document bị tác động |
| `fullDocument` | Nội dung document |

Danh sách record nằm trong key `events` (chữ thường), và mỗi phần tử bọc dữ liệu trong key `event`.

## 2. Điều kiện cần và permission

**📘 Theo docs AWS**

Trước khi dùng Amazon DocumentDB làm event source cho Lambda Event Function, lưu ý các điều kiện cần sau. Bạn phải:

- **Có sẵn một Amazon DocumentDB cluster trong cùng AWS account và AWS Region với function.** Nếu chưa có cluster, bạn có thể tạo bằng cách làm theo các bước trong [Get Started with Amazon DocumentDB](https://docs.aws.amazon.com/documentdb/latest/developerguide/get-started-guide.html) trong *Amazon DocumentDB Developer Guide*. Hoặc, nhóm bước đầu tiên trong [Tutorial: Using AWS Lambda with Amazon DocumentDB Streams](03-11-05-01-with-documentdb-tutorial.md) hướng dẫn bạn tạo một Amazon DocumentDB cluster với mọi điều kiện cần thiết.
- **Cho phép Lambda truy cập các resource trong Amazon Virtual Private Cloud (Amazon VPC) gắn với Amazon DocumentDB cluster.** Để biết thêm thông tin, xem [Cấu hình bảo mật mạng](#3-cấu-hình-bảo-mật-mạng).
- **Bật TLS trên Amazon DocumentDB cluster.** Đây là thiết lập mặc định. Nếu bạn tắt TLS, Lambda không thể giao tiếp với cluster.
- **Kích hoạt change stream trên Amazon DocumentDB cluster.** Để biết thêm thông tin, xem [Using Change Streams with Amazon DocumentDB](https://docs.aws.amazon.com/documentdb/latest/developerguide/change_streams.html) trong *Amazon DocumentDB Developer Guide*.
- **Cung cấp cho Lambda credential để truy cập Amazon DocumentDB cluster.** Khi thiết lập event source, cung cấp [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html) key chứa thông tin authentication (username và password) cần để truy cập cluster. Để cung cấp key này khi thiết lập, làm một trong hai cách sau:
  - Nếu bạn dùng Lambda console để thiết lập, cung cấp key trong field **Secrets manager key**.
  - Nếu bạn dùng AWS Command Line Interface (AWS CLI) để thiết lập, cung cấp key này trong tùy chọn `source-access-configurations`. Bạn có thể đưa tùy chọn này vào lệnh [`create-event-source-mapping`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html) hoặc lệnh [`update-event-source-mapping`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-event-source-mapping.html). Ví dụ:

```
aws lambda create-event-source-mapping \
    ...
    --source-access-configurations  '[{"Type":"BASIC_AUTH","URI":"arn:aws:secretsmanager:us-west-2:123456789012:secret:DocDBSecret-AbC4E6"}]' \
    ...
```

- **Cấp cho Lambda permission quản lý các resource liên quan tới Amazon DocumentDB stream.** Tự thêm các permission sau vào [execution role](03-23-01-00-lambda-intro-execution-role.md) của function:
  - [rds:DescribeDBClusters](https://docs.aws.amazon.com/AmazonRDS/latest/APIReference/API_DescribeDBClusters.html)
  - [rds:DescribeDBClusterParameters](https://docs.aws.amazon.com/AmazonRDS/latest/APIReference/API_DescribeDBClusterParameters.html)
  - [rds:DescribeDBSubnetGroups](https://docs.aws.amazon.com/AmazonRDS/latest/APIReference/API_DescribeDBSubnetGroups.html)
  - [ec2:CreateNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_CreateNetworkInterface.html)
  - [ec2:DescribeNetworkInterfaces](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeNetworkInterfaces.html)
  - [ec2:DescribeVpcs](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeVpcs.html)
  - [ec2:DeleteNetworkInterface](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DeleteNetworkInterface.html)
  - [ec2:DescribeSubnets](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSubnets.html)
  - [ec2:DescribeSecurityGroups](https://docs.aws.amazon.com/AWSEC2/latest/APIReference/API_DescribeSecurityGroups.html)
  - [kms:Decrypt](https://docs.aws.amazon.com/kms/latest/APIReference/API_Decrypt.html)
  - [secretsmanager:GetSecretValue](https://docs.aws.amazon.com/secretsmanager/latest/apireference/API_GetSecretValue.html)
- **Giữ kích thước của các Amazon DocumentDB change stream event gửi tới Lambda dưới 6 MB.** Lambda hỗ trợ payload tối đa 6 MB. Nếu change stream cố gửi cho Lambda một event lớn hơn 6 MB, Lambda bỏ message đó và phát ra metric `OversizedRecordCount`. Lambda phát mọi metric theo kiểu best-effort.

> **Lưu ý**
>
> Tuy Lambda Event Function thường có giới hạn timeout tối đa là 30 phút, event source mapping cho Amazon DocumentDB và Amazon MQ for ActiveMQ and RabbitMQ chỉ hỗ trợ function có timeout tối đa là 14 phút. Ràng buộc này đảm bảo event source mapping có thể xử lý đúng các function error và retry.

## 3. Cấu hình bảo mật mạng

**📘 Theo docs AWS**

Để Lambda có toàn quyền truy cập Amazon DocumentDB qua event source mapping, hoặc cluster của bạn phải dùng một public endpoint (địa chỉ IP public), hoặc bạn phải cung cấp quyền truy cập vào Amazon VPC mà bạn đã tạo cluster trong đó.

Khi dùng Amazon DocumentDB với Lambda, tạo các [AWS PrivateLink VPC endpoint](https://docs.aws.amazon.com/vpc/latest/privatelink/create-interface-endpoint.html) để Event Function truy cập được các resource trong Amazon VPC.

> **Lưu ý**
>
> AWS PrivateLink VPC endpoint là bắt buộc với các function có event source mapping dùng mode mặc định (on-demand) cho event poller. Nếu event source mapping dùng [provisioned mode](03-08-03-00-invocation-eventsourcemapping.md), bạn không cần cấu hình AWS PrivateLink VPC endpoint.

Tạo endpoint để cho phép truy cập các resource sau:

- Lambda — Tạo một endpoint cho Lambda service principal.
- AWS STS — Tạo một endpoint cho AWS STS để một service principal assume được role thay cho bạn.
- Secrets Manager — Nếu cluster dùng Secrets Manager để lưu credential, tạo một endpoint cho Secrets Manager.

Hoặc bạn có thể cấu hình một NAT gateway trên mỗi public subnet trong Amazon VPC. Để biết thêm thông tin, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md).

Khi bạn tạo event source mapping cho Amazon DocumentDB, Lambda kiểm tra xem đã có Elastic Network Interface (ENI) nào cho các subnet và security group được cấu hình cho Amazon VPC chưa. Nếu tìm thấy ENI có sẵn, Lambda cố dùng lại chúng. Nếu không, Lambda tạo ENI mới để kết nối tới event source và gọi function.

> **Lưu ý**
>
> Lambda Event Function luôn chạy bên trong các VPC thuộc sở hữu của Lambda service. Cấu hình VPC của function không ảnh hưởng tới event source mapping. Chỉ cấu hình mạng của event source quyết định cách Lambda kết nối tới event source.

Cấu hình các security group cho Amazon VPC chứa cluster. Mặc định, Amazon DocumentDB dùng port sau: `27017`.

- Inbound rule – Cho phép mọi traffic trên port broker mặc định cho security group gắn với event source. Hoặc bạn có thể dùng một security group rule tự tham chiếu (self-referencing) để cho phép truy cập từ các instance trong cùng security group.
- Outbound rule – Cho phép mọi traffic trên port `443` tới các đích bên ngoài nếu function cần giao tiếp với các AWS service. Hoặc bạn có thể dùng security group rule tự tham chiếu để giới hạn truy cập tới broker nếu không cần giao tiếp với các AWS service khác.
- Inbound rule của Amazon VPC endpoint — Nếu bạn dùng Amazon VPC endpoint, security group gắn với Amazon VPC endpoint phải cho phép inbound traffic trên port `443` từ security group của cluster.

Nếu cluster dùng authentication, bạn cũng có thể hạn chế endpoint policy cho Secrets Manager endpoint. Để gọi Secrets Manager API, Lambda dùng role của function, không dùng Lambda service principal.

**Ví dụ VPC endpoint policy — Secrets Manager endpoint**

```JSON
{
      "Statement": [
          {
              "Action": "secretsmanager:GetSecretValue",
              "Effect": "Allow",
              "Principal": {
                  "AWS": [
                      "arn:aws::iam::123456789012:role/my-role"
                  ]
              },
              "Resource": "arn:aws::secretsmanager:us-west-2:123456789012:secret:my-secret"
          }
      ]
  }
```

Khi bạn dùng Amazon VPC endpoint, AWS định tuyến các API call gọi function qua Elastic Network Interface (ENI) của endpoint. Lambda service principal cần gọi được `lambda:InvokeFunction` trên mọi role và function dùng các ENI đó.

Mặc định, Amazon VPC endpoint có IAM policy mở, cho phép truy cập rộng tới các resource. Best practice là hạn chế các policy này để chỉ thực hiện những action cần thiết qua endpoint đó. Để đảm bảo event source mapping gọi được Lambda Event Function, VPC endpoint policy phải cho phép Lambda service principal gọi `sts:AssumeRole` và `lambda:InvokeFunction`. Hạn chế VPC endpoint policy để chỉ cho phép API call xuất phát từ bên trong organization của bạn sẽ làm event source mapping không hoạt động đúng, nên `"Resource": "*"` là bắt buộc trong các policy này.

Các VPC endpoint policy ví dụ sau cho thấy cách cấp quyền truy cập cần thiết cho Lambda service principal với AWS STS endpoint và Lambda endpoint.

**Ví dụ VPC endpoint policy — AWS STS endpoint**

```JSON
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

**Ví dụ VPC endpoint policy — Lambda endpoint**

```JSON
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

**💡 Giải thích thêm**

| Endpoint | Ai gọi | Action |
| --- | --- | --- |
| Secrets Manager | Role của function | `secretsmanager:GetSecretValue` |
| AWS STS | Lambda service principal | `sts:AssumeRole` |
| Lambda | Lambda service principal | `lambda:InvokeFunction` |

Hai ARN trong policy mẫu của Secrets Manager viết `arn:aws::…`, thừa một dấu `:`. Dạng đúng là `arn:aws:iam::123456789012:role/…` và `arn:aws:secretsmanager:us-west-2:…`.

## 4. Tạo Amazon DocumentDB event source mapping (console)

**📘 Theo docs AWS**

Để Lambda Event Function đọc được change stream của một Amazon DocumentDB cluster, tạo một [event source mapping](03-08-03-00-invocation-eventsourcemapping.md). Phần này mô tả cách làm từ Lambda console. Với hướng dẫn cho AWS SDK và AWS CLI, xem [Tạo Amazon DocumentDB event source mapping (SDK hoặc CLI)](#5-tạo-amazon-documentdb-event-source-mapping-sdk-hoặc-cli).

**Để tạo Amazon DocumentDB event source mapping (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn tên một function.
3. Trong **Function overview**, chọn **Add trigger**.
4. Trong **Trigger configuration**, ở danh sách thả xuống, chọn **DocumentDB**.
5. Cấu hình các tùy chọn bắt buộc, rồi chọn **Add**.

Lambda hỗ trợ các tùy chọn sau cho Amazon DocumentDB event source:

- **DocumentDB cluster** – Chọn một Amazon DocumentDB cluster.
- **Activate trigger** – Chọn có kích hoạt trigger ngay hay không. Nếu bạn đánh dấu ô này, function bắt đầu nhận traffic từ Amazon DocumentDB change stream đã chỉ định ngay khi event source mapping được tạo. Chúng tôi khuyến nghị bạn bỏ dấu ô này để tạo event source mapping ở trạng thái chưa kích hoạt nhằm test. Sau khi tạo, bạn có thể kích hoạt event source mapping bất cứ lúc nào.
- **Database name** – Nhập tên của một database trong cluster để tiêu thụ.
- (Tùy chọn) **Collection name** – Nhập tên của một collection trong database để tiêu thụ. Nếu bạn không chỉ định collection, Lambda lắng nghe mọi event từ từng collection trong database.
- **Batch size** – Đặt số message tối đa lấy trong một batch, tối đa 10.000. Batch size mặc định là 100.
- **Starting position** – Chọn vị trí trong stream để bắt đầu đọc record.
  - **Latest** – Chỉ xử lý các record mới được thêm vào stream. Function chỉ bắt đầu xử lý record sau khi Lambda tạo xong event source. Điều này nghĩa là một số record có thể bị bỏ qua cho tới khi event source được tạo thành công.
  - **Trim horizon** – Xử lý mọi record trong stream. Lambda dùng log retention duration của cluster để xác định nơi bắt đầu đọc event. Cụ thể, Lambda bắt đầu đọc từ `current_time - log_retention_duration`. Change stream của bạn phải đã hoạt động trước timestamp này thì Lambda mới đọc đúng mọi event.
  - **At timestamp** – Xử lý record bắt đầu từ một thời điểm cụ thể. Change stream của bạn phải đã hoạt động trước timestamp đã chỉ định thì Lambda mới đọc đúng mọi event.
- **Authentication** – Chọn cách authentication để truy cập các broker trong cluster.
  - **BASIC\_AUTH** – Với basic authentication, bạn phải cung cấp Secrets Manager key chứa credential để truy cập cluster.
- **Secrets Manager key** – Chọn Secrets Manager key chứa thông tin authentication (username và password) cần để truy cập Amazon DocumentDB cluster.
- (Tùy chọn) **Batch window** – Đặt khoảng thời gian tối đa, tính bằng giây, để gom record trước khi gọi function, tối đa 300.
- (Tùy chọn) **Full document configuration** – Với các thao tác cập nhật document, chọn những gì bạn muốn gửi vào stream. Giá trị mặc định là `Default`, nghĩa là với mỗi change stream event, Amazon DocumentDB chỉ gửi phần delta mô tả các thay đổi. Để biết thêm thông tin về field này, xem [FullDocument](https://mongodb.github.io/mongo-java-driver/3.9/javadoc/com/mongodb/client/model/changestream/FullDocument.html#DEFAULT) trong tài liệu MongoDB Javadoc API.
  - **Default** – Lambda chỉ gửi một phần document mô tả các thay đổi.
  - **UpdateLookup** – Lambda gửi phần delta mô tả các thay đổi, cùng với một bản sao của toàn bộ document.

## 5. Tạo Amazon DocumentDB event source mapping (SDK hoặc CLI)

**📘 Theo docs AWS**

Để tạo hoặc quản lý Amazon DocumentDB event source mapping bằng một [AWS SDK](https://aws.amazon.com/developer/tools/), bạn có thể dùng các API operation sau:

- [CreateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_CreateEventSourceMapping.html)
- [ListEventSourceMappings](https://docs.aws.amazon.com/lambda/latest/api/API_ListEventSourceMappings.html)
- [GetEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_GetEventSourceMapping.html)
- [UpdateEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateEventSourceMapping.html)
- [DeleteEventSourceMapping](https://docs.aws.amazon.com/lambda/latest/api/API_DeleteEventSourceMapping.html)

Để tạo event source mapping bằng AWS CLI, dùng lệnh [`create-event-source-mapping`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-event-source-mapping.html). Ví dụ sau dùng lệnh này để ánh xạ một function tên `my-function` với một Amazon DocumentDB change stream. Event source được chỉ định bằng một Amazon Resource Name (ARN), với batch size là 500, bắt đầu từ timestamp theo Unix time. Lệnh cũng chỉ định Secrets Manager key mà Lambda dùng để kết nối tới Amazon DocumentDB. Ngoài ra, nó có các tham số `document-db-event-source-config` chỉ định database và collection để đọc.

```
aws lambda create-event-source-mapping --function-name my-function \
    --event-source-arn arn:aws:rds:us-west-2:123456789012:cluster:privatecluster7de2-epzcyvu4pjoy
    --batch-size 500 \
    --starting-position AT_TIMESTAMP \
    --starting-position-timestamp 1541139109 \
    --source-access-configurations '[{"Type":"BASIC_AUTH","URI":"arn:aws:secretsmanager:us-east-1:123456789012:secret:DocDBSecret-BAtjxi"}]' \
    --document-db-event-source-config '{"DatabaseName":"test_database", "CollectionName": "test_collection"}' \
```

Bạn sẽ thấy output giống như sau:

```
{
    "UUID": "2b733gdc-8ac3-cdf5-af3a-1827b3b11284",
    "BatchSize": 500,
    "DocumentDBEventSourceConfig": {
        "CollectionName": "test_collection",
        "DatabaseName": "test_database",
        "FullDocument": "Default"
    },
    "MaximumBatchingWindowInSeconds": 0,
    "EventSourceArn": "arn:aws:rds:us-west-2:123456789012:cluster:privatecluster7de2-epzcyvu4pjoy",
    "FunctionArn": "arn:aws:lambda:us-west-2:123456789012:function:my-function",
    "LastModified": 1541348195.412,
    "LastProcessingResult": "No records processed",
    "State": "Creating",
    "StateTransitionReason": "User action"
}
```

Sau khi tạo, bạn có thể dùng lệnh [`update-event-source-mapping`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-event-source-mapping.html) để cập nhật thiết lập của Amazon DocumentDB event source. Ví dụ sau cập nhật batch size thành 1.000 và batch window thành 10 giây. Với lệnh này, bạn cần UUID của event source mapping, lấy được bằng lệnh `list-event-source-mapping` hoặc Lambda console.

```
aws lambda update-event-source-mapping --function-name my-function \
    --uuid f89f8514-cdd9-4602-9e1f-01a5b77d449b \
    --batch-size 1000 \
    --batch-window 10
```

Bạn sẽ thấy output giống như sau:

```
{
    "UUID": "2b733gdc-8ac3-cdf5-af3a-1827b3b11284",
    "BatchSize": 500,
    "DocumentDBEventSourceConfig": {
        "CollectionName": "test_collection",
        "DatabaseName": "test_database",
        "FullDocument": "Default"
    },
    "MaximumBatchingWindowInSeconds": 0,
    "EventSourceArn": "arn:aws:rds:us-west-2:123456789012:cluster:privatecluster7de2-epzcyvu4pjoy",
    "FunctionArn": "arn:aws:lambda:us-west-2:123456789012:function:my-function",
    "LastModified": 1541359182.919,
    "LastProcessingResult": "OK",
    "State": "Updating",
    "StateTransitionReason": "User action"
}
```

Lambda cập nhật thiết lập một cách bất đồng bộ, nên có thể bạn chưa thấy các thay đổi này trong output cho tới khi quá trình hoàn tất. Để xem thiết lập hiện tại của event source mapping, dùng lệnh [`get-event-source-mapping`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/get-event-source-mapping.html).

```
aws lambda get-event-source-mapping --uuid f89f8514-cdd9-4602-9e1f-01a5b77d449b
```

Bạn sẽ thấy output giống như sau:

```
{
    "UUID": "2b733gdc-8ac3-cdf5-af3a-1827b3b11284",
    "DocumentDBEventSourceConfig": {
        "CollectionName": "test_collection",
        "DatabaseName": "test_database",
        "FullDocument": "Default"
    },
    "BatchSize": 1000,
    "MaximumBatchingWindowInSeconds": 10,
    "EventSourceArn": "arn:aws:rds:us-west-2:123456789012:cluster:privatecluster7de2-epzcyvu4pjoy",
    "FunctionArn": "arn:aws:lambda:us-west-2:123456789012:function:my-function",
    "LastModified": 1541359182.919,
    "LastProcessingResult": "OK",
    "State": "Enabled",
    "StateTransitionReason": "User action"
}
```

Để xóa Amazon DocumentDB event source mapping, dùng lệnh [`delete-event-source-mapping`](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/delete-event-source-mapping.html).

```
aws lambda delete-event-source-mapping \
    --uuid 2b733gdc-8ac3-cdf5-af3a-1827b3b11284
```

**💡 Giải thích thêm**

Các lệnh mẫu của AWS ở phần này có vài lỗi, cần sửa trước khi chạy:

| Chỗ sai | Sửa thành |
| --- | --- |
| Lệnh create thiếu `\` cuối dòng `--event-source-arn`, và thừa `\` ở dòng cuối | Thêm `\` sau ARN, bỏ `\` cuối lệnh |
| Lệnh create dùng cluster ở `us-west-2` nhưng secret ở `us-east-1` | Thay bằng ARN thật của bạn |
| `--batch-window` không phải option của AWS CLI | `--maximum-batching-window-in-seconds` |
| `list-event-source-mapping` | `list-event-source-mappings` (có `s`) |
| UUID trong lệnh update, get khác UUID trong output | Dùng UUID mà lệnh create trả về |

Output của lệnh update vẫn hiện `"BatchSize": 500` là đúng như trang nói: cập nhật chạy bất đồng bộ (`"State": "Updating"`), phải gọi lại lệnh get mới thấy giá trị 1000.

## 6. Polling và vị trí bắt đầu của stream

**📘 Theo docs AWS**

Lưu ý rằng việc poll stream trong lúc tạo và cập nhật event source mapping có tính eventually consistent.

- Khi tạo event source mapping, có thể mất vài phút để bắt đầu poll event từ stream.
- Khi cập nhật event source mapping, có thể mất vài phút để dừng và khởi động lại việc poll event từ stream.

Hành vi này nghĩa là nếu bạn chỉ định `LATEST` làm vị trí bắt đầu của stream, event source mapping có thể bỏ lỡ event trong lúc tạo hoặc cập nhật. Để đảm bảo không bỏ lỡ event nào, chỉ định vị trí bắt đầu của stream là `TRIM_HORIZON` hoặc `AT_TIMESTAMP`.

## 7. Theo dõi Amazon DocumentDB event source

**📘 Theo docs AWS**

Để giúp bạn theo dõi Amazon DocumentDB event source, Lambda phát ra metric `IteratorAge` khi function xử lý xong một batch record. *Iterator age* là chênh lệch giữa timestamp của event gần nhất và timestamp hiện tại. Về cơ bản, metric `IteratorAge` cho biết record cuối cùng đã xử lý trong batch cũ tới mức nào.

Nếu function đang xử lý các event mới, bạn có thể dùng iterator age để ước lượng độ trễ từ lúc một record được thêm vào tới lúc function xử lý nó. Xu hướng tăng của `IteratorAge` có thể cho thấy function có vấn đề. Để biết thêm thông tin, xem [Using CloudWatch metrics with Lambda](03-10-01-00-monitoring-metrics.md).

Amazon DocumentDB change stream không được tối ưu để xử lý các khoảng cách thời gian lớn giữa các event. Nếu Amazon DocumentDB event source không nhận event nào trong một thời gian dài, Lambda có thể vô hiệu hóa event source mapping. Độ dài khoảng thời gian này có thể từ vài tuần tới vài tháng, tùy kích thước cluster và các workload khác.

Lambda hỗ trợ payload tối đa 6 MB. Tuy nhiên, Amazon DocumentDB change stream event có thể lớn tới 16 MB. Nếu change stream cố gửi cho Lambda một change stream event lớn hơn 6 MB, Lambda bỏ message đó và phát ra metric `OversizedRecordCount`. Lambda phát mọi metric theo kiểu best-effort.
