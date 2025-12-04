package services;



import demo.avoris.model.SearchRequest;

import demo.avoris.services.KafkaProducer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;

import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class KafkaProducerUnitTest {

    // Mockeamos la dependencia ReplyingKafkaTemplate
    @Mock
    private ReplyingKafkaTemplate<String, SearchRequest, String> replyingKafkaTemplate;

    // Injectamos los mocks en la clase a testear
    @InjectMocks
    private KafkaProducer kafkaProducer;


    private static final String EXPECTED_ID = "search-id-456";



    @Test
    @SuppressWarnings("unchecked") // Para ignorar la advertencia del mock de RequestReplyFuture
    void sendAndReceiveId_SendsRequestAndReturnsResponseValue() throws Exception {

        SearchRequest mockRequest = new SearchRequest(/* aquí van los datos de la petición */);

        // Creamos un mock para el futuro de respuesta
        RequestReplyFuture<String, SearchRequest, String> mockFuture = mock(RequestReplyFuture.class);

        // Creamos el ConsumerRecord que contiene el ID de respuesta
        ConsumerRecord<String, String> mockConsumerRecord = new ConsumerRecord<>(
                "topic-reply", 0, 0, null, EXPECTED_ID
        );

        when(replyingKafkaTemplate.sendAndReceive(any(ProducerRecord.class))).thenReturn(mockFuture);


        when(mockFuture.get()).thenReturn(mockConsumerRecord);


        String resultId = kafkaProducer.sendAndReceiveId(mockRequest);

        // Verificamos que el resultado sea el ID esperado
        assertEquals(EXPECTED_ID, resultId);

        // OPCIONAL: Verificar que se llamó a sendAndReceive
        // (La verificación de get() ya implica que sendAndReceive fue llamado)
        verify(replyingKafkaTemplate).sendAndReceive(any(ProducerRecord.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void sendAndReceiveId_ThrowsExecutionException() throws Exception {

        SearchRequest mockRequest = new SearchRequest();
        RequestReplyFuture<String, SearchRequest, String> mockFuture = mock(RequestReplyFuture.class);

        when(replyingKafkaTemplate.sendAndReceive(any(ProducerRecord.class))).thenReturn(mockFuture);

        // Configuramos el mock para que get() lance la excepción
        when(mockFuture.get()).thenThrow(ExecutionException.class);


        // Verificamos que la excepción se propague correctamente
        assertThrows(ExecutionException.class, () -> {
            kafkaProducer.sendAndReceiveId(mockRequest);
        });
    }
}