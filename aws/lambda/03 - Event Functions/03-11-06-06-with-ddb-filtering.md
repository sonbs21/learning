# Using event filtering with a DynamoDB event source

> Nguồn: **AWS Lambda Developer Guide — Using event filtering with a DynamoDB event source**
> <https://docs.aws.amazon.com/lambda/latest/dg/with-ddb-filtering.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [DynamoDB event](#1-dynamodb-event)
   - [1.1. Lọc theo key của table](#11-lọc-theo-key-của-table)
2. [Lọc theo attribute của table](#2-lọc-theo-attribute-của-table)
3. [Lọc bằng biểu thức Boolean](#3-lọc-bằng-biểu-thức-boolean)
4. [Dùng toán tử Exists](#4-dùng-toán-tử-exists)
5. [Định dạng JSON khi lọc DynamoDB](#5-định-dạng-json-khi-lọc-dynamodb)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Bạn có thể dùng event filtering để kiểm soát record nào từ một stream hoặc queue được Lambda gửi tới Event Function. Để biết thông tin chung về cách event filtering hoạt động, xem [Control which events Lambda sends to your Event Function](03-08-04-invocation-eventfiltering.md).

Phần này tập trung vào event filtering cho DynamoDB event source.

> **Lưu ý**
>
> DynamoDB event source mapping chỉ hỗ trợ lọc trên key `dynamodb`.

## 1. DynamoDB event

**📘 Theo docs AWS**

Giả sử bạn có một DynamoDB table với primary key `CustomerName` và các attribute `AccountManager` và `PaymentTerms`. Sau đây là một record ví dụ từ stream của DynamoDB table.

```
{
      "eventID": "1",
      "eventVersion": "1.0",
      "dynamodb": {
          "ApproximateCreationDateTime": "1678831218.0",
          "Keys": {
              "CustomerName": {
                  "S": "AnyCompany Industries"
              }
          },
          "NewImage": {
              "AccountManager": {
                  "S": "Pat Candella"
              },
              "PaymentTerms": {
                  "S": "60 days"
              },
              "CustomerName": {
                  "S": "AnyCompany Industries"
              }
          },
          "SequenceNumber": "111",
          "SizeBytes": 26,
          "StreamViewType": "NEW_IMAGE"
      }
  }
```

Để lọc theo giá trị key và attribute trong DynamoDB table, dùng key `dynamodb` trong record. Các phần sau cung cấp ví dụ cho các loại filter khác nhau.

### 1.1. Lọc theo key của table

**📘 Theo docs AWS**

Giả sử bạn muốn Event Function chỉ xử lý các record có primary key `CustomerName` là "AnyCompany Industries". Object `FilterCriteria` sẽ như sau.

```
{
     "Filters": [
          {
              "Pattern": "{ \"dynamodb\" : { \"Keys\" : { \"CustomerName\" : { \"S\" : [ \"AnyCompany Industries\" ] } } } }"
          }
      ]
 }
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
     "dynamodb": {
          "Keys": {
              "CustomerName": {
                  "S": [ "AnyCompany Industries" ]
                  }
              }
          }
 }
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "dynamodb" : { "Keys" : { "CustomerName" : { "S" : [ "AnyCompany Industries" ] } } } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:dynamodb:us-east-2:123456789012:table/my-table \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"dynamodb\" : { \"Keys\" : { \"CustomerName\" : { \"S\" : [ \"AnyCompany Industries\" ] } } } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"dynamodb\" : { \"Keys\" : { \"CustomerName\" : { \"S\" : [ \"AnyCompany Industries\" ] } } } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
   Filters:
     - Pattern: '{ "dynamodb" : { "Keys" : { "CustomerName" : { "S" : [ "AnyCompany Industries" ] } } } }'
```

**💡 Giải thích thêm**

- `Pattern` là một **chuỗi** chứa JSON, nên trong `FilterCriteria` và AWS CLI, mọi dấu `"` bên trong phải escape thành `\"`. Ở console và AWS SAM (bọc trong nháy đơn) thì không cần.
- `"S"` là kiểu dữ liệu String của DynamoDB. Nó nằm giữa tên attribute và giá trị, đúng như trong record.
- Các lệnh `create-event-source-mapping` trên trang này dùng ARN của table (`…:table/my-table`) và thiếu `--starting-position`. Khi chạy thật, dùng ARN của **stream** (dạng `…:table/my-table/stream/<timestamp>`) và thêm `--starting-position`. Xem [Lambda parameters for Amazon DynamoDB event source mappings](03-11-06-05-services-ddb-params.md).

## 2. Lọc theo attribute của table

**📘 Theo docs AWS**

Với DynamoDB, bạn cũng có thể dùng các key `NewImage` và `OldImage` để lọc theo giá trị attribute. Giả sử bạn muốn lọc lấy các record có attribute `AccountManager` trong table image mới nhất là "Pat Candella" hoặc "Shirley Rodriguez". Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"dynamodb\" : { \"NewImage\" : { \"AccountManager\" : { \"S\" : [ \"Pat Candella\", \"Shirley Rodriguez\" ] } } } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{
    "dynamodb": {
        "NewImage": {
            "AccountManager": {
                "S": [ "Pat Candella", "Shirley Rodriguez" ]
            }
        }
    }
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "dynamodb" : { "NewImage" : { "AccountManager" : { "S" : [ "Pat Candella", "Shirley Rodriguez" ] } } } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:dynamodb:us-east-2:123456789012:table/my-table \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"dynamodb\" : { \"NewImage\" : { \"AccountManager\" : { \"S\" : [ \"Pat Candella\", \"Shirley Rodriguez\" ] } } } }"}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"dynamodb\" : { \"NewImage\" : { \"AccountManager\" : { \"S\" : [ \"Pat Candella\", \"Shirley Rodriguez\" ] } } } }"}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "dynamodb" : { "NewImage" : { "AccountManager" : { "S" : [ "Pat Candella", "Shirley Rodriguez" ] } } } }'
```

## 3. Lọc bằng biểu thức Boolean

**📘 Theo docs AWS**

Bạn cũng có thể tạo filter bằng biểu thức Boolean AND. Các biểu thức này có thể gồm cả tham số key lẫn tham số attribute của table. Giả sử bạn muốn lọc lấy các record có giá trị `NewImage` của `AccountManager` là "Pat Candella" và giá trị `OldImage` là "Terry Whitlock". Object `FilterCriteria` sẽ như sau.

```
{
    "Filters": [
        {
            "Pattern": "{ \"dynamodb\" : { \"NewImage\" : { \"AccountManager\" : { \"S\" : [ \"Pat Candella\" ] } }, \"OldImage\" : { \"AccountManager\" : { \"S\" : [ \"Terry Whitlock\" ] } } } }"
        }
    ]
}
```

Để dễ nhìn hơn, đây là giá trị `Pattern` của filter viết dưới dạng JSON thường.

```
{ 
    "dynamodb" : { 
        "NewImage" : { 
            "AccountManager" : { 
                "S" : [ 
                    "Pat Candella" 
                ] 
            } 
        }, 
        "OldImage": { 
            "AccountManager": { 
                "S": [ 
                    "Terry Whitlock" 
                ] 
            } 
        } 
    } 
}
```

Bạn có thể thêm filter bằng console, AWS CLI hoặc một AWS SAM template.

**Console**

Để thêm filter này bằng console, làm theo hướng dẫn trong [Attaching filter criteria to an event source mapping (console)](03-08-04-invocation-eventfiltering.md) và nhập chuỗi sau vào **Filter criteria**.

```
{ "dynamodb" : { "NewImage" : { "AccountManager" : { "S" : [ "Pat Candella" ] } }, "OldImage" : { "AccountManager" : { "S" : [ "Terry Whitlock" ] } } } }
```

**AWS CLI**

Để tạo một event source mapping mới với filter criteria này bằng AWS Command Line Interface (AWS CLI), chạy lệnh sau.

```
aws lambda create-event-source-mapping \
    --function-name my-function \
    --event-source-arn arn:aws:dynamodb:us-east-2:123456789012:table/my-table \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"dynamodb\" : { \"NewImage\" : { \"AccountManager\" : { \"S\" : [ \"Pat Candella\" ] } }, \"OldImage\" : { \"AccountManager\" : { \"S\" : [ \"Terry Whitlock\" ] } } } } "}]}'
