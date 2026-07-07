package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Document;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.DocumentRepository;
import com.collabworks.service.service.DocumentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentServiceImpl(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Override
    public Document createDocument(Document document) {

        document.setCreatedAt(LocalDateTime.now());
        document.setUpdatedAt(LocalDateTime.now());

        return documentRepository.save(document);
    }

    @Override
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @Override
    public Optional<Document> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    @Override
    public Document updateDocument(Document document) {

        Document existingDocument = documentRepository.findById(document.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));

        existingDocument.setTitle(document.getTitle());
        existingDocument.setContent(document.getContent());
        existingDocument.setProject(document.getProject());
        existingDocument.setCreatedBy(document.getCreatedBy());

        existingDocument.setUpdatedAt(LocalDateTime.now());

        return documentRepository.save(existingDocument);
    }

    @Override
    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }
}