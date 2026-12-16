package com.xue.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record AskRequest(@NotBlank String question) {
}