# Xác thực request cho Amazon SQS (Authenticating requests for Amazon SQS)

> Nguồn: [Authenticating requests for Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-api-request-authentication.html)

Xác thực (authentication) là quá trình nhận diện và kiểm chứng bên gửi request. Trong giai đoạn đầu của xác thực, AWS kiểm chứng danh tính của producer và việc producer có [đăng ký sử dụng AWS](https://aws.amazon.com/) hay chưa (để biết thêm thông tin, xem [Setting up Amazon SQS](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/sqs-setting-up.html)). Tiếp theo, AWS tuân theo quy trình sau:

1. Producer (bên gửi) lấy credential cần thiết.
2. Producer gửi request kèm credential tới consumer (bên nhận).
3. Consumer dùng credential để kiểm chứng xem producer có thực sự gửi request hay không.
4. Một trong các trường hợp sau xảy ra:
   - Nếu xác thực thành công, consumer xử lý request.
   - Nếu xác thực thất bại, consumer từ chối request và trả về lỗi.

## Quy trình xác thực cơ bản với HMAC-SHA (Basic authentication process with HMAC-SHA)

Khi truy cập Amazon SQS bằng Query API, bạn phải cung cấp các mục sau để xác thực request:

- **AWS Access Key ID** dùng để nhận diện AWS account của bạn, AWS dùng nó để tra cứu Secret Access Key của bạn.
- **Chữ ký request HMAC-SHA (HMAC-SHA request signature)**, được tính bằng Secret Access Key của bạn (một bí mật dùng chung – shared secret – mà chỉ bạn và AWS biết; để biết thêm thông tin, xem [RFC2104](http://www.faqs.org/rfcs/rfc2104.html)). [AWS SDK](https://aws.amazon.com/code/) xử lý quá trình ký; tuy nhiên, nếu bạn gửi query request qua HTTP hoặc HTTPS, bạn phải đính kèm chữ ký trong mọi query request.

  1. Sinh ra (derive) một Signing Key theo Signature Version 4. Để biết thêm thông tin, xem [Deriving the Signing Key with Java](https://docs.aws.amazon.com/general/latest/gr/signature-v4-examples.html#signature-v4-examples-java).

     > **Lưu ý (Note)**
     >
     > Amazon SQS hỗ trợ Signature Version 4, mang lại bảo mật dựa trên SHA256 và hiệu năng tốt hơn so với các phiên bản trước. Khi tạo các ứng dụng mới dùng Amazon SQS, hãy dùng Signature Version 4.

  2. Mã hóa Base64 (Base64-encode) chữ ký request. Đoạn code Java mẫu sau thực hiện việc này:

     ```java
     package amazon.webservices.common;

     // Định nghĩa các routine chung để mã hóa dữ liệu trong các AWS request.
     public class Encoding {

         /* Thực hiện mã hóa base64 cho các byte input.
          * rawData là mảng byte cần mã hóa.
          * giá trị trả về là chuỗi biểu diễn rawData đã được mã hóa base64.
          */
         public static String EncodeBase64(byte[] rawData) {
             return Base64.encodeBytes(rawData);
         }
     }
     ```

- **Timestamp (hoặc thời điểm hết hạn – expiration)** của request. Timestamp bạn dùng trong request phải là một object `dateTime`, với [ngày đầy đủ, bao gồm giờ, phút và giây](http://www.w3.org/TR/xmlschema-2/#dateTime). Ví dụ: `2007-01-31T23:59:59Z`. Mặc dù không bắt buộc, chúng tôi khuyến nghị cung cấp object theo múi giờ Coordinated Universal Time (Greenwich Mean Time).

  > **Lưu ý (Note)**
  >
  > Hãy đảm bảo thời gian server của bạn được đặt chính xác. Nếu bạn chỉ định một timestamp (thay vì expiration), request sẽ tự động hết hạn 15 phút sau thời điểm được chỉ định (AWS không xử lý các request có timestamp sớm hơn thời gian hiện tại trên các AWS server quá 15 phút).
  >
  > Nếu bạn dùng .NET, bạn không được gửi timestamp quá chi tiết (vì có nhiều cách hiểu khác nhau về việc cắt bỏ phần độ chính xác thời gian dư thừa). Trong trường hợp này, bạn nên tự xây dựng các object `dateTime` với độ chính xác không quá một mili giây.

## Phần 1: Request từ phía người dùng (Part 1: The request from the user)

Sau đây là quy trình bạn phải tuân theo để xác thực AWS request bằng chữ ký request HMAC-SHA.

![Sơ đồ mô tả request từ phía người dùng.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-basic-authentication-process-hmac-user.png)

1. Xây dựng một request tới AWS.
2. Tính chữ ký mã xác thực message dựa trên hash có khóa (keyed-hash message authentication code – HMAC-SHA) bằng Secret Access Key của bạn.
3. Đính kèm chữ ký và Access Key ID của bạn vào request, rồi gửi request tới AWS.

## Phần 2: Response từ AWS (Part 2: The response from AWS)

AWS bắt đầu quy trình sau để phản hồi.

![Sơ đồ mô tả response từ AWS.](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/images/sqs-basic-authentication-process-hmac-aws.png)

1. AWS dùng Access Key ID để tra cứu Secret Access Key của bạn.
2. AWS sinh ra một chữ ký từ dữ liệu request và Secret Access Key, dùng cùng thuật toán mà bạn đã dùng để tính chữ ký gửi trong request.
3. Một trong các trường hợp sau xảy ra:
   - Nếu chữ ký AWS sinh ra khớp với chữ ký bạn gửi trong request, AWS coi request là xác thực (authentic).
   - Nếu so sánh thất bại, request bị loại bỏ và AWS trả về lỗi.
