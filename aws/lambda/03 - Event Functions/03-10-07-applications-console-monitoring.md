# Monitoring Lambda applications

> Nguồn: **AWS Lambda Developer Guide — Monitoring Lambda applications**
> <https://docs.aws.amazon.com/lambda/latest/dg/applications-console-monitoring.html>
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

Phần **Applications** của Lambda console có tab **Monitoring**, nơi bạn có thể xem một Amazon CloudWatch dashboard với metric tổng hợp của các tài nguyên trong ứng dụng.

**Để giám sát một Lambda application**

1. Mở [trang Applications](https://console.aws.amazon.com/lambda/home#/applications) của Lambda console.
2. Chọn **Monitoring**.
3. Để xem thêm chi tiết về metric trong bất kỳ đồ thị nào, chọn **View in metrics** từ menu thả xuống.

   ![Một widget giám sát.](https://docs.aws.amazon.com/lambda/latest/dg/images/applications-monitoring-widget.png)

   Đồ thị hiện trong tab mới, với các metric liên quan liệt kê bên dưới đồ thị. Bạn có thể tùy chỉnh cách xem đồ thị này, đổi metric và tài nguyên hiển thị, statistic, period và các yếu tố khác để hiểu rõ hơn tình hình hiện tại.

Mặc định, Lambda console hiển thị một dashboard cơ bản. Bạn có thể tùy chỉnh trang này bằng cách thêm một hoặc nhiều Amazon CloudWatch dashboard vào application template với loại tài nguyên [AWS::CloudWatch::Dashboard](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/aws-properties-cw-dashboard.html). Khi template có một hoặc nhiều dashboard, trang này hiển thị dashboard của bạn thay cho dashboard mặc định. Bạn có thể chuyển giữa các dashboard bằng menu thả xuống ở góc trên bên phải trang. Ví dụ sau tạo một dashboard có một widget vẽ đồ thị số invocation của một Event Function tên `my-function`.

**Ví dụ: template dashboard cho Event Function**

```yaml
Resources:
  MyDashboard:
    Type: AWS::CloudWatch::Dashboard
    Properties:
      DashboardName: my-dashboard
      DashboardBody: |
        {
            "widgets": [
                {
                    "type": "metric",
                    "width": 12,
                    "height": 6,
                    "properties": {
                        "metrics": [
                            [
                                "AWS/Lambda",
                                "Invocations",
                                "FunctionName",
                                "my-function",
                                {
                                    "stat": "Sum",
                                    "label": "MyFunction"
                                }
                            ],
                            [
                                {
                                    "expression": "SUM(METRICS())",
                                    "label": "Total Invocations"
                                }
                            ]
                        ],
                        "region": "us-east-1",
                        "title": "Invocations",
                        "view": "timeSeries",
                        "stacked": false
                    }
                }
            ]
        }
```

Để biết thêm về cách viết CloudWatch dashboard và widget, xem [Dashboard body structure and syntax](https://docs.aws.amazon.com/AmazonCloudWatch/latest/APIReference/CloudWatch-Dashboard-Body-Structure.html) trong *Amazon CloudWatch API Reference*.
