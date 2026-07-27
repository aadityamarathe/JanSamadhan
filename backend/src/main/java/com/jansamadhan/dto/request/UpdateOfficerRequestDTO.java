package com.jansamadhan.dto.request;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UpdateOfficerRequestDTO {
    private Long departmentId;
    private Long wardId;
    private String designation;
}
