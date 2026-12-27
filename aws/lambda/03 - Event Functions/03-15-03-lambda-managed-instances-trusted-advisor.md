# Trusted Advisor recommendations for Event Functions

> Nguồn: **AWS Lambda Developer Guide — Trusted Advisor recommendations for Event Functions**
> <https://docs.aws.amazon.com/lambda/latest/dg/lambda-managed-instances-trusted-advisor.html>
>
> **Cách đọc file này**
> - Khối **📘 Theo docs AWS**: **bản dịch** sang tiếng Việt, đi đúng thứ tự và đúng nội dung của trang gốc, không thêm, không bớt ý.
> - Khối **💡 Giải thích thêm**: chỉ giải thích lại những gì **chính trang này** đã nói, cho dễ hiểu hơn. Không đưa thông tin từ trang khác hay ví dụ tự đặt.
> - Tên tính năng, khái niệm, tên nút trên console và API giữ nguyên tiếng Anh.
> - Tài liệu AWS được phát hành theo giấy phép **Creative Commons Attribution-ShareAlike 4.0**; bản dịch này ghi rõ nguồn ở trên.

---

## Mục lục

0. [Phần mở đầu](#0-phần-mở-đầu)
1. [Cách tính các khuyến nghị](#1-cách-tính-các-khuyến-nghị)
2. [Mỗi khuyến nghị gồm những gì](#2-mỗi-khuyến-nghị-gồm-những-gì)
3. [Xem khuyến nghị trong Trusted Advisor console](#3-xem-khuyến-nghị-trong-trusted-advisor-console)

---

## 0. Phần mở đầu

**📘 Theo docs AWS**

AWS Lambda cung cấp các khuyến nghị tối ưu chi phí cho Event Function trong [AWS Trusted Advisor](https://docs.aws.amazon.com/awssupport/latest/user/trusted-advisor.html). Các khuyến nghị này xác định những function mà bạn có thể chạy trên Lambda Managed Instances để giảm chi phí. Với các khuyến nghị này, bạn có thể giảm chi phí Lambda bằng cách tập trung công sức chuyển đổi vào những function mang lại khoản tiết kiệm lớn nhất.

Khách hàng có [gói AWS Support](https://docs.aws.amazon.com/awssupport/latest/user/aws-support-plans.html) đủ điều kiện có thể xem chúng trong [Trusted Advisor console](https://console.aws.amazon.com/trustedadvisor/) cùng với các [phép kiểm tra tối ưu chi phí](https://docs.aws.amazon.com/awssupport/latest/user/cost-optimization-checks.html#lambda-managed-instances-migration-cost-opt) khác.

## 1. Cách tính các khuyến nghị

**📘 Theo docs AWS**

Lambda tự động phân tích pattern invocation, thời lượng và mức sử dụng tài nguyên của mọi Event Function có khối lượng lớn để tìm các ứng viên tiết kiệm chi phí. Các khoản tiết kiệm ước tính này dựa trên việc mô phỏng pattern invocation của từng function. Khoản tiết kiệm thực tế có thể khác với ước tính được cung cấp.

Lambda tính khoản tiết kiệm ước tính cho từng function bằng giá On-Demand công khai của cả AWS Lambda và Amazon EC2 instance. Vì ước tính dùng giá On-Demand, khoản tiết kiệm thực tế cũng thay đổi nếu bạn dùng Amazon EC2 Savings Plans, Reserved Instances hoặc các thỏa thuận giá khác. Các lựa chọn giá này áp dụng cho phần compute Amazon EC2 bên dưới của Lambda Managed Instances, nên chúng có thể làm khoản tiết kiệm cao hơn mức ước tính.

## 2. Mỗi khuyến nghị gồm những gì

**📘 Theo docs AWS**

Mỗi function ứng viên xuất hiện thành một dòng trong bảng kết quả của phép kiểm tra. Bảng sau mô tả các field trong mỗi dòng.

| Field | Mô tả |
| --- | --- |
| Function ARN and Region | Amazon Resource Name (ARN) và AWS Region của function được khuyến nghị. |
| Instance Type | Amazon EC2 instance type được khuyến nghị để chạy function trên Lambda Managed Instances. |
| Memory to vCPU Ratio | Tỷ lệ bộ nhớ trên vCPU được khuyến nghị cho function. |
| Lambda On-Demand Cost | Chi phí ước tính hiện tại của function, tính theo giá On-Demand của AWS Lambda. |
| Expected LMI Cost | Chi phí dự kiến của function trên Lambda Managed Instances, tính theo giá On-Demand của Amazon EC2. |
| Expected LMI to Current Cost Ratio | Tỷ lệ giữa chi phí Lambda Managed Instances dự kiến và chi phí Lambda On-Demand hiện tại. |
| Date Range | Khoảng ngày của dữ liệu sử dụng mà khuyến nghị dựa vào. |
| Last Refresh Timestamp | Thời điểm Trusted Advisor làm mới khuyến nghị lần gần nhất. |

**💡 Giải thích thêm**

"LMI" là viết tắt của Lambda Managed Instances. Ví dụ đọc cột tỷ lệ: Lambda On-Demand 1.000 USD, LMI dự kiến 400 USD → tỷ lệ 0,4, tức dự kiến tiết kiệm 60%. Tỷ lệ càng thấp càng đáng chuyển.

Khuyến nghị chỉ xét chi phí. Trước khi chuyển một function Java, bạn vẫn phải tự kiểm tra code có thread-safe không (xem [Java runtime](03-15-05-01-lambda-managed-instances-java-runtime.md)).

## 3. Xem khuyến nghị trong Trusted Advisor console

**📘 Theo docs AWS**

Để xem các khuyến nghị tối ưu chi phí bằng Lambda Managed Instances, dùng Trusted Advisor console.

1. Mở Trusted Advisor console tại [https://console.aws.amazon.com/trustedadvisor/](https://console.aws.amazon.com/trustedadvisor/).
2. Trong khung điều hướng, dưới **Recommendations**, chọn **Cost optimization**.
3. Trên trang **Cost optimization**, tìm mục **Cost optimization checks**.
4. Tìm phép kiểm tra có tên [AWS Lambda Managed Instances migration cost optimization recommendation](https://docs.aws.amazon.com/awssupport/latest/user/cost-optimization-checks.html#lambda-managed-instances-migration-cost-opt).
5. Để tìm nhanh phép kiểm tra, nhập một từ như `Lambda` vào ô **Search by keyword**, hoặc dùng bộ lọc **View**, ví dụ **Investigation recommended**.
6. Mở rộng phép kiểm tra để xem mô tả, **Alert Criteria**, **Recommended Action** và **Additional Resources**. Bảng kết quả cho thấy các function ứng viên và các field của chúng.

Ảnh chụp màn hình sau cho thấy phép kiểm tra AWS Lambda Managed Instances migration cost optimization recommendation được mở rộng trong Trusted Advisor console. Phép kiểm tra hiển thị mô tả, **Alert Criteria**, **Recommended Action** và **Additional Resources**, tiếp theo là bảng kết quả. Mỗi dòng trong bảng kết quả liệt kê một function ứng viên với các field mô tả ở bảng trước.

![Các phép kiểm tra tối ưu chi phí của Trusted Advisor](https://docs.aws.amazon.com/lambda/latest/dg/images/lambda-managed-instances-trusted-advisor-cost-check.png)
