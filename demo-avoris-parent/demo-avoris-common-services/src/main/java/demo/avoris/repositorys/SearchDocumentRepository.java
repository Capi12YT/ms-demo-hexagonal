package demo.avoris.repositorys;


import demo.avoris.model.SearchDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SearchDocumentRepository extends MongoRepository<SearchDocument, String> {

    Optional<SearchDocument> findBySearchId(String searchId);

}
