package mapper;

import demo.avoris.mappers.SearchMapper;
import demo.avoris.model.CountResponse;
import demo.avoris.model.HotelData;
import demo.avoris.model.SearchDocument;
import demo.avoris.model.SearchRequest;
import demo.avoris.utils.ConstansDemoAvoris;
import org.modelmapper.ModelMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test Unitario para SearchMapper que usa la lógica de ModelMapper y Records.
 */
public class SearchMapperUnitTest {

    private SearchMapper searchMapper;
    private ModelMapper modelMapper;


    private final String TEST_SEARCH_ID = "12345";
    private final String TEST_HOTEL_ID = "hotelTest";
    private final String CHECK_IN_DATE = "01/01/2023"; // Fechas como String en tu mapper
    private final String CHECK_OUT_DATE = "10/01/2023";
    private final List<Integer> TEST_AGES = List.of(2, 12, 40);
    private final int TEST_COUNT = 10;

    // -------------------------------------------------------------------------


    @BeforeEach
    public void setUp() {
        modelMapper = new ModelMapper();
        searchMapper = new SearchMapper(modelMapper);
        searchMapper.setupMappings();
    }

    // -------------------------------------------------------------------------
    // Equivalente a convertSearchToCountResponse
    // -------------------------------------------------------------------------
    @Test
    public void convertSearchToCountResponse_convertsSuccessfully() {

        HotelData hotelData = new HotelData(TEST_HOTEL_ID, CHECK_IN_DATE, CHECK_OUT_DATE, TEST_AGES);

        SearchDocument sourceDocument = new SearchDocument(
                TEST_SEARCH_ID, TEST_SEARCH_ID, hotelData, TEST_COUNT
        );


        // Act
        CountResponse countResponse = searchMapper.convertSearchToCountResponse(sourceDocument);

        // Assert
        assertNotNull(countResponse);
        assertEquals(TEST_SEARCH_ID, countResponse.getSearchId());
        assertEquals(TEST_COUNT, countResponse.getCount());

        // Verificar mapeo anidado a HotelSearch
        assertNotNull(countResponse.getSearch());
        assertEquals(TEST_HOTEL_ID, countResponse.getSearch().getHotelId());
        assertEquals(CHECK_IN_DATE, countResponse.getSearch().getCheckIn());
        assertEquals(CHECK_OUT_DATE, countResponse.getSearch().getCheckOut());
        assertEquals(TEST_AGES, countResponse.getSearch().getAges());
    }

    // -------------------------------------------------------------------------
    // Equivalente a convertHotelToSearch / convertSearchRequestToSearch
    // -------------------------------------------------------------------------
    @Test
    public void convertSearchRequestToSearch_convertsSuccessfully() {
        // Arrange: Crear el POJO de origen (SearchRequest)

        SearchRequest hotelRequest = new SearchRequest();
        hotelRequest.setHotelId(TEST_HOTEL_ID);
        hotelRequest.setCheckIn(CHECK_IN_DATE);
        hotelRequest.setCheckOut(CHECK_OUT_DATE);
        hotelRequest.setCheckOut(CHECK_OUT_DATE);
        hotelRequest.setAges(TEST_AGES);


        // Act
        SearchDocument searchDocument = searchMapper.convertSearchRequestToSearch(hotelRequest);

        // Assert
        assertNotNull(searchDocument);

        assertNotNull(searchDocument.searchId());


        assertEquals(ConstansDemoAvoris.COUNT_INITIAL, searchDocument.count());


        assertNotNull(searchDocument.hotel());
        assertEquals(TEST_HOTEL_ID, searchDocument.hotel().hotelId());
        assertEquals(CHECK_IN_DATE, searchDocument.hotel().checkIn());
        assertEquals(CHECK_OUT_DATE, searchDocument.hotel().checkOut());
        assertEquals(TEST_AGES, searchDocument.hotel().ages());
    }
}