# Khác biệt giữa JSP và ASP

> Nguồn: https://www.geeksforgeeks.org/websites-apps/difference-between-jsp-and-asp/

Các công nghệ phía server rất cần thiết để xây dựng ứng dụng web động và có tính tương tác. Chúng cho phép lập trình viên xử lý request, làm việc với cơ sở dữ liệu và sinh nội dung động.

- Một cách tiếp cận tập trung vào tính độc lập nền tảng và hệ sinh thái mở.
- Cách tiếp cận khác gắn chặt với các nền tảng và framework cụ thể.

### JSP (JavaServer Pages)

[JSP](04-01-introduction-to-jsp.md) là công nghệ phía server do Sun Microsystems (nay là Oracle) phát triển. Nó cho phép lập trình viên viết trang web động bằng cách nhúng code Java vào HTML. JSP là một phần của nền tảng Java EE (Jakarta EE) và được dùng rộng rãi cho các ứng dụng cấp doanh nghiệp.

- **Dựa trên Java:** tận dụng sức mạnh của Java, nên mạnh mẽ và an toàn.
- **Độc lập nền tảng:** chạy trên mọi hệ điều hành hỗ trợ JVM.
- **Tích hợp:** làm việc liền mạch với các công nghệ Java như JDBC, Servlet và EJB.

*Ghi chú của người dịch: từ 2017 Java EE được chuyển cho Eclipse Foundation và đổi tên thành Jakarta EE; đặc tả JSP nay là Jakarta Server Pages.*

### ASP (Active Server Pages)

[ASP](https://www.geeksforgeeks.org/websites-apps/asp-introduction-and-installation/) là công nghệ script phía server do Microsoft phát triển. Nó cho phép lập trình viên tạo trang web động bằng các ngôn ngữ script như VBScript hoặc JavaScript. ASP chủ yếu chạy trên server IIS (Internet Information Services) của Microsoft.

- **Tích hợp với Microsoft:** làm việc liền mạch với server Windows, SQL Server và các công cụ Microsoft khác.
- **Hỗ trợ ngôn ngữ script:** hỗ trợ VBScript và JScript (JavaScript).
- **Lập trình hướng sự kiện:** cho phép nhúng script để xử lý sự kiện trong trang HTML.

### JSP và ASP

| JSP | ASP |
|---|---|
| JSP là viết tắt của Java Server Pages, giúp lập trình viên tạo trang web động dựa trên HTML, XML hoặc các định dạng khác. | ASP là viết tắt của Active Server Pages, được dùng trong phát triển web để cài đặt trang web động. |
| JSP là một ngôn ngữ script phía server do Sun Microsystems tạo ra. | ASP cũng là một ngôn ngữ script phía server, do Microsoft tạo ra. |
| JSP là công nghệ chuẩn mở, chạy trên nhiều servlet container và application server. | ASP theo truyền thống chạy trên web server IIS của Microsoft. |
| JSP độc lập nền tảng. | ASP không độc lập nền tảng. |
| JSP có cơ chế bảo vệ khỏi rò rỉ bộ nhớ. | ASP không có cơ chế bảo vệ khỏi rò rỉ bộ nhớ. |
| Code JSP được biên dịch lúc chạy. | Code ASP không được biên dịch, vì dùng VBScript, nên là ngôn ngữ thông dịch. |
| JSP bảo mật tốt hơn. | ASP bảo mật kém. |
| Phần mở rộng của JSP là `.jsp` | Phần mở rộng của ASP là `.asp` |
| Chạy trên ngôn ngữ lập trình Java. | Chạy trên ngôn ngữ Visual Basic. |
| Code JSP thực thi nhanh hơn ASP. | Code ASP thực thi chậm hơn JSP. |
| Hoạt động theo mô hình bảo mật Java (Java Security Model). | Hoạt động theo mô hình kiến trúc bảo mật Windows NT. |
| JSP hỗ trợ thư viện (thẻ). | ASP không hỗ trợ thư viện tùy biến. |

*Ghi chú của người dịch: bảng này so sánh với **ASP cổ điển** (Classic ASP, cuối thập niên 1990), công nghệ đã lỗi thời. Thứ thay thế nó là ASP.NET (nay là ASP.NET Core): được biên dịch, chạy đa nền tảng (Windows, Linux, macOS) và có hệ thống thư viện đầy đủ, nên phần lớn các dòng "ASP kém hơn" ở trên không còn đúng với ASP.NET Core. Các nhận định như "bảo vệ rò rỉ bộ nhớ" hay "bảo mật tốt hơn" cũng khá chung chung, không có tiêu chí đo cụ thể.*
