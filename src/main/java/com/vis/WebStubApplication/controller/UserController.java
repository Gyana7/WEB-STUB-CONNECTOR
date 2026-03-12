package com.vis.WebStubApplication.controller;

import com.vis.WebStubApplication.dto.*;
import com.vis.WebStubApplication.exception.NioServerUnavailableException;
import com.vis.WebStubApplication.model.ResponseMessage;
import com.vis.WebStubApplication.service.IRequestHandleService;
import com.vis.WebStubApplication.utility.Constant;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.HttpURLConnection;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IRequestHandleService _requestService;

    @PostMapping("/register")
    public ResponseEntity<ResponseMessage>userRegister(@Valid @RequestBody RequestRegister register){

        ServerResponse registeruser = _requestService.register(register);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseMessage.builder()
                        .statuscode(HttpURLConnection.HTTP_CREATED)
                        .status(Constant.success)
                        .message("User Register Sucessfully")
                        .data(registeruser)
                        .build());

    }

    @PostMapping("/login")
    public ResponseEntity<ResponseMessage>userLogin(@Valid @RequestBody RequestLogin requestlogin){
        ServerResponse loginuser = _requestService.loginUser(requestlogin);
        System.out.println(loginuser);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseMessage.builder()
                        .statuscode(HttpURLConnection.HTTP_OK)
                        .status(loginuser.getStatus())
                        .data(loginuser)
                        .message(loginuser.getMessage())
                        .build());
    }

    @GetMapping("/token")
    public ResponseEntity<ResponseMessage>fetchUserToken(@Valid @RequestBody RequestGetToken username){
        RequestGetToken requestGetToken = _requestService.fetchToken(username);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseMessage.builder()
                        .statuscode(HttpURLConnection.HTTP_OK)
                        .status(Constant.success)
                        .data(requestGetToken)
                        .message("fetch JwtToken sucessfully based on username"+requestGetToken.getUserName())
                        .build()
                );
    }

    @GetMapping("/all")
    public ResponseEntity<ResponseMessage>fetchallUser(){
        ServerResponse serverResponse = _requestService.fetchAlluser();
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseMessage.builder()
                        .statuscode(HttpURLConnection.HTTP_OK)
                        .data(serverResponse.getData())
                        .message(serverResponse.getMessage())
                        .build()

                );
    }



}
