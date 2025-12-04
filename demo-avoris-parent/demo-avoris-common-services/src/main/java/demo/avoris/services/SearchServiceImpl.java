package demo.avoris.services;

import demo.avoris.exeptions.HotelSearchNotFoundException;
import demo.avoris.mappers.SearchMapper;
import demo.avoris.model.CountResponse;
import demo.avoris.interfaces.SearchService;
import demo.avoris.model.SearchDocument;
import demo.avoris.repositorys.SearchDocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SearchServiceImpl implements SearchService {


    @Autowired
    private SearchDocumentRepository searchRepository;

    @Autowired
    private SearchMapper searchMapper;

    /**
     * @param searchId
     * @return
     */
    @Override
    public CountResponse getHotelCount(String searchId) {
        SearchDocument searchHotel = searchRepository.findBySearchId(searchId)
                .orElseThrow(() -> new HotelSearchNotFoundException("Hotel search not found"));

        return searchMapper.convertSearchToCountResponse(getSearchHotelAddCount(searchHotel));
    }

    /**
     * @param search
     * @return
     */
    @Override
    public SearchDocument persistSearch(SearchDocument search) {
        return searchRepository.save(search);
    }


    private SearchDocument getSearchHotelAddCount(SearchDocument searchHotel ) {
        SearchDocument incrementSearchDocument = searchHotel.incrementCount();
        return this.persistSearch(incrementSearchDocument);
    }

}
