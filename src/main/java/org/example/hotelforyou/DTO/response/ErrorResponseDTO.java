package org.example.hotelforyou.DTO.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponseDTO {
    private String message;
    private int status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private String path;
    private Map<String, String> errors;
    private String errorCode;

    public ErrorResponseDTO(String message, int status, String path) {
        this.message = message;
        this.status = status;
        this.timestamp = LocalDateTime.now();
        this.path = path;
    }

    public ErrorResponseDTO(String message, int status, String path, Map<String, String> errors) {
        this(message, status, path);
        this.errors = errors;
    }

    public ErrorResponseDTO(String message, int status, String path, String errorCode) {
        this(message, status, path);
        this.errorCode = errorCode;
    }
}