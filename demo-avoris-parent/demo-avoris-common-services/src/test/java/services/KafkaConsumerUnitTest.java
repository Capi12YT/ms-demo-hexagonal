package services;

import demo.avoris.interfaces.SearchService;
import demo.avoris.mappers.SearchMapper;
import demo.avoris.model.HotelData;
import demo.avoris.model.SearchDocument;
import demo.avoris.model.SearchRequest;
import demo.avoris.services.KafkaConsumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class KafkaConsumerUnitTest {

    // Mocks de las dependencias
    @Mock
    private SearchService searchService;

    @Mock
    private SearchMapper searchMapper;

    @Mock
    private KafkaTemplate<String, String> kafkaDecoupledProducer; // Este mock no se usa, pero debe estar ahí

    // Inyecta los mocks en la instancia de KafkaConsumer
    @InjectMocks
    private KafkaConsumer kafkaConsumer;

    private static final String EXPECTED_SEARCH_ID = "search-789";

    // Creación del Objeto inicial
    private final SearchDocument INITIAL_DOCUMENT = new SearchDocument(
            null,
            null,
            new HotelData(
                    "hotel test",
                    "29/12/2023",
                    "31/12/2023",
                    List.of(12, 18, 5)
            ),
            1
    );
    // Creación del Objeto
    private final SearchDocument INITIAL_DOCUMENT_WITH_SEARCHID = new SearchDocument(
            null,
            EXPECTED_SEARCH_ID,
            new HotelData(
                    "hotel test",
                    "29/12/2023",
                    "31/12/2023",
                    List.of(12, 18, 5)
            ),
            1
    );

    @Test
    void consume_ProcessesRequest_PersistsDocument_AndReturnsSearchId() {
        // Arrange
        SearchRequest mockSearchRequest = new SearchRequest(); // Ejemplo de SearchRequest

        // Documento creado por el Mapper
        SearchDocument documentToPersist = INITIAL_DOCUMENT;

        // Documento después de la persistencia (con el ID generado por el servicio)
        SearchDocument persistedDocument = INITIAL_DOCUMENT_WITH_SEARCHID;

        // 1. Configurar el Mapper: Cuando convierte la request, devuelve el documento intermedio
        when(searchMapper.convertSearchRequestToSearch(mockSearchRequest)).thenReturn(documentToPersist);

        // 2. Configurar el Servicio: Cuando persiste el documento, devuelve el documento con el ID
        when(searchService.persistSearch(documentToPersist)).thenReturn(persistedDocument);

        // Act
        String returnedId = kafkaConsumer.consume(mockSearchRequest);

        // Assert

        // 1. Verificar que el Mapper fue llamado correctamente
        verify(searchMapper, times(1)).convertSearchRequestToSearch(mockSearchRequest);

        // 2. Verificar que el Servicio de persistencia fue llamado con el resultado del Mapper
        verify(searchService, times(1)).persistSearch(documentToPersist);

        // 3. Verificar que el ID devuelto por el método sea el ID esperado del documento persistido
        assertEquals(EXPECTED_SEARCH_ID, returnedId);

        // Opcional: Verificar que el productor desacoplado no fue usado si el flujo es solo de Request/Reply
        verifyNoInteractions(kafkaDecoupledProducer);
    }
}