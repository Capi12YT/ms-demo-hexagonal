package demo.avoris.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "search")
public record SearchDocument(
        @Id
        String id,
        String searchId,
        HotelData hotel,
        Integer count
) {
    public SearchDocument incrementCount(){
        Integer newCount = this.count() + 1;
        return new SearchDocument(this.id, this.searchId,this.hotel, newCount);
    }
}

