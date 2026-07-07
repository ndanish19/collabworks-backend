package com.collabworks.api.controller;

import com.collabworks.api.entity.Document;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface DocumentController {

    Document createDocument(@RequestBody Document document);

    List<Document> getAllDocuments();

    Optional<Document> getDocumentById(@PathVariable("id") Long id);

    Document updateDocument(
            @PathVariable("id") Long id,
            @RequestBody Document document
    );

    void deleteDocument(@PathVariable("id") Long id);

}