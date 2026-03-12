package com.vis.WebStubApplication.exception;

import com.vis.WebStubApplication.model.ResponseMessage;
import com.vis.WebStubApplication.utility.Constant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.HttpURLConnection;

@RestControllerAdvice
public class GlobalException {



    @ExceptionHandler( MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseMessage> handleValidation(MethodArgumentNotValidException ex) {

        String errormessage = ex.getBindingResult().getFieldError().getDefaultMessage();
        String feildName = ex.getBindingResult().getFieldError().getField();
        Object rejectValue = ex.getBindingResult().getFieldError().getRejectedValue();

        ResponseMessage response = ResponseMessage.builder().status(Constant.failed)
                .message(errormessage)
                .statuscode(HttpURLConnection.HTTP_BAD_REQUEST)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseMessage>handleJsonError(HttpMessageNotReadableException jsonexception){


        ResponseMessage response = ResponseMessage.builder().status(Constant.failed)
                .message("Invalid JSON Format Plz Check DataType")
                .statuscode(HttpURLConnection.HTTP_BAD_REQUEST)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseMessage.builder().data(response).build());

    }

    @ExceptionHandler(ServerCloseException.class)
    public ResponseEntity<ResponseMessage>handleServerConnection(ServerCloseException ex){

        ResponseMessage response = ResponseMessage.builder().status(Constant.failed)
                .message("Sorry server is closed plz Try again later")
                .statuscode(HttpURLConnection.HTTP_BAD_REQUEST)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseMessage.builder().data(response).build());

    }

    @ExceptionHandler(NioServerUnavailableException.class)
    public ResponseEntity<ResponseMessage>handleServerConnection(NioServerUnavailableException ex){

        ResponseMessage response = ResponseMessage.builder().status(Constant.failed)
                .message(ex.getMessage())
                .statuscode(HttpURLConnection.HTTP_UNAVAILABLE)
                .build();

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);

    }


}
