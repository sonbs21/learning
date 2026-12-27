# AWS services that support IPv6

> Nguồn: **Amazon VPC User Guide — AWS services that support IPv6**
> <https://docs.aws.amazon.com/vpc/latest/userguide/aws-ipv6-support.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console, tên dịch vụ và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Các dịch vụ hỗ trợ IPv6](#1-các-dịch-vụ-hỗ-trợ-ipv6)
2. [Các hỗ trợ IPv6 khác](#2-các-hỗ-trợ-ipv6-khác)
3. [Tìm hiểu thêm](#3-tìm-hiểu-thêm)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Máy tính và thiết bị thông minh dùng địa chỉ IP để giao tiếp với nhau qua internet và các mạng khác. Khi internet tiếp tục phát triển, nhu cầu về địa chỉ IP cũng tăng theo. Định dạng địa chỉ IP phổ biến nhất là IPv4. Định dạng mới là IPv6, cung cấp không gian địa chỉ lớn hơn IPv4.

Hỗ trợ IPv6 của các dịch vụ AWS gồm hỗ trợ cấu hình dual stack (IPv4 và IPv6) hoặc cấu hình chỉ IPv6 (IPv6 only). Ví dụ, virtual private cloud (VPC) là một phần được cô lập về mặt logic của AWS Cloud, nơi bạn có thể khởi chạy tài nguyên AWS. Trong một VPC, bạn có thể tạo các subnet IPv4 only, dual stack hoặc IPv6 only.

Các dịch vụ AWS hỗ trợ truy cập qua public endpoint. Một số dịch vụ AWS cũng hỗ trợ truy cập qua private endpoint dựa trên AWS PrivateLink. Dịch vụ AWS có thể hỗ trợ IPv6 qua private endpoint ngay cả khi chúng không hỗ trợ IPv6 qua public endpoint. Các endpoint hỗ trợ IPv6 có thể trả lời truy vấn DNS bằng AAAA record.

---

<a id="ipv6-service-support"></a>

## 1. Các dịch vụ hỗ trợ IPv6

**📘 Theo docs AWS**

Bảng sau liệt kê các dịch vụ AWS có hỗ trợ dual stack, hỗ trợ IPv6 only, và các endpoint hỗ trợ IPv6. AWS sẽ cập nhật bảng này khi phát hành thêm hỗ trợ IPv6. Để biết chi tiết cách một dịch vụ hỗ trợ IPv6, hãy xem tài liệu của dịch vụ đó.

| Tên dịch vụ | Hỗ trợ dual stack | Hỗ trợ IPv6 only | Public endpoint hỗ trợ IPv6 | Private endpoint hỗ trợ IPv6 <sup>1</sup> |
| --- | --- | --- | --- | --- |
| AWS Amplify | Có | Không | Có |  |
| Amazon API Gateway | Có | Không | Có | Có |
| AWS App Mesh | Có | Có | Có | Không |
| AWS App Runner | Có | Không | Có | Có |
| AWS AppConfig | [Có](https://docs.aws.amazon.com/appconfig/latest/userguide/setting-up-IPv6.html) | Không | Có | Có |
| Application Auto Scaling | Không | Không | Có | Có |
| AWS Application Discovery Service | Có | Không | Có | Có |
| Application Recovery Controller (ARC) | Có | Không | Có |  |
| Amazon WorkSpaces Applications | Có | Không | Không | Không |
| AWS AppSync <sup>2</sup> | Một phần | Không | Một phần | Có |
| Amazon Athena | Có | Không | Có | [Có](https://aws.amazon.com/about-aws/whats-new/2023/05/amazon-athena-ipv6-endpoints-inbound-connections/) |
| AWS Audit Manager | Không | Không | Có | Có |
| Amazon Aurora | [Có](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/USER_VPC.WorkingWithRDSInstanceinaVPC.html#USER_VPC.IP_addressing) | Không | Có | Không |
| Amazon Aurora DSQL | Không | Không | Có | Có |
| AWS Auto Scaling | Không | Không | Có | Có |
| AWS B2B Data Interchange | Có | Không | Có | Có |
| AWS Backup | Có | Không | [Có](https://docs.aws.amazon.com/general/latest/gr/bk.html) | [Có](https://docs.aws.amazon.com/aws-backup/latest/devguide/backup-network.html#backup-privatelink) |
| AWS Batch | [Có](https://docs.aws.amazon.com/batch/latest/userguide/vpc-interface-endpoints.html) | Không | Có | Có |
| Amazon Bedrock | Không | Không | Có | Có |
| AWS Billing and Cost Management Data Exports | Có | Không | Có | Có |
| AWS Billing and Cost Management Pricing Calculator | Có | Không | Có | Có |
| AWS Billing Conductor | Có | Không | Có | Có |
| AWS Budgets | Có | Không | Có |  |
| Amazon Braket | Có | Có | Có | Có |
| AWS Certificate Manager | Có | Không | Có | Không |
| Amazon Chime SDK | Có | Không | Có |  |
| Amazon Comprehend | Có | Có | Có | Có |
| AWS Clean Rooms | Có | Có | Có | Có |
| AWS Clean Rooms ML | Có | Có | Có | Có |
| AWS Cloud9 | [Có](https://docs.aws.amazon.com/cloud9/latest/user-guide/vpc-settings.html) | Không | Có |  |
| AWS Cloud Control API | Có | Không | Có | Có |
| CloudFormation | Không | Không | Có | Có |
| Amazon CloudFront | [Có](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/cloudfront-enable-ipv6.html) | [Có](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/cloudfront-enable-ipv6.html) | [Có](https://docs.aws.amazon.com/general/latest/gr/cf_region.html) |  |
| AWS CloudHSM | Có | Không | [Có](https://docs.aws.amazon.com/cloudhsm/latest/userguide/ip-access.html) | [Có](https://docs.aws.amazon.com/cloudhsm/latest/userguide/cloudhsm-vpc-endpoint.html) |
| AWS CloudTrail | Có | Không | Có | Có |
| Amazon CloudWatch | Có | Có | Có | Có |
| Amazon CloudWatch Application Insights | Không | Không | Có | Có |
| Amazon CloudWatch Internet Monitor | Không | Không | Có | Có |
| Amazon CloudWatch Logs | Có | Có | Có | Có |
| Amazon CloudWatch Observability Access Manager | Có | Có | Có |  |
| Amazon CloudWatch Synthetics | Có | Không | [Có](https://aws.amazon.com/about-aws/whats-new/2025/01/amazon-cloudwatch-synthetics-ipv6-support/) | Có |
| AWS Cloud Map | [Có](https://docs.aws.amazon.com/cloud-map/latest/dg/registering-instances.html) | Có | Có | Có |
| AWS Cloud WAN | Có | Không | Có | Không |
| AWS CodeArtifact | Có | Không | Có | Có |
| Connect Customer Customer Profiles | Có | Không | Có | Có |
| AWS CodeBuild | Không | Không | Có | Có |
| AWS CodeCommit | Không | Không | Có | Có |
| AWS CodeDeploy | Không | Không | Có | Có |
| AWS Compute Optimizer | Không | Không | Có | Có |
| Amazon Comprehend Medical | Không | Không | Có | Có |
| Amazon CodeGuru Profiler | Có | Không | Có | Có |
| Amazon Cognito | Có | Không | Có |  |
| AWS Config | Không | Không | Có | Có |
| AWS Control Tower | Không | Không | Có | Có |
| AWS Cost Explorer | Có | Không | Có | Có |
| AWS Cost Optimization Hub | Có | Không | Có | Có |
| AWS Data Exchange | Không | Không | Có | Có |
| Amazon Data Firehose | Không | Không | Có | Có |
| Amazon Data Lifecycle Manager | Có | Không | Có | Có |
| AWS Database Migration Service | [Có](https://docs.aws.amazon.com/dms/latest/userguide/CHAP_ReplicationInstance.IPAddressing.html) | Không | Không | Có |
| AWS DataSync | [Có](https://docs.aws.amazon.com/datasync/latest/userguide/datasync-network.html#ipv6-support) | Có | Có | Có |
| Amazon DataZone | Không | Không | Có | Có |
| AWS Deadline Cloud | Có | Không | Có | [Có](https://docs.aws.amazon.com/deadline-cloud/latest/userguide/vpc-interface-endpoints.html) |
| Amazon Detective | Có | Có | [Có](https://docs.aws.amazon.com/general/latest/gr/detective.html) |  |
| Direct Connect | Có | Có | Không | Có |
| Directory Service | Không | Không | Có | Có |
| Amazon EBS direct APIs | Có | Không | Có | Có |
| Amazon EC2 | [Có](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/using-instance-addressing.html#ipv6-addressing) | Có | [Có](https://docs.aws.amazon.com/ec2/latest/devguide/ec2-endpoints.html) | Không |
| EC2 Image Builder | Có | Có | Có | Có |
| Amazon ECR | Có | Không | [Có](https://aws.amazon.com/about-aws/whats-new/2025/05/amazon-ecr-support-ipv6/) | Không |
| Amazon ECS | [Có](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/task-networking-awsvpc.html) | Có | Có | Có |
| Amazon EFS | [Có](https://docs.aws.amazon.com/efs/latest/ug/manage-fs-access-create-delete-mount-targets.html) | Có | [Có](https://aws.amazon.com/about-aws/whats-new/2025/06/amazon-efs-internet-protocol-version-6/) | Có |
| Amazon EKS | [Một phần](https://docs.aws.amazon.com/eks/latest/userguide/network-reqs.html#network-requirements-ip-table) | [Một phần](https://docs.aws.amazon.com/eks/latest/userguide/network-reqs.html#network-requirements-ip-table) | Có | Có |
| Amazon EMR | Không | Không | Có | Có |
| AWS Elastic Beanstalk | [Có](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/environments-cfg-elbv2-ipv6-dualstack.html) | Không | [Có](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/vpc-vpce.html#vpc-vpce.ipv6) | [Có](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/vpc-vpce.html#vpc-vpce.ipv6) |
| AWS Elastic Disaster Recovery | Không | Không | Có | Có |
| Elastic Load Balancing | [Một phần](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html#ip-address-types) | [Một phần](https://docs.aws.amazon.com/elasticloadbalancing/latest/userguide/how-elastic-load-balancing-works.html#ip-address-types) | Có | Không |
| Amazon ElastiCache | [Có](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/network-type.html) | Có | Không | Có |
| AWS Elemental MediaConvert | Không | Không | Có | Có |
| AWS Elemental MediaConnect | Có | Có | Có | Một phần |
| AWS End User Messaging Social | Có | Không | Có | Không |
| AWS Entity Resolution | Có | Không | Có | Có |
| Amazon EventBridge | Không | Không | Có | Có |
| AWS Fargate | [Có](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/fargate-task-networking.html) | Không | Có | Có |
| Amazon FSx | Không | Không | [Có](https://docs.aws.amazon.com/general/latest/gr/fsxn.html) | [Có](https://docs.aws.amazon.com/fsx/latest/ONTAPGuide/fsx-vpc-endpoints.html) |
| Amazon GameLift Streams | Có | Không | [Có](https://docs.aws.amazon.com/general/latest/gr/gameliftstreams.html) | Có |
| AWS Global Accelerator | [Có](https://aws.amazon.com/about-aws/whats-new/2022/07/aws-global-accelerator-announces-ipv6-support/) | Không | Có |  |
| AWS Glue | Có | Không | Không | Có |
| AWS Glue DataBrew | Không | Không | Có | Có |
| Amazon Managed Grafana <sup>3</sup> | Có | Không | Có | Có |
| AWS Ground Station <sup>4</sup> | Có | Không | Có | Có |
| Amazon GuardDuty | Không | Không | Có | Có |
| AWS Health | Có | Không | Có | Có |
| AWS HealthImaging | Không | Không | Có | Có |
| AWS HealthLake | Không | Không | Có | Có |
| AWS HealthOmics | Không | Không | Có | Có |
| AWS Identity and Access Management (IAM) | [Có](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_dual-stack_endpoint_support.html) | Có | Có | Không |
| AWS IAM Access Analyzer | [Có](https://aws.amazon.com/about-aws/whats-new/2025/03/iam-access-analyzer-supports-ipv6/) | Không | Có | Có |
| AWS IAM Identity Center | Có | Không | Có |  |
| AWS IAM Roles Anywhere | Không | Không | Có | Có |
| Amazon Inspector | Có | Có | Có | Có |
| Amazon Interactive Video Service (IVS) <sup>5</sup> | Có | Không | Có | Có |
| AWS IoT Core | Có | Không | [Có](https://docs.aws.amazon.com/iot/latest/developerguide/protocols.html) | Có |
| AWS IoT Device Defender | Có | Không | Có | Không |
| AWS IoT Device Management | Có | Không | Có | Không |
| AWS IoT FleetWise | Có | Không | [Có](https://docs.aws.amazon.com/iot-fleetwise/latest/developerguide/fleetwise-ipv6-access.html) | Có |
| AWS IoT Greengrass | Có | Không | Có | Không |
| AWS IoT SiteWise | Có | Không | Có | Có |
| AWS IoT TwinMaker | Có | Không | Có | Có |
| AWS IoT Wireless | Có | Không | [Có](https://docs.aws.amazon.com/iot-wireless/latest/developerguide/wireless-ipv6-access.html) | [Có](https://docs.aws.amazon.com/iot-wireless/latest/developerguide/vpc-interface-endpoints.html) |
| Amazon Kendra | Không | Không | Có | Không |
| AWS Key Management Service | [Có](https://docs.aws.amazon.com/kms/latest/developerguide/ipv6-kms.html) | [Một phần](https://docs.aws.amazon.com/kms/latest/developerguide/ipv6-kms.html) | Có | Có |
| Amazon Keyspaces | [Có](https://docs.aws.amazon.com/keyspaces/latest/devguide/ipv6-support.html) | Có | Có | Có |
| Amazon Keyspaces CDC streams | Có | Có | Có | Có |
| Amazon Kinesis Data Streams | Có | Không | Có | Có |
| AWS Lake Formation | Không | Không | Không | Có |
| AWS Lambda | [Có](https://docs.aws.amazon.com/lambda/latest/dg/configuration-vpc.html#configuration-vpc-ipv6) | Không | [Có](https://aws.amazon.com/about-aws/whats-new/2021/12/aws-lambda-ipv6-endpoints-inbound-connections/) | Có |
| AWS Launch Wizard | Không | Không | Có | Có |
| AWS License Manager | Không | Không | Có | Có |
| Amazon Lightsail | [Có](https://aws.amazon.com/about-aws/whats-new/2021/01/amazon-lightsail-supports-ipv6/) | [Có](https://aws.amazon.com/about-aws/whats-new/2024/01/ipv6-instance-bundles-amazon-lightsail/) | [Có](https://aws.amazon.com/about-aws/whats-new/2024/12/amazon-lightsail-api-endpoints-connectivity-ipv6/) | Có |
| Amazon Location Service | Không | Không | Có | Có |
| Amazon MQ | Không | Không | Có | Có |
| Amazon MWAA | Không | Không | Có | Có |
| Amazon Macie | Có | Không | Có | Có |
| AWS Mainframe Modernization | Có | Không | Có | Có |
| Amazon Managed Grafana | Không | Không | Có | Có |
| Amazon Managed Service for Prometheus | Có | Không | Có | Có |
| AWS Migration Hub Orchestrator | Không | Không | Có | Có |
| AWS Network Firewall | [Có](https://aws.amazon.com/about-aws/whats-new/2023/01/aws-network-firewall-ipv6-support/) | [Có](https://aws.amazon.com/about-aws/whats-new/2023/04/aws-network-firewall-ipv6-only-subnets/) | Không | Có |
| AWS Network Manager | Có | Không | Có | Không |
| Amazon OpenSearch Service | [Có](https://aws.amazon.com/about-aws/whats-new/2023/10/amazon-opensearch-service-ipv6/) | Không | Có |  |
| AWS Organizations | Có | Không | Có | Có |
| AWS Outposts | Không | Không | Có | Có |
| Amazon Personalize | Có | Không | Có | Có |
| Amazon Pinpoint | Có | Không | Có | Có |
| Amazon Polly | Có | Không | Có | Có |
| AWS Price List | Không | Không | Có | Không |
| AWS Private Certificate Authority | Có | Không | Có | Có |
| AWS Private CA Connector for Active Directory | Có | Không | Có | Có |
| AWS Private CA Connector for SCEP | Có | Không | Có | Có |
| AWS PrivateLink | Có | Có | Có |  |
| Amazon Q Business | Không | Không | Có | Không |
| Amazon RDS | [Có](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/USER_VPC.WorkingWithRDSInstanceinaVPC.html#USER_VPC.IP_addressing) | Không | Có | Không |
| Amazon RDS Data API | Không | Không | Có | Có |
| Amazon RDS Performance Insights | Không | Không | Có | Có |
| Amazon Redshift | Có | Không | Có |  |
| Amazon Rekognition | Không | Không | Có | Có |
| Recycle Bin | Có | Không | Có | Có |
| AWS re:Post Private | Có | Không | Có | Có |
| AWS Resource Access Manager | Có | Không | Có | Có |
| AWS Resource Explorer | Có | Không | Có | Không |
| AWS Resource Groups | Có | Có | Có | Có |
| AWS Resource Groups Tagging API | Có | Có | Có | Có |
| Amazon Route 53 | Có | Có | Có | Có |
| Amazon S3 | [Có](https://docs.aws.amazon.com/AmazonS3/latest/API/ipv6-access.html) | Không | [Có](https://docs.aws.amazon.com/AmazonS3/latest/API/ipv6-access.html) | Không |
| Amazon S3 on Outposts | Không | Không | Có | Không |
| Amazon SageMaker | Không | Không | Có | Có |
| AWS Secrets Manager | Có | Không | [Có](https://docs.aws.amazon.com/secretsmanager/latest/userguide/asm_access.html#endpoints) | Có |
| AWS Security Hub | Không | Không | Có | Có |
| Amazon Security Lake | [Có](https://aws.amazon.com/about-aws/whats-new/2025/04/amazon-security-lake-internet-protocol-version-6/) | Không | [Có](https://docs.aws.amazon.com/general/latest/gr/securitylake.html) | [Có](https://docs.aws.amazon.com/security-lake/latest/userguide/security-vpc-endpoints.html) |
| AWS Security Token Service | Có | Không | Có | Có |
| AWS Service Catalog | Không | Không | Có | Có |
| AWS Shield | Có | Có | Không | Có |
| Amazon Simple Email Service | Có | Không | Có | Có |
| Amazon Simple Notification Service | Có | Không | Có | Có |
| Amazon Simple Queue Service | Có | Không | Có | Có |
| Amazon Simple Workflow Service | Có | Không | Có | Có |
| AWS Site-to-Site VPN | [Có](https://docs.aws.amazon.com/vpn/latest/s2svpn/ipv4-ipv6.html) | Không | [Có](https://docs.aws.amazon.com/ec2/latest/devguide/ec2-endpoints.html) | Không |
| AWS Snow Family | Không | Không | Có |  |
| AWS Step Functions | Có | Không | Có | Có |
| AWS Storage Gateway | Có | Có | Có | Có |
| AWS Systems Manager | Không | Không | Có | Có |
| AWS Systems Manager Incident Manager | Không | Không | Có | Có |
| AWS Systems Manager for SAP | Không | Không | Có | Có |
| Amazon Textract | Không | Không | Có | Có |
| Amazon Timestream | Không | Không | Có | Có |
| Amazon Transcribe | Có | Có | Có | Có |
| AWS Transfer Family <sup>6</sup> | [Có](https://docs.aws.amazon.com/transfer/latest/userguide/ipv6-support.html) | Không | Có | Có |
| AWS Transit Gateway | Có | Không | Có | Không |
| Amazon Translate | Có | Có | Có | Có |
| AWS Trusted Advisor | Không | Không | Có | Có |
| AWS User Notifications | Không | Không | Có | Có |
| Amazon Verified Permissions | Có | Không | Có | Có |
| VMware Cloud on AWS | Không | Không | Có | Có |
| Amazon VPC | [Có](04-00-vpc-ip-addressing.md) | Có | [Có](https://docs.aws.amazon.com/ec2/latest/devguide/ec2-endpoints.html) | Không |
| Amazon VPC Lattice | Không | Không | Có | Có |
| AWS WAF | [Có](https://aws.amazon.com/about-aws/whats-new/2016/10/ipv6-support-for-cloudfront-waf-and-s3-transfer-acceleration/) | Có | Không |  |
| AWS WAFV2 | Không | Không | Có | Có |
| AWS Well-Architected Tool | Không | Không | Có | Có |
| Amazon WorkMail | Không | Không | Có | Có |
| Amazon WorkSpaces | [Có](https://docs.aws.amazon.com/workspaces/latest/adminguide/amazon-workspaces-vpc.html) | Không | Có | Có |
| AWS X-Ray | Có | Không | Có | Có |

<sup>1</sup> Ô trống cho biết dịch vụ không [tích hợp với AWS PrivateLink](https://docs.aws.amazon.com/vpc/latest/privatelink/aws-services-privatelink-support.html).

<sup>2</sup> Dòng này thể hiện hỗ trợ IPv6 cho các thao tác cấu hình AWS AppSync GraphQL và Event API, thông qua [AWS AppSync SDK API](https://docs.aws.amazon.com/appsync/latest/APIReference/API_Operations.html). IPv6 không được hỗ trợ cho kết nối từ client tới các AWS AppSync GraphQL API và Event API do khách hàng quản lý.

<sup>3</sup> Dòng này thể hiện hỗ trợ IPv6 cho các thao tác *quản lý workspace* của Grafana, chẳng hạn cập nhật workspace và quyền của workspace. Không có hỗ trợ IPv6 cho các thao tác chung trong Grafana workspace, chẳng hạn tạo và sửa dashboard hoặc truy vấn data source.

<sup>4</sup> Dòng này thể hiện hỗ trợ IPv6 cho các thao tác *control plane* của AWS Ground Station, chẳng hạn gọi [AWS Ground Station API](https://docs.aws.amazon.com/ground-station/latest/APIReference/API_Operations.html). *Data plane* của AWS Ground Station không hỗ trợ IPv6, vì vậy hãy đảm bảo các tài nguyên mà bạn gửi dữ liệu tới (chẳng hạn Amazon EC2 instance) truy cập được qua IPv4.

<sup>5</sup> Dòng này thể hiện hỗ trợ IPv6 cho các thao tác *control plane* của Amazon IVS, chẳng hạn gọi một [IVS endpoint](https://docs.aws.amazon.com/general/latest/gr/ivs.html).

<sup>6</sup> Để biết thêm chi tiết về hỗ trợ IPv6 trong AWS Transfer Family, xem [IPv6 limitations](https://docs.aws.amazon.com/transfer/latest/userguide/ipv6-support.html#ipv6-limitations).

---

<a id="ipv6-support"></a>

## 2. Các hỗ trợ IPv6 khác

**📘 Theo docs AWS**

**Compute**

- Amazon EC2 hỗ trợ khởi chạy các instance dựa trên Nitro System vào subnet IPv6-only.
- Amazon EC2 cung cấp IPv6 endpoint cho Instance Metadata Service (IMDS) và Amazon Time Sync Service.

**Phát triển game**

- Amazon GameLift Streams hỗ trợ streaming qua IPv6 trên runtime Microsoft Windows Server 2022 Base.

**Mạng và phân phối nội dung**

- Amazon VPC hỗ trợ tạo subnet IPv6-only.
- Amazon VPC giúp các tài nguyên AWS dùng IPv6 giao tiếp với tài nguyên IPv4 bằng cách hỗ trợ DNS64 trên subnet và NAT64 trên NAT gateway.

**Bảo mật, danh tính và tuân thủ**

- Amazon Detective hỗ trợ địa chỉ IPv6 trong các finding liên quan đến mạng và entity profile.
- AWS Identity and Access Management (IAM) hỗ trợ địa chỉ IPv6 trong các IAM identity-based policy.
- Amazon Macie hỗ trợ địa chỉ IPv6 trong thông tin nhận dạng cá nhân (PII).
- Amazon Security Lake hỗ trợ địa chỉ IPv6 trên mọi thao tác với log source và subscriber.

**Quản lý và quản trị**

- Bản ghi AWS CloudTrail có thông tin IPv6 nguồn.
- AWS CLI v2 hỗ trợ tải xuống qua kết nối IPv6 cho các client IPv6-only.

---

<a id="ipv6-learn-more"></a>

## 3. Tìm hiểu thêm

**📘 Theo docs AWS**

- [IPv6 on AWS](https://docs.aws.amazon.com/whitepapers/latest/ipv6-on-aws/IPv6-on-AWS.html)
- [Dual Stack and IPv6-only Amazon VPC Reference Architectures](https://d1.awsstatic.com/architecture-diagrams/ArchitectureDiagrams/IPv6-reference-architectures-for-AWS-and-hybrid-networks-ra.pdf) (PDF)
