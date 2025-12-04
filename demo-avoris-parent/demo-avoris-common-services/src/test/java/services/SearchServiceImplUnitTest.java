package services;

import demo.avoris.exeptions.HotelSearchNotFoundException;
import demo.avoris.mappers.SearchMapper;
import demo.avoris.model.CountResponse;
import demo.avoris.model.HotelData;
import demo.avoris.model.SearchDocument;

import demo.avoris.repositorys.SearchDocumentRepository;
import demo.avoris.services.SearchServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SearchServiceImplUnitTest {

    @Mock
    private SearchDocumentRepository searchRepository;

    @Mock
    private SearchMapper searchMapper;

    @InjectMocks
    private SearchServiceImpl searchService;
    private final String TEST_SEARCH_ID = "test-123";

    // Creación del Objeto
    private final SearchDocument INITIAL_DOCUMENT = new SearchDocument(
            TEST_SEARCH_ID,
            "Barcelona",
            new HotelData(
                    "hotel test",
                    "29/12/2023",
                    "31/12/2023",
                    List.of(12, 18, 5)
            ),
            1
    );

    // -------------------------------------------------------------------------
    // TEST PARA persistSearch
    // -------------------------------------------------------------------------

    @Test
    void persistSearch_SavesDocumentAndReturnsIt() {
        when(searchRepository.save(any(SearchDocument.class))).thenReturn(INITIAL_DOCUMENT);

        SearchDocument savedDocument = searchService.persistSearch(INITIAL_DOCUMENT);

        verify(searchRepository, times(1)).save(INITIAL_DOCUMENT);
        assertNotNull(savedDocument);
        assertEquals(TEST_SEARCH_ID, savedDocument.id());
    }

    // -------------------------------------------------------------------------
    // TEST PARA getHotelCount
    // -------------------------------------------------------------------------

    @Test
    void getHotelCount_WhenSearchExists_IncrementsCountAndReturnsResponse() {
        int initialCount = INITIAL_DOCUMENT.count();
        int expectedCount = initialCount + 1;

        SearchDocument incrementedDocument = new SearchDocument(
                INITIAL_DOCUMENT.id(), INITIAL_DOCUMENT.searchId(), INITIAL_DOCUMENT.hotel(), expectedCount
        );

        CountResponse mockResponse = new CountResponse();
        mockResponse.setSearchId(TEST_SEARCH_ID);
        mockResponse.setCount(expectedCount);

        when(searchRepository.findBySearchId(TEST_SEARCH_ID)).thenReturn(Optional.of(INITIAL_DOCUMENT));
        when(searchRepository.save(any(SearchDocument.class))).thenReturn(incrementedDocument);
        when(searchMapper.convertSearchToCountResponse(incrementedDocument)).thenReturn(mockResponse);

        CountResponse result = searchService.getHotelCount(TEST_SEARCH_ID);

        verify(searchRepository, times(1)).findBySearchId(TEST_SEARCH_ID);
        verify(searchRepository, times(1)).save(incrementedDocument);
        verify(searchMapper, times(1)).convertSearchToCountResponse(incrementedDocument);

        assertNotNull(result);
        assertEquals(expectedCount, result.getCount());
        assertEquals(TEST_SEARCH_ID, result.getSearchId());
    }

    @Test
    void getHotelCount_WhenSearchNotFound_ThrowsException() {
        when(searchRepository.findBySearchId(TEST_SEARCH_ID)).thenReturn(Optional.empty());

        assertThrows(HotelSearchNotFoundException.class, () -> {
            searchService.getHotelCount(TEST_SEARCH_ID);
        });

        verify(searchRepository, never()).save(any());
        verify(searchMapper, never()).convertSearchToCountResponse(any());
    }
}