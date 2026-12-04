# Sử dụng policy với Amazon SQS (Using policies with Amazon SQS)

> Nguồn: [Using policies with Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-using-identity-based-policies.html)

Chủ đề này cung cấp các ví dụ về identity-based policy, trong đó quản trị viên account có thể gắn permissions policy vào các IAM identity (user, group và role).

> **Quan trọng (Important)**
>
> Chúng tôi khuyến nghị bạn đọc trước các chủ đề giới thiệu giải thích các khái niệm cơ bản và các tùy chọn có sẵn để quản lý truy cập tới resource của Amazon Simple Queue Service. Để biết thêm thông tin, xem [Overview of managing access in Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-overview-of-managing-access.html).
>
> Ngoại trừ `ListQueues`, tất cả các action của Amazon SQS đều hỗ trợ permission ở cấp resource (resource-level permission). Để biết thêm thông tin, xem [Amazon SQS API permissions: Actions and resource reference](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-permissions-reference.html).

## Dùng Amazon SQS policy và IAM policy (Using Amazon SQS and IAM policies)

Có hai cách để cấp cho user permission trên các resource Amazon SQS của bạn: dùng hệ thống policy của Amazon SQS (resource-based policy) và dùng hệ thống policy của IAM (identity-based policy). Bạn có thể dùng một hoặc cả hai cách, ngoại trừ action `ListQueues` — đây là permission theo region (regional permission) chỉ có thể được đặt trong IAM policy.

Ví dụ, sơ đồ sau cho thấy một IAM policy và một Amazon SQS policy tương đương với nó. IAM policy cấp quyền thực hiện các action `ReceiveMessage` và `SendMessage` của Amazon SQS cho queue tên `queue_xyz` trong AWS Account của bạn, và policy được gắn vào các user tên Bob và Susan (Bob và Susan có các permission được nêu trong policy). Amazon SQS policy này cũng cấp cho Bob và Susan quyền thực hiện các action `ReceiveMessage` và `SendMessage` cho cùng queue đó.

> **Lưu ý (Note)**
>
> Ví dụ sau cho thấy các policy đơn giản không có condition. Bạn có thể chỉ định một condition cụ thể trong bất kỳ policy nào và nhận được cùng kết quả.

![Sơ đồ so sánh một IAM policy và một Amazon SQS policy tương đương. IAM policy cấp quyền ReceiveMessage và SendMessage cho queue_xyz và được gắn vào user Bob và Susan; Amazon SQS policy cũng cấp cho Bob và Susan quyền tương tự trên cùng queue.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-iam-policies-equivalent.png)

Có một khác biệt lớn giữa IAM policy và Amazon SQS policy: hệ thống policy của Amazon SQS cho phép bạn cấp permission cho các AWS Account khác, còn IAM thì không.

Bạn tự quyết định cách dùng kết hợp hai hệ thống để quản lý permission. Các ví dụ sau cho thấy hai hệ thống policy hoạt động cùng nhau như thế nào.

- Trong ví dụ thứ nhất, Bob có cả một IAM policy và một Amazon SQS policy áp dụng cho account của anh ấy. IAM policy cấp cho account của anh ấy permission thực hiện action `ReceiveMessage` trên `queue_xyz`, trong khi Amazon SQS policy cấp cho account của anh ấy permission thực hiện action `SendMessage` trên cùng queue. Sơ đồ sau minh họa khái niệm này.

  ![Sơ đồ so sánh các thành phần của IAM policy với Amazon SQS policy: IAM policy cấp ReceiveMessage trên queue_xyz, Amazon SQS policy cấp SendMessage trên cùng queue.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-iam-policies-union.png)

  Nếu Bob gửi request `ReceiveMessage` tới `queue_xyz`, IAM policy cho phép action. Nếu Bob gửi request `SendMessage` tới `queue_xyz`, Amazon SQS policy cho phép action.

- Trong ví dụ thứ hai, Bob lạm dụng quyền truy cập vào `queue_xyz`, nên cần phải thu hồi toàn bộ quyền truy cập của anh ấy vào queue. Cách dễ nhất là thêm một policy từ chối anh ấy truy cập mọi action trên queue. Policy này ghi đè hai policy kia vì một `deny` tường minh luôn ghi đè một `allow`. Để biết thêm thông tin về logic đánh giá policy, xem [Using custom policies with the Amazon SQS Access Policy Language](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies.html). Sơ đồ sau minh họa khái niệm này.

  ![Sơ đồ cho thấy một policy deny ghi đè các policy allow: Bob lạm dụng quyền truy cập queue_xyz nên một policy từ chối mọi action trên queue được thêm vào, và deny tường minh luôn ghi đè allow.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-iam-policies-deny-override.png)

  Bạn cũng có thể thêm một statement vào Amazon SQS policy để từ chối Bob mọi loại truy cập vào queue. Nó có tác dụng giống như thêm một IAM policy từ chối Bob truy cập queue. Để xem ví dụ về các policy bao trùm action và resource của Amazon SQS, xem [Basic examples of Amazon SQS policies](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-sqs-policies.html). Để biết thêm thông tin về việc viết Amazon SQS policy, xem [Using custom policies with the Amazon SQS Access Policy Language](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies.html).

## Permission cần thiết để dùng Amazon SQS console (Permissions required to use the Amazon SQS console)

Một user muốn làm việc với Amazon SQS console phải có tập permission tối thiểu để làm việc với các Amazon SQS queue trong AWS account của user. Ví dụ, user phải có permission gọi action `ListQueues` để có thể liệt kê queue, hoặc permission gọi action `CreateQueue` để có thể tạo queue. Ngoài permission của Amazon SQS, để đăng ký (subscribe) một Amazon SQS queue vào một Amazon SNS topic, console còn cần permission cho các action của Amazon SNS.

Nếu bạn tạo một IAM policy hạn chế hơn mức permission tối thiểu cần thiết, console có thể không hoạt động như mong đợi đối với các user có IAM policy đó.

Bạn không cần cấp permission tối thiểu cho console đối với các user chỉ gọi AWS CLI hoặc các action của Amazon SQS.

**Các chủ đề (Topics)**

- [Identity-based policy examples](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-iam-policies.html)
- [Basic Amazon SQS policy examples](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-basic-examples-of-sqs-policies.html)
- [Using custom policies with the Access Policy Language](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies.html)
