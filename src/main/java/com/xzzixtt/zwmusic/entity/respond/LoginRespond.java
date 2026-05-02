package com.xzzixtt.zwmusic.entity.respond;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginRespond {
    private String token;
    private String username;
    private String nickname;
    private String qq;
}
