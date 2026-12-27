# Bảo mật hạ tầng trong Amazon SQS (Infrastructure security in Amazon SQS)

> Nguồn: [Infrastructure security in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/infrastructure-security.html)

Là một managed service, Amazon SQS được bảo vệ bởi các quy trình bảo mật mạng toàn cầu của AWS được mô tả trong whitepaper [Amazon Web Services: Overview of Security Processes](https://d0.awsstatic.com/whitepapers/Security/AWS_Security_Whitepaper.pdf).

Bạn dùng các API action do AWS công bố để truy cập Amazon SQS qua mạng. Client phải hỗ trợ Transport Layer Security (TLS) 1.2 trở lên. Client cũng phải hỗ trợ các cipher suite có Perfect Forward Secrecy (PFS), như Ephemeral Diffie-Hellman (DHE) hoặc Elliptic Curve Ephemeral Diffie-Hellman (ECDHE).

Bạn phải ký request bằng một access key ID và secret access key gắn với một IAM principal. Ngoài ra, bạn có thể dùng [AWS Security Token Service](https://docs.aws.amazon.com/STS/latest/APIReference/Welcome.html) (AWS STS) để tạo security credentials tạm thời dùng để ký request.

Bạn có thể gọi các API action này từ bất kỳ vị trí mạng nào, nhưng Amazon SQS hỗ trợ resource-based access policy, có thể bao gồm các giới hạn dựa trên địa chỉ IP nguồn. Bạn cũng có thể dùng Amazon SQS policy để kiểm soát truy cập từ các Amazon VPC endpoint cụ thể hoặc các VPC cụ thể. Điều này về thực chất cô lập quyền truy cập mạng tới một Amazon SQS queue chỉ từ VPC cụ thể trong mạng AWS. Để biết thêm thông tin, xem [Example 5: Deny access if it isn't from a VPC endpoint](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-access-policy-examples.html#deny-not-from-vpc).
