package dev.lab.l05;

import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

/** Bài 5: ghi 6 event có key vào topic don-hang bằng KafkaProducer. */
public class GuiDon {

    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        String[][] events = {
            {"don-1", "don #1 da dat"},
            {"don-2", "don #2 da dat"},
            {"don-3", "don #3 da dat"},
            {"don-1", "don #1 da thanh toan"},
            {"don-2", "don #2 da thanh toan"},
            {"don-1", "don #1 da giao"},
        };

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            for (String[] e : events) {
                ProducerRecord<String, String> record = new ProducerRecord<>("don-hang", e[0], e[1]);
                RecordMetadata meta = producer.send(record).get(); // .get(): chờ broker xác nhận
                System.out.printf("Đã ghi %-5s → partition %d, offset %d%n", e[0], meta.partition(), meta.offset());
            }
        }
    }
}
