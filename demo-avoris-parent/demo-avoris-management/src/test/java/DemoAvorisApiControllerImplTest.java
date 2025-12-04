import demo.avoris.controller.DemoAvorisApiControllerImpl;
import demo.avoris.exeptions.HotelSearchNotFoundException;
import demo.avoris.interfaces.SearchService;
import demo.avoris.model.CountResponse;
import demo.avoris.model.SearchRequest;
import demo.avoris.model.SearchResponse;
import demo.avoris.services.KafkaProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DemoAvorisApiControllerImplTest {


    // Mocks de las dependencias
    @Mock
    private SearchService searchService;

    @Mock
    private KafkaProducer kafkaProducer;

    // Inyección de Mocks en la clase que vamos a testear
    @InjectMocks
    private DemoAvorisApiControllerImpl demoAvorisApiController;

    // Variables de prueba
    private SearchRequest searchRequest;
    private CountResponse countResponse;
    private final String TEST_SEARCH_ID = "randomSearchId";

    @BeforeEach
    public void setUp() {
        searchRequest = new SearchRequest();
        countResponse = new CountResponse();
        // Configuramos una respuesta base para el CountResponse
        countResponse.setSearchId(TEST_SEARCH_ID);
        countResponse.setCount(1);
    }

    // -------------------------------------------------------------------------
    // TEST PARA detalleSearch (Anteriormente countHotels)
    // -------------------------------------------------------------------------

    @Test
    public void testDetalleSearch_Ok() {
        // Arrange
        when(searchService.getHotelCount(TEST_SEARCH_ID)).thenReturn(countResponse);

        // Act
        ResponseEntity<CountResponse> response = demoAvorisApiController.detalleSearch(TEST_SEARCH_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(countResponse, response.getBody());
    }

    @Test
    public void testDetalleSearch_NotFound() {
        // Arrange
        // Simula la excepción que se lanza cuando el ID no existe
        when(searchService.getHotelCount(TEST_SEARCH_ID)).thenThrow(new HotelSearchNotFoundException("No encontrado"));

        // Act
        ResponseEntity<CountResponse> response = demoAvorisApiController.detalleSearch(TEST_SEARCH_ID);

        // Assert
        // Verifica que se devuelva un 404
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testDetalleSearch_InternalError() {
        // Arrange
        // Simula cualquier otra excepción no manejada
        when(searchService.getHotelCount(TEST_SEARCH_ID)).thenThrow(new RuntimeException("Error inesperado en servicio"));

        // Act
        ResponseEntity<CountResponse> response = demoAvorisApiController.detalleSearch(TEST_SEARCH_ID);

        // Assert
        // Verifica que se devuelva un 500
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }


    // -------------------------------------------------------------------------
    // TEST PARA searchSave (Anteriormente searchHotels)
    // -------------------------------------------------------------------------

    @Test
    public void testSearchSave_Ok() throws InterruptedException, ExecutionException {
        // Arrange
        // Mockeamos el nuevo método de Kafka para que devuelva el ID de búsqueda
        when(kafkaProducer.sendAndReceiveId(any(SearchRequest.class))).thenReturn(TEST_SEARCH_ID);

        // Act
        ResponseEntity<SearchResponse> response = demoAvorisApiController.searchSave(searchRequest);

        // Assert
        SearchResponse expectedResponse = new SearchResponse();
        expectedResponse.setSearchId(TEST_SEARCH_ID);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse.getSearchId(), response.getBody().getSearchId());
    }

    @Test
    public void testSearchSave_InterruptedException() throws InterruptedException, ExecutionException {
        // Arrange
        // Mockeamos el nuevo método para que lance InterruptedException
        when(kafkaProducer.sendAndReceiveId(any(SearchRequest.class)))
                .thenThrow(new InterruptedException("Interrupción en Kafka"));

        // Act
        ResponseEntity<SearchResponse> response = demoAvorisApiController.searchSave(searchRequest);

        // Assert
        // Verifica que el error de Kafka se mapee a 500
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testSearchSave_ExecutionException() throws InterruptedException, ExecutionException {
        // Arrange
        // Mockeamos el nuevo metodo para que lance ExecutionException
        when(kafkaProducer.sendAndReceiveId(any(SearchRequest.class)))
                .thenThrow(new ExecutionException(new RuntimeException("Error de ejecución en Kafka")));

        // Act
        ResponseEntity<SearchResponse> response = demoAvorisApiController.searchSave(searchRequest);

        // Assert
        // Verifica que el error de Kafka se mapee a 500
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}