# Log

> Định dạng lưu trữ log và cách quản lý segment trong Kafka.
>
> Nguồn: <https://kafka.apache.org/44/implementation/log/> (Apache Kafka 4.4, Apache License 2.0)

Log của một topic tên "my-topic" có hai partition gồm hai thư mục (cụ thể là `my-topic-0` và `my-topic-1`), chứa các file dữ liệu lưu message của topic đó. Định dạng của file log là một chuỗi các "mục log" (log entry); mỗi mục log là một số nguyên 4 byte _N_ lưu độ dài message, theo sau là _N_ byte của message. Mỗi message được định danh duy nhất bằng một số nguyên 64-bit gọi là _offset_, cho biết vị trí byte bắt đầu của message này trong luồng tất cả các message từng được gửi tới topic đó trên partition đó. Định dạng trên đĩa của mỗi message được nêu bên dưới. Mỗi file log được đặt tên theo offset của message đầu tiên mà nó chứa. Vì vậy file đầu tiên được tạo sẽ là 00000000000000000000.log, và mỗi file tiếp theo sẽ có tên là một số nguyên cách file trước khoảng _S_ byte, với _S_ là kích thước file log tối đa được cấu hình.

Định dạng nhị phân chính xác của record được đánh phiên bản và duy trì như một interface chuẩn, nhờ vậy record batch có thể được truyền giữa producer, broker và client mà không cần sao chép lại hay chuyển đổi khi cần. Phần trước đã nêu chi tiết về định dạng trên đĩa của record.

Việc dùng offset của message làm id của message là điều không phổ biến. Ý tưởng ban đầu của chúng tôi là dùng một GUID do producer sinh ra, và duy trì một ánh xạ từ GUID sang offset trên mỗi broker. Nhưng vì consumer phải duy trì một ID cho mỗi server, tính duy nhất toàn cục của GUID không mang lại giá trị gì. Hơn nữa, sự phức tạp của việc duy trì ánh xạ từ một id ngẫu nhiên sang offset đòi hỏi một cấu trúc index nặng nề phải được đồng bộ với đĩa, về cơ bản cần một cấu trúc dữ liệu truy cập ngẫu nhiên bền vững đầy đủ. Vì vậy, để đơn giản hoá cấu trúc tra cứu, chúng tôi quyết định dùng một bộ đếm nguyên tử (atomic counter) đơn giản cho mỗi partition, có thể kết hợp với partition id và node id để định danh duy nhất một message; điều này làm cấu trúc tra cứu đơn giản hơn, dù mỗi request của consumer vẫn có thể cần nhiều lần seek. Tuy nhiên, khi đã chọn dùng bộ đếm, việc chuyển sang dùng trực tiếp offset trở nên tự nhiên — suy cho cùng cả hai đều là số nguyên tăng đơn điệu và duy nhất trong một partition. Vì offset được ẩn khỏi consumer API, quyết định này rốt cuộc chỉ là một chi tiết hiện thực, và chúng tôi chọn cách tiếp cận hiệu quả hơn.

