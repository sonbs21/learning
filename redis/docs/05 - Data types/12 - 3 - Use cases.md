# Các trường hợp sử dụng (Use cases)

> Nguồn: <https://redis.io/docs/latest/develop/data-types/timeseries/use_cases/>
> Các trường hợp sử dụng time series

**Giám sát (trung tâm dữ liệu) — Monitoring (data center)**

Các trung tâm dữ liệu hiện đại có rất nhiều thành phần, như hạ tầng (server và mạng) và các hệ thống phần mềm (ứng dụng và service), cần được giám sát liên tục suốt ngày đêm.

Redis Time Series cho phép bạn lên kế hoạch trước cho tài nguyên mới, tối ưu việc sử dụng tài nguyên hiện có, tái hiện các tình huống dẫn tới sự cố ngừng hoạt động (outage), và xác định các vấn đề hiệu năng của ứng dụng bằng cách phân tích và báo cáo các chỉ số sau:

- Mức sử dụng CPU tối đa trên mỗi server
- Độ trễ mạng tối đa giữa hai service
- Mức sử dụng băng thông IO trung bình của một hệ thống lưu trữ
- Phân vị thứ 99 (99th percentile) của thời gian phản hồi khi một ứng dụng cụ thể gặp sự cố

**Phân tích thời tiết (môi trường) — Weather analysis (environment)**

Redis Time Series có thể được dùng để theo dõi các số đo môi trường như số giờ nắng hằng ngày và lượng mưa theo giờ, trong khoảng thời gian nhiều năm. Ví dụ, theo mùa, bạn có thể đo lượng mưa trung bình, nhiệt độ trung bình hằng ngày, và số giờ nắng tối đa mỗi ngày. Theo dõi sự gia tăng của nhiệt độ tối đa hằng ngày qua các năm. Dự đoán nhiệt độ và lượng mưa dự kiến tại một địa điểm cụ thể cho một tuần cụ thể trong năm.

Có thể thu thập nhiều time series, mỗi series cho một địa điểm khác nhau. Bằng cách dùng secondary index (chỉ mục phụ), các số đo có thể được tổng hợp theo các vùng địa lý nhất định (ví dụ: nhiệt độ tối thiểu và tối đa hằng ngày ở châu Âu) hoặc theo các địa điểm có thuộc tính cụ thể (ví dụ: lượng mưa trung bình ở các vùng núi).

Ví dụ các chỉ số gồm:

- Mưa (cm)
- Nhiệt độ (C)
- Thời gian nắng (h)

**Phân tích khí quyển (môi trường) — Analysis of the atmosphere (environment)**

Nồng độ CO2 trong khí quyển quan trọng hơn bao giờ hết. Dùng TimeSeries để theo dõi mức CO2 trung bình, tối đa và tối thiểu theo mùa và CO2 trung bình hằng năm trong những thập kỷ gần đây. Ví dụ các chỉ số gồm:

- Nồng độ CO2 (ppm)
- Địa điểm

**Ghi dữ liệu chuyến bay (dữ liệu cảm biến và IoT) — Flight data recording (sensor data and IoT)**

Máy bay có rất nhiều cảm biến. Dữ liệu cảm biến này được lưu trong hộp đen và cũng được chia sẻ với các hệ thống bên ngoài. TimeSeries có thể giúp bạn tái hiện chuỗi sự kiện theo thời gian, tối ưu vận hành và chu kỳ bảo trì, cải thiện an toàn, và cung cấp phản hồi cho nhà sản xuất thiết bị về chất lượng linh kiện. Ví dụ các chỉ số gồm:

- Độ cao
- Đường bay
- Nhiệt độ động cơ
- Mức độ rung
- Áp suất

**Nhật ký hành trình tàu (dữ liệu cảm biến và IoT) — Ship logbooks (sensor data and IoT)**

Việc theo dõi các chuyến đi của tàu qua nhật ký hành trình (dạng số) là rất phổ biến. Dùng TimeSeries để tính toán tuyến đường tối ưu bằng các chỉ số sau:

