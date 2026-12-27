# Ưu điểm của mô hình hỗ trợ Transaction của Spring Framework (Advantages of the Spring Framework’s Transaction Support Model)

> Nguồn: [Advantages of the Spring Framework’s Transaction Support Model](https://docs.spring.io/spring-framework/reference/data-access/transaction/motivation.html) (Spring Framework 7.1.0)

Theo truyền thống, lập trình viên ứng dụng EE có hai lựa chọn cho quản lý transaction: transaction toàn cục (global) hoặc cục bộ (local), cả hai đều có những hạn chế sâu sắc. Quản lý transaction toàn cục và cục bộ được xem xét trong hai mục tiếp theo, sau đó là phần thảo luận về cách hỗ trợ quản lý transaction của Spring Framework giải quyết các hạn chế của mô hình transaction toàn cục và cục bộ.

<a id="transaction-global"></a>
## Transaction toàn cục (Global Transactions)

Transaction toàn cục cho phép bạn làm việc với nhiều resource có tính transaction, thường là các cơ sở dữ liệu quan hệ và message queue. Application server quản lý transaction toàn cục thông qua JTA, một API cồng kềnh (một phần do mô hình exception của nó). Hơn nữa, một `UserTransaction` của JTA thường cần được lấy từ JNDI, nghĩa là bạn cũng cần dùng JNDI để dùng JTA. Việc dùng transaction toàn cục hạn chế mọi khả năng tái sử dụng code ứng dụng, vì JTA thường chỉ có sẵn trong môi trường application server.

Trước đây, cách được ưa chuộng để dùng transaction toàn cục là qua EJB CMT (Container Managed Transaction). CMT là một dạng quản lý transaction khai báo (phân biệt với quản lý transaction bằng lập trình). EJB CMT loại bỏ nhu cầu tra cứu JNDI liên quan tới transaction, mặc dù bản thân việc dùng EJB lại đòi hỏi dùng JNDI. Nó loại bỏ phần lớn, nhưng không phải tất cả, nhu cầu viết code Java để điều khiển transaction. Nhược điểm đáng kể là CMT gắn với JTA và môi trường application server. Ngoài ra, nó chỉ có sẵn nếu bạn chọn hiện thực logic nghiệp vụ trong EJB (hoặc ít nhất là phía sau một EJB facade có transaction). Các mặt tiêu cực của EJB nói chung lớn đến mức đây không phải là một lựa chọn hấp dẫn, nhất là khi có những lựa chọn thay thế thuyết phục cho quản lý transaction khai báo.

<a id="transaction-local"></a>
## Transaction cục bộ (Local Transactions)

Transaction cục bộ gắn với một resource cụ thể, như một transaction gắn với một JDBC connection. Transaction cục bộ có thể dễ dùng hơn nhưng có một nhược điểm đáng kể: chúng không thể hoạt động trên nhiều resource có tính transaction. Ví dụ, code quản lý transaction bằng một JDBC connection không thể chạy trong một transaction JTA toàn cục. Vì application server không tham gia vào quản lý transaction, nó không thể giúp đảm bảo tính đúng đắn trên nhiều resource. (Đáng chú ý là hầu hết ứng dụng chỉ dùng một resource transaction duy nhất.) Một nhược điểm khác là transaction cục bộ xâm lấn (invasive) vào mô hình lập trình.

<a id="transaction-programming-model"></a>
## Mô hình lập trình nhất quán của Spring Framework (Spring Framework’s Consistent Programming Model)

Spring giải quyết các nhược điểm của transaction toàn cục và cục bộ. Nó cho phép lập trình viên ứng dụng dùng một mô hình lập trình nhất quán trong mọi môi trường. Bạn viết code một lần, và nó có thể hưởng lợi từ các chiến lược quản lý transaction khác nhau trong các môi trường khác nhau. Spring Framework cung cấp cả quản lý transaction khai báo và bằng lập trình. Hầu hết người dùng ưa chuộng quản lý transaction khai báo, cách mà chúng tôi khuyến nghị trong hầu hết trường hợp.

Với quản lý transaction bằng lập trình, lập trình viên làm việc với abstraction transaction của Spring Framework, có thể chạy trên bất kỳ hạ tầng transaction bên dưới nào. Với mô hình khai báo được ưa chuộng, lập trình viên thường viết ít hoặc không viết code nào liên quan tới quản lý transaction, và do đó không phụ thuộc vào API transaction của Spring Framework hay bất kỳ API transaction nào khác.

> **Bạn có cần application server cho quản lý transaction không?**
>
> Hỗ trợ quản lý transaction của Spring Framework thay đổi các quy tắc truyền thống về việc khi nào một ứng dụng Java doanh nghiệp cần application server.
>
> Cụ thể, bạn không cần application server chỉ để có transaction khai báo qua EJB. Thực tế, ngay cả khi application server của bạn có khả năng JTA mạnh mẽ, bạn có thể quyết định rằng transaction khai báo của Spring Framework mang lại nhiều sức mạnh hơn và một mô hình lập trình năng suất hơn EJB CMT.
>
> Thông thường, bạn chỉ cần khả năng JTA của application server nếu ứng dụng cần xử lý transaction trên nhiều resource, điều vốn không phải yêu cầu của nhiều ứng dụng. Nhiều ứng dụng cao cấp dùng một cơ sở dữ liệu duy nhất, có khả năng mở rộng cao (như Oracle RAC) thay vào đó. Các transaction manager độc lập (như [Atomikos Transactions](https://www.atomikos.com/)) là những lựa chọn khác. Tất nhiên, bạn có thể cần các khả năng khác của application server, như Java Message Service (JMS) và Jakarta EE Connector Architecture (JCA).
>
> Spring Framework cho bạn quyền chọn khi nào mở rộng ứng dụng lên một application server đầy đủ. Đã qua rồi cái thời mà lựa chọn duy nhất thay cho EJB CMT hoặc JTA là viết code với transaction cục bộ (như trên JDBC connection) và phải làm lại rất nhiều nếu cần code đó chạy trong transaction toàn cục do container quản lý. Với Spring Framework, chỉ một số bean definition trong file cấu hình cần thay đổi (thay vì code của bạn).
