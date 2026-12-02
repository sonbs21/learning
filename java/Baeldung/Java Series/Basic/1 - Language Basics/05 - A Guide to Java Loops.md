# Hướng dẫn về vòng lặp trong Java

> Nguồn: [A Guide to Java Loops – Baeldung](https://www.baeldung.com/java-loops) (cập nhật lần cuối: 21/10/2026)

## 1. Tổng quan

Trong bài này, chúng ta sẽ xem một khía cạnh cốt lõi của ngôn ngữ Java: **thực thi lặp đi lặp lại** một câu lệnh hoặc một nhóm câu lệnh bằng **vòng lặp** (loops).

## 2. Giới thiệu về vòng lặp

Trong các ngôn ngữ lập trình, vòng lặp là tính năng giúp thực thi một tập lệnh **cho đến khi biểu thức Boolean điều khiển có giá trị `false`**.

Java cung cấp nhiều loại vòng lặp để đáp ứng mọi nhu cầu lập trình. Mỗi loại có mục đích riêng và trường hợp sử dụng phù hợp riêng.

Các loại vòng lặp trong Java:

- Vòng lặp `for` đơn giản
- Vòng lặp **for-each** nâng cao (enhanced for)
- Vòng lặp `while`
- Vòng lặp `do-while`

## 3. Vòng lặp For

Vòng lặp `for` là một cấu trúc điều khiển cho phép **lặp lại một số thao tác** bằng cách **tăng và kiểm tra một biến đếm** (loop counter).

Xem ví dụ chi tiết trong bài riêng: [Java For Loop](https://www.baeldung.com/java-for-loop).

> 📝 Ghi chú của người dịch: bài gốc có liệt kê vòng lặp **for-each** ở mục 2 nhưng không có mục riêng. Ví dụ nhanh cho cả hai dạng:
>
> ```java
> // for đơn giản: dùng khi cần biến đếm/chỉ số
> for (int i = 0; i < 3; i++) {
>     System.out.println("i = " + i);
> }
>
> // for-each: duyệt từng phần tử của mảng hoặc Collection, không cần chỉ số
> String[] names = {"Alice", "Bob"};
> for (String name : names) {
>     System.out.println(name);
> }
> ```

## 4. Vòng lặp While

Vòng lặp `while` là **lệnh lặp cơ bản nhất** của Java. Nó lặp lại một câu lệnh hoặc một khối lệnh **chừng nào** biểu thức Boolean điều khiển còn **`true`**.

Xem ví dụ chi tiết trong bài riêng: [Java While Loop](https://www.baeldung.com/java-while-loop).

## 5. Vòng lặp Do-While

Vòng lặp `do-while` hoạt động giống hệt `while`, chỉ khác ở chỗ **lần kiểm tra điều kiện đầu tiên diễn ra sau lần lặp đầu tiên**. Vì vậy thân vòng lặp luôn chạy **ít nhất một lần**.

Xem ví dụ chi tiết trong bài riêng: [Java Do-While Loop](https://www.baeldung.com/java-do-while-loop).

## 6. Kết luận

Trong bài hướng dẫn ngắn này, chúng ta đã xem các loại vòng lặp có trong ngôn ngữ lập trình Java.

Chúng ta cũng thấy mỗi loại vòng lặp phục vụ một mục đích riêng tùy theo trường hợp sử dụng phù hợp, và đã bàn về những tình huống thích hợp cho từng cách cài đặt vòng lặp.
