package com.vis.WebStubApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@RequiredArgsConstructor
public class RequestGetToken extends Request {
    @NotBlank(message = "Username should not be Blank")
    private String userName;
    @NonNull
    private String jwtToken;
}
