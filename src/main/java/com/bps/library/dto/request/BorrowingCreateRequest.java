package com.bps.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowingCreateRequest {

    @NotNull(message = "Literature ID tidak boleh kosong")
    private Long literatureId;

    @Size(max = 500, message = "Keterangan maksimal 500 karakter")
    private String keterangan;
}