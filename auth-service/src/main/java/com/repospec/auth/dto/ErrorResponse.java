package com.repospec.auth.dto;

import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ErrorResponse{
    private int status;
    private String message;
    private String timestamp;
}
