# Classic queue ở chế độ "lazy" (lazy queue) (Classic Queues Operating in "Lazy" Queue Mode (A Lazy Queue))

> Nguồn: <https://www.rabbitmq.com/docs/lazy-queues>
> Bản dịch tiếng Việt từ tài liệu RabbitMQ, © Broadcom, giấy phép [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0).

> **Mẹo (tip)**
>
> RabbitMQ không còn hỗ trợ chế độ "lazy". Trang này chỉ để tham khảo về mặt lịch sử.

Cho tới RabbitMQ 3.12, có thể cấu hình classic queue hoạt động ở chế độ `lazy`, nghĩa là chúng ghi mọi message xuống đĩa và hoàn toàn không giữ message trong bộ nhớ. Thiết lập này nay bị bỏ qua, dù hành vi hiện tại của classic queue tương tự những gì chế độ lazy từng mang lại. Hành vi hiện tại là:

- nói chung, message được ghi xuống đĩa, dù có độ trễ; message được đệm một lúc ngắn trong bộ nhớ cho tới khi bộ đệm được ghi xuống đĩa
- một phần nhỏ message được giữ trong bộ nhớ để giao nhanh cho consumer (số lượng tùy thuộc consumer tiêu thụ message nhanh đến đâu)
- nếu message do producer publish có thể giao ngay cho consumer và consumer ack trước khi message được ghi xuống đĩa, nó sẽ không được ghi nữa (lúc này message đã được giao và ack, nên không cần ghi xuống đĩa)

Với các phiên bản cũ, bạn phải chọn cho từng queue giữa độ trễ thấp (không lazy) và ít tốn bộ nhớ (lazy). Cài đặt hiện tại cho độ trễ thấp cùng mức dùng bộ nhớ thấp và ổn định.

[Trang classic queue](./03-02-classic-queues.md) trình bày thêm chi tiết về cách hiện thực classic queue.
