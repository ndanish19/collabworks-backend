package com.collabworks.service.exception;

public class DocumentConflictException extends RuntimeException {
    public DocumentConflictException(String message) { super(message); }
}