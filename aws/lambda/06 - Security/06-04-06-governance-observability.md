# Implement observability for Lambda security and compliance

> Nguồn: **AWS Lambda Developer Guide — Implement observability for Lambda security and compliance**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-observability.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Khả năng quan sát cấu hình Lambda](#1-khả-năng-quan-sát-cấu-hình-lambda)
2. [Khả năng quan sát mức tuân thủ của Lambda](#2-khả-năng-quan-sát-mức-tuân-thủ-của-lambda)
3. [Khả năng quan sát ranh giới của Lambda function bằng Security Hub CSPM](#3-khả-năng-quan-sát-ranh-giới-của-lambda-function-bằng-security-hub-cspm)
4. [Xử lý các phát hiện từ observability](#4-xử-lý-các-phát-hiện-từ-observability)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Config là một công cụ hữu ích để tìm và sửa các tài nguyên AWS Serverless không tuân thủ. Mọi thay đổi bạn thực hiện với tài nguyên serverless đều được ghi lại trong AWS Config. Ngoài ra, với AWS Config, bạn có thể lưu dữ liệu snapshot cấu hình trên S3.

Bạn có thể dùng Amazon Athena và AWS Quick để tạo dashboard và xem dữ liệu AWS Config. Trong [Detect non-compliant Lambda deployments and configurations with AWS Config](06-04-03-governance-config-detection.md), chúng tôi đã trình bày cách trực quan hóa một cấu hình nhất định như Lambda layer. Chủ đề này mở rộng các khái niệm đó.

## 1. Khả năng quan sát cấu hình Lambda

**📘 Theo docs AWS**

Bạn có thể dùng truy vấn để lấy các cấu hình quan trọng như AWS account ID, Region, cấu hình AWS X-Ray tracing, cấu hình VPC, kích thước bộ nhớ, runtime và tag. Dưới đây là một truy vấn mẫu bạn có thể dùng để lấy thông tin này từ Athena:

```
WITH unnested AS (
    SELECT
      item.awsaccountid AS account_id,
      item.awsregion AS region,
      item.configuration AS lambda_configuration,
      item.resourceid AS resourceid,
      item.resourcename AS resourcename,
      item.configuration AS configuration,
      json_parse(item.configuration) AS lambda_json
    FROM
      default.aws_config_configuration_snapshot,
      UNNEST(configurationitems) as t(item)
    WHERE
      "dt" = 'latest'
      AND item.resourcetype = 'AWS::Lambda::Function'
  )
  
  SELECT DISTINCT
    account_id,
    tags,
    region as Region,
    resourcename as FunctionName,
    json_extract_scalar(lambda_json, '$.memorySize') AS memory_size,
    json_extract_scalar(lambda_json, '$.timeout') AS timeout,
    json_extract_scalar(lambda_json, '$.runtime') AS version
    json_extract_scalar(lambda_json, '$.vpcConfig.SubnetIds') AS vpcConfig
    json_extract_scalar(lambda_json, '$.tracingConfig.mode') AS tracingConfig
  FROM
    unnested
```

Bạn có thể dùng truy vấn để xây dựng một dashboard Quick và trực quan hóa dữ liệu. Để tổng hợp dữ liệu cấu hình tài nguyên AWS, tạo bảng trong Athena, và xây dựng dashboard Quick trên dữ liệu từ Athena, xem [Visualizing AWS Config data using Athena and AWS Quick](https://aws.amazon.com/blogs/mt/visualizing-aws-config-data-using-amazon-athena-and-amazon-quicksight/) trên blog AWS Cloud Operations and Management. Đáng chú ý, truy vấn này cũng lấy thông tin tag của các function. Điều này cho phép hiểu sâu hơn về workload và môi trường của bạn, đặc biệt nếu bạn dùng tag tùy chỉnh.

![Kết quả truy vấn trong dashboard Quick.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-observability-1.png)

Để biết thêm về các hành động bạn có thể thực hiện, xem phần [Xử lý các phát hiện từ observability](#4-xử-lý-các-phát-hiện-từ-observability) ở phía sau chủ đề này.

**💡 Giải thích thêm**

Truy vấn mẫu thiếu dấu phẩy ở cuối hai dòng `… AS version` và `… AS vpcConfig`, nên phải thêm vào mới chạy được. Cột `version` ở đây chứa **runtime**, không phải phiên bản function.

## 2. Khả năng quan sát mức tuân thủ của Lambda

**📘 Theo docs AWS**

Với dữ liệu do AWS Config tạo ra, bạn có thể tạo các dashboard ở mức tổ chức để giám sát tuân thủ. Điều này cho phép theo dõi và giám sát nhất quán:

- Các compliance pack theo điểm tuân thủ
- Các rule theo tài nguyên không tuân thủ
- Trạng thái tuân thủ

![Dashboard AWS Config console.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-observability-2.png)

Kiểm tra từng rule để nhận diện các tài nguyên không tuân thủ rule đó. Ví dụ, nếu tổ chức của bạn bắt buộc mọi Lambda function phải được liên kết với một VPC và nếu bạn đã deploy một AWS Config rule để xác định việc tuân thủ, bạn có thể chọn rule `lambda-inside-vpc` trong danh sách ở trên.

![Xem các tài nguyên không tuân thủ trong AWS Config console.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-observability-3.png)

Để biết thêm về các hành động bạn có thể thực hiện, xem phần [Xử lý các phát hiện từ observability](#4-xử-lý-các-phát-hiện-từ-observability) bên dưới.

## 3. Khả năng quan sát ranh giới của Lambda function bằng Security Hub CSPM

**📘 Theo docs AWS**

![Sơ đồ ví dụ các input của AWS Security Hub CSPM cho Lambda, như resource policy, runtime và code.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-observability-4.png)

Để đảm bảo các dịch vụ AWS gồm Lambda được dùng một cách an toàn, AWS đã giới thiệu Foundational Security Best Practices v1.0.0. Bộ thực hành tốt nhất này cung cấp hướng dẫn rõ ràng để bảo mật tài nguyên và dữ liệu trong môi trường AWS, nhấn mạnh tầm quan trọng của việc duy trì một tư thế bảo mật vững chắc. AWS Security Hub CSPM bổ sung cho điều này bằng cách cung cấp một trung tâm bảo mật và tuân thủ thống nhất. Nó tổng hợp, sắp xếp và ưu tiên các phát hiện bảo mật từ nhiều dịch vụ AWS như Amazon Inspector, AWS Identity and Access Management Access Analyzer và Amazon GuardDuty.

Nếu bạn đã bật Security Hub CSPM, Amazon Inspector, IAM Access Analyzer và GuardDuty trong tổ chức AWS, Security Hub CSPM tự động tổng hợp các phát hiện từ những dịch vụ này. Chẳng hạn, xét Amazon Inspector. Bằng Security Hub CSPM, bạn có thể nhận diện hiệu quả các lỗ hổng code và package trong Lambda function. Trong Security Hub CSPM console, đi tới phần dưới cùng có nhãn **Latest findings from AWS integrations**. Ở đây, bạn có thể xem và phân tích các phát hiện từ nhiều dịch vụ AWS tích hợp.

![Phần Latest findings from AWS integrations trong Security Hub CSPM console.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-observability-5.png)

Để xem chi tiết, chọn link **See findings** ở cột thứ hai. Thao tác này hiển thị danh sách phát hiện được lọc theo sản phẩm, như Amazon Inspector. Để giới hạn tìm kiếm ở Lambda function, đặt `ResourceType` thành `AwsLambdaFunction`. Thao tác này hiển thị các phát hiện từ Amazon Inspector liên quan tới Lambda function.

![Lọc kết quả Amazon Inspector liên quan tới Lambda function.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-observability-6.png)

Với GuardDuty, bạn có thể nhận diện các mẫu network traffic đáng ngờ. Những bất thường như vậy có thể gợi ý sự tồn tại của code có khả năng độc hại trong Lambda function.

Với IAM Access Analyzer, bạn có thể kiểm tra các policy, đặc biệt là các policy có condition statement cấp quyền truy cập function cho các thực thể bên ngoài. Hơn nữa, IAM Access Analyzer đánh giá các quyền được đặt khi dùng thao tác [AddPermission](https://docs.aws.amazon.com/lambda/latest/api/API_AddPermission.html) trong Lambda API cùng với một `EventSourceToken`.

**💡 Giải thích thêm**

| Dịch vụ | Trả lời câu hỏi |
| --- | --- |
| Amazon Inspector | Code và thư viện có lỗ hổng không? |
| Amazon GuardDuty | Function có đang giao tiếp mạng đáng ngờ không? |
| IAM Access Analyzer | Ai bên ngoài truy cập được function? |
| Security Hub CSPM | Gom kết quả của cả ba về một nơi |

## 4. Xử lý các phát hiện từ observability

**📘 Theo docs AWS**

Vì Lambda function có thể có cấu hình rất đa dạng và yêu cầu riêng biệt, một giải pháp tự động hóa chuẩn để khắc phục có thể không phù hợp với mọi tình huống. Ngoài ra, các thay đổi được triển khai khác nhau ở các môi trường khác nhau. Nếu bạn gặp bất kỳ cấu hình nào có vẻ không tuân thủ, hãy cân nhắc các hướng dẫn sau:

1. **Chiến lược gắn tag**

Chúng tôi khuyến nghị triển khai một chiến lược gắn tag toàn diện. Mỗi Lambda function nên được gắn tag với các thông tin chính như:

- **Owner:** Người hoặc đội chịu trách nhiệm về function.
- **Environment:** Production, staging, development hoặc sandbox.
- **Application:** Bối cảnh rộng hơn mà function này thuộc về, nếu có.

2. **Liên hệ chủ sở hữu**

Thay vì tự động hóa các thay đổi gây gián đoạn (như điều chỉnh cấu hình VPC), hãy chủ động liên hệ chủ sở hữu của các function không tuân thủ (được nhận diện bằng owner tag) và cho họ đủ thời gian để:

- Điều chỉnh các cấu hình không tuân thủ trên Lambda function.
- Cung cấp lời giải thích và yêu cầu ngoại lệ, hoặc tinh chỉnh các tiêu chuẩn tuân thủ.

3. **Duy trì một cơ sở dữ liệu quản lý cấu hình (CMDB)**

Tuy tag có thể cung cấp ngữ cảnh ngay lập tức, việc duy trì một CMDB tập trung có thể mang lại hiểu biết sâu hơn. Nó có thể chứa thông tin chi tiết hơn về mỗi Lambda function, các phụ thuộc của nó và metadata quan trọng khác. Một CMDB là nguồn tài nguyên vô giá cho việc kiểm toán, kiểm tra tuân thủ và nhận diện chủ sở hữu function.

Khi bối cảnh hạ tầng serverless liên tục phát triển, điều thiết yếu là có lập trường chủ động với việc giám sát. Với các công cụ như AWS Config, Security Hub CSPM và Amazon Inspector, các bất thường tiềm ẩn hoặc cấu hình không tuân thủ có thể được nhận diện nhanh chóng. Tuy nhiên, chỉ riêng công cụ không thể đảm bảo tuân thủ hoàn toàn hoặc cấu hình tối ưu. Điều quan trọng là kết hợp các công cụ này với các quy trình được ghi chép tốt và các thực hành tốt nhất.

- **Vòng phản hồi:** Khi đã thực hiện các bước khắc phục, hãy đảm bảo có một vòng phản hồi. Nghĩa là định kỳ xem lại các tài nguyên không tuân thủ để xác nhận chúng đã được cập nhật hay vẫn chạy với cùng các vấn đề đó.
- **Tài liệu:** Luôn ghi lại các quan sát, hành động đã thực hiện và mọi ngoại lệ đã cấp. Tài liệu phù hợp không chỉ giúp ích khi kiểm toán mà còn hỗ trợ cải thiện quy trình để tuân thủ và bảo mật tốt hơn trong tương lai.
- **Đào tạo và nâng cao nhận thức:** Đảm bảo mọi bên liên quan, đặc biệt là chủ sở hữu Lambda function, thường xuyên được đào tạo và nắm được các thực hành tốt nhất, chính sách của tổ chức và các yêu cầu tuân thủ. Các workshop, webinar hoặc buổi đào tạo thường xuyên có thể giúp ích rất nhiều trong việc đảm bảo mọi người có cùng hiểu biết về bảo mật và tuân thủ.

Tóm lại, tuy các công cụ và công nghệ cung cấp khả năng mạnh mẽ để phát hiện và đánh dấu các vấn đề tiềm ẩn, yếu tố con người, gồm sự thấu hiểu, giao tiếp, đào tạo và tài liệu, vẫn giữ vai trò then chốt. Cùng nhau, chúng tạo thành một sự kết hợp hiệu quả để đảm bảo Lambda function và hạ tầng rộng hơn của bạn luôn tuân thủ, an toàn và được tối ưu cho nhu cầu kinh doanh.
