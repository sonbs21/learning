# Customize Java runtime startup behavior for Lambda Event Functions

> Nguồn: **AWS Lambda Developer Guide — Customize Java runtime startup behavior for Lambda Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-customization.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Hiểu environment variable JAVA_TOOL_OPTIONS](#1-hiểu-environment-variable-java_tool_options)
2. [Thay các JVM option mặc định bằng AWS_LAMBDA_JAVA_TOOL_OPTIONS](#2-thay-các-jvm-option-mặc-định-bằng-aws_lambda_java_tool_options)
3. [Đặt kích thước heap tối đa ở runtime Java 21 trở về trước](#3-đặt-kích-thước-heap-tối-đa-ở-runtime-java-21-trở-về-trước)
4. [Bản vá Log4j cho Log4Shell](#4-bản-vá-log4j-cho-log4shell)
5. [Ahead-of-time (AOT) cache và CDS cache](#5-ahead-of-time-aot-cache-và-cds-cache)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Trang này mô tả các thiết lập dành riêng cho Java Event Function trong AWS Lambda. Bạn có thể dùng chúng để tùy chỉnh hành vi khởi động của Java runtime. Việc này có thể giảm độ trễ và cải thiện hiệu năng tổng thể của function mà không phải sửa code.

## 1. Hiểu environment variable JAVA_TOOL_OPTIONS

**📘 Theo docs AWS**

Khi Java virtual machine (JVM) khởi động, nó đọc environment variable `JAVA_TOOL_OPTIONS` và áp dụng giá trị đó như các tùy chọn dòng lệnh bổ sung. Lambda hỗ trợ `JAVA_TOOL_OPTIONS` trong mọi Java runtime. Bạn có thể dùng `JAVA_TOOL_OPTIONS` để tinh chỉnh các thiết lập JVM, như tiered compilation và garbage collection, hoặc để nạp agent bằng tùy chọn như `-javaagent`.

Lambda cũng thêm các JVM option mặc định của riêng nó khi khởi động JVM. Các mặc định này phụ thuộc vào phiên bản Java. Bạn có thể chọn một trong các cách sau để kiểm soát JVM option:

- **Điều chỉnh mặc định của Lambda bằng `JAVA_TOOL_OPTIONS`** – Có ở mọi Java runtime. Lambda giữ các option mặc định và thêm các option bạn đặt trong `JAVA_TOOL_OPTIONS`. Nếu option của bạn đặt một option liên quan, Lambda bỏ qua mặc định đó. Bạn không thể ghi đè mọi mặc định bằng cách này. Ví dụ, Lambda luôn đặt kích thước heap tối đa. Dùng cách này khi mặc định của Lambda phù hợp với function và bạn chỉ muốn thay đổi một vài cái.
- **Thay mặc định của Lambda bằng `AWS_LAMBDA_JAVA_TOOL_OPTIONS`** – Chỉ có ở runtime Java 25. Lambda truyền giá trị của `AWS_LAMBDA_JAVA_TOOL_OPTIONS` cho JVM dưới tên `JAVA_TOOL_OPTIONS`, đúng nguyên văn bạn nhập. Lambda không thêm option tinh chỉnh mặc định nào. Dùng cách này khi bạn cần kiểm soát một option mà `JAVA_TOOL_OPTIONS` không ghi đè được, như kích thước heap tối đa. Bạn phải tự đưa vào từng option mặc định muốn giữ lại. Xem thêm [mục 2](#2-thay-các-jvm-option-mặc-định-bằng-aws_lambda_java_tool_options).

Runtime Java 21 trở về trước bỏ qua `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Với các runtime này, hãy dùng `JAVA_TOOL_OPTIONS`.

> **Quan trọng**
>
> Ở mọi Java runtime, Lambda bỏ qua `-Xmx` và `-XX:MaxHeapSize` trong `JAVA_TOOL_OPTIONS`. Lambda đặt kích thước heap tối đa trên dòng lệnh JVM. JVM đọc dòng lệnh sau `JAVA_TOOL_OPTIONS`, nên giá trị của Lambda được ưu tiên. Ngoại lệ là [Lambda Managed Instances](03-15-00-lambda-managed-instances.md) ở runtime Java 25, nơi Lambda dùng kích thước heap bạn đặt trong `JAVA_TOOL_OPTIONS`.
>
> Để tự đặt kích thước heap tối đa cho các function khác, làm một trong các cách sau:
>
> - Ở runtime Java 25, dùng `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Xem [mục 2](#2-thay-các-jvm-option-mặc-định-bằng-aws_lambda_java_tool_options).
> - Ở runtime Java 21 trở về trước, dùng wrapper script. Xem [mục 3](#3-đặt-kích-thước-heap-tối-đa-ở-runtime-java-21-trở-về-trước).

Bảng sau so sánh hai environment variable này.

| Hành vi | `JAVA_TOOL_OPTIONS` | `AWS_LAMBDA_JAVA_TOOL_OPTIONS` |
| --- | --- | --- |
| JVM option mặc định của Lambda | Lambda thêm vào, trừ những mặc định bị option của bạn ghi đè | Lambda không thêm option tinh chỉnh mặc định nào |
| Kích thước heap tối đa | Lambda luôn đặt nó, và bỏ qua `-Xmx` cùng `-XX:MaxHeapSize`. Ngoại lệ là Lambda Managed Instances ở runtime Java 25. | Bạn đặt nó. Nếu không đặt, JVM dùng mặc định của chính nó. |
| Runtime hỗ trợ | Mọi Java runtime | Java 25 |

Các bảng sau liệt kê JVM option mặc định cho từng phiên bản Java, và những gì cần đưa vào `JAVA_TOOL_OPTIONS` để Lambda bỏ qua từng cái. Bảng đầu tiên dành cho runtime Java 25. Với mỗi mặc định, bảng này còn cho biết khi nào Lambda thêm option đó.

**JVM option mặc định ở runtime Java 25**

| Option mặc định | Khi nào Lambda thêm | Để Lambda bỏ qua, đưa vào `JAVA_TOOL_OPTIONS` |
| --- | --- | --- |
| `-XX:MaxHeapSize=<calculated-value>` | Ở mọi function. Lambda tính giá trị từ memory của function. | Bạn không thể khiến Lambda bỏ qua mặc định này, trừ trên Lambda Managed Instances. Trên đó, đưa vào `-Xmx` hoặc `-XX:MaxHeapSize`. |
| `-XX:+UseSerialGC` | Trừ khi `JAVA_TOOL_OPTIONS` chọn một garbage collector | Một option chọn garbage collector khác, như `-XX:+UseParallelGC` hoặc `-XX:+UseG1GC` |
| `-XX:AOTCache=/var/lang/app.aot` | Khi function không dùng SnapStart, provisioned concurrency hoặc Lambda Managed Instances | `-XX:AOTCache=`, `-XX:AOTCacheOutput`, `-XX:SharedArchiveFile=` hoặc `-XX:ArchiveClassesAtExit=` |
| `-XX:+TieredCompilation -XX:TieredStopAtLevel=1` | Khi function không dùng SnapStart, provisioned concurrency hoặc Lambda Managed Instances | `-XX:+TieredCompilation` hoặc `-XX:-TieredCompilation`. Riêng `-XX:TieredStopAtLevel` một mình thì không có tác dụng. |

Bảng sau liệt kê JVM option mặc định mà Lambda thêm ở runtime Java 17 và Java 21, và những gì cần đưa vào `JAVA_TOOL_OPTIONS` để Lambda bỏ qua từng cái.

**JVM option mặc định ở runtime Java 17 và Java 21**

| Option mặc định | Để Lambda bỏ qua, đưa vào `JAVA_TOOL_OPTIONS` |
| --- | --- |
| `-XX:MaxHeapSize=<calculated-value>` | Không thể khiến Lambda bỏ qua mặc định này bằng `JAVA_TOOL_OPTIONS`. Để tự đặt kích thước heap tối đa, dùng wrapper script. Xem [mục 3](#3-đặt-kích-thước-heap-tối-đa-ở-runtime-java-21-trở-về-trước). |
| Agent vá Log4j (`-javaagent`). Chỉ có ở runtime `java17` (Amazon Linux 2) và `java21`. | Không thể khiến Lambda bỏ qua mặc định này bằng `JAVA_TOOL_OPTIONS`. Để tắt bản vá, đặt `AWS_LAMBDA_DISABLE_CVE_2021_44228_PROTECTION` thành `true`. Xem [mục 4](#4-bản-vá-log4j-cho-log4shell). |
| `-XX:+UseSerialGC` | Một option chọn garbage collector khác, như `-XX:+UseParallelGC` hoặc `-XX:+UseG1GC` |
| `-Xshare:on -XX:SharedArchiveFile=/var/lang/lib/server/runtime.jsa` | Không thể khiến Lambda bỏ qua mặc định này. Lambda bỏ qua `-Xshare:off` và `-XX:SharedArchiveFile` trong `JAVA_TOOL_OPTIONS`. |
| `-XX:+TieredCompilation -XX:TieredStopAtLevel=1` | `-XX:+TieredCompilation` hoặc `-XX:-TieredCompilation`. Riêng `-XX:TieredStopAtLevel` một mình thì không có tác dụng. |

Bảng sau liệt kê JVM option mặc định mà Lambda thêm ở runtime Java 8 và Java 11, và những gì cần đưa vào `JAVA_TOOL_OPTIONS` để Lambda bỏ qua từng cái. Các mặc định này giống nhau trên Amazon Linux 2 và AL2023, trừ agent vá Log4j. Ở các runtime này, Lambda còn đặt kích thước metaspace tối đa (`-XX:MaxMetaspaceSize`) và kích thước code cache tối đa (`-XX:ReservedCodeCacheSize`).

**JVM option mặc định ở runtime Java 8 và Java 11**

| Option mặc định | Để Lambda bỏ qua, đưa vào `JAVA_TOOL_OPTIONS` |
| --- | --- |
| `-XX:MaxHeapSize=<calculated-value>` | Không thể khiến Lambda bỏ qua mặc định này bằng `JAVA_TOOL_OPTIONS`. Để tự đặt kích thước heap tối đa, dùng wrapper script. Xem [mục 3](#3-đặt-kích-thước-heap-tối-đa-ở-runtime-java-21-trở-về-trước). |
| `-XX:+UseSerialGC` | Không thể thay garbage collector ở các runtime này. |
| `-Xshare:on`. Ở Java 11, Lambda còn thêm `-XX:SharedArchiveFile=/var/lang/lib/server/runtime.jsa`. | Không thể khiến Lambda bỏ qua mặc định này. Lambda bỏ qua `-Xshare:off` trong `JAVA_TOOL_OPTIONS`. |
| `-XX:-TieredCompilation` | `-XX:+TieredCompilation`, để bật tiered compilation |
| Agent vá Log4j (`-javaagent`). Chỉ có ở các runtime Amazon Linux 2 (`java8.al2` và `java11`). | Không thể khiến Lambda bỏ qua mặc định này bằng `JAVA_TOOL_OPTIONS`. Để tắt bản vá, đặt `AWS_LAMBDA_DISABLE_CVE_2021_44228_PROTECTION` thành `true`. Xem [mục 4](#4-bản-vá-log4j-cho-log4shell). |

Các ví dụ sau cho thấy cách dùng `JAVA_TOOL_OPTIONS` để điều chỉnh mặc định của Lambda.

### 1.1 Ví dụ: Tùy chỉnh tiered compilation

Tiered compilation là một tính năng của Java virtual machine (JVM). Bạn có thể dùng các thiết lập tiered compilation cụ thể để tận dụng tốt nhất các just-in-time (JIT) compiler của JVM. Thông thường, C1 compiler được tối ưu cho thời gian khởi động nhanh. C2 compiler được tối ưu cho hiệu năng tổng thể tốt nhất, nhưng cũng dùng nhiều memory hơn và mất nhiều thời gian hơn để đạt được điều đó.

Tiered compilation có 5 level. Ở level 0, JVM thông dịch Java byte code. Ở level 4, JVM dùng C2 compiler để phân tích dữ liệu profiling thu thập trong lúc ứng dụng khởi động. Theo thời gian, nó theo dõi việc sử dụng code để xác định các tối ưu tốt nhất.

Tùy chỉnh level của tiered compilation có thể giúp bạn tinh chỉnh hiệu năng Java function. Với các function nhỏ chạy nhanh, đặt tiered compilation ở level 1 có thể cải thiện hiệu năng cold start, vì JVM dùng C1 compiler. Thiết lập này nhanh chóng tạo ra native code đã tối ưu, nhưng không sinh dữ liệu profiling và không bao giờ dùng C2 compiler. Với các function lớn hơn, tính toán nặng, đặt tiered compilation ở level 4 sẽ tối đa hóa hiệu năng tổng thể. Đổi lại, nó tốn thêm memory và thêm công việc tối ưu trong các invocation đầu tiên, sau khi Lambda cấp phát mỗi execution environment.

Với Java 8 và Java 11, Lambda tắt tiered compilation theo mặc định (`-XX:-TieredCompilation`), nên JVM chỉ dùng C2 compiler. Để bật tiered compilation, đưa `-XX:+TieredCompilation` vào `JAVA_TOOL_OPTIONS`. Với Java 17 và Java 21, Lambda cấu hình JVM dừng tiered compilation ở level 1 theo mặc định. Từ Java 25, Lambda vẫn dừng tiered compilation ở level 1 theo mặc định, trừ khi function dùng SnapStart, provisioned concurrency hoặc Lambda Managed Instances. Trong các trường hợp này, JVM dùng thiết lập tiered compilation mặc định của nó. Ở runtime Java 25, nếu bạn đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS`, Lambda không áp dụng mặc định này.

Điều này cải thiện hiệu năng cho SnapStart và provisioned concurrency mà không làm cold start chậm đi, vì trong các trường hợp này tiered compilation diễn ra bên ngoài luồng invoke. Để tận dụng tối đa lợi ích này, bạn có thể dùng priming: chạy các nhánh code trong lúc khởi tạo function để kích hoạt JIT compilation trước khi Lambda chụp SnapStart snapshot, hoặc khi Lambda cấp phát trước execution environment cho provisioned concurrency. Xem thêm bài viết trên AWS Compute Blog: [Optimizing cold start performance of AWS Lambda using advanced priming strategies with SnapStart](https://aws.amazon.com/blogs/compute/optimizing-cold-start-performance-of-aws-lambda-using-advanced-priming-strategies-with-snapstart/).

**Để tùy chỉnh tiered compilation (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) trong Lambda console.
2. Chọn Java function bạn muốn tùy chỉnh tiered compilation.
3. Chọn tab **Configuration**, rồi chọn **Environment variables** ở menu bên trái.
4. Chọn **Edit**.
5. Chọn **Add environment variable**.
6. Ở key, nhập `JAVA_TOOL_OPTIONS`. Ở value, nhập `-XX:+TieredCompilation -XX:TieredStopAtLevel=1`.

   ![Thêm environment variable JAVA_TOOL_OPTIONS bằng Lambda console.](https://docs.aws.amazon.com/lambda/latest/dg/images/java-tool-options-tiered-compilation.png)

7. Chọn **Save**.

Ở mọi Java runtime, `-XX:TieredStopAtLevel` một mình không có tác dụng. Để đổi level, hãy đưa cả `-XX:+TieredCompilation` vào `JAVA_TOOL_OPTIONS`, ví dụ `-XX:+TieredCompilation -XX:TieredStopAtLevel=4`.

> **Lưu ý**
>
> Bạn cũng có thể dùng Lambda SnapStart để giảm vấn đề cold start. SnapStart dùng các snapshot đã cache của execution environment để cải thiện đáng kể hiệu năng khởi động. Để biết thêm về tính năng, giới hạn và các Region được hỗ trợ, xem [Improving startup performance with Lambda SnapStart](03-13-00-snapstart.md).

### 1.2 Ví dụ: Tùy chỉnh hành vi GC bằng JAVA_TOOL_OPTIONS

Ở mọi Java runtime, Lambda dùng [Serial](https://docs.oracle.com/en/java/javase/18/gctuning/available-collectors.html#GUID-45794DA6-AB96-4856-A96D-FDE5F7DEE498) garbage collector (GC) theo mặc định, như mô tả trong tài liệu Java của Oracle. Ở runtime Java 17 trở lên, bạn có thể chọn garbage collector khác bằng cách thêm một option vào `JAVA_TOOL_OPTIONS`. Các lựa chọn gồm Parallel GC, G1 GC và [Shenandoah GC](https://wiki.openjdk.org/display/shenandoah/Main) (mô tả trên OpenJDK Wiki). Khi `JAVA_TOOL_OPTIONS` chọn một garbage collector, Lambda không thêm `-XX:+UseSerialGC`. Ở runtime Java 25, Lambda cũng không thêm `-XX:+UseSerialGC` nếu bạn đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Bạn không thể thay garbage collector ở runtime Java 8 và Java 11.

Ví dụ, nếu workload dùng nhiều memory và nhiều CPU, hãy cân nhắc dùng Parallel GC để có hiệu năng tốt hơn. Bạn làm việc này bằng cách nối thêm nội dung sau vào giá trị của environment variable `JAVA_TOOL_OPTIONS`:

```text
-XX:+UseParallelGC
```

Nếu workload có nhiều object sống ngắn, bạn có thể giảm được lượng memory tiêu thụ bằng cách bật generational mode của Shenandoah garbage collector, được giới thiệu trong Java 25. Để làm vậy, nối thêm nội dung sau vào giá trị của environment variable `JAVA_TOOL_OPTIONS`:

```text
-XX:+UseShenandoahGC -XX:ShenandoahGCMode=generational
```

**💡 Giải thích thêm**

| | C1 compiler | C2 compiler |
| --- | --- | --- |
| Mạnh ở | Khởi động nhanh | Hiệu năng tổng thể tốt nhất |
| Đổi lại | Không sinh dữ liệu profiling | Tốn memory và thời gian hơn |
| Thiết lập | Dừng ở level 1 | Level 4 |
| Hợp với | Function nhỏ, chạy nhanh | Function lớn, tính toán nặng |

## 2. Thay các JVM option mặc định bằng AWS_LAMBDA_JAVA_TOOL_OPTIONS

**📘 Theo docs AWS**

Ở runtime Java 25, bạn có thể dùng environment variable `AWS_LAMBDA_JAVA_TOOL_OPTIONS` để toàn quyền kiểm soát các JVM option. Khi bạn đặt biến này, Lambda truyền giá trị cho JVM dưới tên `JAVA_TOOL_OPTIONS`, đúng nguyên văn bạn nhập. Lambda không thêm bất kỳ option tinh chỉnh mặc định nào liệt kê ở [mục 1](#1-hiểu-environment-variable-java_tool_options), kể cả kích thước heap tối đa.

Dùng `AWS_LAMBDA_JAVA_TOOL_OPTIONS` khi bạn cần đặt một option mà `JAVA_TOOL_OPTIONS` không ghi đè được, như `-Xmx`. Nếu bạn muốn giữ mặc định của Lambda và chỉ thay đổi một vài cái, hãy dùng `JAVA_TOOL_OPTIONS`.

Trên Lambda Managed Instances ở runtime Java 25, Lambda chỉ thêm `-XX:MaxHeapSize` và `-XX:+UseSerialGC`. `JAVA_TOOL_OPTIONS` có thể ghi đè cả hai mặc định này. Để đặt kích thước heap, đưa vào `-Xmx` hoặc `-XX:MaxHeapSize`. Để thay Serial GC, chọn garbage collector khác. Bạn không cần `AWS_LAMBDA_JAVA_TOOL_OPTIONS` trên Lambda Managed Instances, nhưng nếu dùng thì nó hoạt động như nhau.

### 2.1 AWS_LAMBDA_JAVA_TOOL_OPTIONS hoạt động như thế nào

Khi bạn đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS`, runtime hoạt động như sau:

- Lambda truyền giá trị của `AWS_LAMBDA_JAVA_TOOL_OPTIONS` cho JVM dưới tên `JAVA_TOOL_OPTIONS`. Code function và wrapper script của bạn thấy `JAVA_TOOL_OPTIONS` mang giá trị này. Nó thay thế mọi giá trị `JAVA_TOOL_OPTIONS` bạn đã đặt.
- Nếu bạn đặt cả `AWS_LAMBDA_JAVA_TOOL_OPTIONS` và `JAVA_TOOL_OPTIONS`, Lambda dùng `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Lambda bỏ qua `JAVA_TOOL_OPTIONS` và ghi một cảnh báo vào log. Xem ví dụ cảnh báo ở [mục 2.3](#23-cảnh-báo-khi-đặt-cả-hai-biến).
- Lambda không áp dụng option tinh chỉnh mặc định nào cho kích thước heap, garbage collector, AOT cache và tiered compilation. Lambda vẫn thêm một vài option mà runtime cần để chạy. `AWS_LAMBDA_JAVA_TOOL_OPTIONS` không thể thay đổi các option này.
- Nếu bạn đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS` thành giá trị rỗng, Lambda coi như biến đã được đặt và không thêm các option tinh chỉnh mặc định. JVM dùng mặc định của chính nó.
- Nếu bạn dùng `AWS_LAMBDA_JAVA_TOOL_OPTIONS`, hãy thêm các agent option, như `-javaagent`, vào chính biến này. Lambda bỏ qua `JAVA_TOOL_OPTIONS` khi `AWS_LAMBDA_JAVA_TOOL_OPTIONS` được đặt. Nếu bạn chỉ cần thêm agent, hãy thêm nó vào `JAVA_TOOL_OPTIONS` và giữ mặc định của Lambda.
- `AWS_LAMBDA_JAVA_TOOL_OPTIONS` chỉ hoạt động ở Java 25. Nó hoạt động trong managed runtime `java25`. Nó cũng hoạt động trong container image build từ base image `public.ecr.aws/lambda/java:25`, phiên bản `25.2026.10.31.02` trở lên, dùng entry point mặc định của image. Runtime Java 21 trở về trước bỏ qua biến này.

> **Quan trọng**
>
> Khi bạn bỏ các mặc định của Lambda, hiệu năng của function có thể thay đổi. Hãy đưa vào từng option mặc định mà bạn muốn giữ. Test function trước khi dùng thiết lập mới ở production.
>
> Mặc định của chính JVM có thể khác rất nhiều so với mặc định của Lambda. Ví dụ, nếu bạn đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS` thành giá trị rỗng, JVM có thể dùng garbage collector khác và kích thước heap tối đa nhỏ hơn nhiều.
>
> Nếu bạn đặt `-Xmx`, hãy chừa đủ memory của function bên ngoài heap cho phần non-heap. Non-heap memory gồm metaspace, code cache, thread stack, direct buffer và agent. Nếu không, function có thể hết memory. Để giới hạn metaspace và code cache, bạn có thể dùng `-XX:MaxMetaspaceSize` và `-XX:ReservedCodeCacheSize`.

### 2.2 Đặt AWS_LAMBDA_JAVA_TOOL_OPTIONS

Giá trị ví dụ sau của `AWS_LAMBDA_JAVA_TOOL_OPTIONS` dành cho function có 8.192 MB memory và không dùng SnapStart, provisioned concurrency hay Lambda Managed Instances.

```text
-Xmx6144m -XX:+UseSerialGC -XX:AOTCache=/var/lang/app.aot -XX:+TieredCompilation -XX:TieredStopAtLevel=1
```

Trong ví dụ này, `-Xmx6144m` đặt kích thước heap tối đa là 6.144 MB. Như vậy còn 2.048 MB memory của function nằm ngoài heap, dành cho phần non-heap. Các option còn lại giữ mặc định của Lambda cho function này: Serial garbage collector, AOT cache của runtime, và tiered compilation dừng ở level 1.

**Để đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS` (console)**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) trong Lambda console.
2. Chọn một function Java 25.
3. Chọn tab **Configuration**, rồi chọn **Environment variables** ở menu bên trái.
4. Chọn **Edit**.
5. Chọn **Add environment variable**.
6. Ở key, nhập `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Ở value, nhập các JVM option bạn muốn, như giá trị ví dụ ở trên.
7. Chọn **Save**.

Để đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS` bằng AWS CLI, chạy lệnh `update-function-configuration`.

```bash
aws lambda update-function-configuration \
  --function-name my-function \
  --environment '{"Variables":{"AWS_LAMBDA_JAVA_TOOL_OPTIONS":"-Xmx6144m -XX:+UseSerialGC -XX:AOTCache=/var/lang/app.aot -XX:+TieredCompilation -XX:TieredStopAtLevel=1"}}'
```

> **Lưu ý**
>
> Tùy chọn `--environment` thay thế toàn bộ environment variable hiện có của function. Để giữ các biến hiện có, hãy đưa chúng vào lệnh. Xem thêm [Working with Lambda environment variables](03-07-08-00-configuration-envvars.md).

Để quay về các JVM option mặc định của Lambda, xóa environment variable `AWS_LAMBDA_JAVA_TOOL_OPTIONS` khỏi function.

### 2.3 Cảnh báo khi đặt cả hai biến

Nếu bạn đặt cả `AWS_LAMBDA_JAVA_TOOL_OPTIONS` và `JAVA_TOOL_OPTIONS`, Lambda ghi cảnh báo sau vào log của function:

```text
Warning: Both JAVA_TOOL_OPTIONS and AWS_LAMBDA_JAVA_TOOL_OPTIONS are set. Only AWS_LAMBDA_JAVA_TOOL_OPTIONS will be used when setting JVM startup arguments. Please migrate your JAVA_TOOL_OPTIONS configuration to AWS_LAMBDA_JAVA_TOOL_OPTIONS.
```

## 3. Đặt kích thước heap tối đa ở runtime Java 21 trở về trước

**📘 Theo docs AWS**

Ở runtime Java 21 trở về trước, Lambda bỏ qua `-Xmx` và `-XX:MaxHeapSize` trong `JAVA_TOOL_OPTIONS`. Để tự đặt kích thước heap tối đa, hãy dùng wrapper script. Lambda truyền kích thước heap tối đa cho JVM dưới dạng một tham số duy nhất, `-XX:MaxHeapSize=<value>k`. Wrapper script sau thay tham số này bằng giá trị của environment variable `HEAP_SIZE`. Nếu `HEAP_SIZE` không được đặt, script truyền các tham số đi nguyên vẹn.

```bash
#!/bin/bash

# Replace the maximum heap size that Lambda sets with the value of HEAP_SIZE (for example, 1024m)
args=()
for arg in "$@"; do
  [[ -n "$HEAP_SIZE" && "$arg" == -XX:MaxHeapSize=* ]] && arg="-XX:MaxHeapSize=$HEAP_SIZE"
  args+=("$arg")
done

exec "${args[@]}"
```

**Để đặt kích thước heap tối đa bằng wrapper script**

1. Lưu script trên vào file tên `heap_wrapper`.
2. Cấp quyền thực thi cho script.

```bash
chmod +x heap_wrapper
```

3. Tạo file .zip có `heap_wrapper` ở gốc. Lambda giải nén layer vào `/opt`, nên đường dẫn script là `/opt/heap_wrapper`.

```bash
zip heap-layer.zip heap_wrapper
```

4. Publish file .zip thành một layer.

```bash
aws lambda publish-layer-version \
  --layer-name heap-wrapper \
  --zip-file fileb://heap-layer.zip
```

5. Thêm layer vào function. Dùng ARN của layer version từ output của lệnh trước.

```bash
aws lambda update-function-configuration \
  --function-name my-function \
  --layers arn:aws:lambda:us-east-1:123456789012:layer:heap-wrapper:1
```

6. Đặt environment variable `AWS_LAMBDA_EXEC_WRAPPER` thành `/opt/heap_wrapper`, và đặt `HEAP_SIZE` thành kích thước heap tối đa bạn muốn.

```bash
aws lambda update-function-configuration \
  --function-name my-function \
  --environment '{"Variables":{"AWS_LAMBDA_EXEC_WRAPPER":"/opt/heap_wrapper","HEAP_SIZE":"1024m"}}'
```

> **Lưu ý**
>
> Tùy chọn `--environment` thay thế toàn bộ environment variable hiện có của function. Để giữ các biến hiện có, hãy đưa chúng vào lệnh.

`Runtime.maxMemory()` báo giá trị hơi nhỏ hơn kích thước heap bạn đặt. Đây là điều bình thường với Serial garbage collector.

> **Quan trọng**
>
> Hãy chừa đủ memory của function bên ngoài heap cho phần non-heap. Non-heap memory gồm metaspace, code cache, thread stack, direct buffer và agent. Nếu không, function có thể hết memory.

Wrapper script này cũng hoạt động ở runtime Java 25, nhưng ở Java 25 hãy dùng `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Script không có tác dụng khi `AWS_LAMBDA_JAVA_TOOL_OPTIONS` được đặt, vì khi đó Lambda không truyền `-XX:MaxHeapSize`. Để biết thêm về wrapper script, xem [Wrapper scripts](03-05-03-runtimes-modify.md).

## 4. Bản vá Log4j cho Log4Shell

**📘 Theo docs AWS**

Các Lambda runtime sau có kèm bản vá để giảm thiểu lỗ hổng Log4Shell (CVE-2021-44228) trong Log4j, một logging framework Java phổ biến:

- Các runtime Amazon Linux 2 cho Java 8 (`java8.al2`), Java 11 (`java11`) và Java 17 (`java17`)
- Runtime Java 21 (`java21`)

Bản vá này làm tăng chi phí hiệu năng khi cold start. Nếu bạn đang dùng phiên bản Log4j đã được vá (2.17.0 trở lên), bạn có thể tắt bản vá này để cải thiện hiệu năng cold start. Để tắt, đặt environment variable `AWS_LAMBDA_DISABLE_CVE_2021_44228_PROTECTION` thành `true`.

Các runtime AL2023 cho Java 8, Java 11 và Java 17 (`java8.al2023`, `java11.al2023` và `java17.al2023`) không có bản vá này. Nếu bạn dùng các runtime này, hãy kiểm tra để chắc chắn bạn dùng Log4j phiên bản 2.17.0 trở lên.

Từ Java 25, Lambda runtime không còn kèm bản vá Log4Shell. Bạn phải tự kiểm tra rằng mình đang dùng Log4j phiên bản 2.17.0 trở lên.

## 5. Ahead-of-time (AOT) cache và CDS cache

**📘 Theo docs AWS**

Từ Java 25, Lambda runtime có kèm một ahead-of-time (AOT) cache cho Java runtime interface client (RIC). RIC là thành phần của runtime, chủ động poll event từ Lambda Runtime API. AOT cache cải thiện hiệu năng cold start.

AOT cache gắn với một bản build JVM cụ thể. Khi Lambda cập nhật managed runtime, nó cũng cập nhật AOT cache cho RIC. Tuy nhiên, nếu bạn deploy AOT cache của riêng mình, một lần cập nhật runtime có thể làm chúng mất hiệu lực hoặc gây hành vi không mong muốn. Vì vậy, chúng tôi đặc biệt khuyến nghị không dùng AOT cache với managed runtime. Để dùng AOT cache, hãy deploy function dưới dạng container image.

Bạn không thể dùng AOT cache cùng với Class Data Sharing (CDS) cache. Nếu bạn deploy CDS cache trong Lambda function, Lambda sẽ tắt AOT cache.

Ở runtime Java 25, nếu bạn đặt `AWS_LAMBDA_JAVA_TOOL_OPTIONS`, Lambda không áp dụng option mặc định `-XX:AOTCache=/var/lang/app.aot` cho AOT cache của RIC. Để giữ AOT cache này, hãy đưa option đó vào `AWS_LAMBDA_JAVA_TOOL_OPTIONS`. Xem thêm [mục 2](#2-thay-các-jvm-option-mặc-định-bằng-aws_lambda_java_tool_options).

**💡 Giải thích thêm**

Chọn cách làm nào:

| Bạn muốn | Java 25 | Java 21 trở về trước |
| --- | --- | --- |
| Đổi tiered compilation, thêm agent | `JAVA_TOOL_OPTIONS` | `JAVA_TOOL_OPTIONS` |
| Đổi garbage collector | `JAVA_TOOL_OPTIONS` | `JAVA_TOOL_OPTIONS` (chỉ Java 17 và 21) |
| Tự đặt heap tối đa | `AWS_LAMBDA_JAVA_TOOL_OPTIONS` | Wrapper script |
