package com.collabworks.service.service.impl;

import com.collabworks.api.dto.document.DocumentCreateRequestDTO;
import com.collabworks.api.dto.document.DocumentResponseDTO;
import com.collabworks.api.dto.document.DocumentUpdateRequestDTO;
import com.collabworks.api.entity.Document;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import com.collabworks.service.exception.DocumentConflictException;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.DocumentRepository;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.DocumentService;

import com.lowagie.text.Chunk;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public DocumentServiceImpl(DocumentRepository documentRepository,
                               ProjectRepository projectRepository,
                               UserRepository userRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.documentRepository = documentRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public DocumentResponseDTO createDocument(DocumentCreateRequestDTO request, String email) {
        User createdBy = resolveUser(email);
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        validateProjectAccess(project, createdBy);

        Document document = new Document(
                request.getTitle(), request.getContent(),
                LocalDateTime.now(), LocalDateTime.now(),
                project, createdBy
        );
        return toDto(documentRepository.save(document));
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<DocumentResponseDTO> getDocumentsByProject(Long projectId, String email) {
        User user = resolveUser(email);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        validateProjectAccess(project, user);

        return documentRepository.findByProjectId(projectId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public DocumentResponseDTO getDocumentById(Long id, String email) {
        User user = resolveUser(email);
        Document document = findDocument(id);

        validateProjectAccess(document.getProject(), user);

        return toDto(document);
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE')")
    public DocumentResponseDTO updateDocument(Long id, DocumentUpdateRequestDTO request, String email) {
        User user = resolveUser(email);
        Document existing = findDocument(id);

        validateProjectAccess(existing.getProject(), user);

        if (!existing.getVersion().equals(request.getVersion())) {
            throw new DocumentConflictException("This document has been updated by another user.");
        }

        existing.setTitle(request.getTitle());
        existing.setContent(request.getContent());
        existing.setUpdatedAt(LocalDateTime.now());

        DocumentResponseDTO dto = toDto(documentRepository.save(existing));
        messagingTemplate.convertAndSend("/topic/document/" + id, dto);
        return dto;
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public void deleteDocument(Long id, String email) {
        User user = resolveUser(email);
        Document document = findDocument(id);

        validateProjectAccess(document.getProject(), user);

        documentRepository.delete(document);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public Resource generatePdf(Long id, String email) {
        User user = resolveUser(email);
        Document document = findDocument(id);

        validateProjectAccess(document.getProject(), user);

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            com.lowagie.text.Document pdf = new com.lowagie.text.Document();
            PdfWriter.getInstance(pdf, out);
            pdf.open();
            pdf.add(new Paragraph(document.getTitle(), new Font(Font.HELVETICA, 18, Font.BOLD)));
            pdf.add(new Paragraph("Project: " + document.getProject().getProjectName()));
            pdf.add(new Paragraph("Created By: " + document.getCreatedBy().getName()));
            pdf.add(new Paragraph("Last Updated: " + document.getUpdatedAt()));
            pdf.add(Chunk.NEWLINE);
            pdf.add(new Paragraph(document.getContent()));
            pdf.close();
            return new ByteArrayResource(out.toByteArray());
        } catch (DocumentException e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    // ---------------- Helpers ----------------

    private User resolveUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + email));
    }

    private Document findDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    /**
     * Same project access rule used across Project/File/Message modules:
     * - ADMIN: all projects
     * - MANAGER: only projects they created
     * - TEAM_LEAD / EMPLOYEE / CLIENT: only projects they're a member of
     */
    private void validateProjectAccess(Project project, User user) {
        String role = user.getRole() != null ? user.getRole().getRoleName() : null;

        if ("ADMIN".equalsIgnoreCase(role)) {
            return;
        }

        if ("MANAGER".equalsIgnoreCase(role)) {
            if (project.getCreatedBy() != null
                    && project.getCreatedBy().getId().equals(user.getId())) {
                return;
            }
            throw new AccessDeniedException("You do not have access to this project's documents");
        }

        // TEAM_LEAD / EMPLOYEE / CLIENT
        boolean isMember = project.getUsers() != null
                && project.getUsers().stream().anyMatch(u -> u.getId().equals(user.getId()));

        if (!isMember) {
            throw new AccessDeniedException("You do not have access to this project's documents");
        }
    }

    private DocumentResponseDTO toDto(Document d) {
        return new DocumentResponseDTO(
                d.getId(), d.getTitle(), d.getContent(), d.getCreatedAt(), d.getUpdatedAt(), d.getVersion(),
                d.getProject().getId(), d.getProject().getProjectName(),
                d.getCreatedBy().getId(), d.getCreatedBy().getName(), d.getCreatedBy().getEmail()
        );
    }
}