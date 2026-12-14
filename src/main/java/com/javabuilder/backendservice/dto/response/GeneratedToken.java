package com.javabuilder.backendservice.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Builder
public class GeneratedToken {
    private String jwtId;
    private Date createDate;
    private Date expiryDate;
    private String token;
}
