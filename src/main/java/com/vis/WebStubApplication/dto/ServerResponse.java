package com.vis.WebStubApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServerResponse {
    private Long requestId;
    private String requestType;
    private String userName;
    private String userFrom;
    private String userTo;
    private String message;
    private String jwtToken;
    private String status;
    private Object data;

}
