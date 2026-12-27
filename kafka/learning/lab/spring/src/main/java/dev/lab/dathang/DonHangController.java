package dev.lab.dathang;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DonHangController {

    private final KafkaTemplate<String, String> kafkaTemplate; // ① Spring Boot tạo sẵn, chỉ việc inject

    public DonHangController(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // curl -X POST localhost:8080/don-hang/don-1 -d "don #1 da dat"
    @PostMapping("/don-hang/{ma}")
    public String ghi(@PathVariable String ma, @RequestBody String noiDung) {
        SendResult<String, String> kq = kafkaTemplate.send("don-hang", ma, noiDung) // ② topic, key, value
                .join();                                                          // ③ chờ broker xác nhận
        return "Đã ghi %s → partition %d, offset %d%n".formatted(
                ma, kq.getRecordMetadata().partition(), kq.getRecordMetadata().offset());
    }
}
