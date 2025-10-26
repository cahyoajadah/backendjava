package com.bps.library.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowingProcessRequest {

    @NotBlank(message = "Aksi tidak boleh kosong")
    @Pattern(regexp = "SETUJUI|TOLAK|SELESAI", message = "Aksi harus SETUJUI, TOLAK, atau SELESAI")
    private String action;

    private String alasanPenolakan;
}