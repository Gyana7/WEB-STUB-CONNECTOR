package com.vis.WebStubApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.vis.WebStubApplication.enums.UserType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RequestRegister extends Request {
    @NotBlank(message = "userName should not be Blank")
    private String userName;
    @NotBlank(message = "password should not be Blank")
    private String password;
    @NotBlank(message = "userId should not be blank")
    private String userId;
    @NotBlank(message = "LogonId should not be Blank")
    private String loginId;
    @NotNull(message = "UserType must not be null plz provide ADMIN OR CLIENT")
    private UserType userType;

}
