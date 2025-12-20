package com.example.bank.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AttachCardRequest {
    @NotBlank
    private String accountNumber;
}