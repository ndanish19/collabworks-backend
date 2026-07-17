package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.DocumentController;
import com.collabworks.api.dto.document.DocumentCreateRequestDTO;
import com.collabworks.api.dto.document.DocumentResponseDTO;
import com.collabworks.api.dto.document.DocumentUpdateRequestDTO;
import com.collabworks.service.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentControllerImpl implements DocumentController {

    private final DocumentService documentService;

    public DocumentControllerImpl(DocumentService documentService) {
        this.documentService = documentService;
    }

    @Override
    @PostMapping
    public DocumentResponseDTO createDocument(@RequestBody DocumentCreateRequestDTO request, Authentication authentication) {
        return documentService.createDocument(request, authentication.getName());
    }

    @Override
    @GetMapping("/project/{projectId}")
    public List<DocumentResponseDTO> getDocumentsByProject(@PathVariable("projectId") Long projectId, Authentication authentication) {
        return documentService.getDocumentsByProject(projectId, authentication.getName());
    }

    @Override
    @GetMapping("/{id}")
    public DocumentResponseDTO getDocumentById(@PathVariable("id") Long id, Authentication authentication) {
        return documentService.getDocumentById(id, authentication.getName());
    }

    @Override
    @PutMapping("/{id}")
    public DocumentResponseDTO updateDocument(@PathVariable("id") Long id,
                                              @RequestBody DocumentUpdateRequestDTO request,
                                              Authentication authentication) {
        return documentService.updateDocument(id, request, authentication.getName());
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteDocument(@PathVariable("id") Long id, Authentication authentication) {
        documentService.deleteDocument(id, authentication.getName());
    }

    @Override
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable("id") Long id, Authentication authentication) {
        DocumentResponseDTO doc = documentService.getDocumentById(id, authentication.getName());
        Resource pdf = documentService.generatePdf(id, authentication.getName());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getTitle() + ".pdf\"")
                .body(pdf);
    }
}