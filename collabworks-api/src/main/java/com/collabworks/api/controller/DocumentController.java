package com.collabworks.api.controller;

import com.collabworks.api.dto.document.DocumentCreateRequestDTO;
import com.collabworks.api.dto.document.DocumentResponseDTO;
import com.collabworks.api.dto.document.DocumentUpdateRequestDTO;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

public interface DocumentController {

    DocumentResponseDTO createDocument(@RequestBody DocumentCreateRequestDTO request, Authentication authentication);

    List<DocumentResponseDTO> getDocumentsByProject(@PathVariable("projectId") Long projectId, Authentication authentication);

    DocumentResponseDTO getDocumentById(@PathVariable("id") Long id, Authentication authentication);

    DocumentResponseDTO updateDocument(@PathVariable("id") Long id,
                                       @RequestBody DocumentUpdateRequestDTO request,
                                       Authentication authentication);

    void deleteDocument(@PathVariable("id") Long id, Authentication authentication);

    ResponseEntity<Resource> downloadDocument(@PathVariable("id") Long id, Authentication authentication);
}