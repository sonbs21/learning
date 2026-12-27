# Handling uniqueness with Lambda SnapStart

> Nguồn: **AWS Lambda Developer Guide — Handling uniqueness with Lambda SnapStart**
> <https://docs.aws.amazon.com/lambda/latest/dg/snapstart-uniqueness.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

> **Phần đã lược:** các tab Python và .NET của những ví dụ code; chỉ giữ Java.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Tránh lưu trạng thái phụ thuộc vào tính duy nhất trong lúc khởi tạo](#1-tránh-lưu-trạng-thái-phụ-thuộc-vào-tính-duy-nhất-trong-lúc-khởi-tạo)
2. [Dùng bộ sinh số giả ngẫu nhiên an toàn về mật mã (CSPRNG)](#2-dùng-bộ-sinh-số-giả-ngẫu-nhiên-an-toàn-về-mật-mã-csprng)
   - [2.1. Phiên bản thư viện tối thiểu được hỗ trợ](#21-phiên-bản-thư-viện-tối-thiểu-được-hỗ-trợ)
3. [Công cụ quét SnapStart (chỉ Java)](#3-công-cụ-quét-snapstart-chỉ-java)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Khi số invocation tăng lên trên một function dùng SnapStart, Lambda dùng một snapshot đã khởi tạo duy nhất để khôi phục nhiều execution environment. Nếu code khởi tạo của bạn sinh ra nội dung duy nhất được đưa vào snapshot, nội dung đó có thể không còn duy nhất khi được dùng lại ở nhiều execution environment. Để giữ tính duy nhất khi dùng SnapStart, bạn phải sinh nội dung duy nhất sau khi khởi tạo. Điều này gồm ID duy nhất, secret duy nhất và entropy dùng để sinh số giả ngẫu nhiên.

Chúng tôi khuyến nghị các best practice sau để giúp bạn giữ tính duy nhất trong code. Với các function Java, Lambda còn cung cấp một [công cụ quét SnapStart](#3-công-cụ-quét-snapstart-chỉ-java) mã nguồn mở để giúp kiểm tra code giả định tính duy nhất. Nếu bạn sinh dữ liệu duy nhất trong giai đoạn khởi tạo, bạn có thể dùng một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) để khôi phục tính duy nhất. Với runtime hook, bạn có thể chạy code cụ thể ngay trước khi Lambda chụp snapshot hoặc ngay sau khi Lambda khôi phục function từ snapshot.

## 1. Tránh lưu trạng thái phụ thuộc vào tính duy nhất trong lúc khởi tạo

**📘 Theo docs AWS**

Trong [giai đoạn khởi tạo](03-01-01-02-lambda-runtime-environment.md) của Event Function, hãy tránh cache dữ liệu vốn phải là duy nhất, như sinh một ID duy nhất để ghi log hoặc đặt seed cho các hàm ngẫu nhiên. Thay vào đó, chúng tôi khuyến nghị bạn sinh dữ liệu duy nhất hoặc đặt seed cho các hàm ngẫu nhiên bên trong function handler, hoặc dùng một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md).

Các ví dụ sau minh họa cách sinh một UUID trong handler của Event Function.

**Java**

**Ví dụ – Sinh một ID duy nhất trong Event Function handler**

```java
import java.util.UUID;
  public class Handler implements RequestHandler<String, String> {
    private static UUID uniqueSandboxId = null;
    @Override
    public String handleRequest(String event, Context context) {
      if (uniqueSandboxId == null)
        uniqueSandboxId = UUID.randomUUID();
      System.out.println("Unique Sandbox Id: " + uniqueSandboxId);
      return "Hello, World!";
    }
  }
```

**💡 Giải thích thêm**

| Cách viết | Mỗi execution environment có ID riêng không |
| --- | --- |
| `private static final UUID ID = UUID.randomUUID();` | Không. Giá trị nằm trong snapshot, mọi environment khôi phục đều dùng chung |
| `if (uniqueSandboxId == null) uniqueSandboxId = UUID.randomUUID();` trong handler | Có. Lúc chụp snapshot giá trị còn là `null`, tới invocation đầu tiên mới sinh |

Mẫu trên bỏ qua phần import của `RequestHandler` và `Context` (package `com.amazonaws.services.lambda.runtime`).

## 2. Dùng bộ sinh số giả ngẫu nhiên an toàn về mật mã (CSPRNG)

**📘 Theo docs AWS**

Khi SnapStart được bật, Lambda chụp một snapshot của execution environment gồm toàn bộ bộ nhớ của ứng dụng và hệ thống. Điều này có nghĩa là trạng thái bên trong của mọi bộ sinh số ngẫu nhiên (RNG) được giữ đúng như tại thời điểm chụp snapshot, cùng với mọi byte ngẫu nhiên mà ứng dụng hoặc các dependency của nó đã sinh và lưu trong buffer bộ nhớ.

Khi Lambda khôi phục một execution environment từ snapshot, nó đặt lại seed cho bộ sinh số ngẫu nhiên của kernel từ `/dev/random` và `/dev/urandom` với entropy mới. Phần mềm đọc số ngẫu nhiên trực tiếp từ các thiết bị này giữ được tính ngẫu nhiên với SnapStart.

Nếu ứng dụng của bạn phụ thuộc vào tính ngẫu nhiên, chúng tôi khuyến nghị bạn dùng các bộ sinh số ngẫu nhiên an toàn về mật mã (CSPRNG). Ngoài OpenSSL do AL cung cấp, các Lambda managed runtime hỗ trợ SnapStart (Java phiên bản 11+, Python phiên bản 3.12+ và .NET phiên bản 8+) có sẵn các CSPRNG sau:

- **Java:** `new java.security.SecureRandom()`, dùng thuật toán `NativePRNG`. Các thuật toán `DRBG` và `SHA1PRNG` (ví dụ, `SecureRandom.getInstance("DRBG")`) không đảm bảo giá trị duy nhất khi Lambda khôi phục function của bạn từ snapshot.
- **Python:** `random.SystemRandom`
- **.NET:** `System.Security.Cryptography.RandomNumberGenerator`

> **Lưu ý**
>
> Với [Go Lambda runtime](https://docs.aws.amazon.com/lambda/latest/dg/lambda-golang.html), không cần thay đổi gì nếu function của bạn dùng `crypto/rand` của thư viện chuẩn, vốn mặc định tương thích với SnapStart.

Khi bạn đóng gói function dưới dạng container image, base image của bạn quyết định khả năng tương thích về tính duy nhất với SnapStart:

- **Lambda base image cho một managed runtime** (Java phiên bản 11+, Python phiên bản 3.12+ và .NET phiên bản 8+) – Tương thích với SnapStart như mô tả ở trên.
- **Base image provided.al2023** – Tương thích nếu runtime của ngôn ngữ lập trình lấy entropy từ `/dev/random`, `/dev/urandom`, hoặc bản build OpenSSL tương thích với SnapStart (openssl-snapsafe-libs) có trong [danh sách package của Amazon Linux 2023](https://docs.aws.amazon.com/linux/al2023/release-notes/all-packages.html). Nếu runtime của bạn dựa vào các nguồn entropy khác, hãy làm theo các bước mô tả ở phần "Base image của riêng bạn" bên dưới.
- **Base image của riêng bạn** – Rà soát các thư viện mật mã của bạn và dùng một [runtime hook](03-13-03-00-snapstart-runtime-hooks.md) sau khi khôi phục để bỏ mọi trạng thái bộ sinh số ngẫu nhiên (RNG) đã cache hoặc các byte ngẫu nhiên trong buffer, đảm bảo thư viện đọc entropy mới từ hệ thống sau khi khôi phục. Ví dụ, các function Rust dùng `rand::rngs::ThreadRng` phải gọi `reseed()` sau khi khôi phục. Chúng tôi khuyến nghị bạn build bằng Lambda base image bất cứ khi nào có thể. Cụ thể, nếu base image của bạn có phiên bản OpenSSL riêng hoặc một bản fork của OpenSSL (như BoringSSL hoặc LibreSSL), hãy chuyển sang base image provided.al2023, vốn có bản build OpenSSL tương thích với SnapStart (openssl-snapsafe-libs), hoặc dùng [AWS libcrypto (AWS-LC)](#21-phiên-bản-thư-viện-tối-thiểu-được-hỗ-trợ).

### 2.1. Phiên bản thư viện tối thiểu được hỗ trợ

**📘 Theo docs AWS**

Các thư viện mật mã của AWS tự động giữ tính ngẫu nhiên với SnapStart bắt đầu từ các phiên bản tối thiểu trong bảng sau. Nếu bạn dùng các thư viện này với Lambda Event Function, hãy đảm bảo dùng các phiên bản tối thiểu sau hoặc mới hơn:

| Thư viện | Phiên bản tối thiểu được hỗ trợ (x86) | Phiên bản tối thiểu được hỗ trợ (ARM) |
| --- | --- | --- |
| AWS libcrypto (AWS-LC) | 1.16.0 | 1.30.0 |
| AWS libcrypto FIPS | 2.0.13 | 2.0.13 |

Nếu bạn đóng gói các thư viện mật mã ở trên cùng Lambda Event Function dưới dạng dependency bắc cầu thông qua các thư viện sau, hãy đảm bảo dùng các phiên bản tối thiểu sau hoặc mới hơn:

| Thư viện | Phiên bản tối thiểu được hỗ trợ (x86) | Phiên bản tối thiểu được hỗ trợ (ARM) |
| --- | --- | --- |
| AWS SDK for Java 2.x | 2.23.20 | 2.26.12 |
| AWS Common Runtime for Java | 0.29.8 | 0.29.25 |
| Amazon Corretto Crypto Provider | 2.4.1 | 2.4.1 |
| Amazon Corretto Crypto Provider FIPS | 2.4.1 | 2.4.1 |

Các ví dụ sau minh họa cách dùng CSPRNG để đảm bảo các dãy số duy nhất ngay cả khi function được khôi phục từ snapshot.

**Java**

**Ví dụ – java.security.SecureRandom**

```java
import java.security.SecureRandom;
  public class Handler implements RequestHandler<String, String> {
    private static SecureRandom rng = new SecureRandom();
    @Override
    public String handleRequest(String event, Context context) {
      for (int i = 0; i < 10; i++) {
        System.out.println(rng.next());
      }
      return "Hello, World!";
    }
  }
```

**💡 Giải thích thêm**

- **Mẫu trên không biên dịch được:** `SecureRandom` không có method `next()` không tham số. Đổi `rng.next()` thành `rng.nextInt()`:

  ```java
  System.out.println(rng.nextInt());
  ```

- `SecureRandom` được phép để là field `static` (tạo lúc khởi tạo) vì `NativePRNG` đọc từ nguồn ngẫu nhiên của hệ thống, thứ được Lambda đặt lại seed khi khôi phục.
- `java.util.Random` thì khác: nó là bộ sinh thường, giữ seed trong bộ nhớ, nên nếu tạo lúc khởi tạo thì mọi environment khôi phục sẽ cho cùng một dãy số.

## 3. Công cụ quét SnapStart (chỉ Java)

**📘 Theo docs AWS**

Lambda cung cấp một công cụ quét cho Java để giúp bạn kiểm tra code giả định tính duy nhất. Công cụ quét SnapStart là một plugin [SpotBugs](https://spotbugs.github.io/) mã nguồn mở, chạy phân tích tĩnh dựa trên một bộ quy tắc. Công cụ này giúp nhận ra các đoạn code có thể phá vỡ các giả định về tính duy nhất. Để xem hướng dẫn cài đặt và danh sách các phép kiểm tra mà công cụ thực hiện, xem repository [aws-lambda-snapstart-java-rules](https://github.com/aws/aws-lambda-snapstart-java-rules) trên GitHub.

Để tìm hiểu thêm về việc xử lý tính duy nhất với SnapStart, xem [Starting up faster with AWS Lambda SnapStart](https://aws.amazon.com/blogs/compute/starting-up-faster-with-aws-lambda-snapstart/) trên AWS Compute Blog.
