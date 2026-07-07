package com.collabworks.service.service;

import com.collabworks.api.entity.Document;

import java.util.List;
import java.util.Optional;

public interface DocumentService {

    Document createDocument(Document document);

    List<Document> getAllDocuments();

    Optional<Document> getDocumentById(Long id);

    Document updateDocument(Document document);

    void deleteDocument(Long id);

}