# How to test serverless functions and applications

> Nguồn: **AWS Lambda Developer Guide — How to test serverless functions and applications**
> <https://docs.aws.amazon.com/lambda/latest/dg/testing-guide.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Kết quả nghiệp vụ hướng tới](#1-kết-quả-nghiệp-vụ-hướng-tới)
2. [Test cái gì](#2-test-cái-gì)
3. [Cách test serverless](#3-cách-test-serverless)
4. [Các kỹ thuật test](#4-các-kỹ-thuật-test)
   - [4.1. Test trên cloud](#41-test-trên-cloud)
   - [4.2. Test bằng mock](#42-test-bằng-mock)
   - [4.3. Test ở local bằng AWS SAM CLI](#43-test-ở-local-bằng-aws-sam-cli)
   - [4.4. Test bằng emulation](#44-test-bằng-emulation)
5. [Các thực hành tốt nhất](#5-các-thực-hành-tốt-nhất)
   - [5.1. Ưu tiên test trên cloud](#51-ưu-tiên-test-trên-cloud)
   - [5.2. Tổ chức code để dễ test](#52-tổ-chức-code-để-dễ-test)
   - [5.3. Đẩy nhanh vòng phản hồi khi phát triển](#53-đẩy-nhanh-vòng-phản-hồi-khi-phát-triển)
   - [5.4. Tập trung vào integration test](#54-tập-trung-vào-integration-test)
   - [5.5. Tạo môi trường test cô lập](#55-tạo-môi-trường-test-cô-lập)
   - [5.6. Dùng mock cho business logic tách biệt](#56-dùng-mock-cho-business-logic-tách-biệt)
   - [5.7. Dùng emulator một cách hạn chế](#57-dùng-emulator-một-cách-hạn-chế)
6. [Thách thức khi test ở local](#6-thách-thức-khi-test-ở-local)
   - [6.1. Ví dụ: Event Function tạo một S3 bucket](#61-ví-dụ-event-function-tạo-một-s3-bucket)
   - [6.2. Ví dụ: Event Function xử lý message từ một Amazon SQS queue](#62-ví-dụ-event-function-xử-lý-message-từ-một-amazon-sqs-queue)
7. [Câu hỏi thường gặp](#7-câu-hỏi-thường-gặp)
8. [Các bước tiếp theo và tài nguyên](#8-các-bước-tiếp-theo-và-tài-nguyên)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Test serverless function dùng các loại test và kỹ thuật truyền thống, nhưng bạn cũng phải cân nhắc việc test toàn bộ ứng dụng serverless. Test trên cloud cung cấp thước đo **chính xác nhất** về chất lượng của cả function lẫn ứng dụng serverless.

Kiến trúc ứng dụng serverless gồm các managed service cung cấp chức năng quan trọng của ứng dụng qua lời gọi API. Vì lý do này, chu kỳ phát triển nên có các test tự động xác minh chức năng khi function và các service tương tác với nhau.

Nếu không tạo test trên cloud, bạn có thể gặp vấn đề do khác biệt giữa môi trường local và môi trường đã deploy. Quy trình continuous integration nên chạy test trên một bộ tài nguyên được cấp phát trên cloud trước khi đưa code lên môi trường deploy tiếp theo, như QA, Staging hoặc Production.

Đọc tiếp hướng dẫn ngắn này để tìm hiểu các chiến lược test cho ứng dụng serverless, hoặc vào [Serverless Test Samples repository](https://github.com/aws-samples/serverless-test-samples) để bắt tay ngay vào các ví dụ thực tế theo ngôn ngữ và runtime bạn chọn.

![Hình minh họa quan hệ giữa các loại test.](https://docs.aws.amazon.com/lambda/latest/dg/images/test-type-illustration2.png)

Với việc test serverless, bạn vẫn viết *unit test*, *integration test* và *end-to-end test*.

- **Unit test** - Test chạy trên một khối code tách biệt. Ví dụ, xác minh business logic tính phí giao hàng cho một mặt hàng và điểm đến cụ thể.
- **Integration test** - Test liên quan tới hai hoặc nhiều thành phần hay service tương tác với nhau, thường trong môi trường cloud. Ví dụ, xác minh một function xử lý event từ một queue.
- **End-to-end test** - Test xác minh hành vi trên toàn bộ ứng dụng. Ví dụ, đảm bảo hạ tầng được thiết lập đúng và event đi giữa các service như mong đợi để ghi nhận đơn hàng của khách.

**💡 Giải thích thêm**

Tóm tắt lời khuyên của cả bài:

| Cần kiểm tra | Cách nên dùng |
| --- | --- |
| Business logic (tính toán, kiểm tra đầu vào) | Unit test trên máy, dùng mock khi cần |
| Service có gọi được function không, IAM có đủ quyền không | Integration test trên cloud |
| Toàn bộ luồng của người dùng | End-to-end test trên cloud, không dùng mock |

Bài này viết bằng ví dụ Python. Các ví dụ Java trong khối 💡 do người dịch thêm, dùng JUnit 5 và Mockito.

## 1. Kết quả nghiệp vụ hướng tới

**📘 Theo docs AWS**

Test giải pháp serverless có thể cần nhiều thời gian thiết lập hơn. Bạn phải xác minh các tương tác hướng sự kiện giữa các service. Hãy ghi nhớ các lý do nghiệp vụ thực tế sau khi đọc hướng dẫn này:

- Tăng chất lượng ứng dụng
- Giảm thời gian xây dựng tính năng và sửa lỗi

Chất lượng của một ứng dụng phụ thuộc vào việc test nhiều kịch bản. Hãy cân nhắc các kịch bản nghiệp vụ của bạn và tự động hóa test để chạy trên các cloud service. Việc này nâng cao chất lượng ứng dụng.

Lỗi và vấn đề cấu hình tốn ít chi phí hơn khi được phát hiện sớm trong chu kỳ phát triển. Các vấn đề không được phát hiện cho tới production cần nhiều công sức và nhiều người hơn để sửa.

Một chiến lược test serverless tốt cải thiện chất lượng phần mềm và tăng tốc các vòng lặp. Nó xác minh Lambda Event Function và ứng dụng hoạt động như mong đợi trên cloud.

## 2. Test cái gì

**📘 Theo docs AWS**

Chúng tôi khuyến nghị một chiến lược test kiểm tra *hành vi* của managed service, cấu hình cloud, security policy, và việc tích hợp với code của bạn. *Behavior testing*, còn gọi là black box testing, xác minh một hệ thống hoạt động như mong đợi mà không cần biết bên trong.

- Chạy unit test để kiểm tra business logic bên trong Lambda function.
- Xác minh các service tích hợp thực sự được invoke, và tham số đầu vào là đúng.
- Kiểm tra một event đi qua mọi service dự kiến từ đầu tới cuối trong một workflow.

Trong kiến trúc truyền thống dựa trên server, các nhóm thường chỉ test code chạy trên application server. Họ coi các thành phần, service hoặc phụ thuộc khác là bên ngoài và không thuộc phạm vi.

Ứng dụng serverless gồm các đơn vị công việc nhỏ. Ví dụ gồm các Lambda function lấy sản phẩm từ database, xử lý item từ queue, hoặc đổi kích thước ảnh trong storage. Mỗi thành phần chạy trong môi trường riêng. Các nhóm quản lý nhiều đơn vị nhỏ này trong một ứng dụng.

Một số chức năng có thể do managed service như Amazon S3 xử lý hoàn toàn, hoặc được xây dựng mà không cần code tùy chỉnh. Bạn không cần test các managed service này. Tuy nhiên, bạn phải test cách code của mình tích hợp với chúng.

## 3. Cách test serverless

**📘 Theo docs AWS**

Có lẽ bạn đã biết cách test các ứng dụng deploy ở local. Bạn viết test cho code trên máy hoặc trong container. Ví dụ, bạn có thể gọi một web service local rồi kiểm tra response.

Giải pháp serverless dùng code function của bạn và các managed service trên cloud, như queue, database, event bus và hệ thống nhắn tin. Các thành phần này kết nối qua một *kiến trúc hướng sự kiện*, trong đó các message, gọi là *event*, đi từ tài nguyên này tới tài nguyên khác. Một số tương tác là đồng bộ, như một web service trả về kết quả ngay.

Một số khác là bất đồng bộ, như đưa item vào queue hoặc khởi động một bước workflow. Chiến lược test phải bao phủ cả hai loại và test các tương tác giữa các service. Với tương tác bất đồng bộ, bạn có thể cần phát hiện các side effect trong những thành phần phía sau mà không thấy được ngay.

Bạn không thể tái tạo đầy đủ một môi trường cloud ở local. Điều này gồm queue, database table, event bus và security policy. Khác biệt giữa môi trường local và cloud gây ra vấn đề. Những khác biệt này làm tăng thời gian tái hiện và sửa lỗi.

Trong ứng dụng serverless, các thành phần tồn tại hoàn toàn trên cloud. Cần test với code và service trên cloud để phát triển tính năng và sửa lỗi.

**💡 Giải thích thêm**

Với luồng bất đồng bộ, test không nhận được kết quả ngay sau khi gửi event. Cách làm thường gặp: gửi event, rồi hỏi lại nhiều lần nơi chứa kết quả (ví dụ một DynamoDB table) cho tới khi thấy dữ liệu hoặc hết thời gian chờ. Đừng dùng một lệnh `sleep` cố định, vì test sẽ lúc đậu lúc rớt.

## 4. Các kỹ thuật test

**📘 Theo docs AWS**

Chiến lược test của bạn có thể gồm nhiều kỹ thuật kết hợp. Bạn dùng các test tương tác nhanh để debug function trong console. Bạn viết unit test tự động để kiểm tra business logic. Bạn xác minh các lời gọi tới service bên ngoài bằng mock. Bạn cũng có thể test với emulator bắt chước một service.

- [Test trên cloud](#41-test-trên-cloud): Bạn deploy hạ tầng và code để test với service, security policy và cấu hình thật. Test trên cloud cung cấp thước đo **chính xác nhất** về chất lượng code.

  Debug một function trong console là cách nhanh để test trên cloud. Bạn có thể chọn từ các test event mẫu hoặc tạo một event tùy chỉnh. Bạn cũng có thể chia sẻ test event với nhóm qua console.

  Để **tự động hóa** việc test trong vòng đời phát triển và build, hãy test bên ngoài console. Xem các mục test theo từng ngôn ngữ trong hướng dẫn này để biết các chiến lược tự động hóa.
- [Test bằng mock](#42-test-bằng-mock): Mock là các đối tượng trong code mô phỏng một service bên ngoài. Chúng cung cấp hành vi định sẵn để xác minh lời gọi service và tham số. Một *fake* là một mock đi đường tắt để đơn giản hóa hoặc tăng tốc việc test. Ví dụ, một fake data access object có thể trả về dữ liệu từ một datastore trong bộ nhớ. Mock có thể đơn giản hóa các phụ thuộc phức tạp, nhưng có thể dẫn tới nhiều mock hơn để thay thế các phụ thuộc lồng nhau.
- [Test ở local bằng AWS SAM CLI](#43-test-ở-local-bằng-aws-sam-cli): Dùng AWS SAM CLI để invoke Lambda function ở local trong các Docker container dùng cùng runtime environment với AWS Lambda. Bạn có thể test logic của function và việc xử lý event mà không cần deploy lên cloud.
- [Test bằng emulation](#44-test-bằng-emulation): Dùng [tích hợp LocalStack trong VS Code](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/lambda-localstack.html) để giả lập nhiều AWS service ở local khi test tích hợp service.

**💡 Giải thích thêm**

| | Trên cloud | Mock | AWS SAM CLI | Emulator |
| --- | --- | --- | --- | --- |
| Tốc độ | Chậm nhất, phải deploy | Nhanh nhất | Khá nhanh | Khá nhanh |
| Kiểm tra được IAM, quota | Có | Không | Không đầy đủ | Không đầy đủ |
| Đụng tới tài nguyên AWS thật | Có | Không | **Có**, nếu function gọi AWS | Không |
| Cần cài thêm | AWS account | Thư viện test | Docker | Docker và emulator |

### 4.1. Test trên cloud

**📘 Theo docs AWS**

Test trên cloud có giá trị cho mọi giai đoạn test: unit test, integration test và end-to-end test. Các test chạy với code và service trên cloud cho thước đo **chính xác nhất** về chất lượng code.

Một cách đơn giản để chạy Lambda function trên cloud là dùng một test event trong AWS Management Console. Một *test event* là một đầu vào JSON cho function. Nếu function không cần đầu vào, event có thể là một tài liệu JSON rỗng `({})`. Console cung cấp các event mẫu cho nhiều tích hợp service. Bạn có thể chia sẻ event với nhóm để việc test dễ hơn.

Tìm hiểu cách [debug một function mẫu trong console](03-08-05-testing-functions.md).

> **Lưu ý**
>
> Dù chạy function trong console là cách nhanh để debug, **tự động hóa** các chu kỳ test là điều thiết yếu để tăng chất lượng ứng dụng và tốc độ phát triển.

Các mẫu tự động hóa test có trong [Serverless Test Samples repository](https://github.com/aws-samples/serverless-test-samples). Dòng lệnh sau chạy một [ví dụ integration test bằng Python](https://github.com/aws-samples/serverless-test-samples/blob/main/python-test-samples/apigw-lambda/tests/integration/test_api_gateway.py) tự động:

`python -m pytest -s tests/integration -v`

Dù test chạy ở local, nó giao tiếp với các tài nguyên trên cloud. Các tài nguyên này được deploy bằng AWS Serverless Application Model và công cụ dòng lệnh AWS SAM. Code test trước tiên lấy các output của stack đã deploy, như API endpoint, function ARN và security role.

Sau đó, nó gửi một request tới API endpoint. Response chứa một danh sách Amazon S3 bucket. Test này chạy với các tài nguyên trên cloud để xác minh chúng đã được deploy, được bảo mật và đang hoạt động.

```bash
========================= test session starts =========================
      platform darwin -- Python 3.10.10, pytest-7.3.1, pluggy-1.0.0
      -- /Users/t/code/aws/serverless-test-samples/python-test-samples/apigw-lambda/venv/bin/python
      cachedir: .pytest_cache
      rootdir: /Users/t/code/aws/serverless-test-samples/python-test-samples/apigw-lambda
      plugins: mock-3.10.0
      collected 1 item                                                                                                        

      tests/integration/test_api_gateway.py::TestApiGateway::test_api_gateway 

      --> Stack outputs:

        HelloWorldApi
        = https://p7teqs3162.execute-api.us-east-2.amazonaws.com/Prod/hello/
        > API Gateway endpoint URL for Prod stage for Hello World function

        PythonTestDemo
        = arn:aws:lambda:us-east-2:123456789012:function:testing-apigw-lambda-PythonTestDemo-iSij8evaTdxl
        > Hello World Lambda Function ARN

        PythonTestDemoIamRole
        = arn:aws:iam::123456789012:role/testing-apigw-lambda-PythonTestDemoRole-IZELQQ9MG4HQ
        > Implicit IAM Role created for Hello World function

      --> Found API endpoint for "testing-apigw-lambda" stack...
      --> https://p7teqs3162.execute-api.us-east-2.amazonaws.com/Prod/hello/
      API Gateway response:
      amplify-dev-123456789-deployment|myapp-prod-p-loggingbucket-123456|s3-java-bucket-123456789
      PASSED

      ========================= 1 passed in 1.53s =========================
```

Với việc phát triển ứng dụng cloud-native, test trên cloud mang lại các lợi ích sau:

- Bạn có thể test **mọi** service hiện có.
- Bạn luôn dùng các service API và giá trị trả về mới nhất.
- Môi trường test trên cloud rất giống môi trường production.
- Test có thể bao phủ security policy, service quota, cấu hình và các tham số riêng của hạ tầng.
- Mọi lập trình viên có thể nhanh chóng tạo một hoặc nhiều môi trường test trên cloud.
- Test trên cloud tăng sự tin tưởng rằng code chạy đúng trong production.

Test trên cloud có một số nhược điểm. Deploy lên cloud thường mất nhiều thời gian hơn deploy trên máy local.

Các công cụ như [AWS Serverless Application Model (AWS SAM) Accelerate](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/accelerate.html), [AWS Cloud Development Kit (AWS CDK) watch mode](https://docs.aws.amazon.com/cdk/v2/guide/cli.html#cli-deploy-watch) và [SST](https://sst.dev/) (bên thứ ba) giảm độ trễ này. Các công cụ này theo dõi hạ tầng và code, rồi tự động deploy các cập nhật lên môi trường cloud.

> **Lưu ý**
>
> Xem cách [tạo infrastructure as code](https://docs.aws.amazon.com/serverless/latest/devguide/serverless-dev-workflow.html#dev_create-infrastructure-with-code) trong *Serverless Developer Guide* để tìm hiểu thêm về AWS Serverless Application Model, CloudFormation và AWS Cloud Development Kit (AWS CDK).

Khác với test local, test trên cloud dùng các tài nguyên có thể phát sinh chi phí. Môi trường test cô lập có thể làm tăng khối lượng việc cho nhóm DevOps, đặc biệt trong các tổ chức kiểm soát account chặt chẽ. Dù vậy, thời gian lập trình viên bỏ ra để thiết lập một môi trường local phức tạp có thể tốn hơn việc dùng các môi trường cloud dùng xong bỏ, được dựng bằng công cụ Infrastructure as Code.

Dù có những cân nhắc này, test trên cloud vẫn là **cách tốt nhất** để đảm bảo chất lượng của giải pháp serverless.

**💡 Giải thích thêm**

Ví dụ tối giản bằng Java: test chạy trên máy bạn nhưng gọi API đã deploy. Địa chỉ API lấy từ biến môi trường `API_URL`. Khi không có biến này, test được bỏ qua:

```java
package example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

// Runs only when API_URL points to a deployed stack
@EnabledIfEnvironmentVariable(named = "API_URL", matches = "https?://.+")
class HelloApiIT {

    @Test
    void deployedApiReturns200() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(System.getenv("API_URL"))).build();

        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
        }
    }
}
```

Chạy với URL trong output của stack:

```bash
API_URL=https://abcd1234.execute-api.us-east-1.amazonaws.com/prod/ mvn test -Dtest=HelloApiIT
```

Class có đuôi `IT` không được `mvn test` tự chạy. Nhờ đó unit test vẫn nhanh, còn test trên cloud chỉ chạy khi bạn gọi đích danh hoặc cấu hình plugin Maven Failsafe.

### 4.2. Test bằng mock

**📘 Theo docs AWS**

Test bằng mock là kỹ thuật mà bạn tạo các đối tượng thay thế trong code để mô phỏng hành vi của một cloud service.

Ví dụ, bạn có thể viết một test dùng mock của Amazon S3 service. Mock trả về một response định sẵn mỗi khi method **CreateObject** được gọi. Nó không gọi Amazon S3 hay bất kỳ service endpoint nào khác.

Các mock framework thường tạo sẵn đối tượng mock cho bạn. Một số framework là đa dụng. Một số khác nhắm tới AWS SDK, như [Moto](https://pypi.org/project/moto/), một thư viện Python để mock các AWS service.

Đối tượng mock khác với emulator. Lập trình viên tạo mock như một phần của code test. Emulator là các ứng dụng độc lập cung cấp cùng chức năng với hệ thống mà chúng bắt chước.

Ưu điểm của việc dùng mock gồm:

- Mock có thể mô phỏng các service của bên thứ ba nằm ngoài tầm kiểm soát của ứng dụng, như API và nhà cung cấp software as a service (SaaS), mà không cần truy cập trực tiếp các service đó.
- Mock hữu ích để test các điều kiện lỗi, đặc biệt khi các điều kiện đó khó mô phỏng, như khi service ngừng hoạt động.
- Mock có thể cung cấp test local nhanh sau khi đã cấu hình.
- Mock có thể cung cấp hành vi thay thế cho gần như mọi loại đối tượng, nên chiến lược mock có thể bao phủ nhiều service hơn emulator.
- Khi có tính năng hoặc hành vi mới, test bằng mock có thể phản ứng nhanh hơn. Bằng cách dùng một mock framework đa dụng, bạn có thể mô phỏng các tính năng mới ngay khi AWS SDK cập nhật được phát hành.

Test bằng mock có các nhược điểm sau:

- Mock thường cần lượng công sức thiết lập và cấu hình đáng kể, đặc biệt khi cố xác định giá trị trả về từ các service khác nhau để mock response cho đúng.
- Mock do lập trình viên viết, cấu hình và phải bảo trì, làm tăng trách nhiệm của họ.
- Bạn có thể cần truy cập cloud để hiểu API và giá trị trả về của các service.
- Mock có thể khó bảo trì. Khi chữ ký của cloud API được mock thay đổi, hoặc schema giá trị trả về phát triển, bạn cần cập nhật mock. Mock cũng cần cập nhật nếu bạn mở rộng logic ứng dụng để gọi API mới.
- Test dùng mock có thể đậu trong môi trường desktop nhưng rớt trên cloud. Kết quả có thể không khớp với API hiện tại. Không thể test cấu hình service và quota.
- Mock framework bị hạn chế trong việc test hoặc phát hiện các giới hạn của AWS Identity and Access Management (IAM) policy hoặc quota. Dù mock giỏi hơn trong việc mô phỏng khi ủy quyền thất bại hoặc vượt quota, việc test không thể xác định kết quả nào thực sự xảy ra trong môi trường production.

**💡 Giải thích thêm**

Docs viết method **CreateObject** của S3, nhưng S3 không có API tên này. Thao tác tạo object là `PutObject`.

Mock bằng Java với Mockito. Function cần test nằm ở [mục 5.2](#52-tổ-chức-code-để-dễ-test):

```java
package example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SqsException;

class OrderHandlerTest {

    private final SqsClient sqs = mock(SqsClient.class);
    private final OrderHandler handler = new OrderHandler(sqs, "test-queue");

    @Test
    void sendsFeeToQueue() {
        // Act
        int fee = handler.handleRequest(new OrderHandler.Order("A1", 2), null);

        // Assert
        assertEquals(25_000, fee);
        verify(sqs).sendMessage(SendMessageRequest.builder()
                .queueUrl("test-queue")
                .messageBody("A1:25000")
                .build());
    }

    @Test
    void sendsNothingWhenOrderIsInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> handler.handleRequest(new OrderHandler.Order("A1", 0), null));
        verifyNoInteractions(sqs);
    }

    @Test
    void failsWhenQueueIsUnavailable() {
        when(sqs.sendMessage(any(SendMessageRequest.class)))
                .thenThrow(SqsException.builder().message("Service unavailable").build());

        assertThrows(SqsException.class,
                () -> handler.handleRequest(new OrderHandler.Order("A1", 2), null));
    }
}
```

Test thứ ba cho thấy điểm mạnh của mock: giả lập SQS bị lỗi, điều rất khó tạo ra với SQS thật. Tuy vậy, cả ba test đều đậu dù execution role thiếu quyền `sqs:SendMessage`. Chỉ test trên cloud mới phát hiện được lỗi đó.

### 4.3. Test ở local bằng AWS SAM CLI

**📘 Theo docs AWS**

Dùng AWS SAM CLI để [test function trong Docker container](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-using-invoke.html) dùng cùng runtime environment với AWS Lambda. Bạn có thể test logic của function và việc xử lý event ở local mà không cần deploy lên cloud. Nếu function gọi API tới các AWS service khác, các lời gọi đó tới tài nguyên AWS thật.

Ưu điểm của việc test bằng container local gồm:

- Dùng runtime environment của AWS Lambda để test chính xác.
- Cho phép các vòng lặp phát triển local nhanh mà không cần deploy lên cloud.
- Hỗ trợ debug bằng các công cụ phát triển local quen thuộc.

Test bằng container local có các hạn chế sau:

- Lời gọi AWS service từ function tương tác với tài nguyên AWS thật, có thể phát sinh chi phí và ảnh hưởng tới dữ liệu production.
- Cần cài Docker và để Docker chạy ở local.

### 4.4. Test bằng emulation

**📘 Theo docs AWS**

Emulator là các ứng dụng chạy ở local, bắt chước AWS service bằng cách cung cấp API và giá trị trả về tương tự. LocalStack là một công cụ emulation phổ biến, cung cấp một môi trường phát triển local hoàn chỉnh để test tích hợp service.

LocalStack là một AWS Cloud emulator mà bạn có thể dùng để test ứng dụng serverless ở local. Bạn có thể test các Lambda function tích hợp với những service như DynamoDB, Amazon S3 và Amazon SQS mà không cần kết nối tới AWS service thật. Bạn có thể dùng [LocalStack trong AWS Toolkit for VS Code](https://docs.aws.amazon.com/toolkit-for-vscode/latest/userguide/lambda-localstack.html).

Ưu điểm của việc test bằng emulator gồm:

- Emulator có thể giúp các vòng lặp phát triển và test ở local nhanh hơn.
- Emulator cung cấp một môi trường quen thuộc cho lập trình viên đã quen phát triển code trong môi trường local. Ví dụ, nếu bạn quen phát triển ứng dụng *n*-tier, bạn có thể có một database engine và web server, tương tự các thành phần chạy trong production, chạy trên máy local để có khả năng test nhanh, local và cô lập.
- Emulator không cần thay đổi hạ tầng cloud (như cloud account của lập trình viên), nên dễ áp dụng với các mẫu test hiện có.
- Vì emulator không dùng tài nguyên AWS thật, bạn sẽ không bị tính phí ngoài dự kiến khi khởi động nhiều service hoặc để một số tài nguyên chạy trong thời gian dài.

Test bằng emulator có các nhược điểm sau:

- Emulator có thể khó thiết lập và tái tạo, đặc biệt khi dùng trong CI/CD pipeline. Điều này có thể tăng khối lượng việc cho nhân viên IT hoặc lập trình viên tự quản lý phần mềm của mình.
- Tính năng và API được giả lập thường chậm hơn các cập nhật của service. Điều này có thể dẫn tới lỗi vì code được test không khớp với API thật, và cản trở việc áp dụng tính năng mới.
- Emulator cần được hỗ trợ, cập nhật, sửa lỗi và bổ sung tính năng cho ngang bằng. Đây là trách nhiệm của tác giả emulator, có thể là một công ty bên thứ ba.
- Test dựa vào emulator có thể cho kết quả thành công ở local, nhưng rớt trên cloud do security policy của production, cấu hình giữa các service, hoặc vượt Lambda quota.

## 5. Các thực hành tốt nhất

**📘 Theo docs AWS**

Các mục sau đưa ra khuyến nghị để test thành công ứng dụng serverless.

Bạn có thể tìm thấy các ví dụ thực tế về test và tự động hóa test trong [Serverless Test Samples repository](https://github.com/aws-samples/serverless-test-samples).

### 5.1. Ưu tiên test trên cloud

**📘 Theo docs AWS**

Test trên cloud cung cấp độ bao phủ test đáng tin cậy, chính xác và đầy đủ nhất. Thực hiện test trong bối cảnh cloud kiểm tra toàn diện không chỉ business logic mà còn cả security policy, cấu hình service, quota, cùng chữ ký API và giá trị trả về mới nhất.

### 5.2. Tổ chức code để dễ test

**📘 Theo docs AWS**

Đơn giản hóa test và Lambda function bằng cách tách code riêng của Lambda khỏi business logic cốt lõi.

*Handler* của Lambda function nên là một adapter mỏng, nhận dữ liệu event và chỉ truyền các chi tiết quan trọng tới (các) method business logic. Với chiến lược này, bạn có thể viết test toàn diện quanh business logic mà không phải lo về các chi tiết riêng của Lambda. AWS Lambda function không nên đòi hỏi thiết lập một môi trường phức tạp hoặc lượng lớn phụ thuộc để tạo và khởi tạo thành phần cần test.

Nói chung, bạn nên viết một handler trích xuất và xác thực dữ liệu từ các đối tượng *event* và *context* đi vào, rồi gửi đầu vào đó tới các method thực hiện business logic.

**💡 Giải thích thêm**

Ví dụ Java theo đúng cách tổ chức này. Business logic nằm trong một class không biết gì về Lambda:

```java
package example;

// Business logic only: no Lambda or AWS SDK types
final class DeliveryFee {

    private static final int BASE_FEE = 20_000;
    private static final int FEE_PER_EXTRA_KG = 5_000;

    private DeliveryFee() {
    }

    static int calculate(int weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("weightKg must be positive");
        }
        return BASE_FEE + (weightKg - 1) * FEE_PER_EXTRA_KG;
    }
}
```

Handler chỉ nhận đơn hàng, gọi business logic và gửi kết quả vào SQS:

```java
package example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class OrderHandler implements RequestHandler<OrderHandler.Order, Integer> {

    public record Order(String id, int weightKg) {
    }

    private final SqsClient sqs;
    private final String queueUrl;

    // Used by Lambda
    public OrderHandler() {
        this(SqsClient.create(), System.getenv("QUEUE_URL"));
    }

    // Used by tests
    OrderHandler(SqsClient sqs, String queueUrl) {
        this.sqs = sqs;
        this.queueUrl = queueUrl;
    }

    @Override
    public Integer handleRequest(Order order, Context context) {
        int fee = DeliveryFee.calculate(order.weightKg());
        sqs.sendMessage(SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(order.id() + ":" + fee)
                .build());
        return fee;
    }
}
```

Nhờ có hai constructor, Lambda dùng client thật còn test truyền client giả vào.

### 5.3. Đẩy nhanh vòng phản hồi khi phát triển

**📘 Theo docs AWS**

Có các công cụ và kỹ thuật để đẩy nhanh vòng phản hồi khi phát triển. Ví dụ, [AWS SAM Accelerate](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/accelerate.html) và [AWS CDK watch mode](https://docs.aws.amazon.com/cdk/v2/guide/cli.html#cli-deploy-watch) đều giảm thời gian cần để cập nhật môi trường cloud.

Các mẫu trong [Serverless Test Samples repository](https://github.com/aws-samples/serverless-test-samples) trên GitHub tìm hiểu một số kỹ thuật này.

Chúng tôi cũng khuyến nghị bạn tạo và test tài nguyên cloud càng sớm càng tốt trong quá trình phát triển, không chỉ sau khi check-in vào source control. Thực hành này cho phép khám phá và thử nghiệm nhanh hơn khi phát triển giải pháp. Ngoài ra, tự động hóa việc deploy từ máy phát triển giúp bạn phát hiện các vấn đề cấu hình cloud nhanh hơn và giảm công sức lãng phí cho quá trình cập nhật và code review.

**💡 Giải thích thêm**

`sam sync --watch` (SAM Accelerate) và `cdk watch` đều theo dõi file và tự deploy khi có thay đổi. Chỉ dùng chúng cho môi trường phát triển, không dùng cho production.

### 5.4. Tập trung vào integration test

**📘 Theo docs AWS**

Khi xây dựng ứng dụng với Lambda, test các thành phần cùng nhau là một thực hành tốt.

Các test chạy trên hai hoặc nhiều thành phần kiến trúc được gọi là *integration test*. Mục tiêu của integration test là hiểu không chỉ code thực thi thế nào qua các thành phần, mà cả môi trường chứa code hoạt động ra sao. *End-to-end test* là loại integration test đặc biệt, xác minh hành vi trên toàn bộ ứng dụng.

Để xây dựng integration test, deploy ứng dụng lên một môi trường cloud. Việc này có thể thực hiện từ môi trường local hoặc qua một CI/CD pipeline. Sau đó, viết test để chạy thử system under test (SUT) và xác thực hành vi mong đợi.

Ví dụ, system under test có thể là một ứng dụng dùng API Gateway, Lambda và DynamoDB. Một test có thể thực hiện một lời gọi HTTP nhân tạo tới một API Gateway endpoint và xác thực response có payload mong đợi. Test này xác thực code AWS Lambda là đúng, và mỗi service được cấu hình đúng để xử lý request, gồm cả quyền IAM giữa chúng. Hơn nữa, bạn có thể thiết kế test để ghi các bản ghi nhiều kích thước khác nhau nhằm xác minh service quota, như kích thước bản ghi tối đa trong DynamoDB, được thiết lập đúng.

![Sơ đồ một system under test gồm ba service.](https://docs.aws.amazon.com/lambda/latest/dg/images/testing-system-under-test.png)

### 5.5. Tạo môi trường test cô lập

**📘 Theo docs AWS**

Test trên cloud thường cần các môi trường cô lập cho lập trình viên, để test, dữ liệu và event không chồng lấn nhau.

Một cách tiếp cận là cấp cho mỗi lập trình viên một AWS account riêng. Cách này tránh xung đột tên tài nguyên có thể xảy ra khi nhiều lập trình viên làm việc trong một codebase chung cùng deploy tài nguyên hoặc invoke một API.

Các quy trình test tự động nên tạo tài nguyên có tên duy nhất cho mỗi stack. Ví dụ, bạn có thể thiết lập script hoặc file cấu hình TOML để lệnh [sam deploy](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-deploy.html) hoặc [sam sync](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/sam-cli-command-reference-sam-sync.html) của AWS SAM CLI tự động chỉ định một stack có tiền tố duy nhất.

Trong một số trường hợp, các lập trình viên dùng chung một AWS account. Lý do có thể là stack có những tài nguyên tốn kém khi vận hành, hoặc khi cấp phát và cấu hình. Ví dụ, một database có thể được dùng chung để dễ thiết lập và nạp dữ liệu ban đầu đúng cách.

Nếu các lập trình viên dùng chung một account, bạn nên đặt ranh giới để xác định quyền sở hữu và loại bỏ sự chồng lấn. Một cách làm là thêm user ID của lập trình viên làm tiền tố cho tên stack. Một cách phổ biến khác là thiết lập stack dựa trên **nhánh code**. Với ranh giới theo nhánh, các môi trường được cô lập, nhưng lập trình viên vẫn có thể dùng chung tài nguyên, như một relational database. Cách này là thực hành tốt nhất khi lập trình viên làm việc trên nhiều nhánh cùng lúc.

Test trên cloud có giá trị cho mọi giai đoạn test, gồm unit test, integration test và end-to-end test. Duy trì sự cô lập phù hợp là điều thiết yếu; nhưng bạn vẫn muốn môi trường QA giống môi trường production nhất có thể. Vì lý do này, các nhóm thêm quy trình kiểm soát thay đổi cho môi trường QA.

Với môi trường pre-production và production, ranh giới thường được đặt ở mức account để cách ly workload khỏi các vấn đề noisy neighbor và áp dụng các biện pháp bảo mật least privilege nhằm bảo vệ dữ liệu nhạy cảm. Workload có quota. Bạn không muốn việc test tiêu thụ quota dành cho production (noisy neighbor) hoặc có quyền truy cập dữ liệu khách hàng. Load test là một hoạt động khác bạn nên cô lập khỏi stack production.

Trong mọi trường hợp, các môi trường nên được cấu hình cảnh báo và biện pháp kiểm soát để tránh chi tiêu không cần thiết. Ví dụ, bạn có thể giới hạn loại, tier hoặc kích thước tài nguyên có thể tạo, và thiết lập cảnh báo qua email khi chi phí ước tính vượt một ngưỡng nhất định.

### 5.6. Dùng mock cho business logic tách biệt

**📘 Theo docs AWS**

Mock framework là một công cụ giá trị để viết unit test nhanh. Chúng đặc biệt có ích khi test bao phủ business logic nội bộ phức tạp, như các phép tính hoặc mô phỏng toán học hay tài chính. Hãy tìm các unit test có số lượng lớn test case hoặc biến thể đầu vào, trong đó các đầu vào không làm thay đổi mẫu hoặc nội dung lời gọi tới các cloud service khác.

Code được bao phủ bởi unit test dùng mock cũng nên được bao phủ bởi test trên cloud. Điều này được khuyến nghị vì laptop của lập trình viên hoặc môi trường máy build có thể được cấu hình khác với môi trường production trên cloud. Ví dụ, Lambda function có thể dùng nhiều bộ nhớ hoặc thời gian hơn mức được cấp khi chạy với một số tham số đầu vào nhất định. Hoặc code có thể dùng các biến môi trường không được cấu hình giống nhau (hoặc không được cấu hình), và khác biệt đó có thể làm code hoạt động khác đi hoặc thất bại.

Lợi ích của mock ít hơn với integration test, vì công sức để hiện thực các mock cần thiết tăng theo số điểm kết nối. End-to-end test không nên dùng mock, vì các test này thường xử lý trạng thái và logic phức tạp, không dễ mô phỏng bằng mock framework.

Cuối cùng, tránh dùng cloud service được mock để xác thực việc hiện thực đúng các lời gọi service. Thay vào đó, hãy gọi cloud service trên cloud để xác thực hành vi, cấu hình và việc hiện thực chức năng.

**💡 Giải thích thêm**

"Nhiều biến thể đầu vào" rất hợp với parameterized test của JUnit 5. Business logic đã tách riêng ở mục 5.2 nên không cần mock nào:

```java
package example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeliveryFeeTest {

    @ParameterizedTest
    @CsvSource({"1, 20000", "2, 25000", "10, 65000"})
    void addsFeeForEachExtraKg(int weightKg, int expectedFee) {
        assertEquals(expectedFee, DeliveryFee.calculate(weightKg));
    }

    @Test
    void rejectsNonPositiveWeight() {
        assertThrows(IllegalArgumentException.class, () -> DeliveryFee.calculate(0));
    }
}
```

### 5.7. Dùng emulator một cách hạn chế

**📘 Theo docs AWS**

Emulator có thể tiện cho một số trường hợp, ví dụ, cho một nhóm phát triển có truy cập internet hạn chế, không ổn định hoặc chậm. Nhưng trong hầu hết hoàn cảnh, hãy chọn dùng emulator một cách hạn chế.

Bằng cách tránh emulator, bạn có thể xây dựng và đổi mới với các tính năng service mới nhất và API cập nhật. Bạn không phải chờ các bản phát hành của nhà cung cấp để đạt được tính năng ngang bằng. Bạn giảm chi phí ban đầu và chi phí liên tục cho việc mua và cấu hình trên nhiều hệ thống phát triển và máy build. Hơn nữa, bạn tránh được vấn đề là nhiều cloud service đơn giản là không có emulator. Một chiến lược test phụ thuộc vào emulation khiến bạn không thể dùng các service đó (dẫn tới các giải pháp thay thế có thể tốn kém hơn) hoặc tạo ra code và cấu hình không được test kỹ.

Khi dùng emulation để test, bạn vẫn phải test trên cloud để xác minh cấu hình và để test các tương tác với cloud service vốn chỉ có thể được mô phỏng hoặc mock trong môi trường giả lập.

## 6. Thách thức khi test ở local

**📘 Theo docs AWS**

Khi dùng emulator và lời gọi được mock để test trên máy local, bạn có thể gặp sự không nhất quán khi code đi từ môi trường này sang môi trường khác trong CI/CD pipeline. Unit test xác thực business logic của ứng dụng trên máy có thể không test chính xác các khía cạnh quan trọng của cloud service.

Các ví dụ sau đưa ra những trường hợp cần chú ý khi test ở local bằng mock và emulator:

### 6.1. Ví dụ: Event Function tạo một S3 bucket

**📘 Theo docs AWS**

Nếu logic của một Lambda function phụ thuộc vào việc tạo một S3 bucket, một test hoàn chỉnh nên xác nhận Amazon S3 đã được gọi và bucket đã được tạo thành công.

- Trong thiết lập test bằng mock, bạn có thể mock một response thành công và có thể thêm một test case để xử lý response thất bại.
- Trong kịch bản test bằng emulation, API **CreateBucket** có thể được gọi, nhưng bạn cần biết rằng danh tính thực hiện lời gọi local **không** bắt nguồn từ Lambda service. Danh tính gọi không assume một security role như trên cloud, nên một xác thực giữ chỗ được dùng thay thế, có thể với một role hoặc danh tính người dùng rộng quyền hơn và khác với khi chạy trên cloud.

Các thiết lập mock và emulation test xem Lambda function làm gì nếu nó gọi Amazon S3; tuy nhiên, các test đó không xác minh Lambda function, với cấu hình hiện tại, có khả năng tạo thành công Amazon S3 bucket. Bạn phải đảm bảo role được gán cho function có gắn một security policy cho phép function thực hiện action `s3:CreateBucket`. Nếu không, function có khả năng thất bại khi được deploy lên môi trường cloud.

### 6.2. Ví dụ: Event Function xử lý message từ một Amazon SQS queue

**📘 Theo docs AWS**

Nếu một Amazon SQS queue là nguồn của một Lambda function, một test hoàn chỉnh nên xác minh Lambda function được invoke thành công khi một message được đưa vào queue.

Test bằng emulation và test bằng mock thường được thiết lập để chạy trực tiếp code Lambda function, và mô phỏng tích hợp Amazon SQS bằng cách truyền một JSON event payload (hoặc một đối tượng đã deserialize) làm đầu vào của function handler.

Test local mô phỏng tích hợp Amazon SQS kiểm tra Lambda function làm gì khi được Amazon SQS gọi với một payload nhất định, nhưng test không xác minh Amazon SQS invoke thành công Lambda function khi nó được deploy lên môi trường cloud.

Một số ví dụ về vấn đề cấu hình bạn có thể gặp với Amazon SQS và Lambda gồm:

- Amazon SQS visibility timeout quá thấp, dẫn tới nhiều invocation trong khi chỉ cần một.
- Execution role của Lambda function không cho phép đọc message từ queue (qua `sqs:ReceiveMessage`, `sqs:DeleteMessage` hoặc `sqs:GetQueueAttributes`).
- Event mẫu truyền cho Lambda function vượt quota kích thước message của Amazon SQS. Do đó, test không hợp lệ vì Amazon SQS không bao giờ có thể gửi một message có kích thước đó.

Như các ví dụ này cho thấy, các test bao phủ business logic nhưng không bao phủ cấu hình giữa các cloud service có khả năng cho kết quả không đáng tin cậy.

## 7. Câu hỏi thường gặp

**📘 Theo docs AWS**

**Tôi có một Lambda function thực hiện tính toán và trả về kết quả mà không gọi service nào khác. Tôi có thực sự cần test nó trên cloud không?**

Có. Lambda function có các tham số cấu hình có thể thay đổi kết quả của test. Mọi code Lambda function đều phụ thuộc vào cài đặt [timeout](03-07-07-configuration-timeout.md) và [memory](03-07-04-configuration-memory.md), có thể khiến function thất bại nếu các cài đặt đó không được đặt đúng.

Lambda policy cũng cho phép ghi log standard output vào [Amazon CloudWatch](http://aws.amazon.com/cloudwatch/). Ngay cả khi code không gọi CloudWatch trực tiếp, vẫn cần quyền để bật logging. Quyền bắt buộc này không thể được mock hoặc giả lập chính xác.

**Test trên cloud giúp gì cho unit test? Nếu nó ở trên cloud và kết nối tới các tài nguyên khác, chẳng phải đó là integration test sao?**

Chúng tôi định nghĩa *unit test* là các test hoạt động trên các thành phần kiến trúc một cách cô lập, nhưng điều này không ngăn test bao gồm các thành phần có thể gọi service khác hoặc dùng một số giao tiếp mạng.

Nhiều ứng dụng serverless có các thành phần kiến trúc có thể test cô lập, ngay cả trên cloud. Một ví dụ là một Lambda function nhận đầu vào, xử lý dữ liệu và gửi một message tới một Amazon SQS queue. Một unit test của function này có thể sẽ kiểm tra các giá trị đầu vào có dẫn tới những giá trị nhất định trong message được đưa vào queue hay không.

Xét một test được viết theo mẫu Arrange, Act, Assert:

- *Arrange*: Cấp phát tài nguyên (một queue để nhận message, và function cần test).
- *Act*: Gọi function cần test.
- *Assert*: Lấy message do function gửi, và xác thực output.

Cách tiếp cận test bằng mock sẽ gồm việc mock queue bằng một đối tượng mock trong cùng process, và tạo một instance trong cùng process của class hoặc module chứa code Lambda function. Trong giai đoạn Assert, message đã đưa vào queue sẽ được lấy từ đối tượng mock.

Trong cách tiếp cận trên cloud, test sẽ tạo một Amazon SQS queue cho mục đích test, và deploy Lambda function với các biến môi trường được cấu hình để dùng Amazon SQS queue cô lập làm đích output. Sau khi chạy Lambda function, test sẽ lấy message từ Amazon SQS queue.

Test trên cloud sẽ chạy cùng code, assert cùng hành vi, và xác thực tính đúng đắn về chức năng của ứng dụng. Tuy nhiên, nó có thêm lợi thế là có thể xác thực các cài đặt của Lambda function: IAM role, IAM policy, cùng cài đặt timeout và memory của function.

**💡 Giải thích thêm**

`OrderHandlerTest` ở [mục 4.2](#42-test-bằng-mock) chính là cách tiếp cận bằng mock mà docs mô tả: Arrange là tạo mock và handler, Act là gọi `handleRequest`, Assert là `verify` message đã gửi.

## 8. Các bước tiếp theo và tài nguyên

**📘 Theo docs AWS**

Dùng các tài nguyên sau để tìm hiểu thêm và khám phá các ví dụ thực tế về việc test.

**Các bản hiện thực mẫu**

[Serverless Test Samples repository](https://github.com/aws-samples/serverless-test-samples) trên GitHub chứa các ví dụ cụ thể về test theo các mẫu và thực hành tốt nhất được mô tả trong hướng dẫn này. Repository chứa code mẫu và các bài hướng dẫn từng bước về quá trình test bằng mock, emulation và trên cloud được mô tả ở các mục trước. Dùng repository này để nắm được hướng dẫn test serverless mới nhất từ AWS.

**Đọc thêm**

Vào [Serverless Land](https://serverlessland.com/) để xem các blog, video và khóa đào tạo mới nhất về công nghệ serverless của AWS.

Các bài blog AWS sau cũng nên đọc:

- [Accelerating serverless development with AWS SAM Accelerate](https://aws.amazon.com/blogs/compute/accelerating-serverless-development-with-aws-sam-accelerate/) (bài blog AWS)
- [Increasing development speed with CDK Watch](https://aws.amazon.com/blogs/developer/increasing-development-speed-with-cdk-watch/) (bài blog AWS)
- [Mocking service integrations with AWS Step Functions Local](https://aws.amazon.com/blogs/compute/mocking-service-integrations-with-aws-step-functions-local/) (bài blog AWS)
- [Getting started with testing serverless applications](https://aws.amazon.com/blogs/compute/getting-started-with-testing-serverless-applications/) (bài blog AWS)

**Công cụ**

- AWS SAM – [Testing and debugging serverless applications](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-test-and-debug.html)
- AWS SAM – [Integrating with automated tests](https://docs.aws.amazon.com/serverless-application-model/latest/developerguide/serverless-sam-cli-using-automated-tests.html)
- Lambda – [Testing Lambda functions in the Lambda console](03-08-05-testing-functions.md)

**💡 Giải thích thêm**

Mẫu test bằng Java trong repository trên nằm ở thư mục [java-test-samples](https://github.com/aws-samples/serverless-test-samples/tree/main/java-test-samples). Nên bắt đầu từ `apigw-lambda-list-s3-buckets`.
