# Vì sao Field Injection không được khuyến khích?

> Nguồn: [Baeldung – Why Is Field Injection Not Recommended?](https://www.baeldung.com/java-spring-field-injection-cons) (tác giả: Ana Peterlić, cập nhật lần cuối: 11/05/2024)

## 1. Tổng quan

Khi chạy công cụ phân tích code trong IDE, nó có thể đưa ra cảnh báo **"Field injection is not recommended"** đối với các field được gắn annotation `@Autowired`.

Trong bài này, chúng ta sẽ tìm hiểu **vì sao field injection không được khuyến khích** và có thể dùng những cách thay thế nào.

## 2. Dependency Injection

Quá trình mà các đối tượng sử dụng các đối tượng phụ thuộc của chúng **mà không cần tự định nghĩa hay tự tạo ra** chúng được gọi là **dependency injection**. Đây là một trong những chức năng cốt lõi của Spring Framework.

Ta có thể inject các đối tượng phụ thuộc theo ba cách:

- Constructor injection
- Setter injection
- Field injection

Cách thứ ba là **inject dependency trực tiếp vào class bằng annotation `@Autowired`**. Dù có thể là cách đơn giản nhất, ta cần hiểu rằng nó có thể gây ra một số vấn đề tiềm ẩn.

Hơn nữa, **ngay cả tài liệu chính thức của Spring cũng không còn liệt kê field injection** là một trong các lựa chọn DI.

## 3. An toàn với null (Null-Safety)

Field injection tạo ra **nguy cơ `NullPointerException`** nếu các dependency không được khởi tạo đúng cách.

Hãy định nghĩa class `EmailService` và thêm dependency `EmailValidator` bằng field injection:

```java
@Service
public class EmailService {

    @Autowired
    private EmailValidator emailValidator;
}
```

Bây giờ, thêm method `process()`:

```java
public void process(String email) {
    if(!emailValidator.isValid(email)){
        throw new IllegalArgumentException(INVALID_EMAIL);
    }
    // ...
}
```

`EmailService` chỉ hoạt động đúng nếu ta cung cấp dependency `EmailValidator`. Tuy nhiên, khi dùng field injection, ta **không cung cấp cách trực tiếp nào** để khởi tạo `EmailService` cùng với các dependency bắt buộc.

Hơn nữa, ta **vẫn tạo được instance `EmailService` bằng constructor mặc định**:

```java
EmailService emailService = new EmailService();
emailService.process("test@baeldung.com");
```

Chạy đoạn code trên sẽ gây ra **`NullPointerException`**, vì ta chưa cung cấp dependency bắt buộc của nó là `EmailValidator`.

Giờ ta có thể giảm nguy cơ `NullPointerException` bằng **constructor injection**:

```java
private final EmailValidator emailValidator;

public EmailService(final EmailValidator emailValidator) {
    this.emailValidator = emailValidator;
}
```

Với cách này, ta đã **công khai (expose) các dependency bắt buộc**. Ngoài ra, giờ đây ta **buộc phía sử dụng (client) phải cung cấp** các dependency bắt buộc. Nói cách khác, **không có cách nào tạo instance `EmailService` mới mà không truyền vào instance `EmailValidator`**.

## 4. Tính bất biến (Immutability)

Dùng field injection, ta **không thể tạo các class bất biến (immutable)**.

Các field `final` phải được khởi tạo ngay khi khai báo hoặc thông qua constructor. Hơn nữa, Spring thực hiện autowiring **sau khi** constructor đã được gọi. Vì vậy, **không thể autowire các field `final` bằng field injection**.

Vì các dependency có thể thay đổi (mutable), ta không thể đảm bảo chúng giữ nguyên sau khi đã khởi tạo. Thêm vào đó, việc gán lại các field không phải `final` có thể gây ra **tác dụng phụ ngoài ý muốn** khi chạy ứng dụng.

Thay vào đó, ta có thể dùng **constructor injection cho dependency bắt buộc** và **setter injection cho dependency tùy chọn**. Bằng cách này, ta đảm bảo các dependency bắt buộc sẽ không bị thay đổi.

## 5. Các vấn đề về thiết kế

Giờ hãy bàn về một số vấn đề thiết kế có thể xảy ra với field injection.

### 5.1. Vi phạm nguyên tắc Single Responsibility

Là một phần của bộ nguyên tắc **SOLID**, **Single Responsibility Principle** phát biểu rằng mỗi class chỉ nên có **một trách nhiệm duy nhất**. Nói cách khác, một class chỉ nên chịu trách nhiệm cho một việc, và do đó chỉ có **một lý do để thay đổi**.

Khi dùng field injection, ta có thể vô tình vi phạm nguyên tắc này. Ta **rất dễ thêm nhiều dependency hơn mức cần thiết** và tạo ra một class làm nhiều hơn một việc.

Ngược lại, nếu dùng constructor injection, ta sẽ **nhận ra có vấn đề thiết kế** khi một constructor có quá nhiều dependency. Thậm chí IDE cũng sẽ đưa ra cảnh báo nếu constructor có **hơn bảy tham số**.

### 5.2. Phụ thuộc vòng (Circular Dependencies)

Nói đơn giản, **phụ thuộc vòng** xảy ra khi hai hay nhiều class phụ thuộc lẫn nhau. Vì các phụ thuộc này, ta không thể tạo được các đối tượng, và việc thực thi có thể kết thúc bằng lỗi runtime hoặc vòng lặp vô hạn.

Dùng field injection có thể khiến phụ thuộc vòng **không bị phát hiện**:

```java
@Component
public class DependencyA {

    @Autowired
    private DependencyB dependencyB;
}

@Component
public class DependencyB {

    @Autowired
    private DependencyA dependencyA;
}
```

Vì các dependency được inject khi cần đến chứ không phải lúc load context, Spring sẽ **không ném `BeanCurrentlyInCreationException`**.

Với constructor injection, ta có thể **phát hiện phụ thuộc vòng** vì chúng sẽ tạo ra các lỗi không thể giải quyết được.

> *(Ghi chú người dịch: bài gốc viết là phát hiện "at compile time" – lúc biên dịch. Thực tế code vẫn biên dịch bình thường; lỗi `BeanCurrentlyInCreationException` xuất hiện khi Spring **khởi động application context**, tức là sớm ngay lúc chạy ứng dụng chứ không đợi tới khi dùng bean.)*

Hơn nữa, nếu code có phụ thuộc vòng, đó có thể là **dấu hiệu thiết kế có vấn đề**. Vì vậy, ta nên cân nhắc thiết kế lại ứng dụng nếu có thể.

Tuy nhiên, **từ Spring Boot 2.6, phụ thuộc vòng không còn được cho phép theo mặc định**.

## 6. Kiểm thử (Testing)

Unit test bộc lộ một trong những **nhược điểm lớn nhất** của field injection.

Giả sử ta muốn viết unit test để kiểm tra method `process()` trong `EmailService` có hoạt động đúng không.

Đầu tiên, ta muốn mock đối tượng `EmailValidator`. Tuy nhiên, vì ta đã inject `EmailValidator` bằng field injection, ta **không thể thay trực tiếp** nó bằng phiên bản mock:

```java
EmailValidator validator = Mockito.mock(EmailValidator.class);
EmailService emailService = new EmailService();
```

Hơn nữa, việc thêm setter method vào class `EmailService` sẽ tạo ra **thêm một lỗ hổng**, vì các class khác – không chỉ class test – đều có thể gọi method đó.

Tuy nhiên, ta có thể khởi tạo class thông qua **reflection**. Ví dụ, dùng Mockito:

```java
@Mock
private EmailValidator emailValidator;

@InjectMocks
private EmailService emailService;

@BeforeEach
public void setup() {
    MockitoAnnotations.openMocks(this);
}
```

Ở đây, Mockito sẽ cố gắng inject các mock thông qua annotation `@InjectMocks`. Tuy nhiên, **nếu chiến lược field injection thất bại, Mockito sẽ không báo lỗi**.

Ngược lại, khi dùng constructor injection, ta có thể cung cấp các dependency cần thiết **mà không cần reflection**:

```java
private EmailValidator emailValidator;

private EmailService emailService;

@BeforeEach
public void setup() {
    this.emailValidator = Mockito.mock(EmailValidator.class);
    this.emailService = new EmailService(emailValidator);
}
```

## 7. Kết luận

Trong bài này, chúng ta đã tìm hiểu các lý do khiến field injection không được khuyến khích.

Tóm lại, thay vì field injection, ta nên dùng **constructor injection cho dependency bắt buộc** và **setter injection cho dependency tùy chọn**.

Code của bài viết có trên GitHub (kho mã nguồn của Baeldung).
