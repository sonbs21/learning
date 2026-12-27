# Configuring Amazon S3 Files access

> Nguồn: **AWS Lambda Developer Guide — Configuring Amazon S3 Files access**
> <https://docs.aws.amazon.com/lambda/latest/dg/configuration-filesystem-s3files.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Điều kiện cần có và thiết lập](#1-điều-kiện-cần-có-và-thiết-lập)
2. [Permission của execution role và user](#2-permission-của-execution-role-và-user)
3. [Kết nối tới file system (console)](#3-kết-nối-tới-file-system-console)
4. [Cấu hình direct read](#4-cấu-hình-direct-read)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

Amazon S3 Files cung cấp một file system dùng chung, kết nối trực tiếp mọi tài nguyên tính toán AWS với dữ liệu của bạn trong Amazon S3. Amazon S3 Files cho phép truy cập các Amazon S3 object như file, bằng các thao tác file system chuẩn như đọc và ghi trên local mount path. Tìm hiểu thêm về [Amazon S3 Files](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files.html).

## 1. Điều kiện cần có và thiết lập

**📘 Theo docs AWS**

Trước khi thiết lập Amazon S3 Files với Lambda function, đảm bảo bạn có:

- Một Amazon S3 file system và các mount target ở trạng thái available, trong cùng tài khoản và AWS Region với Lambda function.
- Một Lambda function trong cùng VPC với mount target. Bạn phải có một mount target ở mỗi subnet mà function được deploy.
- Các security group cho phép traffic NFS (port 2049) giữa Lambda function và các mount target. [Tìm hiểu thêm về cách cấu hình security group](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-prereq-policies.html#s3-files-prereq-security-groups).

Xem thêm các chủ đề sau trong *Amazon S3 User Guide*:

- [Getting started with Amazon S3 Files](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-getting-started.html)
- [Amazon S3 Files prerequisites](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-prereq-policies.html)
- [Amazon S3 Files best practices](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-best-practices.html)

## 2. Permission của execution role và user

**📘 Theo docs AWS**

Execution role của function phải có các permission sau để truy cập một Amazon S3 Files file system:

**Permission của execution role**

- **s3files:ClientMount** – Cần để mount file system.
- **s3files:ClientWrite** – Cần cho truy cập đọc-ghi. Không cần cho kết nối read-only.

Các permission này có trong managed policy [AmazonS3FilesClientReadWriteAccess](https://docs.aws.amazon.com/aws-managed-policy/latest/reference/AmazonS3FilesClientReadWriteAccess.html). Ngoài ra, execution role phải có các [permission cần để kết nối tới VPC của file system](03-07-09-configuration-vpc.md).

> **Lưu ý**
>
> Amazon S3 Files tối ưu throughput bằng cách stream các read request đủ điều kiện trực tiếp từ Amazon S3 bucket của bạn. Direct read được bật theo mặc định cho function cấu hình từ 512 MB memory trở lên. Xem thêm [Cấu hình direct read](#4-cấu-hình-direct-read).

Function cũng cần các permission sau để đọc trực tiếp từ Amazon S3:

- **s3:GetObject**
- **s3:GetObjectVersion**

Để biết thêm về các permission cần có, xem [IAM permissions for Amazon S3 Files](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-prereq-policies.html#s3-files-prereq-iam) trong *Amazon S3 User Guide*.

Khi bạn cấu hình file system trong console, Lambda dùng permission của bạn để xác minh các mount target và access point. Để cấu hình function kết nối tới file system, user của bạn cần các permission sau:

**Permission của user**

- **s3files:ListFileSystems**
- **s3files:ListAccessPoints**
- **s3files:GetFileSystem**
- **s3files:GetAccessPoint**
- **s3files:CreateAccessPoint** – Cần nếu gắn file system vào function từ console.

Policy ví dụ sau cấp cho execution role của function permission mount một Amazon S3 file system với quyền đọc-ghi, và đọc trực tiếp từ Amazon S3.

```JSON
{
    "Version": "2012-10-17", 		 	 	 
    "Statement": [
        {
            "Sid": "S3FilesLambdaAccess",
            "Effect": "Allow",
            "Action": [
                "s3files:ClientMount",
                "s3files:ClientWrite"
            ],
            "Resource": "*"
        },
        {
            "Sid": "S3DirectRead",
            "Effect": "Allow",
            "Action": [
                "s3:GetObject",
                "s3:GetObjectVersion"
            ],
            "Resource": "arn:aws:s3:::bucket-name/*"
        },
        {
            "Sid": "S3FilesConsoleSetup",
            "Effect": "Allow",
            "Action": [
                "s3files:ListFileSystems",
                "s3files:ListAccessPoints",
                "s3files:GetFileSystem",
                "s3files:GetAccessPoint",
                "s3files:CreateAccessPoint"
            ],
            "Resource": "*"
        }
    ]
}
```

## 3. Kết nối tới file system (console)

**📘 Theo docs AWS**

Function kết nối tới file system qua mạng cục bộ trong một VPC. Các subnet mà function kết nối tới có thể là chính các subnet chứa mount point của file system, hoặc các subnet trong cùng Availability Zone có thể định tuyến traffic NFS (port 2049) tới file system.

> **Lưu ý**
>
> Nếu function chưa kết nối với VPC, xem [Giving Lambda Event Functions access to resources in an Amazon VPC](03-07-09-configuration-vpc.md).

**Để cấu hình truy cập S3 Files**

1. Mở [trang Event Functions](https://console.aws.amazon.com/lambda/home#/functions) của Lambda console.
2. Chọn một function.
3. Chọn **Configuration**, rồi chọn **File systems**.
4. Chọn **Add file system** (hoặc **Edit** để sửa cấu hình hiện có).
5. Chọn **S3 Files**.
6. Cấu hình các thuộc tính sau:
   - **S3 file system** – Chọn một file system từ danh sách thả xuống.
   - **Access point** (tùy chọn) – Chọn một access point. Nếu file system không có access point nào, Lambda tự động tạo một access point khi bạn lưu (UID/GID 1000:1000, thư mục root `/lambda`, permission 755). Nếu đã có access point, bạn phải chọn một.
   - **Local mount path** – Vị trí mount file system trên Lambda function, bắt đầu bằng `/mnt/`.
   - **Advanced configuration**
     - **Direct S3 Reads** – Kiểm soát việc Lambda có được stream các lượt đọc đủ điều kiện trực tiếp từ Amazon S3 bucket để có throughput cao hơn không. Xem thêm [Cấu hình direct read](#4-cấu-hình-direct-read).
7. Chọn **Save**.

File system được gắn vào lần tiếp theo bạn gọi Lambda function.

## 4. Cấu hình direct read

**📘 Theo docs AWS**

Direct read tối ưu throughput bằng cách stream dữ liệu trực tiếp từ Amazon S3 bucket của bạn. Lambda dùng direct read cho các lượt đọc lớn và khi bộ nhớ hiệu năng cao của file system không chứa dữ liệu file. Xem thêm [How S3 Files delivers performance](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-performance.html#s3-files-performance-how). Cấu hình tùy chọn này thuộc `FileSystemConfigs` của function và chỉ áp dụng cho Amazon S3 file system. Thiết lập `DirectS3Read` nhận các giá trị sau:

- `AUTO` (mặc định) – Bật direct read cho function cấu hình từ 512 MB memory trở lên.
- `ENABLED` – Bật direct read cho function, kể cả function có dưới 512 MB memory.
- `DISABLED` – Định tuyến mọi lượt đọc qua bộ nhớ hiệu năng cao của file system.

> **Lưu ý**
>
> Nếu một direct read thất bại, Lambda tự động chuyển về đọc qua file system.

Để dùng direct read, execution role của function phải có các permission cần thiết. Xem thêm [Amazon S3 Files prerequisite policies](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-files-prereq-policies.html).
