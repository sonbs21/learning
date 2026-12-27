# Tạo một Amazon SQS queue bằng CloudFormation (Creating an Amazon SQS queue using CloudFormation)

> Nguồn: [Creating an Amazon SQS queue using CloudFormation](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/create-queue-cloudformation.html)

Sử dụng CloudFormation console cùng với một template JSON hoặc YAML để tạo một Amazon SQS queue. Để biết thêm chi tiết, xem [Working with CloudFormation Templates](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/template-guide.html) và [`AWS::SQS::Queue` Resource](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-resource-sqs-queue.html) trong *AWS CloudFormation User Guide*.

**Để dùng CloudFormation tạo một Amazon SQS queue (To use CloudFormation to create an Amazon SQS queue).**

1. Sao chép đoạn code JSON sau vào một file tên `MyQueue.json`. Để tạo standard queue, hãy bỏ các property `FifoQueue` và `ContentBasedDeduplication`. Để biết thêm thông tin về content-based deduplication, xem [Exactly-once processing in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/FIFO-queues-exactly-once-processing.html).

   > **Lưu ý (Note)**
   >
   > Tên của một FIFO queue phải kết thúc bằng hậu tố `.fifo`.

   ```json
   {
      "AWSTemplateFormatVersion": "2010-09-09",
      "Resources": {
         "MyQueue": {
            "Properties": {
               "QueueName": "MyQueue.fifo",
               "FifoQueue": true,
               "ContentBasedDeduplication": true
                },
            "Type": "AWS::SQS::Queue"
            }
         },
      "Outputs": {
         "QueueName": {
            "Description": "The name of the queue",
            "Value": {
               "Fn::GetAtt": [
                  "MyQueue",
                  "QueueName"
               ]
            }
         },
         "QueueURL": {
            "Description": "The URL of the queue",
            "Value": {
               "Ref": "MyQueue"
            }
         },
         "QueueARN": {
            "Description": "The ARN of the queue",
            "Value": {
               "Fn::GetAtt": [
                  "MyQueue",
                  "Arn"
               ]
            }
         }
      }
   }
   ```

   > **Ghi chú của người dịch:** nếu tạo standard queue, ngoài việc bỏ `FifoQueue` và `ContentBasedDeduplication`, bạn cũng cần đổi `QueueName` sang tên không có hậu tố `.fifo` (ví dụ `MyQueue`), vì tên kết thúc bằng `.fifo` chỉ dành cho FIFO queue.

2. Đăng nhập vào [CloudFormation console](https://console.aws.amazon.com/cloudformation), rồi chọn **Create Stack**.

3. Trên panel **Specify Template**, chọn **Upload a template file**, chọn file `MyQueue.json`, rồi chọn **Next**.

4. Trên trang **Specify Details**, nhập `MyQueue` cho **Stack Name**, rồi chọn **Next**.

5. Trên trang **Options**, chọn **Next**.

6. Trên trang **Review**, chọn **Create**.

   CloudFormation bắt đầu tạo stack `MyQueue` và hiển thị trạng thái **CREATE_IN_PROGRESS**. Khi quá trình hoàn tất, CloudFormation hiển thị trạng thái **CREATE_COMPLETE**.

   ![CloudFormation console hiển thị trạng thái CREATE_COMPLETE.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-tutorials-creating-queue-cfn-create-complete.png)

7. (Tùy chọn) Để hiển thị tên, URL và ARN của queue, chọn tên của stack, rồi ở trang tiếp theo, mở rộng mục **Outputs**.
