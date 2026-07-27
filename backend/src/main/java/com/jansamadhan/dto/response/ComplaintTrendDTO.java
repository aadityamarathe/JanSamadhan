package com.jansamadhan.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ComplaintTrendDTO {
    private String date;
    private long count;
}
