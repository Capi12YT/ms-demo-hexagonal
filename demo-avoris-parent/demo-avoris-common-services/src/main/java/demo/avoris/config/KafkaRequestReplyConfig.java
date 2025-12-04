package demo.avoris.config;

import demo.avoris.model.SearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;


@Configuration
public class KafkaRequestReplyConfig {

    @Value("${spring.kafka.replies}")
    private String REPLY_TOPIC ;
    @Value("${spring.kafka.group-id}")
    private String groupId;

    // 1. Crea el ReplyingKafkaTemplate para enviar y esperar la respuesta.
    @Bean
    public ReplyingKafkaTemplate<String, SearchRequest, String> replyingKafkaTemplate(ProducerFactory<String, SearchRequest> pf,
                                                                                          ConcurrentKafkaListenerContainerFactory<String, String> factory) {
        ConcurrentMessageListenerContainer<String, String> replyContainer = factory.createContainer(REPLY_TOPIC);
        replyContainer.getContainerProperties().setMissingTopicsFatal(false);
        replyContainer.getContainerProperties().setGroupId(groupId);
        ReplyingKafkaTemplate<String, SearchRequest, String> replyingKafkaTemplate = new ReplyingKafkaTemplate<>(pf, replyContainer);

        return replyingKafkaTemplate;
    }

    // configuracion del servicio que realiza la réplica del mensaje.
    @Bean
    public KafkaTemplate<String, String> replyTemplate
            (ProducerFactory<String, String> pf,
             ConcurrentKafkaListenerContainerFactory<String, String> factory) {
        KafkaTemplate<String, String> kafkaTemplate = new KafkaTemplate<>(pf);
        factory.getContainerProperties().setMissingTopicsFatal(false);
        factory.setReplyTemplate(kafkaTemplate);
        return kafkaTemplate;
    }
}
