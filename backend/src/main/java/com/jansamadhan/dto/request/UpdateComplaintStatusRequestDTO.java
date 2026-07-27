package com.jansamadhan.dto.request;

import com.jansamadhan.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateComplaintStatusRequestDTO {

    @NotNull
    private ComplaintStatus newStatus;

    private String remarks;
}