- Gió (km/h)
- Tình trạng biển (theo cấp)
- Tốc độ (hải lý/giờ — knots)
- Vị trí (kinh độ, vĩ độ)

**Xe kết nối (dữ liệu cảm biến và IoT) — Connected car (sensor data and IoT)**

Ô tô hiện đại cung cấp nhiều chỉ số thông qua một giao diện chuẩn. Dùng TimeSeries để tìm mối tương quan giữa mức tiêu thụ nhiên liệu trung bình và áp suất lốp, xác định nên giữ một chiếc xe trong đội xe bao lâu, xác định chu kỳ bảo trì tối ưu, và tính khoản tiết kiệm thuế theo loại đường (đường chịu thuế và không chịu thuế). Ví dụ các chỉ số gồm:

- Gia tốc
- Vị trí (kinh độ, vĩ độ)
- Mức nhiên liệu (lít)
- Quãng đường (km)
- Tốc độ (km/h)
- Áp suất lốp
- Quãng đường còn lại tới lần kiểm tra bảo dưỡng tiếp theo

**Đồng hồ đo thông minh (dữ liệu cảm biến và IoT) — Smart metering (sensor data and IoT)**

Các ngôi nhà và cơ sở hiện đại thu thập chi tiết về việc tiêu thụ/sản xuất năng lượng. Dùng Redis Time Series để tổng hợp hoá đơn dựa trên mức tiêu thụ hằng tháng. Tối ưu mạng lưới bằng cách điều hướng việc cung cấp năng lượng theo biến động của nhu cầu. Đưa ra khuyến nghị về cách cải thiện hành vi tiêu thụ năng lượng. Ví dụ các chỉ số gồm:

- Mức tiêu thụ theo từng địa điểm
- Lượng điện năng được sản xuất theo từng địa điểm

**Chất lượng dịch vụ (viễn thông) — Quality of service (telecom)**

Việc sử dụng điện thoại di động đang tăng, tạo ra mức tăng trưởng tự nhiên tương quan với số lượng điện thoại ngày càng tăng. Tuy nhiên, cũng có thể có những đợt tăng đột biến tương quan với các sự kiện cụ thể (ví dụ: nhiều tin nhắn hơn vào dịp giải vô địch thế giới).

Các nhà cung cấp viễn thông cần đảm bảo họ cung cấp hạ tầng cần thiết để mang lại chất lượng dịch vụ phù hợp. Điều này bao gồm việc dùng các trạm mini cho các đợt cao điểm ngắn hạn. Dùng TimeSeries để tìm mối tương quan giữa các đợt cao điểm lưu lượng và các sự kiện cụ thể, cân bằng tải lưu lượng qua nhiều trạm hoặc trạm mini, và lập kế hoạch hạ tầng mang tính dự báo. Các chỉ số gồm lưu lượng trên mỗi trạm.

**Giao dịch chứng khoán (tài chính) — Stock trading (finance)**

Ngày nay giao dịch chứng khoán được tự động hoá cao độ. Các thuật toán, chứ không chỉ con người, đang giao dịch, từ số lượng lệnh mua (bid) và lệnh bán (ask) cho việc giao dịch một cổ phiếu cho tới khối lượng giao dịch cực lớn mỗi giây (hàng triệu thao tác mỗi giây). Giao dịch do máy tính điều khiển đòi hỏi thời gian phản hồi tính bằng mili giây. Cần giữ rất nhiều điểm dữ liệu trong một khoảng thời gian rất ngắn (ví dụ: biến động giá mỗi giây trong vòng một phút). Ngoài ra, lịch sử dài hạn cũng cần được giữ lại để đưa ra nhận định về xu hướng hoặc cho mục đích tuân thủ quy định.

Dùng Redis Time Series để xác định mối tương quan giữa hành vi giao dịch và các sự kiện khác (ví dụ: bài đăng trên mạng xã hội). Phát hiện một thị trường đang hình thành. Phát hiện bất thường để tìm ra giao dịch nội gián. Ví dụ các chỉ số gồm:

- Thời điểm và thứ tự chính xác của bản thân một giao dịch
- Loại sự kiện (giao dịch/đặt mua)
- Giá cổ phiếu
