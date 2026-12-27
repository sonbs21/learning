# Giving Lambda Event Functions access to resources in an Amazon VPC

> Nguồn: **AWS Lambda Developer Guide — Giving Lambda Event Functions access to resources in an Amazon VPC**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-vpc.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các permission IAM cần có](#1-các-permission-iam-cần-có)
2. [Gắn Lambda function vào Amazon VPC trong tài khoản AWS của bạn](#2-gắn-lambda-function-vào-amazon-vpc-trong-tài-khoản-aws-của-bạn)
3. [Truy cập internet khi gắn vào VPC](#3-truy-cập-internet-khi-gắn-vào-vpc)
4. [Hỗ trợ IPv6](#4-hỗ-trợ-ipv6)
5. [Best practice khi dùng Lambda với Amazon VPC](#5-best-practice-khi-dùng-lambda-với-amazon-vpc)
6. [Tìm hiểu Hyperplane Elastic Network Interface (ENI)](#6-tìm-hiểu-hyperplane-elastic-network-interface-eni)
7. [Dùng IAM condition key cho thiết lập VPC](#7-dùng-iam-condition-key-cho-thiết-lập-vpc)
8. [Tutorial về VPC](#8-tutorial-về-vpc)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Với Amazon Virtual Private Cloud (Amazon VPC), bạn có thể tạo các mạng riêng trong tài khoản AWS để đặt các tài nguyên như Amazon Elastic Compute Cloud (Amazon EC2) instance, Amazon Relational Database Service (Amazon RDS) instance và Amazon ElastiCache instance. Bạn có thể cho Lambda function truy cập các tài nguyên nằm trong một Amazon VPC bằng cách gắn function vào VPC qua các private subnet chứa tài nguyên đó. Làm theo hướng dẫn trong các mục sau để gắn Lambda function vào Amazon VPC bằng Lambda console, AWS Command Line Interface (AWS CLI) hoặc AWS SAM.

> **Lưu ý**
>
> Mọi Lambda function đều chạy bên trong một VPC do dịch vụ Lambda sở hữu và quản lý. Các VPC này được Lambda tự động bảo trì và khách hàng không nhìn thấy. Việc cấu hình function truy cập các tài nguyên AWS khác trong một Amazon VPC không ảnh hưởng tới VPC do Lambda quản lý mà function đang chạy bên trong.

## 1. Các permission IAM cần có

**📘 Theo docs AWS**

Để gắn Lambda function vào một Amazon VPC trong tài khoản AWS của bạn, Lambda cần permission tạo và quản lý các network interface mà nó dùng để cho function truy cập tài nguyên trong VPC.

Các network interface mà Lambda tạo được gọi là Hyperplane Elastic Network Interface, hay Hyperplane ENI. Để tìm hiểu thêm về các network interface này, xem [mục 6](#6-tìm-hiểu-hyperplane-elastic-network-interface-eni).

Bạn có thể cấp cho function các permission cần thiết bằng cách gắn AWS managed policy [AWSLambdaVPCAccessExecutionRole](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AWSLambdaVPCAccessExecutionRole.html) vào execution role của function. Khi bạn tạo function mới trong Lambda console và gắn nó vào VPC, Lambda tự động thêm permissions policy này cho bạn.

Nếu bạn muốn tự tạo IAM permissions policy, đảm bảo thêm tất cả các permission sau và cho phép chúng trên mọi tài nguyên (`"Resource": "*"`):

- ec2:CreateNetworkInterface
- ec2:DescribeNetworkInterfaces
- ec2:DescribeSubnets
- ec2:DeleteNetworkInterface
- ec2:AssignPrivateIpAddresses
- ec2:UnassignPrivateIpAddresses

Lưu ý rằng role của function chỉ cần các permission này để tạo network interface, không cần để gọi function. Bạn vẫn gọi được function khi nó đã gắn vào Amazon VPC, kể cả khi bạn gỡ các permission này khỏi execution role của function.

Để gắn function vào VPC, Lambda cũng cần xác minh các tài nguyên mạng bằng IAM user role của bạn. Đảm bảo user role của bạn có các permission IAM sau:

- **ec2:DescribeSecurityGroups**
- **ec2:DescribeSubnets**
- **ec2:DescribeVpcs**
- **ec2:GetSecurityGroupsForVpc**

> **Lưu ý**
>
> Các permission Amazon EC2 bạn cấp cho execution role của function được dịch vụ Lambda dùng để gắn function vào VPC. Tuy nhiên, bạn cũng đang ngầm cấp các permission này cho code của function. Nghĩa là code function có thể thực hiện các lời gọi Amazon EC2 API này. Để xem lời khuyên về việc tuân theo best practice bảo mật, xem [Best practice về bảo mật](#51-best-practice-về-bảo-mật).

**💡 Giải thích thêm**

| Ai cần permission | Để làm gì |
| --- | --- |
| Execution role của function | Lambda tạo và quản lý network interface |
| User (hoặc role) của bạn | Lambda xác minh security group, subnet và VPC khi bạn gắn function |

## 2. Gắn Lambda function vào Amazon VPC trong tài khoản AWS của bạn

**📘 Theo docs AWS**

Gắn function vào Amazon VPC trong tài khoản AWS của bạn bằng Lambda console, AWS CLI hoặc AWS SAM. Nếu bạn dùng AWS CLI hoặc AWS SAM, hoặc gắn một function hiện có vào VPC bằng Lambda console, đảm bảo execution role của function có các permission cần thiết nêu ở mục trước.

Lambda function không thể kết nối trực tiếp tới VPC có [dedicated instance tenancy](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/dedicated-instance.html). Để kết nối tới tài nguyên trong một dedicated VPC, [peer nó với một VPC thứ hai có default tenancy](https://aws.amazon.com/premiumsupport/knowledge-center/lambda-dedicated-vpc/).

### 2.1 Dùng Lambda console

**Để gắn function vào Amazon VPC khi tạo function**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn **Create Event Function**.
2. Dưới **Basic information**, ở **Function name**, nhập tên cho function.
3. Cấu hình thiết lập VPC cho function bằng cách làm như sau:
   1. Mở rộng **Advanced settings**.
   2. Chọn **Enable VPC**, rồi chọn VPC mà bạn muốn gắn function vào.
   3. (Tùy chọn) Để cho phép [traffic IPv6 đi ra](#4-hỗ-trợ-ipv6), chọn **Allow IPv6 traffic for dual-stack subnets**.
   4. Chọn các subnet và security group để tạo network interface. Nếu bạn đã chọn **Allow IPv6 traffic for dual-stack subnets**, mọi subnet được chọn phải có một IPv4 CIDR block và một IPv6 CIDR block.

      > **Lưu ý**
      >
      > Để truy cập tài nguyên riêng tư, kết nối function với private subnet. Nếu function cần truy cập internet, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md). Kết nối function với public subnet không cho nó truy cập internet hay địa chỉ IP công khai.

4. Chọn **Create Event Function**.

**Để gắn function hiện có vào Amazon VPC**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console và chọn function của bạn.
2. Chọn tab **Configuration**, rồi chọn **VPC**.
3. Chọn **Edit**.
4. Dưới **VPC**, chọn Amazon VPC mà bạn muốn gắn function vào.
5. (Tùy chọn) Để cho phép [traffic IPv6 đi ra](#4-hỗ-trợ-ipv6), chọn **Allow IPv6 traffic for dual-stack subnets**.
6. Chọn các subnet và security group để tạo network interface. Nếu bạn đã chọn **Allow IPv6 traffic for dual-stack subnets**, mọi subnet được chọn phải có một IPv4 CIDR block và một IPv6 CIDR block.

   > **Lưu ý**
   >
   > Để truy cập tài nguyên riêng tư, kết nối function với private subnet. Nếu function cần truy cập internet, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md). Kết nối function với public subnet không cho nó truy cập internet hay địa chỉ IP công khai.

7. Chọn **Save**.

### 2.2 Dùng AWS CLI

**Để gắn function vào Amazon VPC khi tạo function**

- Để tạo Lambda function và gắn nó vào VPC, chạy lệnh CLI `create-function` sau.

```
aws lambda create-function --function-name my-function \
--runtime nodejs24.x --handler index.js --zip-file fileb://function.zip \
--role arn:aws:iam::123456789012:role/lambda-role \
--vpc-config Ipv6AllowedForDualStack=true,SubnetIds=subnet-071f712345678e7c8,subnet-07fd123456788a036,SecurityGroupIds=sg-085912345678492fb
```

Chỉ định subnet và security group của riêng bạn, và đặt `Ipv6AllowedForDualStack` thành `true` hoặc `false` theo trường hợp sử dụng.

**Để gắn function hiện có vào Amazon VPC**

- Để gắn function hiện có vào VPC, chạy lệnh CLI `update-function-configuration` sau.

```
aws lambda update-function-configuration --function-name my-function \
--vpc-config Ipv6AllowedForDualStack=true, SubnetIds=subnet-071f712345678e7c8,subnet-07fd123456788a036,SecurityGroupIds=sg-085912345678492fb
```

**💡 Giải thích thêm**

Lệnh trên chép nguyên từ docs gốc và thừa một dấu cách trước `SubnetIds`. Bỏ dấu cách đó trước khi chạy, nếu không shell tách nó thành tham số riêng.

**📘 Theo docs AWS**

**Để tháo function khỏi VPC**

- Để tháo function khỏi VPC, chạy lệnh CLI `update-function-configuration` sau với danh sách VPC subnet và security group rỗng.

```
aws lambda update-function-configuration --function-name my-function \
--vpc-config SubnetIds=[],SecurityGroupIds=[]
```

### 2.3 Dùng AWS SAM

**Để gắn function vào VPC**

- Để gắn Lambda function vào Amazon VPC, thêm thuộc tính `VpcConfig` vào định nghĩa function như trong template ví dụ sau. Để biết thêm về thuộc tính này, xem [AWS::Lambda::Function VpcConfig](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-properties-lambda-function-vpcconfig.html) trong *CloudFormation User Guide* (thuộc tính `VpcConfig` của AWS SAM được truyền thẳng tới thuộc tính `VpcConfig` của resource CloudFormation `AWS::Lambda::Function`).

```YAML
AWSTemplateFormatVersion: '2010-09-09'
Transform: AWS::Serverless-2016-10-31

Resources:
  MyFunction:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: ./lambda_function/
      Handler: lambda_function.handler
      Runtime: python3.12
      VpcConfig:
        SecurityGroupIds:
          - !Ref MySecurityGroup
        SubnetIds:
          - !Ref MySubnet1
          - !Ref MySubnet2
      Policies:
        - AWSLambdaVPCAccessExecutionRole

  MySecurityGroup:
    Type: AWS::EC2::SecurityGroup
    Properties:
      GroupDescription: Security group for Lambda function
      VpcId: !Ref MyVPC

  MySubnet1:
    Type: AWS::EC2::Subnet
    Properties:
      VpcId: !Ref MyVPC
      CidrBlock: 10.0.1.0/24

  MySubnet2:
    Type: AWS::EC2::Subnet
    Properties:
      VpcId: !Ref MyVPC
      CidrBlock: 10.0.2.0/24

  MyVPC:
    Type: AWS::EC2::VPC
    Properties:
      CidrBlock: 10.0.0.0/16
```

Để biết thêm về cấu hình VPC trong AWS SAM, xem [AWS::EC2::VPC](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-ec2-vpc.html) trong *CloudFormation User Guide*.

## 3. Truy cập internet khi gắn vào VPC

**📘 Theo docs AWS**

Theo mặc định, Lambda function truy cập được internet công cộng. Khi bạn gắn function vào VPC, nó chỉ truy cập được các tài nguyên có trong VPC đó. Để cho function truy cập internet, bạn cũng cần cấu hình VPC có truy cập internet. Để tìm hiểu thêm, xem [Enable internet access for VPC-connected Lambda Event Functions](03-07-11-configuration-vpc-internet.md).

## 4. Hỗ trợ IPv6

**📘 Theo docs AWS**

Function của bạn có thể kết nối tới tài nguyên trong các dual-stack VPC subnet qua IPv6. Tùy chọn này tắt theo mặc định. Để cho phép traffic IPv6 đi ra, dùng console hoặc tùy chọn `--vpc-config Ipv6AllowedForDualStack=true` với lệnh [create-function](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/create-function.html) hoặc [update-function-configuration](https://awscli.amazonaws.com/v2/documentation/api/latest/reference/lambda/update-function-configuration.html).

> **Lưu ý**
>
> Để cho phép traffic IPv6 đi ra trong một VPC, mọi subnet kết nối với function phải là dual-stack subnet. Lambda không hỗ trợ kết nối IPv6 đi ra cho các subnet chỉ có IPv6 trong VPC, hoặc kết nối IPv6 đi ra cho các function không kết nối với VPC.

Bạn có thể cập nhật code function để kết nối tường minh tới tài nguyên trong subnet qua IPv6. Ví dụ Python sau mở một socket và kết nối tới một server IPv6.

**Ví dụ — Kết nối tới server IPv6**

```python
def connect_to_server(event, context):
    server_address = event['host']
    server_port = event['port']
    message = event['message']
    run_connect_to_server(server_address, server_port, message)

def run_connect_to_server(server_address, server_port, message):
    sock = socket.socket(socket.AF_INET6, socket.SOCK_STREAM, 0)
    try:
        # Send data
        sock.connect((server_address, int(server_port), 0, 0))
        sock.sendall(message.encode())
        BUFF_SIZE = 4096
        data = b''
        while True:
            segment = sock.recv(BUFF_SIZE)
            data += segment
            # Either 0 or end of data
            if len(segment) < BUFF_SIZE:
                break
        return data
    finally:
        sock.close()
```

## 5. Best practice khi dùng Lambda với Amazon VPC

**📘 Theo docs AWS**

Để đảm bảo cấu hình Lambda VPC của bạn đáp ứng các hướng dẫn best practice, làm theo lời khuyên trong các mục sau.

### 5.1 Best practice về bảo mật

Để gắn Lambda function vào VPC, bạn cần cấp cho execution role của function một số permission Amazon EC2. Các permission này cần để tạo network interface mà function dùng để truy cập tài nguyên trong VPC. Tuy nhiên, các permission này cũng được ngầm cấp cho code của function. Nghĩa là code function có permission thực hiện các lời gọi Amazon EC2 API này.

Để tuân theo nguyên tắc truy cập với quyền tối thiểu (least-privilege), thêm một deny policy như ví dụ sau vào execution role của function. Policy này ngăn code function gọi các Amazon EC2 API, trong khi vẫn cho phép dịch vụ Lambda quản lý tài nguyên VPC thay mặt bạn. Policy dùng condition key `lambda:SourceFunctionArn`, chỉ áp dụng cho các lời gọi API do code function thực hiện trong lúc thực thi. Xem thêm [Using source function ARN to control function access behavior](03-23-01-03-permissions-source-function-arn.md).

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Effect": "Deny",
            "Action": [ 
                 "ec2:CreateNetworkInterface",
                 "ec2:DeleteNetworkInterface",
                 "ec2:DescribeNetworkInterfaces",
                 "ec2:DescribeSubnets",
                 "ec2:DetachNetworkInterface",
                 "ec2:AssignPrivateIpAddresses",
                 "ec2:UnassignPrivateIpAddresses"
            ],
            "Resource": [ "*" ],
            "Condition": {
                "ArnEquals": {
                    "lambda:SourceFunctionArn": [
                        "arn:aws:lambda:us-west-2:123456789012:function:my_function"
                    ]
                }
            }
        }
    ]
}
```

AWS cung cấp *[security group](https://docs.aws.amazon.com/vpc/latest/userguide/VPC_SecurityGroups.html)* và *[network Access Control List (ACL)](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-network-acls.html)* để tăng bảo mật trong VPC. Security group kiểm soát traffic đi vào và đi ra của các tài nguyên, còn network ACL kiểm soát traffic đi vào và đi ra của các subnet. Security group cung cấp đủ kiểm soát truy cập cho hầu hết subnet. Bạn có thể dùng network ACL nếu muốn thêm một lớp bảo mật cho VPC. Để xem hướng dẫn chung về best practice bảo mật khi dùng Amazon VPC, xem [Security best practices for your VPC](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-security-best-practices.html) trong *Amazon Virtual Private Cloud User Guide*.

### 5.2 Best practice về hiệu năng

Khi bạn gắn function vào VPC, Lambda kiểm tra xem có tài nguyên mạng (Hyperplane ENI) sẵn có nào để kết nối không. Mỗi Hyperplane ENI gắn với một tổ hợp cụ thể của security group và VPC subnet. Nếu bạn đã gắn một function vào VPC, việc chỉ định cùng subnet và security group khi gắn function khác nghĩa là Lambda có thể dùng chung tài nguyên mạng và không cần tạo Hyperplane ENI mới. Để biết thêm về Hyperplane ENI và vòng đời của chúng, xem [mục 6](#6-tìm-hiểu-hyperplane-elastic-network-interface-eni).

## 6. Tìm hiểu Hyperplane Elastic Network Interface (ENI)

**📘 Theo docs AWS**

Hyperplane ENI là một tài nguyên được quản lý, đóng vai trò network interface giữa Lambda function và các tài nguyên mà bạn muốn function kết nối tới. Dịch vụ Lambda tự động tạo và quản lý các ENI này khi bạn gắn function vào VPC.

Bạn không nhìn thấy trực tiếp các Hyperplane ENI, và không cần cấu hình hay quản lý chúng. Tuy nhiên, biết cách chúng hoạt động có thể giúp bạn hiểu hành vi của function khi gắn nó vào VPC.

Lần đầu bạn gắn một function vào VPC với một tổ hợp subnet và security group cụ thể, Lambda tạo một Hyperplane ENI. Các function khác trong tài khoản dùng cùng tổ hợp subnet và security group cũng có thể dùng ENI này. Bất cứ khi nào có thể, Lambda dùng lại các ENI hiện có để tối ưu việc sử dụng tài nguyên và giảm tối đa việc tạo ENI mới. Mỗi Hyperplane ENI hỗ trợ tối đa 65.000 kết nối/port. Nếu số kết nối vượt giới hạn này, Lambda tự động scale số ENI dựa trên network traffic và yêu cầu concurrency.

Với function mới, trong lúc Lambda tạo Hyperplane ENI, function ở trạng thái Pending và bạn không thể gọi nó. Function chỉ chuyển sang trạng thái Active khi Hyperplane ENI sẵn sàng, việc này có thể mất vài phút. Với function hiện có, bạn không thể thực hiện thêm thao tác nhắm vào function, như tạo version hoặc cập nhật code function, nhưng bạn vẫn có thể tiếp tục gọi các version trước của function.

Trong quá trình quản lý vòng đời ENI, Lambda có thể xóa và tạo lại ENI để cân bằng tải network traffic giữa các ENI, hoặc để xử lý vấn đề phát hiện khi health-check ENI. Ngoài ra, nếu một Lambda function không hoạt động trong 14 ngày, Lambda thu hồi các Hyperplane ENI không dùng và đặt trạng thái function thành `Inactive`. Lần thử invocation tiếp theo sẽ thất bại, và function quay lại trạng thái Pending cho tới khi Lambda hoàn thành việc tạo hoặc cấp phát Hyperplane ENI. Chúng tôi khuyến nghị thiết kế của bạn không phụ thuộc vào việc ENI tồn tại lâu dài.

Khi bạn cập nhật function để gỡ cấu hình VPC, Lambda cần tới 20 phút để xóa Hyperplane ENI đã gắn. Lambda chỉ xóa ENI nếu không có function nào khác (hoặc function version đã publish nào) đang dùng Hyperplane ENI đó.

Lambda dựa vào các permission trong [execution role](03-23-01-00-lambda-intro-execution-role.md) của function để xóa Hyperplane ENI. Nếu bạn xóa execution role trước khi Lambda xóa Hyperplane ENI, Lambda sẽ không xóa được Hyperplane ENI. Bạn có thể tự xóa thủ công.

Nếu Lambda không dọn được một Hyperplane ENI không còn cần, ví dụ vì bạn đã xóa execution role của function trước khi gỡ cấu hình VPC của function, network interface đó trở thành orphaned ENI (còn gọi là stuck ENI). Lambda không còn quản lý orphaned ENI, và interface type của nó đổi từ `lambda` sang `interface`. Sau khi interface type không còn là `lambda`, bạn có thể xóa ENI thủ công. Bạn có thể phân biệt Hyperplane ENI bình thường với orphaned ENI bằng các đặc điểm sau.

Một Lambda Hyperplane ENI có các đặc điểm sau:

- Mô tả bắt đầu bằng `AWS Lambda VPC ENI-`.
- Interface type là `lambda`.

Một orphaned (hoặc stuck) Lambda Hyperplane ENI có các đặc điểm sau:

- Mô tả bắt đầu bằng `AWS Lambda VPC ENI-`.
- Interface type là `interface`.

**💡 Giải thích thêm**

Khi muốn gỡ function khỏi VPC, làm theo thứ tự: gỡ cấu hình VPC trước, chờ Lambda xóa ENI (tới 20 phút), rồi mới xóa execution role. Làm ngược lại có thể để lại orphaned ENI.

## 7. Dùng IAM condition key cho thiết lập VPC

**📘 Theo docs AWS**

Bạn có thể dùng các condition key riêng của Lambda cho thiết lập VPC để thêm kiểm soát permission cho Lambda function. Ví dụ, bạn có thể yêu cầu mọi function trong tổ chức phải kết nối với VPC. Bạn cũng có thể chỉ định các subnet và security group mà user của function được và không được dùng.

Lambda hỗ trợ các condition key sau trong IAM policy:

- **lambda:VpcIds** – Cho phép hoặc từ chối một hoặc nhiều VPC.
- **lambda:SubnetIds** – Cho phép hoặc từ chối một hoặc nhiều subnet.
- **lambda:SecurityGroupIds** – Cho phép hoặc từ chối một hoặc nhiều security group.

Các thao tác Lambda API [CreateFunction](https://docs.aws.amazon.com/lambda/latest/api/API_CreateFunction.html) và [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html) hỗ trợ các condition key này. Để biết thêm về cách dùng condition key trong IAM policy, xem [IAM JSON Policy Elements: Condition](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_policies_elements_condition.html) trong *IAM User Guide*.

> **Mẹo**
>
> Nếu function đã có cấu hình VPC từ một API request trước đó, bạn có thể gửi request `UpdateFunctionConfiguration` mà không cần cấu hình VPC.

### 7.1 Policy ví dụ với condition key cho thiết lập VPC

Các ví dụ sau minh họa cách dùng condition key cho thiết lập VPC. Sau khi bạn tạo policy statement với các hạn chế mong muốn, thêm policy statement đó cho user hoặc role đích.

#### Đảm bảo user chỉ deploy function kết nối với VPC

Để đảm bảo mọi user chỉ deploy các function kết nối với VPC, bạn có thể từ chối các thao tác tạo và cập nhật function không có VPC ID hợp lệ.

Lưu ý rằng VPC ID không phải là tham số đầu vào của request `CreateFunction` hoặc `UpdateFunctionConfiguration`. Lambda lấy giá trị VPC ID dựa trên các tham số subnet và security group.

```json
{
  "Version":"2012-10-17",		 	 	 
  "Statement": [
    {
      "Sid": "EnforceVPCFunction",
      "Action": [
          "lambda:CreateFunction",
          "lambda:UpdateFunctionConfiguration"
       ],
      "Effect": "Deny",
      "Resource": "*",
      "Condition": {
        "Null": {
           "lambda:VpcIds": "true"
        }
      }
    }
  ]
}
```

#### Từ chối user truy cập các VPC, subnet hoặc security group cụ thể

Để từ chối user truy cập các VPC cụ thể, dùng `StringEquals` để kiểm tra giá trị của điều kiện `lambda:VpcIds`. Ví dụ sau từ chối user truy cập `vpc-1` và `vpc-2`.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "EnforceOutOfVPC",
            "Action": [
                "lambda:CreateFunction",
                "lambda:UpdateFunctionConfiguration"
            ],
            "Effect": "Deny",
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "lambda:VpcIds": [
                        "vpc-1",
                        "vpc-2"
                    ]
                }
            }
        }
    ]
}
```

Để từ chối user truy cập các subnet cụ thể, dùng `StringEquals` để kiểm tra giá trị của điều kiện `lambda:SubnetIds`. Ví dụ sau từ chối user truy cập `subnet-1` và `subnet-2`.

```
{
      "Sid": "EnforceOutOfSubnet",
      "Action": [
          "lambda:CreateFunction",
          "lambda:UpdateFunctionConfiguration"
       ],
      "Effect": "Deny",
      "Resource": "*",
      "Condition": {
        "ForAnyValue:StringEquals": {
            "lambda:SubnetIds": ["subnet-1", "subnet-2"]
        }
      }
    }
```

Để từ chối user truy cập các security group cụ thể, dùng `StringEquals` để kiểm tra giá trị của điều kiện `lambda:SecurityGroupIds`. Ví dụ sau từ chối user truy cập `sg-1` và `sg-2`.

```
{
      "Sid": "EnforceOutOfSecurityGroups",
      "Action": [
          "lambda:CreateFunction",
          "lambda:UpdateFunctionConfiguration"
       ],
      "Effect": "Deny",
      "Resource": "*",
      "Condition": {
        "ForAnyValue:StringEquals": {
            "lambda:SecurityGroupIds": ["sg-1", "sg-2"]
        }
      }
    }
  ]
}
```

#### Cho phép user tạo và cập nhật function với thiết lập VPC cụ thể

Để cho phép user truy cập các VPC cụ thể, dùng `StringEquals` để kiểm tra giá trị của điều kiện `lambda:VpcIds`. Ví dụ sau cho phép user truy cập `vpc-1` và `vpc-2`.

```json
{
    "Version":"2012-10-17",		 	 	 
    "Statement": [
        {
            "Sid": "EnforceStayInSpecificVpc",
            "Action": [
                "lambda:CreateFunction",
                "lambda:UpdateFunctionConfiguration"
            ],
            "Effect": "Allow",
            "Resource": "*",
            "Condition": {
                "StringEquals": {
                    "lambda:VpcIds": [
                        "vpc-1",
                        "vpc-2"
                    ]
                }
            }
        }
    ]
}
```

Để cho phép user truy cập các subnet cụ thể, dùng `StringEquals` để kiểm tra giá trị của điều kiện `lambda:SubnetIds`. Ví dụ sau cho phép user truy cập `subnet-1` và `subnet-2`.

```
{
      "Sid": "EnforceStayInSpecificSubnets",
      "Action": [
          "lambda:CreateFunction",
          "lambda:UpdateFunctionConfiguration"
       ],
      "Effect": "Allow",
      "Resource": "*",
      "Condition": {
        "ForAllValues:StringEquals": {
            "lambda:SubnetIds": ["subnet-1", "subnet-2"]
        }
      }
    }
```

Để cho phép user truy cập các security group cụ thể, dùng `StringEquals` để kiểm tra giá trị của điều kiện `lambda:SecurityGroupIds`. Ví dụ sau cho phép user truy cập `sg-1` và `sg-2`.

```
{
      "Sid": "EnforceStayInSpecificSecurityGroup",
      "Action": [
          "lambda:CreateFunction",
          "lambda:UpdateFunctionConfiguration"
       ],
      "Effect": "Allow",
      "Resource": "*",
      "Condition": {
        "ForAllValues:StringEquals": {
            "lambda:SecurityGroupIds": ["sg-1", "sg-2"]
        }
      }
    }
  ]
}
```

## 8. Tutorial về VPC

**📘 Theo docs AWS**

Trong các tutorial sau, bạn kết nối một Lambda function với tài nguyên trong VPC của mình.

- [Tutorial: Using a Lambda function to access Amazon RDS in an Amazon VPC](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/rds-lambda-tutorial.html)
- [Tutorial: Configuring a Lambda function to access Amazon ElastiCache in an Amazon VPC](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/LambdaRedis.html)

Để kết nối function với tài nguyên trong VPC thuộc tài khoản AWS khác, xem [Giving Lambda Event Functions access to a resource in an Amazon VPC in another account](03-07-10-configuration-vpc-cross-account.md).
