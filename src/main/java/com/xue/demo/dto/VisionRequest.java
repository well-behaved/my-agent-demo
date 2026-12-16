package com.xue.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record VisionRequest(@NotBlank String prompt, @NotBlank String imageUrl) {
}