package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.DocumentController;
import com.collabworks.api.entity.Document;
import com.collabworks.service.service.impl.DocumentServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/documents")
public class DocumentControllerImpl implements DocumentController {

    private final DocumentServiceImpl documentService;

    public DocumentControllerImpl(DocumentServiceImpl documentService) {
        this.documentService = documentService;
    }

    @Override
    @PostMapping
    public Document createDocument(@RequestBody Document document) {
        return documentService.createDocument(document);
    }

    @Override
    @GetMapping
    public List<Document> getAllDocuments() {
        return documentService.getAllDocuments();
    }

    @Override
    @GetMapping("/{id}")
    public Optional<Document> getDocumentById(@PathVariable("id") Long id) {
        return documentService.getDocumentById(id);
    }

    @Override
    @PutMapping("/{id}")
    public Document updateDocument(
            @PathVariable("id") Long id,
            @RequestBody Document document) {

        document.setId(id);
        return documentService.updateDocument(document);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteDocument(@PathVariable("id") Long id) {
        documentService.deleteDocument(id);
    }
}