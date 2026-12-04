# Tutorial: Gửi message tới một Amazon SQS queue từ Amazon Virtual Private Cloud (Tutorial: Sending a message to an Amazon SQS queue from Amazon Virtual Private Cloud)

> Nguồn: [Tutorial: Sending a message to an Amazon SQS queue from Amazon Virtual Private Cloud](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-sending-messages-from-vpc.html)

Tutorial này hướng dẫn bạn cách gửi message tới một Amazon SQS queue qua một mạng riêng (private network) bảo mật. Mạng này gồm:

- Một VPC chứa một Amazon EC2 instance.
- Một interface VPC endpoint, cho phép Amazon EC2 instance kết nối tới Amazon SQS mà không đi qua internet công cộng (public internet).

Ngay cả trong một mạng hoàn toàn riêng tư, bạn vẫn có thể kết nối tới Amazon EC2 instance và gửi message tới Amazon SQS queue. Để biết thêm thông tin, xem [Amazon Virtual Private Cloud endpoints for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-internetwork-traffic-privacy.html#sqs-vpc-endpoints).

> **Quan trọng (Important)**
>
> Bạn chỉ có thể dùng Amazon Virtual Private Cloud với các endpoint HTTPS của Amazon SQS.
>
> Khi cấu hình Amazon SQS để gửi message từ Amazon VPC, bạn phải bật private DNS và chỉ định endpoint theo định dạng `sqs.us-east-2.amazonaws.com`, hoặc `sqs.us-east-2.api.aws` cho dual-stack endpoint.
>
> Amazon SQS cũng hỗ trợ FIPS endpoint thông qua PrivateLink bằng endpoint service `com.amazonaws.region.sqs-fips`. Bạn có thể kết nối tới FIPS endpoint theo định dạng `sqs-fips.region.amazonaws.com`.
>
> Khi dùng dual-stack endpoint trong Amazon Virtual Private Cloud, request sẽ được gửi bằng cả IPv4 và IPv6.
>
> Private DNS không hỗ trợ các endpoint cũ (legacy) như `queue.amazonaws.com` hoặc `us-east-2.queue.amazonaws.com`.

## Bước 1: Tạo một Amazon EC2 key pair (Step 1: Create an Amazon EC2 key pair)

Một *key pair* cho phép bạn kết nối tới một Amazon EC2 instance. Nó gồm một public key dùng để mã hóa thông tin đăng nhập của bạn, và một private key dùng để giải mã.

1. Đăng nhập vào [Amazon EC2 console](https://console.aws.amazon.com/ec2/).

2. Trên menu điều hướng, trong mục **Network & Security**, chọn **Key Pairs**.

3. Chọn **Create Key Pair**.

4. Trong hộp thoại **Create Key Pair**, ở ô **Key pair name**, nhập `SQS-VPCE-Tutorial-Key-Pair`, rồi chọn **Create**.

5. Trình duyệt tự động tải về file private key `SQS-VPCE-Tutorial-Key-Pair.pem`.

   > **Quan trọng (Important)**
   >
   > Hãy lưu file này ở nơi an toàn. EC2 không tạo lại file `.pem` cho cùng một key pair lần thứ hai.

6. Để cho phép một SSH client kết nối tới EC2 instance, hãy đặt permission cho file private key sao cho chỉ user của bạn có quyền đọc, ví dụ:

   ```bash
   chmod 400 SQS-VPCE-Tutorial-Key-Pair.pem
   ```

## Bước 2: Tạo các tài nguyên AWS (Step 2: Create AWS resources)

Để thiết lập hạ tầng cần thiết, bạn phải dùng một CloudFormation *template*, là một bản thiết kế (blueprint) để tạo một *stack* gồm các tài nguyên AWS, như Amazon EC2 instance và Amazon SQS queue.

Stack cho tutorial này gồm các tài nguyên sau:

- Một VPC và các tài nguyên mạng liên quan, bao gồm một subnet, một security group, một internet gateway và một route table
- Một Amazon EC2 instance được khởi chạy trong subnet của VPC
- Một Amazon SQS queue

1. Tải CloudFormation template tên [`SQS-VPCE-Tutorial-CloudFormation.yaml`](https://github.com/aws-samples/amazon-sqs-samples/blob/master/templates/SQS-VPCE-Tutorial-CloudFormation.yaml) từ GitHub.

2. Đăng nhập vào [CloudFormation console](https://console.aws.amazon.com/cloudformation/).

3. Chọn **Create Stack**.

4. Trên trang **Select Template**, chọn **Upload a template to Amazon S3**, chọn file `SQS-VPCE-SQS-Tutorial-CloudFormation.yaml`, rồi chọn **Next**.

5. Trên trang **Specify Details**, thực hiện như sau:

   1. Ở ô **Stack name**, nhập `SQS-VPCE-Tutorial-Stack`.

   2. Ở ô **KeyName**, chọn **SQS-VPCE-Tutorial-Key-Pair**.

   3. Chọn **Next**.

6. Trên trang **Options**, chọn **Next**.

7. Trên trang **Review**, trong mục **Capabilities**, chọn **I acknowledge that AWS CloudFormation might create IAM resources with custom names.**, rồi chọn **Create**.

CloudFormation bắt đầu tạo stack và hiển thị trạng thái **CREATE_IN_PROGRESS**. Khi quá trình hoàn tất, CloudFormation hiển thị trạng thái **CREATE_COMPLETE**.

> **Ghi chú của người dịch:** ở bước 1 tên file là `SQS-VPCE-Tutorial-CloudFormation.yaml`, nhưng bước 4 lại ghi `SQS-VPCE-SQS-Tutorial-CloudFormation.yaml` — đây là lỗi đánh máy trong bản gốc, hãy chọn đúng file bạn đã tải về.

## Bước 3: Xác nhận EC2 instance không thể truy cập công khai (Step 3: Confirm that your EC2 instance isn't publicly accessible)

CloudFormation template của bạn khởi chạy một EC2 instance tên `SQS-VPCE-Tutorial-EC2-Instance` trong VPC. EC2 instance này không cho phép traffic đi ra ngoài (outbound) và không thể gửi message tới Amazon SQS. Để kiểm chứng điều này, bạn phải kết nối tới instance, thử kết nối tới một public endpoint, rồi thử gửi message tới Amazon SQS.

1. Đăng nhập vào [Amazon EC2 console](https://console.aws.amazon.com/ec2/).

2. Trên menu điều hướng, trong mục **Instances**, chọn **Instances**.

3. Chọn **SQS-VPCE-Tutorial-EC2Instance**.

4. Sao chép hostname trong mục **Public DNS**, ví dụ **ec2-203-0-113-0.us-west-2.compute.amazonaws.com**.

5. Từ thư mục chứa [key pair bạn đã tạo trước đó](#bước-1-tạo-một-amazon-ec2-key-pair-step-1-create-an-amazon-ec2-key-pair), kết nối tới instance bằng lệnh sau, ví dụ:

   ```bash
   ssh -i SQS-VPCE-Tutorial-Key-Pair.pem ec2-user@ec2-203-0-113-0.us-east-2.compute.amazonaws.com
   ```

6. Thử kết nối tới một public endpoint bất kỳ, ví dụ:

   ```bash
   ping amazon.com
   ```

   Việc kết nối thất bại, đúng như mong đợi.

7. Đăng nhập vào [Amazon SQS console](https://console.aws.amazon.com/sqs/).

8. Từ danh sách queue, chọn queue được tạo bởi CloudFormation template của bạn, ví dụ **VPCE-SQS-Tutorial-Stack-CFQueue-1ABCDEFGH2IJK**.

9. Trong bảng **Details**, sao chép URL, ví dụ **https://sqs.us-east-2.amazonaws.com/123456789012/**.

10. Từ EC2 instance, thử gửi (publish) một message tới queue bằng lệnh sau, ví dụ:

    ```bash
    aws sqs send-message --region us-east-2 --endpoint-url https://sqs.us-east-2.amazonaws.com/ --queue-url https://sqs.us-east-2.amazonaws.com/123456789012/ --message-body "Hello from Amazon SQS."
    ```

    Việc gửi thất bại, đúng như mong đợi.

    > **Quan trọng (Important)**
    >
    > Sau này, khi bạn tạo một VPC endpoint cho Amazon SQS, việc gửi sẽ thành công.

> **Ghi chú của người dịch:** bản gốc dùng các tên không nhất quán: instance lúc là `SQS-VPCE-Tutorial-EC2-Instance`, lúc là `SQS-VPCE-Tutorial-EC2Instance`; ví dụ tên queue bắt đầu bằng `VPCE-SQS-Tutorial-Stack` trong khi stack tên là `SQS-VPCE-Tutorial-Stack`; ví dụ hostname lúc là `us-west-2`, lúc là `us-east-2`. Hãy dùng tên thực tế hiển thị trên console của bạn. Ngoài ra, queue URL trong ví dụ chỉ là phần đầu — URL thật luôn có tên queue ở cuối (dạng `https://sqs.us-east-2.amazonaws.com/123456789012/<tên-queue>`).

## Bước 4: Tạo một Amazon VPC endpoint cho Amazon SQS (Step 4: Create an Amazon VPC endpoint for Amazon SQS)

Để kết nối VPC của bạn tới Amazon SQS, bạn phải định nghĩa một interface VPC endpoint. Sau khi thêm endpoint, bạn có thể dùng Amazon SQS API từ EC2 instance trong VPC. Điều này cho phép bạn gửi message tới một queue bên trong mạng AWS mà không đi qua internet công cộng.

> **Lưu ý (Note)**
>
> EC2 instance vẫn không có quyền truy cập tới các AWS service khác và các endpoint trên internet.

1. Đăng nhập vào [Amazon VPC console](https://console.aws.amazon.com/vpc/).

2. Trên menu điều hướng, chọn **Endpoints**.

3. Chọn **Create Endpoint**.

4. Trên trang **Create Endpoint**, ở ô **Service Name**, chọn service name của Amazon SQS.

   > **Lưu ý (Note)**
   >
   > Service name thay đổi tùy theo AWS Region hiện tại. Ví dụ, nếu bạn ở US East (Ohio), service name là **com.amazonaws.us-east-2.sqs**.

5. Ở ô **VPC**, chọn **SQS-VPCE-Tutorial-VPC**.

6. Ở ô **Subnets**, chọn subnet có **Subnet ID** chứa **SQS-VPCE-Tutorial-Subnet**.

7. Ở ô **Security group**, chọn **Select security groups**, rồi chọn security group có **Group Name** chứa **SQS VPCE Tutorial Security Group**.

8. Chọn **Create endpoint**.

   Interface VPC endpoint được tạo và ID của nó được hiển thị, ví dụ **vpce-0ab1cdef2ghi3j456k**.

9. Chọn **Close**.

   Amazon VPC console mở trang **Endpoints**.

Amazon VPC bắt đầu tạo endpoint và hiển thị trạng thái **pending**. Khi quá trình hoàn tất, Amazon VPC hiển thị trạng thái **available**.

## Bước 5: Gửi một message tới Amazon SQS queue (Step 5: Send a message to your Amazon SQS queue)

Giờ VPC của bạn đã có một endpoint cho Amazon SQS, bạn có thể kết nối tới EC2 instance và gửi message tới queue.

1. Kết nối lại tới EC2 instance, ví dụ:

   ```bash
   ssh -i SQS-VPCE-Tutorial-Key-Pair.pem ec2-user@ec2-203-0-113-0.us-east-2.compute.amazonaws.com
   ```

2. Thử gửi lại một message tới queue bằng lệnh sau, ví dụ:

   ```bash
   aws sqs send-message --region us-east-2 --endpoint-url https://sqs.us-east-2.amazonaws.com/ --queue-url https://sqs.us-east-2.amazonaws.com/123456789012/ --message-body "Hello from Amazon SQS."
   ```

   Việc gửi thành công, và MD5 digest của message body cùng message ID được hiển thị, ví dụ:

   ```json
   {
   	"MD5OfMessageBody": "a1bcd2ef3g45hi678j90klmn12p34qr5",
   	"MessageId": "12345a67-8901-2345-bc67-d890123e45fg"
   }
   ```

Để biết thông tin về việc nhận và xóa message khỏi queue được tạo bởi CloudFormation template của bạn (ví dụ **VPCE-SQS-Tutorial-Stack-CFQueue-1ABCDEFGH2IJK**), xem [Receiving and deleting a message in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/step-receive-delete-message.html).

Để biết thông tin về việc xóa các tài nguyên của bạn, xem:

- [Deleting a VPC Endpoint](https://docs.aws.amazon.com/vpc/latest/userguide/delete-vpc-endpoint.html) trong *Amazon VPC User Guide*
- [Deleting an Amazon SQS queue](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/step-delete-queue.html)
- [Terminate Your Instance](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/terminating-instances.html) trong *Amazon EC2 User Guide*
- [Deleting Your VPC](https://docs.aws.amazon.com/vpc/latest/userguide/delete-vpc.html) trong *Amazon VPC User Guide*
- [Deleting a Stack on the CloudFormation Console](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/cfn-console-delete-stack.html) trong *AWS CloudFormation User Guide*
- [Deleting Your Key Pair](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/ec2-key-pairs.html#delete-key-pair) trong *Amazon EC2 User Guide*
