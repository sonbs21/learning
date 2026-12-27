# Lan truyền Transaction (Transaction Propagation)

> Nguồn: [Transaction Propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html) (Spring Framework 7.1.0)

Mục này mô tả một số ngữ nghĩa của việc lan truyền (propagation) transaction trong Spring. Lưu ý rằng mục này không phải là phần giới thiệu đầy đủ về lan truyền transaction. Thay vào đó, nó trình bày chi tiết một số ngữ nghĩa liên quan tới lan truyền transaction trong Spring.

Trong các transaction do Spring quản lý, hãy chú ý tới sự khác biệt giữa transaction vật lý (physical) và logic (logical), và cách thiết lập propagation áp dụng cho sự khác biệt này.

<a id="tx-propagation-required"></a>
## Hiểu `PROPAGATION_REQUIRED` (Understanding `PROPAGATION_REQUIRED`)

![tx prop required](https://docs.spring.io/spring-framework/reference/_images/tx_prop_required.png)

`PROPAGATION_REQUIRED` bắt buộc có một transaction vật lý: hoặc cục bộ cho phạm vi hiện tại nếu chưa có transaction nào, hoặc tham gia vào một transaction 'bên ngoài' hiện có được định nghĩa cho một phạm vi lớn hơn. Đây là một giá trị mặc định tốt cho các cách sắp xếp call stack phổ biến trong cùng một thread (ví dụ, một service facade ủy quyền cho nhiều method repository, trong đó mọi resource bên dưới phải tham gia vào transaction ở mức service).

> **Ghi chú (Note)**
>
> Mặc định, một transaction tham gia sẽ nhận các đặc tính của phạm vi bên ngoài, âm thầm bỏ qua mức isolation, giá trị timeout hoặc cờ read-only cục bộ (nếu có). Hãy cân nhắc chuyển cờ `validateExistingTransaction` thành `true` trên transaction manager nếu bạn muốn các khai báo mức isolation bị từ chối khi tham gia vào một transaction hiện có với mức isolation khác. Chế độ không khoan nhượng này cũng từ chối các trường hợp không khớp read-only (tức là một transaction read-write bên trong cố tham gia vào một phạm vi bên ngoài read-only).

Khi thiết lập propagation là `PROPAGATION_REQUIRED`, một phạm vi transaction logic được tạo cho mỗi method mà thiết lập được áp dụng. Mỗi phạm vi transaction logic như vậy có thể xác định trạng thái rollback-only riêng lẻ, với phạm vi transaction bên ngoài độc lập về mặt logic với phạm vi transaction bên trong. Trong trường hợp hành vi `PROPAGATION_REQUIRED` chuẩn, tất cả các phạm vi này được ánh xạ tới cùng một transaction vật lý. Vì vậy, một dấu rollback-only được đặt trong phạm vi transaction bên trong thực sự ảnh hưởng tới khả năng commit của transaction bên ngoài.

Tuy nhiên, trong trường hợp một phạm vi transaction bên trong đặt dấu rollback-only, transaction bên ngoài chưa tự quyết định rollback, nên việc rollback (được kích hoạt âm thầm bởi phạm vi transaction bên trong) là điều không mong đợi. Một `UnexpectedRollbackException` tương ứng được ném ra tại thời điểm đó. Đây là hành vi được mong đợi, để bên gọi một transaction không bao giờ bị đánh lừa rằng một commit đã được thực hiện trong khi thực ra không phải. Vì vậy, nếu một transaction bên trong (mà bên gọi bên ngoài không biết) âm thầm đánh dấu một transaction là rollback-only, bên gọi bên ngoài vẫn gọi commit. Bên gọi bên ngoài cần nhận được một `UnexpectedRollbackException` để chỉ ra rõ ràng rằng một rollback đã được thực hiện thay vào đó.

<a id="tx-propagation-requires_new"></a>
## Hiểu `PROPAGATION_REQUIRES_NEW` (Understanding `PROPAGATION_REQUIRES_NEW`)

![tx prop requires new](https://docs.spring.io/spring-framework/reference/_images/tx_prop_requires_new.png)

`PROPAGATION_REQUIRES_NEW`, trái với `PROPAGATION_REQUIRED`, luôn dùng một transaction vật lý độc lập cho mỗi phạm vi transaction bị ảnh hưởng, không bao giờ tham gia vào một transaction hiện có của phạm vi bên ngoài. Trong cách sắp xếp như vậy, các transaction resource bên dưới là khác nhau và do đó có thể commit hoặc rollback độc lập, với transaction bên ngoài không bị ảnh hưởng bởi trạng thái rollback của transaction bên trong, và các lock của transaction bên trong được giải phóng ngay sau khi nó hoàn tất. Một transaction bên trong độc lập như vậy cũng có thể khai báo mức isolation, timeout và thiết lập read-only riêng, không kế thừa các đặc tính của transaction bên ngoài.

> **Ghi chú (Note)**
>
> Các resource gắn với transaction bên ngoài sẽ vẫn bị giữ ở đó trong khi transaction bên trong lấy các resource riêng như một database connection mới. Điều này có thể dẫn tới cạn kiệt connection pool và có thể dẫn tới deadlock nếu nhiều thread có transaction bên ngoài đang hoạt động và chờ lấy connection mới cho transaction bên trong, trong khi pool không thể cấp thêm connection bên trong nào nữa. Đừng dùng `PROPAGATION_REQUIRES_NEW` trừ khi connection pool của bạn có kích thước phù hợp, vượt số thread đồng thời ít nhất 1.

<a id="tx-propagation-nested"></a>
## Hiểu `PROPAGATION_NESTED` (Understanding `PROPAGATION_NESTED`)

`PROPAGATION_NESTED` dùng một transaction vật lý duy nhất với nhiều savepoint mà nó có thể rollback về. Các rollback một phần như vậy cho phép một phạm vi transaction bên trong kích hoạt rollback cho phạm vi của nó, trong khi transaction bên ngoài có thể tiếp tục transaction vật lý dù một số thao tác đã bị rollback. Thiết lập này thường được ánh xạ lên các savepoint của JDBC, nên nó chỉ hoạt động với các transaction resource JDBC. Xem [`DataSourceTransactionManager`](https://docs.spring.io/spring-framework/docs/7.1.0/javadoc-api/org/springframework/jdbc/datasource/DataSourceTransactionManager.html) của Spring.
