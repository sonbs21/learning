# Phiên bản Java (Java Version)

> Các phiên bản Java được hỗ trợ và khuyến nghị về môi trường chạy cho Kafka.
>
> Nguồn: <https://kafka.apache.org/44/operations/java-version/> (Apache Kafka 4.4, Apache License 2.0)

Java 17, Java 21 và Java 25 được hỗ trợ đầy đủ, còn Java 11 được hỗ trợ cho một nhóm module (client, streams và các module liên quan). Việc hỗ trợ các phiên bản mới hơn bản LTS gần nhất chỉ ở mức cố gắng hết sức (best-effort), và dự án thường chỉ kiểm thử với phiên bản non-LTS mới nhất.

Nói chung, chúng tôi khuyên chạy Apache Kafka với bản phát hành LTS mới nhất (Java 25 tại thời điểm viết) vì lý do hiệu năng, hiệu quả và hỗ trợ. Về mặt bảo mật, chúng tôi khuyên dùng bản vá (patch) mới nhất, vì các phiên bản cũ hơn thường đã có lỗ hổng bảo mật được công bố.

Các tham số điển hình khi chạy Kafka với các hiện thực Java dựa trên OpenJDK (bao gồm Oracle JDK) là:

```bash
-Xmx6g -Xms6g -XX:MetaspaceSize=96m -XX:+UseG1GC
-XX:MaxGCPauseMillis=20 -XX:InitiatingHeapOccupancyPercent=35 -XX:G1HeapRegionSize=16M
-XX:MinMetaspaceFreeRatio=50 -XX:MaxMetaspaceFreeRatio=80 -XX:+ExplicitGCInvokesConcurrent
```

Để tham khảo, đây là số liệu (lúc cao điểm) của một trong những cluster bận rộn nhất của LinkedIn, dùng các tham số Java nói trên:

- 60 broker
- 50k partition (replication factor 2)
- 800k message/giây đi vào
- 300 MB/giây đi vào, hơn 1 GB/giây đi ra

Mọi broker trong cluster đó có thời gian dừng GC (GC pause) ở mức 90% vào khoảng 21ms, với ít hơn 1 lần young GC mỗi giây.

---

Trang trước: [Đa người thuê](04-multi-tenancy.md) · Trang tiếp theo: [Phần cứng và hệ điều hành](06-hardware-and-os.md)
