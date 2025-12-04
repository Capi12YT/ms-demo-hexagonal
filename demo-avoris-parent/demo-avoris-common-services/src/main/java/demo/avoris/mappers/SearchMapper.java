package demo.avoris.mappers;


import demo.avoris.model.*;
import demo.avoris.utils.ConstansDemoAvoris;
import jakarta.annotation.PostConstruct;
import org.apache.commons.lang3.RandomStringUtils;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;

import org.springframework.stereotype.Component;


@Component
public class SearchMapper {

    private final ModelMapper modelMapper;


    public SearchMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    @PostConstruct
    public void setupMappings() {
        // ------------ SearchDocument → CountResponse ------------
        Converter<SearchDocument, CountResponse> toCountResponse =
                ctx -> {
                    SearchDocument src = ctx.getSource();
                    if (src == null) return null;

                    CountResponse dest = new CountResponse();
                    HotelSearch hotelSearch = new HotelSearch();
                    dest.setSearch(hotelSearch);
                    dest.setSearchId(src.searchId());
                    dest.getSearch().setHotelId(src.hotel().hotelId());
                    dest.getSearch().setCheckIn(src.hotel().checkIn());
                    dest.getSearch().setCheckOut(src.hotel().checkOut());
                    dest.getSearch().setAges(src.hotel().ages());
                    dest.setCount(src.count());

                    return dest;
                };

        modelMapper.createTypeMap(SearchDocument.class, CountResponse.class)
                .setConverter(toCountResponse);


        // ------------ SearchRequest → SearchDocument ------------
        modelMapper.createTypeMap(SearchRequest.class, SearchDocument.class)
                .setConverter(context -> {
                    SearchRequest src = context.getSource();

                    // 2. Llama directamente al constructor canónico del Record
                    // Asegúrate de que los argumentos coincidan con el orden del Record
                    return new SearchDocument(
                            null,
                            RandomStringUtils.randomAlphanumeric(5),   // searchId
                            new HotelData(
                                    src.getHotelId(),
                                    src.getCheckIn(),
                                    src.getCheckOut(),
                                    src.getAges()
                            ),
                            ConstansDemoAvoris.COUNT_INITIAL
                    );
                });

    }

    /** convertir para el get **/
    public CountResponse convertSearchToCountResponse(SearchDocument searchDocument) {
        return modelMapper.map(searchDocument, CountResponse.class);
    }

    /** convertir para el post **/
    public SearchDocument convertSearchRequestToSearch(SearchRequest searchRequest) {
        return modelMapper.map(searchRequest, SearchDocument.class);
    }

}
