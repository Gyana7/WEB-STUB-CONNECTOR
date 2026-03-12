package com.vis.WebStubApplication.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;


@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseMessage {
    private String status;
    private String message;
    private Integer statuscode;
    private Object data;
    private List<?> list;
}
