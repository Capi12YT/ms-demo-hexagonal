package demo.avoris.controller;

import demo.avoris.api.DemoAvorisApiDelegate;
import demo.avoris.exeptions.HotelSearchNotFoundException;
import demo.avoris.model.CountResponse;
import demo.avoris.model.SearchRequest;
import demo.avoris.model.SearchResponse;
import demo.avoris.interfaces.SearchService;
import demo.avoris.services.KafkaProducer;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;


@Controller
public class DemoAvorisApiControllerImpl implements DemoAvorisApiDelegate {

    private static final Logger log = LoggerFactory.getLogger(DemoAvorisApiControllerImpl.class);


    private final SearchService searchService;

    private final KafkaProducer kafkaProducer;

    public DemoAvorisApiControllerImpl(SearchService searchService, KafkaProducer kafkaProducer) {
        this.searchService = searchService;
        this.kafkaProducer = kafkaProducer;
    }

    @Override
    public ResponseEntity<CountResponse> detalleSearch(String searchId) {

        try{
           return ResponseEntity.ok(searchService.getHotelCount(searchId));
        }catch (HotelSearchNotFoundException e){
            return ResponseEntity.notFound().build();
        } catch (Exception e){
            return ResponseEntity.internalServerError().build();
        }
    }


    @Override
    public ResponseEntity<SearchResponse> searchSave(@Valid SearchRequest searchRequest) {
        String searchId = null;
        SearchResponse responseSearch = new SearchResponse();
        try {
            searchId = kafkaProducer.sendAndReceiveId(searchRequest);
            responseSearch.setSearchId(searchId);
        } catch (InterruptedException | ExecutionException e) {
            return ResponseEntity.internalServerError().build();
        }
        return ResponseEntity.ok(responseSearch);
    }

}
