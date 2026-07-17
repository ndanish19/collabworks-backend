package com.collabworks.service.service;

import com.collabworks.api.dto.document.DocumentCreateRequestDTO;
import com.collabworks.api.dto.document.DocumentResponseDTO;
import com.collabworks.api.dto.document.DocumentUpdateRequestDTO;
import org.springframework.core.io.Resource;
import java.util.List;

public interface DocumentService {
    DocumentResponseDTO createDocument(DocumentCreateRequestDTO request, String email);
    List<DocumentResponseDTO> getDocumentsByProject(Long projectId, String email);
    DocumentResponseDTO getDocumentById(Long id, String email);
    DocumentResponseDTO updateDocument(Long id, DocumentUpdateRequestDTO request, String email);
    void deleteDocument(Long id, String email);
    Resource generatePdf(Long id, String email);
}