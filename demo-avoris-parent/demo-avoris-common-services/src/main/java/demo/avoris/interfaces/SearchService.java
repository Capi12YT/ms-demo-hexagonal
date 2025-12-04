package demo.avoris.interfaces;

import demo.avoris.model.CountResponse;
import demo.avoris.model.SearchDocument;

public interface SearchService {

    CountResponse getHotelCount(String searchId);

    SearchDocument persistSearch(SearchDocument search);
}
