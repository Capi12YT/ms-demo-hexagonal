package demo.avoris.services;


import demo.avoris.model.SearchRequest;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;

import org.springframework.stereotype.Service;


import java.util.concurrent.ExecutionException;



@Service
public class KafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);

    private static final String REQUEST_TOPIC = "hotel_availability_searches";

    private final ReplyingKafkaTemplate<String, SearchRequest, String> replyingKafkaTemplate;

    public KafkaProducer(ReplyingKafkaTemplate<String, SearchRequest, String> replyingKafkaTemplate) {
        this.replyingKafkaTemplate = replyingKafkaTemplate;
    }

    /**
     * Envía la solicitud a Kafka, espera la respuesta (el ID) y lo retorna.
     */
    public String sendAndReceiveId(SearchRequest request) throws ExecutionException, InterruptedException {

        // 1. Crea el ProducerRecord.
        ProducerRecord<String, SearchRequest> record = new ProducerRecord<>(REQUEST_TOPIC, request);

        // 2. Envía y obtiene un futuro para la respuesta.
        RequestReplyFuture<String, SearchRequest, String> future =
                replyingKafkaTemplate.sendAndReceive(record);

        ConsumerRecord<String, String> response = future.get();
        log.info("id de search recibido: " + response.value());
        return response.value();

    }


}