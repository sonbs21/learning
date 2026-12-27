# Detect non-compliant Lambda deployments and configurations with AWS Config

> Nguồn: **AWS Lambda Developer Guide — Detect non-compliant Lambda deployments and configurations with AWS Config**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-config-detection.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Giai đoạn 1: Nhận diện tài nguyên truy cập](#1-giai-đoạn-1-nhận-diện-tài-nguyên-truy-cập)
2. [Giai đoạn 2: Trực quan hóa và thiết kế](#2-giai-đoạn-2-trực-quan-hóa-và-thiết-kế)
3. [Giai đoạn 3: Triển khai và thực thi](#3-giai-đoạn-3-triển-khai-và-thực-thi)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Ngoài việc [đánh giá proactive](06-04-02-governance-config.md), AWS Config cũng có thể phát hiện theo kiểu phản ứng (reactive) các lần deploy tài nguyên và cấu hình không tuân thủ policy governance của bạn. Điều này quan trọng vì các policy governance phát triển dần khi tổ chức của bạn học hỏi và áp dụng các thực hành tốt nhất mới.

Xét một tình huống bạn đặt ra một policy hoàn toàn mới khi deploy hoặc cập nhật Lambda function: mọi Lambda function phải luôn dùng một phiên bản Lambda layer cụ thể đã được phê duyệt. Bạn có thể cấu hình AWS Config để giám sát cấu hình layer của các function mới hoặc được cập nhật. Nếu AWS Config phát hiện một function không dùng phiên bản layer được phê duyệt, nó đánh dấu function là một tài nguyên không tuân thủ.

Bạn có thể tùy chọn cấu hình AWS Config để tự động khắc phục tài nguyên bằng cách chỉ định một remediation action dùng một AWS Systems Manager automation document. Ví dụ, bạn có thể viết một automation document bằng Python dùng AWS SDK for Python (Boto3), cập nhật function không tuân thủ để trỏ tới phiên bản layer được phê duyệt. Như vậy, AWS Config vừa là biện pháp kiểm soát phát hiện vừa là biện pháp kiểm soát khắc phục, tự động hóa việc quản lý tuân thủ.

Hãy chia quy trình này thành ba giai đoạn triển khai quan trọng:

![Ba giai đoạn triển khai là nhận diện, thông báo và triển khai khắc phục.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-detective-1.png)

## 1. Giai đoạn 1: Nhận diện tài nguyên truy cập

**📘 Theo docs AWS**

Bắt đầu bằng cách kích hoạt AWS Config trên các account và cấu hình nó để ghi lại AWS Lambda function. Việc này cho phép AWS Config quan sát khi Lambda function được tạo hoặc cập nhật. Sau đó bạn có thể cấu hình [các custom policy rule](https://docs.aws.amazon.com/config/latest/developerguide/evaluate-config_develop-rules_cfn-guard.html) để kiểm tra các vi phạm policy cụ thể, dùng cú pháp AWS CloudFormation Guard. Guard rule có dạng chung sau:

```
rule name when condition { assertion }
```

Dưới đây là một rule mẫu kiểm tra để đảm bảo một layer không được đặt thành một phiên bản layer cũ:

```
rule desiredlayer when configuration.layers !empty {
    some configuration.layers[*].arn != CONFIG_RULE_PARAMETERS.OldLayerArn
}
```

Hãy tìm hiểu cú pháp và cấu trúc của rule:

- **Tên rule:** Tên của rule trong ví dụ là `desiredlayer`.
- **Điều kiện:** Mệnh đề này chỉ định điều kiện mà rule cần được kiểm tra. Trong ví dụ, điều kiện là `configuration.layers !empty`. Nghĩa là tài nguyên chỉ nên được đánh giá khi thuộc tính `layers` trong cấu hình không rỗng.
- **Assertion:** Sau mệnh đề `when`, một assertion xác định rule kiểm tra điều gì. Assertion `some configuration.layers[*].arn != CONFIG_RULE_PARAMETERS.OldLayerArn` kiểm tra xem có bất kỳ Lambda layer ARN nào không khớp giá trị `OldLayerArn` hay không. Nếu chúng không khớp, assertion là đúng và rule đạt; ngược lại, rule không đạt.

`CONFIG_RULE_PARAMETERS` là một tập tham số đặc biệt được cấu hình cùng AWS Config rule. Trong trường hợp này, `OldLayerArn` là một tham số bên trong `CONFIG_RULE_PARAMETERS`. Điều này cho phép người dùng cung cấp một giá trị ARN cụ thể mà họ coi là cũ hoặc deprecated, rồi rule kiểm tra xem có Lambda function nào đang dùng ARN cũ này không.

**💡 Giải thích thêm**

Rule mẫu có một kẽ hở. `some` nghĩa là "chỉ cần **một** layer thỏa". Nếu function dùng hai layer, trong đó một là layer cũ, layer còn lại vẫn khác `OldLayerArn`, nên rule báo đạt.

| Layer của function | Có `some` | Bỏ `some` |
| --- | --- | --- |
| Chỉ layer cũ | Không đạt | Không đạt |
| Layer cũ và một layer khác | **Đạt** (sai ý định) | Không đạt |
| Chỉ layer mới | Đạt | Đạt |

Bỏ từ `some` thì **mọi** layer phải khác layer cũ, đúng với mục đích hơn.

## 2. Giai đoạn 2: Trực quan hóa và thiết kế

**📘 Theo docs AWS**

AWS Config thu thập dữ liệu cấu hình và lưu dữ liệu đó trong các Amazon Simple Storage Service (Amazon S3) bucket. Bạn có thể dùng [Amazon Athena](https://aws.amazon.com/athena/) để truy vấn dữ liệu này trực tiếp từ S3 bucket. Với Athena, bạn có thể tổng hợp dữ liệu này ở mức tổ chức, tạo ra cái nhìn toàn diện về cấu hình tài nguyên trên mọi account. Để thiết lập tổng hợp dữ liệu cấu hình tài nguyên, xem [Visualizing AWS Config data using Athena and AWS Quick](https://aws.amazon.com/blogs/mt/visualizing-aws-config-data-using-amazon-athena-and-amazon-quicksight/) trên blog AWS Cloud Operations and Management.

Dưới đây là một truy vấn Athena mẫu để nhận diện mọi Lambda function dùng một layer ARN cụ thể:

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
    region as Region,
    resourcename as FunctionName,
    json_extract_scalar(lambda_json, '$.memorySize') AS memory_size,
    json_extract_scalar(lambda_json, '$.timeout') AS timeout,
    json_extract_scalar(lambda_json, '$.version') AS version
  FROM
    unnested
  WHERE
    lambda_configuration LIKE '%arn:aws:lambda:us-east-1:111122223333:layer:AnyGovernanceLayer:24%'
```

Đây là kết quả từ truy vấn:

![Kết quả truy vấn trong Athena console.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-detective-2.png)

Với dữ liệu AWS Config được tổng hợp trên toàn tổ chức, bạn có thể tạo một dashboard bằng [AWS Quick](https://aws.amazon.com/quicksight/). Bằng cách import kết quả Athena vào Quick, bạn có thể trực quan hóa mức độ Lambda function tuân thủ rule về phiên bản layer. Dashboard này có thể làm nổi bật các tài nguyên tuân thủ và không tuân thủ, giúp bạn xác định policy thực thi, như nêu trong [phần tiếp theo](#3-giai-đoạn-3-triển-khai-và-thực-thi). Hình sau là một dashboard ví dụ báo cáo về phân bố các phiên bản layer được áp dụng cho các function trong tổ chức.

![Dashboard Quick ví dụ hiển thị phân bố phiên bản layer trong các Lambda function.](https://docs.aws.amazon.com/lambda/latest/dg/images/governance-config-detective-3.png)

## 3. Giai đoạn 3: Triển khai và thực thi

**📘 Theo docs AWS**

Bây giờ bạn có thể tùy chọn ghép rule phiên bản layer đã tạo ở [giai đoạn 1](#1-giai-đoạn-1-nhận-diện-tài-nguyên-truy-cập) với một remediation action thông qua một Systems Manager automation document, được bạn viết dưới dạng một script Python dùng AWS SDK for Python (Boto3). Script gọi API action [UpdateFunctionConfiguration](https://docs.aws.amazon.com/lambda/latest/api/API_UpdateFunctionConfiguration.html) cho mỗi Lambda function, cập nhật cấu hình function với layer ARN mới. Ngoài ra, bạn có thể cho script gửi một pull request tới code repository để cập nhật layer ARN. Bằng cách này, các lần deploy code trong tương lai cũng được cập nhật với đúng layer ARN.

**💡 Giải thích thêm**

Cách gửi pull request thường bền hơn. Nếu chỉ sửa trực tiếp function trên AWS mà template trong repository vẫn ghi layer cũ, lần deploy sau có thể đưa layer cũ trở lại.
