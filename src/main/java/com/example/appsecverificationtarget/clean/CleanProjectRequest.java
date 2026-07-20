package com.example.appsecverificationtarget.clean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CleanProjectRequest(
        @NotBlank
        @Size(max = 80)
        String name,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}-[0-9]{4}")
        String referenceCode,

        @NotBlank
        @Size(min = 12, max = 120)
        String apiSecret
) {
}
