# Implement code before or after Lambda Event Function snapshots

> Nguồn: **AWS Lambda Developer Guide — Implement code before or after Lambda Event Function snapshots**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-runtime-hooks.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

Bạn có thể dùng runtime hook để hiện thực code chạy trước khi Lambda tạo snapshot hoặc sau khi Lambda khôi phục function từ snapshot. Runtime hook hữu ích cho nhiều mục đích, như:

- **Dọn dẹp và khởi tạo:** Trước khi snapshot được tạo, bạn có thể dùng runtime hook để dọn dẹp hoặc giải phóng tài nguyên. Sau khi snapshot được khôi phục, bạn có thể dùng runtime hook để khởi tạo lại các tài nguyên hoặc trạng thái không được giữ trong snapshot.
- **Cấu hình động:** Bạn có thể dùng runtime hook để cập nhật động cấu hình hoặc metadata khác trước khi snapshot được tạo hoặc sau khi nó được khôi phục. Việc này hữu ích nếu function của bạn cần thích ứng với các thay đổi trong môi trường runtime.
- **Tích hợp bên ngoài:** Bạn có thể dùng runtime hook để tích hợp với các service hoặc hệ thống bên ngoài, như gửi thông báo hoặc cập nhật trạng thái bên ngoài, như một phần của quá trình checkpoint và khôi phục.
- **Tinh chỉnh hiệu năng:** Bạn có thể dùng runtime hook để tinh chỉnh trình tự khởi động của function, chẳng hạn bằng cách nạp trước các dependency. Để biết thêm thông tin, xem [Performance tuning](03-13-06-snapstart-best-practices.md).

Các trang sau giải thích cách hiện thực runtime hook cho runtime bạn chọn.

**Các trang con**

- [Java](03-13-03-01-snapstart-runtime-hooks-java.md)
- [Python](https://docs.aws.amazon.com/lambda/latest/dg/snapstart-runtime-hooks-python.html)
- [.NET](https://docs.aws.amazon.com/lambda/latest/dg/snapstart-runtime-hooks-dotnet.html)
- [Container image functions](03-13-03-04-snapstart-runtime-hooks-custom.md)

**💡 Giải thích thêm**

| Hook | Chạy khi nào | Bao nhiêu lần | Hợp cho |
| --- | --- | --- | --- |
| Trước snapshot | Lúc publish phiên bản, ngay trước khi chụp | Mỗi lần tạo snapshot | Đóng kết nối, nạp trước dependency |
| Sau khôi phục | Mỗi khi một execution environment được khôi phục | Mỗi lần khôi phục | Mở lại kết nối, sinh ID duy nhất |

Trang Python và .NET không được dịch trong bộ này nên link dẫn tới trang gốc của AWS.
