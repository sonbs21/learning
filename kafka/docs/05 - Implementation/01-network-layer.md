# Tầng mạng (Network Layer)

> Hiện thực tầng mạng của Kafka dựa trên NIO.
>
> Nguồn: <https://kafka.apache.org/44/implementation/network-layer/> (Apache Kafka 4.4, Apache License 2.0)

Tầng mạng là một NIO server khá đơn giản, nên sẽ không được mô tả quá chi tiết. Việc hiện thực sendfile được thực hiện bằng cách cung cấp cho interface `TransferableRecords` một method `writeTo`. Điều này cho phép message set được lưu trên file dùng hiện thực `transferTo` hiệu quả hơn, thay vì ghi qua buffer bên trong process. Mô hình thread gồm một thread acceptor duy nhất và _N_ thread processor, mỗi thread xử lý một số lượng kết nối cố định. Thiết kế này đã được kiểm thử khá kỹ [ở nơi khác](https://web.archive.org/web/20120619234320/https://sna-projects.com/blog/2009/08/introducing-the-nio-socketserver-implementation/) và cho thấy dễ hiện thực và nhanh. Giao thức được giữ khá đơn giản để sau này có thể hiện thực client bằng các ngôn ngữ khác.

---

Trang trước: [Giao thức](<../04 - Design/02-protocol.md>) · Trang tiếp theo: [Message](02-messages.md)
