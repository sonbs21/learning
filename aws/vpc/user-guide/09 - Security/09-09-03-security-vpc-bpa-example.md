# Advanced example

> Nguồn: **Amazon VPC User Guide — Advanced example**
> <https://docs.aws.amazon.com/vpc/latest/userguide/security-vpc-bpa-example.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Deploy CloudFormation template (tùy chọn)](#1-deploy-cloudformation-template-tùy-chọn)
2. [Xem ảnh hưởng của VPC BPA bằng Network Access Analyzer](#2-xem-ảnh-hưởng-của-vpc-bpa-bằng-network-access-analyzer)
3. [Scenario 1 - Kết nối tới instance khi chưa bật VPC BPA](#3-scenario-1---kết-nối-tới-instance-khi-chưa-bật-vpc-bpa)
4. [Scenario 2 - Bật VPC BPA ở mode Bidirectional](#4-scenario-2---bật-vpc-bpa-ở-mode-bidirectional)
5. [Scenario 3 - Đổi VPC BPA sang mode Ingress-only](#5-scenario-3---đổi-vpc-bpa-sang-mode-ingress-only)
6. [Scenario 4 - Tạo exclusion](#6-scenario-4---tạo-exclusion)
7. [Scenario 5 - Sửa mode của exclusion](#7-scenario-5---sửa-mode-của-exclusion)
8. [Scenario 6 - Sửa mode của VPC BPA](#8-scenario-6---sửa-mode-của-vpc-bpa)
9. [Cleanup](#9-cleanup)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Phần này có một ví dụ nâng cao giúp bạn hiểu tính năng VPC Block Public Access hoạt động thế nào trong các tình huống khác nhau. Mỗi scenario xây trên scenario trước đó, nên điều quan trọng là thực hiện các bước theo thứ tự.

> **Quan trọng**
>
> Không làm ví dụ này trong tài khoản production. AWS đặc biệt khuyến nghị bạn xem kỹ các workload cần truy cập Internet trước khi bật VPC BPA trong tài khoản production.

> **Lưu ý**
>
> Để hiểu đầy đủ tính năng VPC BPA, bạn cần một số tài nguyên trong tài khoản. Trong phần này, AWS cung cấp một CloudFormation template bạn có thể dùng để tạo các tài nguyên cần có nhằm hiểu đầy đủ cách tính năng này hoạt động. Có chi phí đi kèm với các tài nguyên bạn tạo bằng CloudFormation template và các phân tích bạn thực hiện bằng Network Access Analyzer và Reachability Analyzer. Nếu dùng template trong phần này, đảm bảo bạn hoàn thành các bước Cleanup khi làm xong ví dụ.

---

<a id="security-vpc-bpa-example-deploy-cfn"></a>

## 1. Deploy CloudFormation template (tùy chọn)

**📘 Theo docs AWS**

Để minh họa cách tính năng này hoạt động, bạn cần một VPC, các subnet, instance và tài nguyên khác. Để làm phần minh họa này dễ hơn, AWS cung cấp CloudFormation template dưới đây để bạn tạo nhanh các tài nguyên cần cho các scenario. Bước này là tùy chọn, và bạn có thể chỉ xem các sơ đồ trong những phần Scenario.

> **Lưu ý**
>
> Có chi phí đi kèm với các tài nguyên bạn tạo trong phần này bằng CloudFormation template, chẳng hạn chi phí của NAT gateway và các địa chỉ public IPv4. Để tránh chi phí vượt dự kiến, đảm bảo bạn hoàn thành các bước Cleanup để gỡ mọi tài nguyên đã tạo cho ví dụ này.

CloudFormation template này tạo các tài nguyên nền cần cho VPC BPA nhưng không bật chính tính năng VPC BPA. Các tài nguyên được triển khai ở đây nhằm giúp bạn hiểu và thử chức năng VPC BPA khi bạn chọn bật nó riêng.

Template tạo các tài nguyên sau trong tài khoản:

- Egress-only internet gateway
- Internet gateway
- NAT gateway
- Hai public subnet
- Một private subnet
- Hai EC2 instance có địa chỉ public và private IPv4
- Một EC2 instance có địa chỉ IPv6 và địa chỉ private IPv4
- Một EC2 instance chỉ có địa chỉ private IPv4
- Security group cho phép inbound SSH và ICMP traffic và cho phép MỌI outbound traffic
- VPC flow log
- Một EC2 Instance Connect endpoint trong Subnet B

Sao chép template dưới đây và lưu vào một file .yaml.

```
AWSTemplateFormatVersion: '2010-09-09'
Description: Creates a VPC with public and private subnets, NAT gateway, and EC2 instances for VPC BPA.

Parameters:
  InstanceAMI:
    Description: ID of the Amazone Machine Image (AMI) to use with the instances launched by this template
    Type: AWS::EC2::Image::Id
  InstanceType:
    Description: EC2 Instance type to use with the instances launched by this template
    Type: String
    Default: t2.micro

Resources:

  # VPC
  VPCBPA:
    Type: AWS::EC2::VPC
    Properties:
      CidrBlock: 10.0.0.0/16
      EnableDnsHostnames: true
      EnableDnsSupport: true
      InstanceTenancy: default
      Tags:
        - Key: Name
          Value: VPC BPA

  # VPC IPv6 CIDR
  VPCBPAIpv6CidrBlock:
    Type: AWS::EC2::VPCCidrBlock
    Properties:
      VpcId: !Ref VPCBPA
      AmazonProvidedIpv6CidrBlock: true

  # EC2 Key Pair
  VPCBPAKeyPair:
    Type: AWS::EC2::KeyPair
    Properties:
      KeyName: vpc-bpa-key

  # Internet Gateway
  VPCBPAInternetGateway:
    Type: AWS::EC2::InternetGateway
    Properties:
      Tags:
        - Key: Name
          Value: VPC BPA Internet Gateway

  VPCBPAInternetGatewayAttachment:
    Type: AWS::EC2::VPCGatewayAttachment
    Properties:
      VpcId: !Ref VPCBPA
      InternetGatewayId: !Ref VPCBPAInternetGateway

  # Egress-Only Internet Gateway
  VPCBPAEgressOnlyInternetGateway:
    Type: AWS::EC2::EgressOnlyInternetGateway
    Properties:
      VpcId: !Ref VPCBPA

  # Subnets
  VPCBPAPublicSubnetA:
    Type: AWS::EC2::Subnet
    Properties:
      VpcId: !Ref VPCBPA
      CidrBlock: 10.0.1.0/24
      MapPublicIpOnLaunch: true
      Tags:
        - Key: Name
          Value: VPC BPA Public Subnet A

  VPCBPAPublicSubnetB:
    Type: AWS::EC2::Subnet
    Properties:
      VpcId: !Ref VPCBPA
      CidrBlock: 10.0.2.0/24
      MapPublicIpOnLaunch: true
      Tags:
        - Key: Name
          Value: VPC BPA Public Subnet B

  VPCBPAPrivateSubnetC:
    Type: AWS::EC2::Subnet
    Properties:
      VpcId: !Ref VPCBPA
      CidrBlock: 10.0.3.0/24
      MapPublicIpOnLaunch: false
      Ipv6CidrBlock: !Select [0, !GetAtt VPCBPA.Ipv6CidrBlocks]
      AssignIpv6AddressOnCreation: true
      Tags:
        - Key: Name
          Value: VPC BPA Private Subnet C

  # NAT Gateway
  VPCBPANATGateway:
    Type: AWS::EC2::NatGateway
    Properties:
      AllocationId: !GetAtt VPCBPANATGatewayEIP.AllocationId
      SubnetId: !Ref VPCBPAPublicSubnetB
      Tags:
        - Key: Name
          Value: VPC BPA NAT Gateway

  VPCBPANATGatewayEIP:
    Type: AWS::EC2::EIP
    Properties:
      Domain: vpc
      Tags:
        - Key: Name
          Value: VPC BPA NAT Gateway EIP

  # Route Tables
  VPCBPAPublicRouteTable:
    Type: AWS::EC2::RouteTable
    Properties:
      VpcId: !Ref VPCBPA
      Tags:
        - Key: Name
          Value: VPC BPA Public Route Table

  VPCBPAPublicRoute:
    Type: AWS::EC2::Route
    DependsOn: VPCBPAInternetGatewayAttachment
    Properties:
      RouteTableId: !Ref VPCBPAPublicRouteTable
      DestinationCidrBlock: 0.0.0.0/0
      GatewayId: !Ref VPCBPAInternetGateway

  VPCBPAPublicSubnetARouteTableAssoc:
    Type: AWS::EC2::SubnetRouteTableAssociation
    Properties:
      SubnetId: !Ref VPCBPAPublicSubnetA
      RouteTableId: !Ref VPCBPAPublicRouteTable

  VPCBPAPublicSubnetBRouteTableAssoc:
    Type: AWS::EC2::SubnetRouteTableAssociation
    Properties:
      SubnetId: !Ref VPCBPAPublicSubnetB
      RouteTableId: !Ref VPCBPAPublicRouteTable

  VPCBPAPrivateRouteTable:
    Type: AWS::EC2::RouteTable
    Properties:
      VpcId: !Ref VPCBPA
      Tags:
        - Key: Name
          Value: VPC BPA Private Route Table

  VPCBPAPrivateRoute:
    Type: AWS::EC2::Route
    Properties:
      RouteTableId: !Ref VPCBPAPrivateRouteTable
      DestinationCidrBlock: 0.0.0.0/0
      NatGatewayId: !Ref VPCBPANATGateway

  VPCBPAPrivateSubnetCRoute:
    Type: AWS::EC2::Route
    Properties:
      RouteTableId: !Ref VPCBPAPrivateRouteTable
      DestinationIpv6CidrBlock: ::/0
      EgressOnlyInternetGatewayId: !Ref VPCBPAEgressOnlyInternetGateway

  VPCBPAPrivateSubnetCRouteTableAssociation:
    Type: AWS::EC2::SubnetRouteTableAssociation
    Properties:
      SubnetId: !Ref VPCBPAPrivateSubnetC
      RouteTableId: !Ref VPCBPAPrivateRouteTable

  # EC2 Instances Security Group
  VPCBPAInstancesSecurityGroup:
    Type: AWS::EC2::SecurityGroup
    Properties:
      GroupName: VPC BPA Instances Security Group
      GroupDescription: Allow SSH and ICMP access
      SecurityGroupIngress:
        - IpProtocol: tcp
          FromPort: 22
          ToPort: 22
          CidrIp: 0.0.0.0/0
        - IpProtocol: icmp
          FromPort: -1
          ToPort: -1
          CidrIp: 0.0.0.0/0
      VpcId: !Ref VPCBPA
      Tags:
        - Key: Name
          Value: VPC BPA Instances Security Group

  # EC2 Instances
  VPCBPAInstanceA:
    Type: AWS::EC2::Instance
    Properties:
      ImageId: !Ref InstanceAMI
      InstanceType: t2.micro
      KeyName: !Ref VPCBPAKeyPair
      SubnetId: !Ref VPCBPAPublicSubnetA
      SecurityGroupIds:
        - !Ref VPCBPAInstancesSecurityGroup
      Tags:
        - Key: Name
          Value: VPC BPA Instance A

  VPCBPAInstanceB:
    Type: AWS::EC2::Instance
    Properties:
      ImageId: !Ref InstanceAMI
      InstanceType: !Ref InstanceType
      KeyName: !Ref VPCBPAKeyPair
      SubnetId: !Ref VPCBPAPublicSubnetB
      SecurityGroupIds:
        - !Ref VPCBPAInstancesSecurityGroup
      Tags:
        - Key: Name
          Value: VPC BPA Instance B

  VPCBPAInstanceC:
    Type: AWS::EC2::Instance
    Properties:
      ImageId: !Ref InstanceAMI
      InstanceType: !Ref InstanceType
      KeyName: !Ref VPCBPAKeyPair
      SubnetId: !Ref VPCBPAPrivateSubnetC
      SecurityGroupIds:
        - !Ref VPCBPAInstancesSecurityGroup
      Tags:
        - Key: Name
          Value: VPC BPA Instance C

  VPCBPAInstanceD:
    Type: AWS::EC2::Instance
    Properties:
      ImageId: !Ref InstanceAMI
      InstanceType: !Ref InstanceType
      KeyName: !Ref VPCBPAKeyPair
      NetworkInterfaces:
        - DeviceIndex: '0'
          GroupSet:
            - !Ref VPCBPAInstancesSecurityGroup
          SubnetId: !Ref VPCBPAPrivateSubnetC
          Ipv6AddressCount: 1
      Tags:
        - Key: Name
          Value: VPC BPA Instance D

  # Flow Logs IAM Role
  VPCBPAFlowLogRole:
    Type: AWS::IAM::Role
    Properties:
      AssumeRolePolicyDocument:
        Version: '2012-10-17'
        Statement:
          - Effect: Allow
            Principal:
              Service: vpc-flow-logs.amazonaws.com
            Action: 'sts:AssumeRole'
      Tags:
        - Key: Name
          Value: VPC BPA Flow Logs Role

  VPCBPAFlowLogPolicy:
    Type: AWS::IAM::Policy
    Properties:
      PolicyName: VPC-BPA-FlowLogsPolicy
      PolicyDocument:
        Version: '2012-10-17'
        Statement:
          - Effect: Allow
            Action:
              - 'logs:CreateLogGroup'
              - 'logs:CreateLogStream'
              - 'logs:PutLogEvents'
              - 'logs:DescribeLogGroups'
              - 'logs:DescribeLogStreams'
            Resource: '*'
      Roles:
        - !Ref VPCBPAFlowLogRole

  # Flow Logs
  VPCBPAFlowLog:
    Type: AWS::EC2::FlowLog
    Properties:
      ResourceId: !Ref VPCBPA
      ResourceType: VPC
      TrafficType: ALL
      LogDestinationType: cloud-watch-logs
      LogGroupName: /aws/vpc-flow-logs/VPC-BPA
      DeliverLogsPermissionArn: !GetAtt VPCBPAFlowLogRole.Arn
      LogFormat: '${version} ${account-id} ${interface-id} ${srcaddr} ${dstaddr} ${srcport} ${dstport} ${protocol} ${packets} ${bytes} ${start} ${end} ${action} ${log-status} ${vpc-id} ${subnet-id} ${instance-id} ${tcp-flags} ${type} ${pkt-srcaddr} ${pkt-dstaddr} ${region} ${az-id} ${sublocation-type} ${sublocation-id} ${pkt-src-aws-service} ${pkt-dst-aws-service} ${flow-direction} ${traffic-path} ${reject-reason}'
      Tags:
        - Key: Name
          Value: VPC BPA Flow Logs

  # EC2 Instance Connect Endpoint
  VPCBPAEC2InstanceConnectEndpoint:
    Type: AWS::EC2::InstanceConnectEndpoint
    Properties:
      SecurityGroupIds:
        - !Ref VPCBPAInstancesSecurityGroup
      SubnetId: !Ref VPCBPAPublicSubnetB

Outputs:
  VPCBPAVPCId:
    Description: A reference to the created VPC
    Value: !Ref VPCBPA
    Export:
      Name: vpc-id

  VPCBPAPublicSubnetAId:
    Description: The ID of the public subnet A
    Value: !Ref VPCBPAPublicSubnetA

  VPCBPAPublicSubnetAName:
    Description: The name of the public subnet A
    Value: VPC BPA Public Subnet A

  VPCBPAPublicSubnetBId:
    Description: The ID of the public subnet B
    Value: !Ref VPCBPAPublicSubnetB

  VPCBPAPublicSubnetBName:
    Description: The name of the public subnet B
    Value: VPC BPA Public Subnet B

  VPCBPAPrivateSubnetCId:
    Description: The ID of the private subnet C
    Value: !Ref VPCBPAPrivateSubnetC

  VPCBPAPrivateSubnetCName:
    Description: The name of the private subnet C
    Value: VPC BPA Private Subnet C

  VPCBPAInstanceAId:
    Description: The ID of instance A
    Value: !Ref VPCBPAInstanceA

  VPCBPAInstanceBId:
    Description: The ID of instance B
    Value: !Ref VPCBPAInstanceB

  VPCBPAInstanceCId:
    Description: The ID of instance C
    Value: !Ref VPCBPAInstanceC

  VPCBPAInstanceDId:
    Description: The ID of instance D
    Value: !Ref VPCBPAInstanceD
```

**AWS Management Console**

1. Mở CloudFormation console tại [https://console.aws.amazon.com/cloudformation/](https://console.aws.amazon.com/cloudformation/).
1. Chọn **Create stack** và tải file template .yaml lên.
1. Làm theo các bước để khởi chạy template. Bạn cần nhập một [image ID](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/finding-an-ami.html) và một [instance type](https://aws.amazon.com/ec2/instance-types/) (như t2.micro). Bạn cũng cần cho phép CloudFormation tạo một IAM role cho bạn để tạo flow log và có quyền ghi log vào CloudWatch.
1. Khi đã khởi chạy stack, xem tab **Events** để theo dõi tiến độ và đảm bảo stack hoàn thành trước khi tiếp tục.

**AWS CLI**

1. Chạy lệnh sau để tạo CloudFormation stack:

   ```
   aws cloudformation create-stack --stack-name VPC-BPA-stack --template-body file://sampletemplate.yaml --capabilities CAPABILITY_IAM --region us-east-2
   ```

   Output:

   ```
   {
       "StackId": "arn:aws:cloudformation:us-east-2:470889052923:stack/VPC-BPA-stack/8a7a2cc0-8001-11ef-b196-06386a84b72f"
   }
   ```

1. Xem tiến độ và đảm bảo stack hoàn thành trước khi tiếp tục:

   ```
   aws cloudformation describe-stack-events --stack-name VPC-BPA-stack --region us-east-2
   ```

---

<a id="vpc-bpa-naa"></a>

## 2. Xem ảnh hưởng của VPC BPA bằng Network Access Analyzer

**📘 Theo docs AWS**

Trong phần này, bạn dùng Network Access Analyzer để xem các tài nguyên trong tài khoản dùng internet gateway. Dùng phân tích này để hiểu ảnh hưởng của việc bật VPC BPA trong tài khoản và chặn traffic.

Để biết các Region có Network Access Analyzer, xem [Limitations](https://docs.aws.amazon.com/vpc/latest/network-access-analyzer/how-network-access-analyzer-works.html#analyzer-limitations) trong *Network Access Analyzer Guide*.

**AWS Management Console**

1. Mở AWS Network Insights console tại [https://console.aws.amazon.com/networkinsights/](https://console.aws.amazon.com/networkinsights/).
1. Chọn **Network Access Analyzer**.
1. Chọn **Create Network Access Scope**.
1. Chọn **Assess impact of VPC Block Public Access** rồi chọn **Next**.
1. Template đã được cấu hình sẵn để phân tích traffic tới và từ các internet gateway trong tài khoản. Bạn có thể xem điều này trong **Source** và **Destination**.
1. Chọn **Next**.
1. Chọn **Create Network Access Scope**.
1. Chọn scope bạn vừa tạo rồi chọn **Analyze**.
1. Chờ phân tích hoàn thành.
1. Xem các finding của phân tích. Mỗi dòng trong **Findings** cho thấy một network path mà gói tin có thể đi trong mạng tới hoặc từ một internet gateway trong tài khoản. Trong trường hợp này, nếu bạn bật VPC BPA và không VPC hay subnet nào xuất hiện trong các finding này được cấu hình làm VPC BPA exclusion, traffic tới các VPC và subnet đó sẽ bị hạn chế.
1. Phân tích từng finding để hiểu ảnh hưởng của VPC BPA lên các tài nguyên trong VPC.

Việc phân tích ảnh hưởng đã hoàn thành.

**AWS CLI**

1. Tạo network access scope:

   ```
   aws ec2 create-network-insights-access-scope --match-paths "Source={ResourceStatement={ResourceTypes=["AWS::EC2::InternetGateway"]}}" "Destination={ResourceStatement={ResourceTypes=["AWS::EC2::InternetGateway"]}}" --region us-east-2
   ```

   Output:

   ```
   {
     "NetworkInsightsAccessScope": {
       "NetworkInsightsAccessScopeId": "nis-04cad3c4b3a1d5e3e",
       "NetworkInsightsAccessScopeArn": "arn:aws:ec2:us-east-2:470889052923:network-insights-access-scope/nis-04cad3c4b3a1d5e3e",
       "CreatedDate": "2024-09-30T15:55:53.171000+00:00",
       "UpdatedDate": "2024-09-30T15:55:53.171000+00:00"
     },
     "NetworkInsightsAccessScopeContent": {
       "NetworkInsightsAccessScopeId": "nis-04cad3c4b3a1d5e3e",
       "MatchPaths": [
         {
           "Source": {
             "ResourceStatement": {
               "ResourceTypes": [
                 "AWS::EC2::InternetGateway"
               ]
             }
           }
         },
         {
           "Destination": {
             "ResourceStatement": {
               "ResourceTypes": [
                 "AWS::EC2::InternetGateway"
               ]
             }
           }
         }
       ]
     }
   }
   ```

1. Bắt đầu phân tích scope:

   ```
   aws ec2 start-network-insights-access-scope-analysis --network-insights-access-scope-id nis-04cad3c4b3a1d5e3e --region us-east-2
   ```

   Output:

   ```
   {
     "NetworkInsightsAccessScopeAnalysis": {
       "NetworkInsightsAccessScopeAnalysisId": "nisa-0aa383a1938f94cd1",
       "NetworkInsightsAccessScopeAnalysisArn": "arn:aws:ec2:us-east-2:470889052923:network-insights-access-scope-analysis/nisa-0aa383a1938f94cd",
       "NetworkInsightsAccessScopeId": "nis-04cad3c4b3a1d5e3e",
       "Status": "running",
       "StartDate": "2024-09-30T15:56:59.109000+00:00",
       "AnalyzedEniCount": 0
     }
   }
   ```

1. Lấy kết quả phân tích:

   ```
   aws ec2 get-network-insights-access-scope-analysis-findings --network-insights-access-scope-analysis-id nisa-0aa383a1938f94cd1 --region us-east-2 --max-items 1
   ```

   Output:

   ```
   {
     "AnalysisFindings": [
       {
         "NetworkInsightsAccessScopeAnalysisId": "nisa-0aa383a1938f94cd1",
         "NetworkInsightsAccessScopeId": "nis-04cad3c4b3a1d5e3e",
         "FindingId": "AnalysisFinding-1",
         "FindingComponents": [
           {
             "SequenceNumber": 1,
             "Component": {
               "Id": "igw-04a5344b4e30486f1",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:internet-gateway/igw-04a5344b4e30486f1",
               "Name": "VPC BPA Internet Gateway"
             },
             "OutboundHeader": {
               "DestinationAddresses": [
                 "10.0.1.85/32"
               ]
             },
             "InboundHeader": {
               "DestinationAddresses": [
                 "10.0.1.85/32"
               ],
               "DestinationPortRanges": [
                 {
                   "From": 22,
                   "To": 22
                 }
               ],
               "Protocol": "6",
               "SourceAddresses": [
                 "0.0.0.0/5",
                 "100.0.0.0/10",
                 "96.0.0.0/6"
               ],
               "SourcePortRanges": [
                 {
                   "From": 0,
                   "To": 65535
                 }
               ]
             },
             "Vpc": {
               "Id": "vpc-0762547ec48b6888d",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:vpc/vpc-0762547ec48b6888d",
               "Name": "VPC BPA"
             }
           },
           {
             "SequenceNumber": 2,
             "AclRule": {
               "Cidr": "0.0.0.0/0",
               "Egress": false,
               "Protocol": "all",
               "RuleAction": "allow",
               "RuleNumber": 100
             },
             "Component": {
               "Id": "acl-06194fc3a4a03040b",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:network-acl/acl-06194fc3a4a03040b"
             }
           },
           {
             "SequenceNumber": 3,
             "Component": {
               "Id": "sg-093dde06415d03924",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:security-group/sg-093dde06415d03924",
               "Name": "VPC BPA Instances Security Group"
             },
             "SecurityGroupRule": {
               "Cidr": "0.0.0.0/0",
               "Direction": "ingress",
               "PortRange": {
                 "From": 22,
                 "To": 22
               },
               "Protocol": "tcp"
             }
           },
           {
             "SequenceNumber": 4,
             "AttachedTo": {
               "Id": "i-058db34f9a0997895",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:instance/i-058db34f9a0997895",
               "Name": "VPC BPA Instance A"
             },
             "Component": {
               "Id": "eni-0fa23f2766f03b286",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:network-interface/eni-0fa23f2766f03b286"
             },
             "InboundHeader": {
               "DestinationAddresses": [
                 "10.0.1.85/32"
               ],
               "DestinationPortRanges": [
                 {
                   "From": 22,
                   "To": 22
                 }
               ],
               "Protocol": "6",
               "SourceAddresses": [
                 "0.0.0.0/5",
                 "100.0.0.0/10",
                 "96.0.0.0/6"
               ],
               "SourcePortRanges": [
                 {
                   "From": 0,
                   "To": 65535
                 }
               ]
             },
             "Subnet": {
               "Id": "subnet-035d235a762eeed04",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:subnet/subnet-035d235a762eeed04",
               "Name": "VPC BPA Public Subnet A"
             },
             "Vpc": {
               "Id": "vpc-0762547ec48b6888d",
               "Arn": "arn:aws:ec2:us-east-2:470889052923:vpc/vpc-0762547ec48b6888d",
               "Name": "VPC BPA"
             }
           }
         ]
       }
     ],
     "AnalysisStatus": "succeeded",
     "NetworkInsightsAccessScopeAnalysisId": "nisa-0aa383a1938f94cd1",
     "NextToken": "eyJOZXh0VG9rZW4iOiBudWxsLCAiYm90b190cnVuY2F0ZV9hbW91bnQiOiAxfQ=="
   }
   ```

   Kết quả cho thấy traffic tới và từ các internet gateway trong mọi VPC của tài khoản. Kết quả được tổ chức thành các "finding". "FindingId": "AnalysisFinding-1" cho biết đây là finding đầu tiên trong phân tích. Lưu ý rằng có nhiều finding, và mỗi finding cho biết một luồng traffic sẽ bị ảnh hưởng khi bật VPC BPA. Finding đầu tiên cho thấy traffic bắt đầu ở một internet gateway ("SequenceNumber": 1), đi qua một NACL ("SequenceNumber": 2) tới một security group ("SequenceNumber": 3) và kết thúc ở một instance ("SequenceNumber": 4).
1. Phân tích các finding để hiểu ảnh hưởng của VPC BPA lên các tài nguyên trong VPC.

Việc phân tích ảnh hưởng đã hoàn thành.

---

<a id="vpc-bpa-scenario-1-connect-scen1"></a>

## 3. Scenario 1 - Kết nối tới instance khi chưa bật VPC BPA

**📘 Theo docs AWS**

Trong phần này, các EC2 instance trong public subnet A và B truy cập được từ internet qua internet gateway, gateway này cho phép cả inbound và outbound traffic. Instance C và D trong private subnet có thể khởi tạo outbound traffic qua NAT gateway hoặc egress-only internet gateway, nhưng không truy cập trực tiếp được từ internet. Thiết lập này cung cấp truy cập internet cho một số tài nguyên trong khi bảo vệ các tài nguyên khác. Mục đích của thiết lập này là đặt một mốc so sánh và đảm bảo rằng, trước khi bật VPC BPA, mọi instance đều truy cập được; bạn sẽ kết nối tới mọi instance và ping một địa chỉ public IP.

Sơ đồ VPC chưa bật VPC BPA:

![Sơ đồ cho thấy một VPC chưa bật VPC BPA.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-bpa-1.png)

<a id="vpc-bpa-scenario-1-connect-scen1-sub"></a>

### 1.1 Kết nối tới instance

Hoàn thành phần này để kết nối tới các instance khi VPC BPA đang tắt, nhằm đảm bảo bạn kết nối được mà không gặp sự cố. Mọi instance được tạo bằng CloudFormation cho ví dụ này có tên dạng "VPC BPA Instance A".

**AWS Management Console**

1. Mở Amazon EC2 console tại [https://console.aws.amazon.com/ec2/](https://console.aws.amazon.com/ec2/).
1. Mở phần chi tiết của Instance A.
1. Kết nối tới instance A bằng tùy chọn **EC2 Instance Connect** > **Connect using EC2 Instance Connect Endpoint**.
1. Chọn **Connect**. Khi kết nối thành công tới instance, ping www.amazon.com để xác minh bạn gửi được outbound request ra internet.
1. Dùng cùng cách đã dùng để kết nối tới instance A để kết nối tới các instance B, C và D. Từ mỗi instance, ping www.amazon.com để xác minh bạn gửi được outbound request ra internet.

**AWS CLI**

1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 18.225.8.244
   ```

   Output:

   ```
   Pinging 18.225.8.244 with 32 bytes of data:

   Reply from 18.225.8.244: bytes=32 time=51ms TTL=110
   Reply from 18.225.8.244: bytes=32 time=61ms TTL=110
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available. Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #_   ~_  ####_        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~._.   _/
   / /
   /m/'
   Last login: Fri Sep 27 18:27:57 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING www-amazon-com.customer.fastly.net (18.65.233.187) 56(84) bytes of data.
   64 bytes from 18.65.233.187 (18.65.233.187): icmp_seq=15 ttl=58 time=2.06 ms
   64 bytes from 18.65.233.187 (18.65.233.187): icmp_seq=16 ttl=58 time=2.26 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Ping Instance B bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 3.18.106.198
   ```

   Output:

   ```
   Pinging 3.18.106.198 with 32 bytes of data:
   Reply from 3.18.106.198: bytes=32 time=83ms TTL=110
   Reply from 3.18.106.198: bytes=32 time=54ms TTL=110
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id  i-08552a0774b5c8f72 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.
   Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   / /
   /m/'
   Last login: Fri Sep 27 18:12:27 2024 from 3.16.146.5
   [ec2-user@ip-10-0-2-98 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=1 ttl=249 time=1.55 ms
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=2 ttl=249 time=1.67 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Kết nối tới Instance C. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-04eca55f2a482b2c4 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.
   Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   / /
   /m/'
   Last login: Thu Sep 19 20:31:26 2024 from 10.0.2.86
   [ec2-user@ip-10-0-3-180 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=1 ttl=248 time=1.75 ms
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=2 ttl=248 time=1.97 ms
   64 bytes from server-3-160-24-26.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=3 ttl=248 time=1.08 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Kết nối tới Instance D. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-05f9e6a9cfac1dba0 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   The authenticity of host '10.0.3.59 can't be established.
   ECDSA key fingerprint is SHA256:c4naBCqbC61/cExDyccEproNU+1HHSpMSzl2J6cOtIZA8g.
   Are you sure you want to continue connecting (yes/no/[fingerprint])? yes
   Warning: Permanently added '10.0.3.59' (ECDSA) to the list of known hosts.
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   _/ _/
   _/m/'
   [ec2-user@ip-10-0-3-59 ~]$ ping www.amazon.com
   PING www.amazon.com(2600:9000:25f3:ee00:7:49a5:5fd4:b121 (2600:9000:25f3:ee00:7:49a5:5fd4:b121)) 56 data bytes
   64 bytes from 2600:9000:25f3:ee00:7:49a5:5fd4:b121 (2600:9000:25f3:ee00:7:49a5:5fd4:b121): icmp_seq=1 ttl=58 time=1.19 ms
   64 bytes from 2600:9000:25f3:ee00:7:49a5:5fd4:b121 (2600:9000:25f3:ee00:7:49a5:5fd4:b121): icmp_seq=2 ttl=58 time=1.38 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.

---

<a id="vpc-bpa-scenario-1-connect-scen2"></a>

## 4. Scenario 2 - Bật VPC BPA ở mode Bidirectional

**📘 Theo docs AWS**

Trong phần này, bạn bật VPC BPA và chặn traffic tới và từ các internet gateway trong tài khoản.

Sơ đồ cho thấy VPC BPA được bật ở mode Bidirectional:

![Sơ đồ cho thấy VPC có VPC BPA được bật ở mode bidirectional.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-bpa-2.png)

<a id="vpc-bpa-scenario-1-connect-scen2-sub1"></a>

### 2.1 Bật mode bidirectional của VPC BPA

Hoàn thành phần này để bật VPC BPA. Mode bidirectional của VPC BPA chặn mọi traffic tới và từ các internet gateway và egress-only internet gateway trong Region này (trừ các VPC và subnet được loại trừ).

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Chọn **Edit public access settings**.
1. Chọn **Turn on block public access** và **Bidirectional**, rồi chọn **Save changes**.
1. Chờ **Status** đổi thành **On**. Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.

VPC BPA giờ đã bật.

**AWS CLI**

1. Dùng lệnh modify-vpc-block-public-access-options để bật VPC BPA:

   ```
   aws ec2 --region us-east-2 modify-vpc-block-public-access-options --internet-gateway-block-mode block-bidirectional
   ```

   Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.
1. Xem trạng thái của VPC BPA:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-options
   ```

<a id="vpc-bpa-scenario-1-connect-scen2-sub2"></a>

### 2.2 Kết nối tới instance

Hoàn thành phần này để kết nối tới các instance.

**AWS Management Console**

1. Ping địa chỉ public IPv4 của Instance A và Instance B như đã làm ở Scenario 1. Lưu ý rằng traffic bị chặn.
1. Kết nối tới instance A bằng tùy chọn **EC2 Instance Connect** > **Connect using EC2 Instance Connect Endpoint** như đã làm ở Scenario 1. Đảm bảo bạn dùng tùy chọn endpoint.
1. Chọn **Connect**. Khi kết nối thành công tới instance, ping www.amazon.com. Lưu ý rằng mọi outbound traffic bị chặn.
1. Dùng cùng cách đã dùng để kết nối tới instance A để kết nối tới các instance B, C và D, thử các outbound request ra internet. Lưu ý rằng mọi outbound traffic bị chặn.

**AWS CLI**

1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 18.225.8.244
   ```

   Output:

   ```
   Pinging 18.225.8.244 with 32 bytes of data:

   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   The authenticity of host '10.0.1.85' can't be established.
   ECDSA key fingerprint is SHA256:3zo/gSss+HAZ+7eTyWlOB/Ke04IM+hadjsoLJeRTWBk.
   Are you sure you want to continue connecting (yes/no/[fingerprint])? yes
   Warning: Permanently added '10.0.1.85' (ECDSA) to the list of known hosts.
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #_   ~_  ####_        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~._.   _/
   / /
   /m/'
   Last login: Fri Sep 27 14:16:53 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Ping Instance B bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 3.18.106.198
   ```

   Output:

   ```
   Pinging 3.18.106.198 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id  i-08552a0774b5c8f72 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   The authenticity of host '10.0.2.98' can't be established.
   ECDSA key fingerprint is SHA256:0IjXKKyVlDthcCfI0IPIJMUiItAOLYKRNLGTYURnFXo.
   Are you sure you want to continue connecting (yes/no/[fingerprint])? yes
   Warning: Permanently added '10.0.2.98' (ECDSA) to the list of known hosts.
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   / /
   /m/'
   Last login: Fri Sep 27 14:18:16 2024 from 3.16.146.5
   [ec2-user@ip-10-0-2-98 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance C. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-04eca55f2a482b2c4 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   / /
   /m/'
   Last login: Tue Sep 24 15:17:56 2024 from 10.0.2.86
   [ec2-user@ip-10-0-3-180 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance D. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-05f9e6a9cfac1dba0 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   _/ _/
   _/m/'
   Last login: Fri Sep 27 16:42:01 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-59 ~]$ ping www.amazon.com
   PING www.amazon.com(2600:9000:25f3:8200:7:49a5:5fd4:b121 (2600:9000:25f3:8200:7:49a5:5fd4:b121)) 56 data bytes
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.

<a id="vpc-bpa-scenario-1-connect-scen2-sub3"></a>

### 2.3 Tùy chọn: Xác minh kết nối bị chặn bằng Reachability Analyzer

[VPC Reachability Analyzer](https://docs.aws.amazon.com/vpc/latest/reachability/what-is-reachability-analyzer.html) có thể được dùng để hiểu các network path nhất định có tới được hay không với cấu hình mạng của bạn, gồm cả thiết lập VPC BPA. Trong ví dụ này, bạn phân tích cùng network path đã thử trước đó để xác nhận VPC BPA là lý do kết nối thất bại.

**AWS Management Console**

1. Vào Network Insights console tại [https://console.aws.amazon.com/networkinsights/home#ReachabilityAnalyzer](https://console.aws.amazon.com/networkinsights/home#ReachabilityAnalyzer).
1. Chọn **Create and analyze path**.
1. Với **Source Type**, chọn **Internet Gateways** rồi chọn internet gateway có tag **VPC BPA Internet Gateway** trong dropdown **Source**.
1. Với **Destination Type**, chọn **Instances** rồi chọn instance có tag **VPC BPA Instance A** trong dropdown **Destination**.
1. Chọn **Create and analyze path**.
1. Chờ phân tích hoàn thành. Có thể mất vài phút.
1. Khi hoàn thành, bạn sẽ thấy **Reachability Status** là **Not reachable**, và **Path details** cho thấy `VPC_BLOCK_PUBLIC_ACCESS_ENABLED` là nguyên nhân.

**AWS CLI**

1. Tạo network path bằng ID của internet gateway có tag VPC BPA Internet Gateway và ID của instance có tag VPC BPA Instance A:

   ```
   aws ec2 --region us-east-2 create-network-insights-path --source igw-id --destination instance-id --protocol TCP
   ```

1. Bắt đầu phân tích network path:

   ```
   aws ec2 --region us-east-2 start-network-insights-analysis --network-insights-path-id nip-id
   ```

1. Lấy kết quả phân tích:

   ```
   aws ec2 --region us-east-2 describe-network-insights-analyses --network-insights-analysis-ids nia-id
   ```

1. Xác minh `VPC_BLOCK_PUBLIC_ACCESS_ENABLED` là `ExplanationCode` của việc không kết nối được.

Lưu ý rằng bạn cũng có thể [giám sát ảnh hưởng của VPC BPA bằng flow log](09-09-02-security-vpc-bpa-assess-impact-main.md#security-vpc-bpa-fl).

---

<a id="vpc-bpa-scenario-3"></a>

## 5. Scenario 3 - Đổi VPC BPA sang mode Ingress-only

**📘 Theo docs AWS**

Trong phần này, bạn đổi chiều traffic của VPC BPA và chỉ cho phép traffic dùng NAT gateway hoặc egress-only internet gateway. EC2 instance A và B trong các public subnet sẽ không truy cập được từ internet vì BPA chặn inbound traffic qua Internet Gateway. Instance C và D trong private subnet vẫn khởi tạo được outbound traffic qua NAT gateway và egress-only internet gateway, do đó vẫn ra được internet.

Sơ đồ VPC BPA được bật ở mode Ingress-only:

![Sơ đồ cho thấy VPC có VPC BPA được bật ở mode ingress-only.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-bpa-3.png)

<a id="vpc-bpa-scenario-1-connect-scen3-sub1"></a>

### 3.1 Đổi mode sang ingress-only

Hoàn thành phần này để đổi mode.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Ở tab **Block public access**, chọn **Edit public access settings**.
1. Sửa các thiết lập truy cập public trong VPC console và đổi chiều thành **Ingress-only**.
1. Lưu các thay đổi và chờ trạng thái được cập nhật. Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.

**AWS CLI**

1. Sửa mode VPC BPA:

   ```
   aws ec2 --region us-east-2 modify-vpc-block-public-access-options --internet-gateway-block-mode block-ingress
   ```

   Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.
1. Xem trạng thái của VPC BPA:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-options
   ```

<a id="vpc-bpa-scenario-1-connect-scen3-sub2"></a>

### 3.2 Kết nối tới instance

Hoàn thành phần này để kết nối tới các instance.

**AWS Management Console**

1. Ping địa chỉ public IPv4 của Instance A và Instance B như đã làm ở Scenario 1. Lưu ý rằng traffic bị chặn.
1. Kết nối tới Instance A và B bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com từ chúng. Lưu ý rằng bạn không ping được một trang public trên internet từ Instance A hoặc B và traffic bị chặn.
1. Kết nối tới Instance C và D bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com từ chúng. Lưu ý rằng bạn ping được một trang public trên internet từ Instance C hoặc D và traffic được cho phép.

**AWS CLI**

1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 18.225.8.244
   ```

   Output:

   ```
   Pinging 18.225.8.244 with 32 bytes of data:

   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   The authenticity of host '10.0.1.85' can't be established.
   ECDSA key fingerprint is SHA256:3zo/gSss+HAZ+7eTyWlOB/Ke04IM+hadjsoLJeRTWBk.
   Are you sure you want to continue connecting (yes/no/[fingerprint])? yes
   Warning: Permanently added '10.0.1.85' (ECDSA) to the list of known hosts.
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #_   ~_  ####_        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~._.   _/
   / /
   /m/'
   Last login: Fri Sep 27 14:16:53 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Ping Instance B bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 3.18.106.198
   ```

   Output:

   ```
   Pinging 3.18.106.198 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-08552a0774b5c8f72 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   The authenticity of host '10.0.2.98 ' can't be established.
   ECDSA key fingerprint is SHA256:0IjXKKyVlDthcCfI0IPIJMUiItAOLYKRNLGTYURnFXo.
   Are you sure you want to continue connecting (yes/no/[fingerprint])? yes
   Warning: Permanently added '10.0.2.98' (ECDSA) to the list of known hosts.
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   _/ /
   /m/'
   Last login: Fri Sep 27 14:18:16 2024 from 3.16.146.5
   [ec2-user@ip-10-0-2-98 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance C. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-04eca55f2a482b2c4 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Tue Sep 24 15:28:09 2024 from 10.0.2.86
   [ec2-user@ip-10-0-3-180 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=1 ttl=248 time=1.84 ms
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=2 ttl=248 time=1.40 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Kết nối tới Instance D. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-05f9e6a9cfac1dba0 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 16:48:38 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-59 ~]$ ping www.amazon.com
   PING www.amazon.com(2600:9000:25f3:5800:7:49a5:5fd4:b121 (2600:9000:25f3:5800:7:49a5:5fd4:b121)) 56 data bytes
   64 bytes from 2600:9000:25f3:5800:7:49a5:5fd4:b121 (2600:9000:25f3:5800:7:49a5:5fd4:b121): icmp_seq=14 ttl=58 time=1.47 ms
   64 bytes from 2600:9000:25f3:5800:7:49a5:5fd4:b121 (2600:9000:25f3:5800:7:49a5:5fd4:b121): icmp_seq=16 ttl=58 time=1.59 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.

---

<a id="vpc-bpa-scenario-4"></a>

## 6. Scenario 4 - Tạo exclusion

**📘 Theo docs AWS**

Trong phần này, bạn tạo một exclusion. Khi đó VPC BPA chỉ chặn traffic trên các subnet *không có* exclusion. VPC BPA exclusion là một mode có thể áp dụng cho một VPC hoặc subnet, miễn cho nó khỏi mode VPC BPA của tài khoản, và cho phép truy cập bidirectional hoặc egress-only. Bạn có thể tạo VPC BPA exclusion cho VPC và subnet kể cả khi VPC BPA chưa được bật trên tài khoản, để đảm bảo traffic của các exclusion không bị gián đoạn khi VPC BPA được bật.

Trong ví dụ này, bạn tạo exclusion cho Subnet A để thấy traffic tới các exclusion chịu ảnh hưởng của VPC BPA thế nào.

Sơ đồ VPC BPA được bật ở mode Ingress-only và exclusion của Subnet A được bật ở mode Bidirectional:

![Sơ đồ cho thấy VPC có VPC BPA ở mode ingress-only với một exclusion.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-bpa-4.png)

<a id="vpc-bpa-scenario-1-connect-scen4-sub1"></a>

### 4.1 Tạo exclusion cho Subnet A

Hoàn thành phần này để tạo exclusion. VPC BPA exclusion là một mode có thể áp dụng cho một VPC hoặc subnet, miễn cho nó khỏi mode VPC BPA của tài khoản, và cho phép truy cập bidirectional hoặc egress-only. Bạn có thể tạo VPC BPA exclusion cho VPC và subnet kể cả khi VPC BPA chưa được bật trên tài khoản, để đảm bảo traffic của các exclusion không bị gián đoạn khi VPC BPA được bật.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Ở tab **Block public access**, trong **Exclusions**, chọn **Create exclusions**.
1. Chọn **VPC BPA Public Subnet A**, đảm bảo chiều cho phép **Bidirectional** được chọn, rồi chọn **Create exclusions**.
1. Chờ **Exclusion status** đổi thành **Active**. Bạn có thể phải làm mới bảng exclusion để thấy thay đổi.

Exclusion đã được tạo.

**AWS CLI**

1. Sửa chiều cho phép của exclusion:

   ```
   aws ec2 --region us-east-2 create-vpc-block-public-access-exclusion --subnet-id subnet-id --internet-gateway-exclusion-mode allow-bidirectional
   ```

1. Có thể mất thời gian để trạng thái exclusion được cập nhật. Để xem trạng thái của exclusion:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-exclusions --exclusion-ids exclusion-id
   ```

<a id="vpc-bpa-scenario-1-connect-scen4-sub2"></a>

### 4.2 Kết nối tới instance

Hoàn thành phần này để kết nối tới các instance.

**AWS Management Console**

1. Ping địa chỉ public IPv4 của Instance A. Lưu ý rằng traffic được cho phép.
1. Ping địa chỉ public IPv4 của Instance B. Lưu ý rằng traffic bị chặn.
1. Kết nối tới Instance A bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com. Lưu ý rằng bạn ping được một trang public trên internet từ Instance A. Traffic được cho phép.
1. Kết nối tới Instance B bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com từ đó. Lưu ý rằng bạn không ping được một trang public trên internet từ Instance B. Traffic bị chặn.
1. Kết nối tới Instance C và D bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com từ chúng. Lưu ý rằng bạn ping được một trang public trên internet từ Instance C hoặc D. Traffic được cho phép.

**AWS CLI**

1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 18.225.8.244
   ```

   Output:

   ```
   Pinging 18.225.8.244 with 32 bytes of data:

   Reply from 18.225.8.244: bytes=32 time=51ms TTL=110
   Reply from 18.225.8.244: bytes=32 time=61ms TTL=110
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #_   ~_  ####_        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~._.   _/
   / /
   /m/'
   Last login: Fri Sep 27 17:58:12 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=1 ttl=249 time=1.03 ms
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=2 ttl=249 time=1.72 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Ping Instance B bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 3.18.106.198
   ```

   Output:

   ```
   Pinging 3.18.106.198 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-08552a0774b5c8f72 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   _/ /
   /m/'
   Last login: Fri Sep 27 18:12:03 2024 from 3.16.146.5
   [ec2-user@ip-10-0-2-98 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance C. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-04eca55f2a482b2c4 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
   ,     #   ~_  ####        Amazon Linux 2023
   ~~  _#####\  ~~     ###|
   ~~       #/ ___   https://aws.amazon.com/linux/amazon-linux-2023
   ~~       V~' '->
   ~~~         /
   ~~..   _/
   _/ /
   /m/'
   Last login: Tue Sep 24 15:28:09 2024 from 10.0.2.86
   [ec2-user@ip-10-0-3-180 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=1 ttl=248 time=1.84 ms
   64 bytes from server-3-160-24-126.cmh68.r.cloudfront.net (18.65.233.187): icmp_seq=2 ttl=248 time=1.40 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Kết nối tới Instance D. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-05f9e6a9cfac1dba0 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:00:52 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-59 ~]$ ping www.amazon.com
   PING www.amazon.com(g2600-141f-4000-059a-0000-0000-0000-3bd4.deploy.static.akamaitechnologies.com (2600:141f:4000:59a::3bd4)) 56 data bytes
   64 bytes from g2600-141f-4000-059a-0000-0000-0000-3bd4.deploy.static.akamaitechnologies.com (2600:141f:4000:59a::3bd4): icmp_seq=1 ttl=48 time=15.9 ms
   64 bytes from g2600-141f-4000-059a-0000-0000-0000-3bd4.deploy.static.akamaitechnologies.com (2600:141f:4000:59a::3bd4): icmp_seq=2 ttl=48 time=15.8 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.

<a id="vpc-bpa-scenario-1-connect-scen4-sub3"></a>

### 4.3 Tùy chọn: Xác minh kết nối bằng Reachability Analyzer

Dùng cùng network path đã tạo trong Reachability Analyzer ở Scenario 2, giờ bạn có thể chạy một phân tích mới và xác nhận path tới được sau khi đã tạo exclusion cho Public Subnet A.

Để biết các Region có Reachability Analyzer, xem [Considerations](https://docs.aws.amazon.com/vpc/latest/reachability/how-reachability-analyzer-works.html#considerations) trong *Reachability Analyzer Guide*.

**AWS Management Console**

1. Từ Network Path bạn đã tạo trước đó trong Network Insights console, chọn **Re-run analysis**.
1. Chờ phân tích hoàn thành. Có thể mất vài phút.
1. Xác nhận path giờ là **Reachable**.

**AWS CLI**

1. Dùng network path ID đã tạo trước đó để bắt đầu một phân tích mới:

   ```
   aws ec2 --region us-east-2 start-network-insights-analysis --network-insights-path-id nip-id
   ```

1. Lấy kết quả phân tích:

   ```
   aws ec2 --region us-east-2 describe-network-insights-analyses --network-insights-analysis-ids nia-id
   ```

1. Xác nhận explanation code `VPC_BLOCK_PUBLIC_ACCESS_ENABLED` không còn xuất hiện.

---

<a id="vpc-bpa-scenario-5"></a>

## 7. Scenario 5 - Sửa mode của exclusion

**📘 Theo docs AWS**

Trong phần này, bạn đổi chiều traffic được cho phép trên exclusion để thấy nó ảnh hưởng tới VPC BPA thế nào.

> **Lưu ý**
>
> Trong scenario này, bạn đổi mode của exclusion sang Egress-only. Lưu ý rằng khi làm vậy, exclusion Egress-only trên Subnet A không cho phép outbound traffic. Điều này ngược với trực giác, vì bạn sẽ kỳ vọng nó cho phép outbound traffic. Tuy nhiên, vì BPA ở cấp tài khoản là Ingress-only, các exclusion Egress-only bị bỏ qua, và việc Subnet A định tuyến tới internet gateway bị VPC BPA hạn chế, nên outbound traffic bị chặn. Để cho phép outbound traffic trên Subnet A, bạn phải chuyển VPC BPA sang mode Bidirectional.

Sơ đồ VPC BPA được bật ở mode Ingress-only và exclusion của Subnet A được bật ở mode egress-only:

![Sơ đồ cho thấy VPC có VPC BPA ở mode ingress-only, cho phép outbound traffic qua NAT gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-bpa-5.png)

<a id="vpc-bpa-scenario-1-connect-scen5-sub1"></a>

### 5.1 Đổi chiều cho phép của exclusion sang egress-only

Hoàn thành phần này để đổi chiều cho phép của exclusion.

**AWS Management Console**

1. Sửa exclusion bạn đã tạo ở Scenario 4 và đổi chiều cho phép thành **Egress-only**.
1. Chọn **Save changes**.
1. Chờ trạng thái **Exclusion** đổi thành **Active**. Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật. Bạn có thể phải làm mới bảng exclusion để thấy thay đổi.

**AWS CLI**

1. Sửa chiều cho phép của exclusion:

   ```
   aws ec2 --region us-east-2 modify-vpc-block-public-access-exclusion --exclusion-id exclusion-id --internet-gateway-exclusion-mode allow-egress
   ```

   Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.
1. Có thể mất thời gian để trạng thái exclusion được cập nhật. Để xem trạng thái của exclusion:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-exclusion
   ```

<a id="vpc-bpa-scenario-1-connect-scen5-sub2"></a>

### 5.2 Kết nối tới instance

Hoàn thành phần này để kết nối tới các instance.

**AWS Management Console**

1. Ping địa chỉ public IPv4 của Instance A và B. Lưu ý rằng traffic bị chặn.
1. Kết nối tới Instance A và B bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com. Lưu ý rằng bạn không ping được một trang public trên internet từ Instance A hoặc B. Traffic bị chặn.
1. Kết nối tới Instance C và D bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com từ chúng. Lưu ý rằng bạn ping được một trang public trên internet từ Instance C hoặc D. Traffic được cho phép.

**AWS CLI**

1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 18.225.8.244
   ```

   Output:

   ```
   Pinging 18.225.8.244 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:09:55 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Ping Instance B bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 3.18.106.198
   ```

   Output:

   ```
   Pinging 3.18.106.198 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:09:55 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance C. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-04eca55f2a482b2c4 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:00:31 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-180 ~]$ ping www.amazon.com
   PING www.amazon.com(2600:9000:25f3:a600:7:49a5:5fd4:b121 (2600:9000:25f3:a600:7:49a5:5fd4:b121)) 56 data bytes
   64 bytes from 2600:9000:25f3:a600:7:49a5:5fd4:b121 (2600:9000:25f3:a600:7:49a5:5fd4:b121): icmp_seq=1 ttl=58 time=1.51 ms
   64 bytes from 2600:9000:25f3:a600:7:49a5:5fd4:b121 (2600:9000:25f3:a600:7:49a5:5fd4:b121): icmp_seq=2 ttl=58 time=1.49 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.
1. Kết nối tới Instance D. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-05f9e6a9cfac1dba0 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:13:55 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-59 ~]$ ping www.amazon.com
   PING www.amazon.com(2606:2cc0::374 (2606:2cc0::374)) 56 data bytes
   64 bytes from 2606:2cc0::374 (2606:2cc0::374): icmp_seq=1 ttl=58 time=1.21 ms
   64 bytes from 2606:2cc0::374 (2606:2cc0::374): icmp_seq=2 ttl=58 time=1.51 ms
   ```

   Lưu ý rằng ping thành công và traffic không bị chặn.

**💡 Giải thích thêm**

- Ở nhóm lệnh AWS CLI, bước kết nối sau khi ping Instance B lại dùng instance ID `i-058db34f9a0997895`, tức ID của Instance A trong các scenario trước. Instance B là `i-08552a0774b5c8f72`. Nhiều khả năng trang gốc chép nhầm; khi tự làm, hãy dùng ID của Instance B.

---

<a id="vpc-bpa-scenario-6"></a>

## 8. Scenario 6 - Sửa mode của VPC BPA

**📘 Theo docs AWS**

Trong phần này, bạn đổi chiều chặn của VPC BPA để thấy nó ảnh hưởng tới traffic thế nào. Trong scenario này, VPC BPA được bật ở mode bidirectional chặn mọi traffic giống như ở Scenario 1. Trừ khi một exclusion có quyền truy cập NAT gateway hoặc egress-only internet gateway, traffic bị chặn.

Sơ đồ VPC BPA được bật ở mode Bidirectional và exclusion của Subnet A được bật ở mode egress-only:

![Sơ đồ cho thấy VPC có VPC BPA ở mode ingress-only, cho phép outbound traffic qua NAT gateway.](https://docs.aws.amazon.com/vpc/latest/userguide/images/vpc-bpa-6.png)

<a id="vpc-bpa-scenario-1-connect-scen6-sub1"></a>

### 6.1 Đổi VPC BPA sang mode bidirectional

Hoàn thành phần này để đổi mode VPC BPA.

**AWS Management Console**

1. Mở Amazon VPC console tại [https://console.aws.amazon.com/vpc/](https://console.aws.amazon.com/vpc/).
1. Trong navigation pane bên trái, chọn **Settings**.
1. Chọn **Edit public access settings**.
1. Đổi chiều chặn thành **Bidirectional** rồi chọn **Save changes**.
1. Chờ **Status** đổi thành **On**. Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.

**AWS CLI**

1. Sửa chiều chặn của VPC BPA:

   ```
   aws ec2 --region us-east-2 modify-vpc-block-public-access-options --internet-gateway-block-mode block-bidirectional
   ```

   Có thể mất vài phút để thiết lập VPC BPA có hiệu lực và trạng thái được cập nhật.
1. Xem trạng thái của VPC BPA:

   ```
   aws ec2 --region us-east-2 describe-vpc-block-public-access-options
   ```

<a id="vpc-bpa-scenario-1-connect-scen6-sub2"></a>

### 6.2 Kết nối tới instance

Hoàn thành phần này để kết nối tới các instance.

**AWS Management Console**

1. Ping địa chỉ public IPv4 của Instance A và B. Lưu ý rằng traffic bị chặn.
1. Kết nối tới Instance A và B bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com. Lưu ý rằng bạn không ping được một trang public trên internet từ Instance A hoặc B. Traffic bị chặn.
1. Kết nối tới Instance C và D bằng EC2 instance connect như đã làm ở Scenario 1 và ping www.amazon.com từ chúng. Lưu ý rằng bạn không ping được một trang public trên internet từ Instance C hoặc D. Traffic bị chặn.

**AWS CLI**

1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 18.225.8.244
   ```

   Output:

   ```
   Pinging 18.225.8.244 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:17:44 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Ping Instance A bằng địa chỉ public IPv4 để kiểm tra inbound traffic:

   ```
   ping 3.18.106.198
   ```

   Output:

   ```
   Pinging 3.18.106.198 with 32 bytes of data:
   Request timed out.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Dùng địa chỉ private IPv4 để kết nối và kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-058db34f9a0997895 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:09:55 2024 from 3.16.146.5
   [ec2-user@ip-10-0-1-85 ~]$ ping www.amazon.com
   PING d3ag4hukkh62yn.cloudfront.net (18.65.233.187) 56(84) bytes of data.
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance C. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-04eca55f2a482b2c4 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:19:45 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-180 ~]$ ping www.amazon.com
   PING www.amazon.com(2600:9000:25f3:6200:7:49a5:5fd4:b121 (2600:9000:25f3:6200:7:49a5:5fd4:b121)) 56 data bytes
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.
1. Kết nối tới Instance D. Vì không có địa chỉ public IP để ping, dùng EC2 Instance Connect để kết nối rồi ping một public IP từ instance để kiểm tra outbound traffic:

   ```
   aws ec2-instance-connect ssh --instance-id i-05f9e6a9cfac1dba0 --region us-east-2 --connection-type eice
   ```

   Output:

   ```
   A newer release of "Amazon Linux" is available.  Version 2023.5.20240916:
   Run "/usr/bin/dnf check-release-update" for full release and version update info
      ,     #_   ~\_  ####_        Amazon Linux 2023
     ~~  \_#####\  ~~     \###|
     ~~       \#/ ___   https://aws.amazon.com/linux/amazon-linux-2023
      ~~       V~' '->
       ~~~         /
         ~~._.   _/
            _/ _/
          _/m/'
   Last login: Fri Sep 27 18:20:58 2024 from 3.16.146.5
   [ec2-user@ip-10-0-3-59 ~]$ ping www.amazon.com
   PING www.amazon.com(2600:9000:25f3:b400:7:49a5:5fd4:b121 (2600:9000:25f3:b400:7:49a5:5fd4:b121)) 56 data bytes
   ```

   Lưu ý rằng ping thất bại và traffic bị chặn.

**💡 Giải thích thêm**

Vài chỗ trong trang gốc có vẻ viết nhầm:

- "Chặn mọi traffic giống như ở Scenario 1": Scenario 1 là lúc **chưa bật** VPC BPA. Scenario bật mode Bidirectional và chặn mọi traffic là **Scenario 2**.
- Bước CLI thứ ba ghi "Ping Instance A" nhưng IP `3.18.106.198` là của **Instance B**. Bước kết nối ngay sau đó cũng dùng ID của Instance A.
- Mô tả của ảnh ghi "mode ingress-only", trong khi scenario này dùng mode **Bidirectional**.
- Scenario 5 nói phải chuyển VPC BPA sang Bidirectional thì exclusion Egress-only của Subnet A mới cho outbound traffic đi ra. Scenario này đã chuyển, nhưng kết quả vẫn ghi Instance A bị chặn. Hai chỗ này không khớp nhau và trang gốc không giải thích rõ, nên hãy tự kiểm chứng nếu bạn cần dựa vào hành vi này.

Tóm tắt kết quả **outbound** (ping từ instance ra internet) mà trang này ghi nhận:

| Scenario | Mode VPC BPA | Exclusion trên Subnet A | A | B | C, D |
| --- | --- | --- | --- | --- | --- |
| 1 | Tắt | Không | Được | Được | Được |
| 2 | Bidirectional | Không | Chặn | Chặn | Chặn |
| 3 | Ingress-only | Không | Chặn | Chặn | Được |
| 4 | Ingress-only | Bidirectional | Được | Chặn | Được |
| 5 | Ingress-only | Egress-only | Chặn | Chặn | Được |
| 6 | Bidirectional | Egress-only | Chặn | Chặn | Chặn |

---

<a id="vpc-bpa-scenario-cleanup"></a>

## 9. Cleanup

**📘 Theo docs AWS**

Trong phần này, bạn xóa mọi tài nguyên đã tạo cho ví dụ nâng cao này. Việc dọn dẹp tài nguyên là quan trọng để tránh phát sinh thêm chi phí cho các tài nguyên đã tạo trong tài khoản.

<a id="vpc-bpa-scenario-1-connect-cleanup-sub1"></a>

### 9.1. Xóa các tài nguyên CloudFormation

Hoàn thành phần này để xóa các tài nguyên bạn đã tạo bằng CloudFormation template.

**AWS Management Console**

1. Mở CloudFormation console tại [https://console.aws.amazon.com/cloudformation/](https://console.aws.amazon.com/cloudformation/).
1. Chọn stack VPC BPA.
1. Chọn **Delete**.
1. Khi bắt đầu xóa stack, xem tab **Events** để theo dõi tiến độ và đảm bảo stack được xóa. Bạn có thể phải [force delete stack](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/cfn-console-delete-stack.html) để nó bị xóa hoàn toàn.

**AWS CLI**

1. Xóa CloudFormation stack. Bạn có thể phải [force delete stack](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/cfn-console-delete-stack.html) để nó bị xóa hoàn toàn.

   ```
   aws cloudformation delete-stack --stack-name VPC-BPA-stack --region us-east-2
   ```

1. Xem tiến độ và đảm bảo stack được xóa.

   ```
   aws cloudformation describe-stack-events --stack-name VPC-BPA-stack --region us-east-2
   ```

<a id="vpc-bpa-scenario-1-connect-cleanup-sub2"></a>

### 9.2. Theo dõi việc xóa exclusion bằng CloudTrail

Hoàn thành phần này để theo dõi việc xóa exclusion bằng AWS CloudTrail. Các mục CloudTrail xuất hiện khi bạn xóa một exclusion.

**AWS Management Console**

Bạn có thể xem các exclusion đã xóa trong CloudTrail Event history bằng cách tra **Resource type** > **AWS::EC2::VPCBlockPublicAccessExclusion** trong AWS CloudTrail console tại [https://console.aws.amazon.com/cloudtrailv2/](https://console.aws.amazon.com/cloudtrailv2/).

**AWS CLI**

Bạn có thể dùng lệnh lookup-events để xem các event liên quan tới việc xóa exclusion:

```
aws cloudtrail lookup-events --lookup-attributes AttributeKey=ResourceType,AttributeValue=AWS::EC2::VPCBlockPublicAccessExclusion
```

Ví dụ nâng cao đã hoàn thành.
