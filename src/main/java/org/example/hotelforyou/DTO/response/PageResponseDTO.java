package org.example.hotelforyou.DTO.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class PageResponseDTO<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;


    public static <T> PageResponseDTO<T> of(List<T> content, int page, int size,
                                            long totalElements, int totalPages) {
        return new PageResponseDTO<>(
                content, page, size, totalElements, totalPages
        );
    }
}