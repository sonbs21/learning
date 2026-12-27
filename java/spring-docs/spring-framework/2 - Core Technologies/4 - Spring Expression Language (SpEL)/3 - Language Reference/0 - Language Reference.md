# Tham khảo ngôn ngữ (Language Reference)

> Nguồn: [Language Reference](https://docs.spring.io/spring-framework/reference/core/expressions/language-ref.html) (Spring Framework 7.1.0)

Biểu thức Spring Expression Language (SpEL) được tạo thành từ một chuỗi các token như literal, toán tử, lời gọi method, v.v.

Khoảng trắng có thể được dùng tự do giữa các token để định dạng và tăng tính dễ đọc của biểu thức. Cụ thể, các ký tự `\s` (dấu cách), `\t` (tab), `\r` (carriage return) và `\n` (xuống dòng) đều là dấu phân cách hợp lệ giữa các token. Tuy nhiên, khoảng trắng bị parser biểu thức bỏ qua trừ khi nó là một phần của string literal.

Các mục sau mô tả các tính năng và cú pháp của SpEL.

## Tóm tắt các mục (Section Summary)

1. [Biểu thức Literal](1%20-%20Literal%20Expressions.md)
2. [Property, mảng, List, Map và Indexer](2%20-%20Properties,%20Arrays,%20Lists,%20Maps,%20and%20Indexers.md)
3. [Inline List](3%20-%20Inline%20Lists.md)
4. [Inline Map](4%20-%20Inline%20Maps.md)
5. [Tạo mảng](5%20-%20Array%20Construction.md)
6. [Method](6%20-%20Methods.md)
7. [Toán tử](7%20-%20Operators.md)
8. [Kiểu](8%20-%20Types.md)
9. [Constructor](9%20-%20Constructors.md)
10. [Biến](10%20-%20Variables.md)
11. [Hàm](11%20-%20Functions.md)
12. [Gọi Varargs](12%20-%20Varargs%20Invocations.md)
13. [Tham chiếu Bean](13%20-%20Bean%20References.md)
14. [Toán tử ba ngôi (If-Then-Else)](14%20-%20Ternary%20Operator%20%28If-Then-Else%29.md)
15. [Toán tử Elvis](15%20-%20The%20Elvis%20Operator.md)
16. [Toán tử Safe Navigation](16%20-%20Safe%20Navigation%20Operator.md)
17. [Collection Selection](17%20-%20Collection%20Selection.md)
18. [Collection Projection](18%20-%20Collection%20Projection.md)
19. [Biểu thức Template](19%20-%20Expression%20Templating.md)
