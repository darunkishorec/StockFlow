package com.stockflow.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierDto {

    private Long id;

    @NotBlank(message = "Supplier name is required")
    private String name;

    private String contactPhone;

    @Email(message = "Invalid email format")
    private String email;

    private String address;
}
