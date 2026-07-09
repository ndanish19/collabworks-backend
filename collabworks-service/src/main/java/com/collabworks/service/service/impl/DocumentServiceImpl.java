package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Document;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.DocumentRepository;
import com.collabworks.service.service.DocumentService;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasRole('TEAM_LEAD')")
    public Document createDocument(Document document) {

        document.setCreatedAt(LocalDateTime.now());
        document.setUpdatedAt(LocalDateTime.now());

        return documentRepository.save(document);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public Optional<Document> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    @Override
    @PreAuthorize("hasAnyRole('TEAM_LEAD','EMPLOYEE')")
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
    @PreAuthorize("hasRole('TEAM_LEAD')")
    public void deleteDocument(Long id) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));

        documentRepository.delete(document);
    }
}