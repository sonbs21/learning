# Customize serialization for Lambda Java Event Functions

> Nguồn: **AWS Lambda Developer Guide — Customize serialization for Lambda Java Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/java-custom-serialization.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Các [Java managed runtime](03-04-05-00-lambda-java.md) của Lambda hỗ trợ custom serialization cho JSON event. Custom serialization có thể đơn giản hóa code và có khả năng cải thiện hiệu năng.

## 1. Khi nào dùng custom serialization

**📘 Theo docs AWS**

Khi Lambda function được gọi, dữ liệu input event cần được deserialize thành một Java object, và output của function cần được serialize trở lại thành định dạng có thể trả về làm response. Các Java managed runtime của Lambda có sẵn khả năng serialize và deserialize mặc định, hoạt động tốt với event payload từ nhiều dịch vụ AWS như Amazon API Gateway và Amazon Simple Queue Service (Amazon SQS). Để làm việc với event từ các dịch vụ này trong function, hãy thêm dependency [aws-java-lambda-events](https://mvnrepository.com/artifact/com.amazonaws/aws-lambda-java-events) vào project. Thư viện AWS này chứa các Java object biểu diễn những event đó.

Bạn cũng có thể dùng object của riêng mình để biểu diễn event JSON truyền vào Lambda function. Managed runtime cố gắng chuyển JSON thành một instance mới của object theo hành vi mặc định. Nếu serializer mặc định không có hành vi mong muốn cho use case của bạn, hãy dùng custom serialization.

Ví dụ, giả sử function handler mong đợi input là class `Vehicle` có cấu trúc sau:

```java
public class Vehicle {
    private String vehicleType;
    private long vehicleId;
}
```

Nhưng JSON event payload lại như sau:

```JSON
{
    "vehicle-type": "car",
    "vehicleID": 123
}
```

Trong tình huống này, serialization mặc định của managed runtime mong đợi tên thuộc tính JSON khớp với tên thuộc tính camel case của class Java (`vehicleType`, `vehicleId`). Vì tên thuộc tính trong JSON event không ở dạng camel case (`vehicle-type`, `vehicleID`), bạn phải dùng custom serialization.

## 2. Triển khai custom serialization

**📘 Theo docs AWS**

Dùng [Service Provider Interface](https://docs.oracle.com/javase/tutorial/sound/SPI-intro.html) để nạp một serializer do bạn chọn, thay cho logic serialization mặc định của managed runtime. Bạn có thể chuyển trực tiếp JSON event payload thành Java object, dùng interface `RequestHandler` tiêu chuẩn.

**Để dùng custom serialization trong Java Lambda Event Function**

1. Thêm thư viện [aws-lambda-java-core](https://mvnrepository.com/artifact/com.amazonaws/aws-lambda-java-core) làm dependency. Thư viện này có interface [CustomPojoSerializer](https://github.com/aws/aws-lambda-java-libs/blob/main/aws-lambda-java-core/src/main/java/com/amazonaws/services/lambda/runtime/CustomPojoSerializer.java), cùng các interface khác để làm việc với Java trong Lambda.
2. Tạo file tên `com.amazonaws.services.lambda.runtime.CustomPojoSerializer` trong thư mục `src/main/resources/META-INF/services/` của project.
3. Trong file này, ghi tên đầy đủ (fully qualified name) của class serializer tự viết. Class này phải implement interface `CustomPojoSerializer`. Ví dụ:

```
com.mycompany.vehicles.CustomLambdaSerialzer
```

4. Implement interface `CustomPojoSerializer` để cung cấp logic serialization của riêng bạn.
5. Dùng interface `RequestHandler` tiêu chuẩn trong Lambda function. Managed runtime sẽ dùng serializer tự viết của bạn.

Để xem thêm ví dụ triển khai custom serialization bằng các thư viện phổ biến như fastJson, Gson, Moshi và jackson-jr, xem mẫu [custom-serialization](https://github.com/aws/aws-lambda-java-libs/tree/main/samples/custom-serialization) trong GitHub repository của AWS.

## 3. Test custom serialization

**📘 Theo docs AWS**

Hãy test function để đảm bảo logic serialize và deserialize hoạt động như mong đợi. Bạn có thể dùng AWS Serverless Application Model Command Line Interface (AWS SAM CLI) để giả lập việc gọi function với payload của mình. Cách này giúp bạn nhanh chóng test và chỉnh sửa function khi đưa vào một serializer tự viết.

1. Tạo một file chứa JSON event payload mà bạn muốn dùng để gọi function, rồi gọi AWS SAM CLI.
2. Chạy lệnh [sam local invoke](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-local-invoke.html) để gọi function ở local. Ví dụ:

```
sam local invoke -e src/test/resources/event.json
```

Xem thêm [Locally invoke Lambda functions with AWS SAM](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-using-invoke.html).

**💡 Giải thích thêm**

- **Deserialize**: JSON → Java object (chiều vào). **Serialize**: Java object → JSON (chiều ra). Docs đôi chỗ dùng chung từ "serialize" cho cả hai chiều.
- **Service Provider Interface (SPI)** ở đây nghĩa là: bạn đặt một file text có **tên file** là tên interface, **nội dung** là tên class của bạn. Runtime đọc file đó và tự tìm ra serializer cần dùng, nên handler không phải sửa gì.
- Tên thư viện `aws-java-lambda-events` trong docs là lỗi gõ. Artifact thật là `aws-lambda-java-events`, đúng như trong URL của link.
