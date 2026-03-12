package com.vis.WebStubApplication.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RequestMessage extends Request{
    @NotBlank(message = "Sender userName should not be Blank")
    private String userFrom;
    @NotBlank(message = "Reciver userName should not be Blank")
    private String userTo;
    @NotBlank(message = "Message should not be Blank")
    private String message;
}