```

Để thêm filter criteria này vào một event source mapping có sẵn, chạy lệnh sau.

```
aws lambda update-event-source-mapping \
    --uuid "a1b2c3d4-5678-90ab-cdef-11111EXAMPLE" \
    --filter-criteria '{"Filters": [{"Pattern": "{ \"dynamodb\" : { \"NewImage\" : { \"AccountManager\" : { \"S\" : [ \"Pat Candella\" ] } }, \"OldImage\" : { \"AccountManager\" : { \"S\" : [ \"Terry Whitlock\" ] } } } } "}]}'
```

**AWS SAM**

Để thêm filter này bằng AWS SAM, thêm đoạn sau vào YAML template cho event source của bạn.

```YAML
FilterCriteria:
  Filters:
    - Pattern: '{ "dynamodb" : { "NewImage" : { "AccountManager" : { "S" : [ "Pat Candella" ] } }, "OldImage" : { "AccountManager" : { "S" : [ "Terry Whitlock" ] } } } }'
```

> **Lưu ý**
>
> DynamoDB event filtering không hỗ trợ dùng các toán tử số (numeric equals và numeric range). Kể cả khi item trong table được lưu dưới dạng số, các tham số này được chuyển thành chuỗi trong JSON record object.

**💡 Giải thích thêm**

| Muốn | Viết |
| --- | --- |
| HOẶC giữa các giá trị của một field | Đặt nhiều giá trị trong cùng một mảng: `"S": ["Pat Candella", "Shirley Rodriguez"]` |
| VÀ giữa các field | Đặt nhiều field trong cùng một pattern: `NewImage` và `OldImage` |

Filter ở phần này bắt đúng thời điểm khách hàng được **chuyển** từ Terry Whitlock sang Pat Candella, vì nó so cả giá trị cũ lẫn giá trị mới.

## 4. Dùng toán tử Exists

**📘 Theo docs AWS**

Do cách các JSON event object từ DynamoDB được cấu trúc, việc dùng toán tử Exists cần đặc biệt cẩn thận. Toán tử Exists chỉ hoạt động trên các leaf node trong event JSON, nên nếu filter pattern dùng Exists để kiểm tra một node trung gian, nó sẽ không hoạt động. Xét DynamoDB table item sau:

```JSON
{
  "UserID": {"S": "12345"},
  "Name": {"S": "John Doe"},
  "Organizations": {"L": [
      {"S":"Sales"},
      {"S":"Marketing"},
      {"S":"Support"}
    ]
  }
}
```

Có thể bạn muốn tạo một filter pattern như sau để kiểm tra các event có chứa `"Organizations"`:

```
{ "dynamodb" : { "NewImage" : { "Organizations" : [ { "exists": true } ] } } }
```

Tuy nhiên, filter pattern này sẽ không bao giờ khớp, vì `"Organizations"` không phải leaf node. Ví dụ sau cho thấy cách dùng đúng toán tử Exists để tạo filter pattern mong muốn:

```
{ "dynamodb" : { "NewImage" : {"Organizations": {"L": {"S": [ {"exists": true } ] } } } } }
```

**💡 Giải thích thêm**

Trong item này, đường đi tới giá trị thật là `Organizations` → `L` (List) → `S` (String) → `"Sales"`. Chỉ `S` chứa giá trị cuối cùng, nên `exists` phải đặt ở đó.

## 5. Định dạng JSON khi lọc DynamoDB

**📘 Theo docs AWS**

Để lọc đúng event từ DynamoDB source, cả field dữ liệu và filter criteria cho field dữ liệu (`dynamodb`) đều phải ở định dạng JSON hợp lệ. Nếu một trong hai không phải JSON hợp lệ, Lambda bỏ message hoặc ném exception. Bảng sau tóm tắt hành vi cụ thể:

| Định dạng dữ liệu đến | Định dạng filter pattern cho data property | Hành động |
| --- | --- | --- |
| JSON hợp lệ | JSON hợp lệ | Lambda lọc theo filter criteria của bạn. |
| JSON hợp lệ | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| JSON hợp lệ | Không phải JSON | Lambda ném exception tại thời điểm tạo hoặc cập nhật event source mapping. Filter pattern cho data property phải ở định dạng JSON hợp lệ. |
| Không phải JSON | JSON hợp lệ | Lambda bỏ record. |
| Không phải JSON | Không có filter pattern cho data property | Lambda lọc (chỉ trên các metadata property khác) theo filter criteria của bạn. |
| Không phải JSON | Không phải JSON | Lambda ném exception tại thời điểm tạo hoặc cập nhật event source mapping. Filter pattern cho data property phải ở định dạng JSON hợp lệ. |
