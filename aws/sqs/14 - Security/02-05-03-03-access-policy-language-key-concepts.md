# Các khái niệm chính của Amazon SQS Access Policy Language (Amazon SQS Access Policy Language key concepts)

> Nguồn: [Amazon SQS Access Policy Language key concepts](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-creating-custom-policies-key-concepts.html)

Để viết policy của riêng mình, bạn phải quen thuộc với [JSON](http://json.org/) và một số khái niệm chính.

**Allow**

Kết quả của một [Statement](#statement) có [Effect](#effect) được đặt là `allow`.

**Action**

Hoạt động mà [Principal](#principal) có permission thực hiện, thường là một request tới AWS.

**Default-deny (Từ chối mặc định)**

Kết quả của một [Statement](#statement) không có thiết lập [Allow](#allow) hay [Explicit-deny](#explicit-deny).

**Condition**

Bất kỳ giới hạn hoặc chi tiết nào về một [Permission](#permission). Các condition thường gặp liên quan đến ngày giờ và địa chỉ IP.

**Effect**

Kết quả mà bạn muốn [Statement](#statement) của một [Policy](#policy) trả về tại thời điểm đánh giá. Bạn chỉ định giá trị `deny` hoặc `allow` khi viết policy statement. Có thể có ba kết quả tại thời điểm đánh giá policy: [Default-deny](#default-deny), [Allow](#allow), và [Explicit-deny](#explicit-deny).

**Explicit-deny (Từ chối tường minh)**

Kết quả của một [Statement](#statement) có [Effect](#effect) được đặt là `deny`.

**Evaluation (Đánh giá)**

Quá trình Amazon SQS dùng để xác định một request gửi đến nên bị từ chối hay được cho phép dựa trên một [Policy](#policy).

**Issuer (Người phát hành)**

User viết một [Policy](#policy) để cấp permission cho một resource. Theo định nghĩa, issuer luôn là chủ sở hữu resource. AWS không cho phép user Amazon SQS tạo policy cho các resource mà họ không sở hữu.

**Key**

Đặc điểm cụ thể làm cơ sở cho việc giới hạn truy cập.

**Permission**

Khái niệm cho phép hoặc không cho phép truy cập một resource bằng một [Condition](#condition) và một [Key](#key).

**Policy**

Tài liệu đóng vai trò là vùng chứa (container) cho một hoặc nhiều **[statement](#statement)**.

![Policy A chứa statement 1 và statement 2 tương đương với policy A chứa statement 1 và Policy B chứa statement 2.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/AccessPolicyLanguage_Statement_and_Policy.png)

Amazon SQS dùng policy để xác định có cấp quyền truy cập resource cho một user hay không.

**Principal**

User nhận [Permission](#permission) trong [Policy](#policy).

**Resource**

Object mà [Principal](#principal) yêu cầu truy cập.

**Statement**

Mô tả chính thức của một permission đơn lẻ, được viết bằng access policy language như một phần của một tài liệu [Policy](#policy) lớn hơn.

**Requester**

User gửi request yêu cầu truy cập một [Resource](#resource).
