package com.repospec.auth.dto;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangePassword {

    private String email;
    private String oldPassword;
    private String newPassword;
}
