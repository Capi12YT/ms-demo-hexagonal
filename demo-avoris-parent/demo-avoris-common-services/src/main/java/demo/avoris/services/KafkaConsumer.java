package demo.avoris.services;

import demo.avoris.interfaces.SearchService;
import demo.avoris.mappers.SearchMapper;

import demo.avoris.model.SearchDocument;
import demo.avoris.model.SearchRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Service;


@Service
public class KafkaConsumer {
    private static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);


    private final SearchService searchService;

    private final SearchMapper searchMapper;

    private final KafkaTemplate<String, String> kafkaDecoupledProducer;


    public KafkaConsumer(SearchService searchService, SearchMapper searchMapper, KafkaTemplate<String, String> kafkaDecoupledProducer) {
        this.searchService = searchService;
        this.searchMapper = searchMapper;
        this.kafkaDecoupledProducer = kafkaDecoupledProducer;
    }

    @KafkaListener(topics = "${spring.kafka.topic}", groupId = "${spring.kafka.group-id}")
    @SendTo("${spring.kafka.replies}")
    public String consume(SearchRequest searchRequest) {

        log.info("Consumed message: " + searchRequest);
        SearchDocument searchPersist = searchService.persistSearch(searchMapper.convertSearchRequestToSearch(searchRequest));

        return searchPersist.searchId();
    }


}
