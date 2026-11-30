package dev.lab.kho;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KhoListener {

    // ① Spring tạo consumer, subscribe, chạy vòng poll và gọi hàm này cho TỪNG event
    @KafkaListener(topics = "don-hang")
    public void nhan(ConsumerRecord<String, String> r) {
        System.out.printf("  kho nhận p%d/offset %d: %s%n", r.partition(), r.offset(), r.value());
    }
}
