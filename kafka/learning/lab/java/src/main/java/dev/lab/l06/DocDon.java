package dev.lab.l06;

import java.time.Duration;
import java.util.List;
import java.util.Properties;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

/** Bài 6: service kho đọc topic don-hang bằng vòng poll, trong group "kho". */
public class DocDon {

    public static void main(String[] args) {
        long batDau = System.currentTimeMillis();
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "kho");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of("don-hang"));
            System.out.println("Service kho đã bật, đang chờ event... (Ctrl+C để tắt)");
            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(1));
                if (!records.isEmpty()) {
                    System.out.printf("-- [%.1fs] poll trả về %d event%n", (System.currentTimeMillis() - batDau) / 1000.0, records.count());
                }
                for (ConsumerRecord<String, String> r : records) {
                    System.out.printf("partition %d, offset %d: %s = %s%n", r.partition(), r.offset(), r.key(), r.value());
                }
            }
        }
    }
}