![Cấu trúc Kafka log](https://kafka.apache.org/44/images/kafka_log.png)

## Ghi (Writes)

Log cho phép nối thêm (append) tuần tự, luôn đi vào file cuối cùng. File này được chuyển sang (roll over) một file mới khi đạt một kích thước có thể cấu hình (ví dụ 1GB). Log nhận hai tham số cấu hình: _M_, số message ghi trước khi buộc hệ điều hành flush file xuống đĩa, và _S_, số giây mà sau đó việc flush bị buộc thực hiện. Điều này cho đảm bảo độ bền là mất tối đa _M_ message hoặc _S_ giây dữ liệu khi hệ thống bị crash.

## Đọc (Reads)

Việc đọc được thực hiện bằng cách cung cấp offset logic 64-bit của một message và một kích thước khối tối đa _S_ byte. Kết quả trả về là một iterator duyệt qua các message chứa trong buffer _S_ byte. _S_ được dự định lớn hơn mọi message đơn lẻ, nhưng trong trường hợp có message lớn bất thường, việc đọc có thể được thử lại nhiều lần, mỗi lần nhân đôi kích thước buffer, cho đến khi đọc được message thành công. Có thể chỉ định kích thước message và buffer tối đa để server từ chối các message lớn hơn một kích thước nhất định, và để cho client một giới hạn về lượng dữ liệu tối đa nó cần đọc để có một message hoàn chỉnh. Nhiều khả năng buffer đọc sẽ kết thúc bằng một message không trọn vẹn; điều này dễ dàng phát hiện nhờ việc phân tách theo kích thước.

Quá trình thực tế khi đọc từ một offset đòi hỏi trước tiên xác định file log segment chứa dữ liệu, tính offset riêng trong file từ giá trị offset toàn cục, rồi đọc từ offset đó trong file. Việc tìm kiếm được thực hiện bằng một biến thể tìm kiếm nhị phân đơn giản trên một khoảng (range) được duy trì trong bộ nhớ cho mỗi file.

Log cung cấp khả năng lấy message được ghi gần nhất, để client có thể bắt đầu subscribe tính từ "ngay bây giờ". Điều này cũng hữu ích trong trường hợp consumer không tiêu thụ kịp dữ liệu của mình trong số ngày được quy định bởi SLA. Khi đó, lúc client cố tiêu thụ một offset không tồn tại, nó sẽ nhận một OutOfRangeException và có thể tự đặt lại hoặc thất bại, tuỳ theo trường hợp sử dụng.

Dưới đây là định dạng kết quả gửi tới consumer.

```text
MessageSetSend (fetch result)

total length     : 4 bytes
error code       : 2 bytes
message 1        : x bytes
...
message n        : x bytes


MultiMessageSetSend (multiFetch result)

total length       : 4 bytes
error code         : 2 bytes
messageSetSend 1
...
messageSetSend n
```

## Xoá (Deletes)

Dữ liệu được xoá theo từng log segment. Log manager áp dụng hai tiêu chí để xác định segment đủ điều kiện bị xoá: thời gian và kích thước. Với chính sách dựa trên thời gian, timestamp của record được xem xét, trong đó timestamp lớn nhất trong một file segment (thứ tự record không quan trọng) quyết định thời gian lưu giữ của toàn bộ segment. Lưu giữ theo kích thước mặc định bị tắt. Khi được bật, log manager sẽ liên tục xoá file segment cũ nhất cho đến khi tổng kích thước của partition lại nằm trong giới hạn đã cấu hình. Nếu cả hai chính sách được bật cùng lúc, một segment đủ điều kiện bị xoá theo bất kỳ chính sách nào cũng sẽ bị xoá. Để tránh khoá việc đọc trong khi vẫn cho phép xoá (vốn làm thay đổi danh sách segment), chúng tôi dùng một hiện thực danh sách segment theo kiểu copy-on-write, cung cấp các view nhất quán để việc tìm kiếm nhị phân có thể tiến hành trên một snapshot tĩnh bất biến của các log segment trong khi việc xoá đang diễn ra.

## Đảm bảo (Guarantees)

Log cung cấp một tham số cấu hình _M_, điều khiển số message tối đa được ghi trước khi buộc flush xuống đĩa. Khi khởi động, một quá trình phục hồi log được chạy, duyệt qua mọi message trong log segment mới nhất và xác minh rằng mỗi mục message đều hợp lệ. Một mục message hợp lệ nếu tổng kích thước và offset của nó nhỏ hơn độ dài file VÀ CRC32 của payload message khớp với CRC được lưu cùng message. Khi phát hiện hỏng dữ liệu, log sẽ bị cắt (truncate) về offset hợp lệ cuối cùng.

Lưu ý rằng phải xử lý hai loại hỏng dữ liệu: bị cắt cụt (truncation), khi một khối chưa được ghi bị mất do crash, và hỏng dữ liệu (corruption), khi một khối vô nghĩa bị THÊM vào file. Lý do là nói chung hệ điều hành không đảm bảo thứ tự ghi giữa inode của file và dữ liệu khối thực sự, nên ngoài việc mất dữ liệu đã ghi, file có thể có thêm dữ liệu vô nghĩa nếu inode được cập nhật với kích thước mới nhưng crash xảy ra trước khi khối chứa dữ liệu đó được ghi. CRC phát hiện trường hợp biên này và ngăn nó làm hỏng log (dù tất nhiên các message chưa được ghi vẫn bị mất).

---

Trang trước: [Định dạng message](03-message-format.md) · Trang tiếp theo: [Phân tán](05-distribution.md)
