# Getting started with Lambda Managed Instances

> Nguồn: **AWS Lambda Developer Guide — Getting started with Lambda Managed Instances**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-getting-started.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

1. [Tạo một function Lambda Managed Instance (console)](#1-tạo-một-function-lambda-managed-instance-console)
2. [Tạo một function Lambda Managed Instance (AWS CLI)](#2-tạo-một-function-lambda-managed-instance-aws-cli)
   - [2.1. Điều kiện cần](#21-điều-kiện-cần)
   - [2.2. Bước 1: Tạo các IAM role cần thiết](#22-bước-1-tạo-các-iam-role-cần-thiết)
   - [2.3. Bước 2: Thiết lập các VPC resource](#23-bước-2-thiết-lập-các-vpc-resource)
   - [2.4. Bước 3: Tạo một capacity provider](#24-bước-3-tạo-một-capacity-provider)
   - [2.5. Bước 4: Tạo một Lambda function với inline code](#25-bước-4-tạo-một-lambda-function-với-inline-code)
   - [2.6. Bước 5: Publish một phiên bản function](#26-bước-5-publish-một-phiên-bản-function)
   - [2.7. Bước 6: Invoke function](#27-bước-6-invoke-function)
   - [2.8. Dọn dẹp](#28-dọn-dẹp)

---

## 1. Tạo một function Lambda Managed Instance (console)

**📘 Theo docs AWS**

Bạn có thể dùng Lambda console để tạo một function Managed Instance chạy trên các Amazon EC2 instance do một capacity provider quản lý.

**Quan trọng:** Trước khi tạo một function Managed Instance, bạn phải tạo một capacity provider. Các Lambda Event Function này cần một capacity provider để định nghĩa hạ tầng Amazon EC2 chạy function của bạn.

**Để tạo một function Lambda Managed Instance (console), làm theo:**

1. Mở Lambda console.
2. Chọn **Capacity providers** ở khung điều hướng bên trái.
3. Chọn **Create capacity provider**.
4. Trong mục **Capacity provider settings**, nhập tên cho capacity provider.
5. Chọn VPC và quyền cho capacity provider. Bạn có thể dùng cái có sẵn hoặc tạo mới. Để biết cách tạo operator role cần thiết, xem [Lambda Operator role for Lambda Managed Instances](03-15-02-05-lambda-managed-instances-operator-role.md).
6. Mở rộng **Advanced settings**.
7. Định nghĩa **Instance requirements** bằng cách chọn kiến trúc bộ xử lý và các instance type.
8. Dưới **Auto scaling**, chỉ định số EC2 vCPU tối đa cho capacity provider. Bạn cũng có thể chọn **Manual instance scaling mode** để tự đặt giá trị scaling nhằm kiểm soát chính xác.
9. Chọn **Create capacity provider** để tạo mới.
10. Tiếp theo, chọn **Create function**.
11. Chọn **Author from scratch**.
12. Trong khung **Basic information**, nhập **Function name**.
13. Ở **Runtime**, chọn bất kỳ runtime được hỗ trợ nào.
14. Chọn **Architecture** cho function (giống kiến trúc bạn đã chọn cho capacity provider). Mặc định là **x86_64**.
15. Dưới **Permissions**, đảm bảo bạn có quyền với **Execution role** đã chọn. Nếu không, bạn có thể tạo role mới.
16. Dưới **Additional configurations**, chọn **Compute type** là **Lambda Managed Instances**.
17. Capacity provider ARN của capacity provider bạn đã tạo ở các bước trước sẽ được chọn sẵn.
18. Chọn **Memory size** và **Execution environment memory (GiB) per vCPU ratio**.
19. Chọn **Create function**.

Function Lambda Managed Instance của bạn được tạo và cấp phát capacity trên capacity provider đã chỉ định. Việc tạo function thường mất vài phút. Khi xong, bạn có thể sửa code function và chạy test đầu tiên.

## 2. Tạo một function Lambda Managed Instance (AWS CLI)

### 2.1. Điều kiện cần

**📘 Theo docs AWS**

Trước khi bắt đầu, hãy đảm bảo bạn có:

- **AWS CLI** – Cài đặt và cấu hình AWS CLI. Để biết thêm thông tin, xem [Installing or updating the latest version of the AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html).
- **Quyền IAM** – IAM user hoặc role của bạn phải có quyền tạo Lambda function, capacity provider và truyền IAM role. Lưu ý rằng bạn cũng cần `iam:CreateServiceLinkedRole` nếu đây là lần đầu tạo capacity provider trong account hoặc nếu Service Linked Role (SLR) đã bị xóa.

**💡 Giải thích thêm**

Hướng dẫn này tạo **ba EC2 instance chạy liên tục** (mặc định, sau khi publish), tính tiền cả khi không có request. Làm xong nhớ thực hiện phần [Dọn dẹp](#28-dọn-dẹp).

### 2.2. Bước 1: Tạo các IAM role cần thiết

**📘 Theo docs AWS**

Lambda Managed Instances cần hai IAM role: một execution role cho function và một operator role cho capacity provider. Operator role cho phép Lambda khởi chạy, terminate và giám sát các Amazon EC2 instance thay bạn. Execution role của function cấp cho function quyền truy cập các AWS service và resource khác.

**Để tạo Lambda execution role, làm theo:**

1. Tạo một tài liệu trust policy cho phép Lambda assume role:

```bash
cat > lambda-trust-policy.json << 'EOF'
{
  "Version": "2012-10-17",		 	 	 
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
EOF
```

2. Tạo execution role:

```bash
aws iam create-role \
  --role-name MyLambdaExecutionRole \
  --assume-role-policy-document file://lambda-trust-policy.json
```

3. Gắn basic execution policy:

```bash
aws iam attach-role-policy \
  --role-name MyLambdaExecutionRole \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

**Để tạo operator role cho capacity provider, làm theo:**

1. Tạo một tài liệu trust policy cho phép Lambda assume operator role:

```bash
cat > operator-trust-policy.json << 'EOF'
{
  "Version": "2012-10-17",		 	 	 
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
EOF
```

2. Tạo operator role:

```bash
aws iam create-role \
  --role-name MyCapacityProviderOperatorRole \
  --assume-role-policy-document file://operator-trust-policy.json
```

3. Gắn policy quyền EC2 cần thiết:

```bash
aws iam attach-role-policy \
  --role-name MyCapacityProviderOperatorRole \
  --policy-arn arn:aws:iam::aws:policy/AWSLambdaManagedEC2ResourceOperator
```

### 2.3. Bước 2: Thiết lập các VPC resource

**📘 Theo docs AWS**

Lambda Managed Instances chạy trong VPC của bạn và cần một subnet và một security group.

**Để tạo các VPC resource, làm theo:**

1. Tạo một VPC:

```bash
VPC_ID=$(aws ec2 create-vpc \
  --cidr-block 10.0.0.0/16 \
  --query 'Vpc.VpcId' \
  --output text)
```

2. Tạo một subnet:

```bash
SUBNET_ID=$(aws ec2 create-subnet \
  --vpc-id $VPC_ID \
  --cidr-block 10.0.1.0/24 \
  --query 'Subnet.SubnetId' \
  --output text)
```

3. Tạo một security group:

```bash
SECURITY_GROUP_ID=$(aws ec2 create-security-group \
  --group-name my-capacity-provider-sg \
  --description "Security group for Lambda Managed Instances" \
  --vpc-id $VPC_ID \
  --query 'GroupId' \
  --output text)
```

**Lưu ý:** Các function Lambda Managed Instances cần cấu hình VPC để truy cập resource ngoài VPC và để truyền dữ liệu telemetry tới CloudWatch Logs và X-Ray. Để biết chi tiết cấu hình, xem [Networking for Lambda Managed Instances](03-15-06-lambda-managed-instances-networking.md).

**💡 Giải thích thêm**

VPC tạo ở trên chỉ có một subnet, không có đường ra Internet và không có VPC endpoint. Theo lưu ý của trang, function vẫn chạy được nhưng log sẽ **không tới được CloudWatch Logs** cho tới khi bạn cấu hình thêm mạng. Nó cũng chỉ nằm ở một Availability Zone, chỉ hợp để thử.

### 2.4. Bước 3: Tạo một capacity provider

**📘 Theo docs AWS**

Một capacity provider quản lý các EC2 instance chạy Lambda function của bạn.

**Để tạo một capacity provider:**

```bash
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)

aws lambda create-capacity-provider \
  --capacity-provider-name my-capacity-provider \
  --vpc-config SubnetIds=[$SUBNET_ID],SecurityGroupIds=[$SECURITY_GROUP_ID] \
  --permissions-config CapacityProviderOperatorRoleArn=arn:aws:iam::${ACCOUNT_ID}:role/MyCapacityProviderOperatorRole \
  --instance-requirements Architectures=[x86_64] \
  --capacity-provider-scaling-config MaxVCpuCount=30
```

Lệnh này tạo một capacity provider với cấu hình sau:

- **Cấu hình VPC** – Chỉ định subnet và security group cho các EC2 instance
- **Quyền** – Định nghĩa IAM role mà Lambda dùng để quản lý EC2 instance
- **Yêu cầu về instance** – Chỉ định kiến trúc x86_64
- **Cấu hình scaling** – Đặt tối đa 30 vCPU cho capacity provider

**💡 Giải thích thêm**

Nếu dùng **zsh**, phải đặt giá trị của `--vpc-config` trong dấu nháy kép, nếu không zsh báo `no matches found`:

```bash
  --vpc-config "SubnetIds=[$SUBNET_ID],SecurityGroupIds=[$SECURITY_GROUP_ID]" \
```

### 2.5. Bước 4: Tạo một Lambda function với inline code

**📘 Theo docs AWS**

**Để tạo một function với inline code, làm theo:**

1. Trước tiên, tạo một function Python đơn giản và đóng gói nó inline:

```bash
# Create a temporary directory for the function code
mkdir -p /tmp/my-lambda-function
cd /tmp/my-lambda-function

# Create a simple Python handler
cat > lambda_function.py << 'EOF'
import json

def lambda_handler(event, context):
    return {
        'statusCode': 200,
        'body': json.dumps({
            'message': 'Hello from Lambda Managed Instances!',
            'event': event
        })
    }
EOF

# Create a ZIP file
zip function.zip lambda_function.py
```

2. Tạo Lambda function bằng file ZIP inline:

```bash
ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION=$(aws configure get region)

aws lambda create-function \
  --function-name my-managed-instance-function \
  --package-type Zip \
  --runtime python3.13 \
  --handler lambda_function.lambda_handler \
  --zip-file fileb:///tmp/my-lambda-function/function.zip \
  --role arn:aws:iam::${ACCOUNT_ID}:role/MyLambdaExecutionRole \
  --architectures x86_64 \
  --memory-size 2048 \
  --ephemeral-storage Size=512 \
  --capacity-provider-config LambdaManagedInstancesCapacityProviderConfig={CapacityProviderArn=arn:aws:lambda:${REGION}:${ACCOUNT_ID}:capacity-provider:my-capacity-provider}
```

   Function được tạo với:
   - **Runtime** – Python 3.13
   - **Handler** – Hàm `lambda_handler` trong `lambda_function.py`
   - **Bộ nhớ** – 2048 MB
   - **Ephemeral storage** – 512 MB
   - **Capacity provider** – Liên kết tới capacity provider bạn đã tạo

**💡 Giải thích thêm**

Trang gốc chỉ có mẫu Python. Bản Java tương đương (Lambda Managed Instances cần **Java 21 trở lên**; handler này đã chạy thử trên máy, lệnh deploy thì chưa):

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;

public class HelloHandler implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
        return Map.of("message", "Hello from Lambda Managed Instances!", "event", event);
    }
}
```

Build ra file JAR có kèm dependency, rồi thay ba tùy chọn sau trong lệnh `create-function`:

```bash
  --runtime java21 \
  --handler example.HelloHandler \
  --zip-file fileb://target/my-managed-instance-function.jar \
```

Handler này không có field nào bị sửa khi chạy, nên an toàn khi nhiều request chạy đồng thời.

### 2.6. Bước 5: Publish một phiên bản function

**📘 Theo docs AWS**

Để chạy function trên Lambda Managed Instances, bạn phải publish một phiên bản.

**Để publish một phiên bản function:**

```bash
aws lambda publish-version \
  --function-name my-managed-instance-function
```

Lệnh này publish version 1 của function và deploy nó lên capacity provider.

### 2.7. Bước 6: Invoke function

**📘 Theo docs AWS**

Sau khi publish, bạn có thể invoke function.

**Để invoke function:**

```bash
aws lambda invoke \
  --function-name my-managed-instance-function:1 \
  --payload '{"name": "World"}' \
  response.json

# View the response
cat response.json
```

Function chạy trên các EC2 instance do capacity provider của bạn quản lý và trả về một response.

**💡 Giải thích thêm**

- Với AWS CLI version 2, lệnh trên cần thêm `--cli-binary-format raw-in-base64-out`, nếu không CLI coi payload là base64 và báo lỗi.
- Hãy chờ phiên bản đạt trạng thái `Active` rồi mới invoke:

  ```bash
  aws lambda wait function-active-v2 --function-name my-managed-instance-function:1
  ```

### 2.8. Dọn dẹp

**📘 Theo docs AWS**

Để tránh phát sinh phí, hãy xóa các resource bạn đã tạo:

1. Xóa function:

```bash
aws lambda delete-function --function-name my-managed-instance-function
```

2. Xóa capacity provider:

```bash
aws lambda delete-capacity-provider --capacity-provider-name my-capacity-provider
```

3. Xóa các VPC resource:

```bash
aws ec2 delete-security-group --group-id $SECURITY_GROUP_ID
aws ec2 delete-subnet --subnet-id $SUBNET_ID
aws ec2 delete-vpc --vpc-id $VPC_ID
```

4. Xóa các IAM role:

```bash
aws iam detach-role-policy \
  --role-name MyLambdaExecutionRole \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
aws iam detach-role-policy \
  --role-name MyCapacityProviderOperatorRole \
  --policy-arn arn:aws:iam::aws:policy/AWSLambdaManagedEC2ResourceOperator

aws iam delete-role --role-name MyLambdaExecutionRole
aws iam delete-role --role-name MyCapacityProviderOperatorRole
```

**💡 Giải thích thêm**

Các bước xóa không hoàn tất tức thì: capacity provider còn ở trạng thái `Deleting` trong lúc Lambda terminate các instance. Nếu lệnh xóa security group hoặc subnet báo còn dependency, hãy chờ capacity provider xóa xong rồi chạy lại.
