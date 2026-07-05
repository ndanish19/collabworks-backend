package com.collabworks.controller;

import com.collabworks.entity.Document;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface DocumentController {

    Document createDocument(@RequestBody Document document);

    List<Document> getAllDocuments();

    Optional<Document> getDocumentById(@PathVariable Long id);

    Document updateDocument(@PathVariable Long id,
                            @RequestBody Document document);

    void deleteDocument(@PathVariable Long id);

}