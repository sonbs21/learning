# Lambda code signing with AWS Signer

> Nguồn: **AWS Lambda Developer Guide — Lambda code signing with AWS Signer**
> <https://docs.aws.amazon.com/lambda/latest/dg/governance-code-signing.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Nội dung](#0-nội-dung)

---

## 0. Nội dung

**📘 Theo docs AWS**

[AWS Signer](https://docs.aws.amazon.com/signer/latest/developerguide/Welcome.html) là một dịch vụ ký code được quản lý hoàn toàn, mà bạn có thể dùng để xác thực code theo một chữ ký số nhằm xác nhận code không bị thay đổi và đến từ một nhà phát hành đáng tin cậy. AWS Signer có thể được dùng cùng với AWS Lambda để xác minh rằng function và layer không bị thay đổi trước khi deploy vào các môi trường AWS của bạn. Điều này bảo vệ tổ chức của bạn khỏi các tác nhân độc hại có thể đã lấy được thông tin xác thực để tạo function mới hoặc cập nhật function có sẵn.

Để thiết lập code signing cho Lambda function, bắt đầu bằng cách tạo một S3 bucket có bật versioning. Sau đó, tạo một signing profile với AWS Signer, chỉ định Lambda làm platform, rồi chỉ định số ngày mà signing profile có hiệu lực. Ví dụ:

```yaml
  Signer:
    Type: AWS::Signer::SigningProfile
    Properties:
      PlatformId: AWSLambda-SHA384-ECDSA
      SignatureValidityPeriod:
        Type: DAYS
        Value: !Ref pValidDays
```

Sau đó dùng signing profile và tạo một signing configuration với Lambda. Bạn phải chỉ định việc cần làm khi signing configuration gặp một artifact không khớp với chữ ký số mà nó mong đợi: cảnh báo (nhưng cho phép deploy) hoặc thực thi (và chặn deploy). Ví dụ dưới đây được cấu hình để thực thi và chặn các lần deploy.

```yaml
  SigningConfig:
    Type: AWS::Lambda::CodeSigningConfig
    Properties:
      AllowedPublishers:
        SigningProfileVersionArns:
          - !GetAtt Signer.ProfileVersionArn
      CodeSigningPolicies:
        UntrustedArtifactOnDeployment: Enforce
```

Bây giờ bạn đã cấu hình AWS Signer với Lambda để chặn các lần deploy không đáng tin cậy. Giả sử bạn đã code xong một yêu cầu tính năng và giờ sẵn sàng deploy function. Bước đầu tiên là nén code cùng các dependency phù hợp rồi ký artifact bằng signing profile bạn đã tạo. Bạn có thể làm điều này bằng cách upload zip artifact lên S3 bucket rồi bắt đầu một signing job.

```
aws signer start-signing-job \
--source 's3={bucketName=your-versioned-bucket,key=your-prefix/your-zip-artifact.zip,version=QyaJ3c4qa50LXV.9VaZgXHlsGbvCXxpT}' \
--destination 's3={bucketName=your-versioned-bucket,prefix=your-prefix/}' \
--profile-name your-signer-id
```

Bạn nhận được output như sau, trong đó `jobId` là object được tạo trong bucket và prefix đích, còn `jobOwner` là AWS account ID gồm 12 chữ số nơi job được chạy.

```json
{
    "jobId": "87a3522b-5c0b-4d7d-b4e0-4255a8e05388",
    "jobOwner": "111122223333"
  }
```

Và giờ bạn có thể deploy function bằng S3 object đã ký và code signing configuration đã tạo.

```yaml
  Fn:
    Type: AWS::Serverless::Function
    Properties:
      CodeUri: s3://your-versioned-bucket/your-prefix/87a3522b-5c0b-4d7d-b4e0-4255a8e05388.zip
      Handler: fn.handler
      Role: !GetAtt FnRole.Arn
      CodeSigningConfigArn: !Ref pSigningConfigArn
```

Ngoài ra, bạn có thể thử deploy function với zip artifact nguồn ban đầu chưa ký. Việc deploy sẽ thất bại với thông báo sau:

```
Lambda cannot deploy the function. The function or layer might be signed using a signature that the client is not configured to accept. Check the provided signature for unsigned.
```

Nếu bạn build và deploy function bằng AWS Serverless Application Model (AWS SAM), lệnh package lo việc upload zip artifact lên S3, đồng thời bắt đầu signing job và lấy artifact đã ký. Bạn có thể làm điều này bằng lệnh và các tham số sau:

```
sam package -t your-template.yaml \
--output-template-file your-output.yaml \
--s3-bucket your-versioned-bucket \
--s3-prefix your-prefix \
--signing-profiles your-signer-id
```

AWS Signer giúp bạn xác minh rằng các zip artifact được deploy vào account của bạn là đáng tin cậy để deploy. Bạn có thể đưa quy trình trên vào CI/CD pipeline và yêu cầu mọi function phải có một code signing configuration bằng các kỹ thuật nêu ở các chủ đề trước. Bằng cách dùng code signing với các lần deploy Lambda function, bạn ngăn các tác nhân độc hại có thể đã lấy được thông tin xác thực để tạo hoặc cập nhật function chèn code độc hại vào function của bạn.

**💡 Giải thích thêm**

Các bước, rút gọn:

1. Tạo **signing profile** (ai được ký).
2. Tạo **code signing configuration** của Lambda (tin profile nào, sai thì `Warn` hay `Enforce`).
3. Upload gói `.zip` hoặc `.jar` lên bucket có versioning, rồi chạy signing job.
4. Deploy function từ file đã ký, kèm `CodeSigningConfigArn`.

Với Java, build xong rồi mới ký. Chỉ cần build lại là gói thay đổi và phải ký lại.

`--signing-profiles` của SAM nhận cặp *tên function hoặc layer*=*tên profile*, ví dụ `--signing-profiles Fn=my_profile`. Lệnh mẫu ở trên chỉ ghi tên profile, thiếu phần tên function.

Cách làm trên console nằm ở trang [Creating code signing configurations for Lambda](06-09-01-configuration-codesigning-create.md).
