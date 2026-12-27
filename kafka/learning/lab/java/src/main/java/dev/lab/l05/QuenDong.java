package dev.lab.l05;

import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

/** Bài 5, thí nghiệm: gọi send() nhưng KHÔNG chờ kết quả và KHÔNG close() producer. */
public class QuenDong {

    public static void main(String[] args) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        KafkaProducer<String, String> producer = new KafkaProducer<>(props); // không có try-with-resources
        for (int i = 1; i <= 3; i++) {
            producer.send(new ProducerRecord<>("don-hang", "don-9", "don #9 su kien " + i)); // không .get()
            System.out.println("Đã gọi send lần " + i);
        }
        System.out.println("main kết thúc");
    }
}
