package com.vis.WebStubApplication.serviceimpl;

import com.vis.WebStubApplication.dto.*;
import com.vis.WebStubApplication.proxy.NioConnectorClient;
import com.vis.WebStubApplication.service.IRequestHandleService;
import com.vis.WebStubApplication.utility.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RequestServiceimpl implements IRequestHandleService {

    @Autowired
    private NioConnectorClient _nioclient;

    @Override
    public ServerResponse register(RequestRegister register) {
        ServerResponse serverResponse = _nioclient.messageForwardtoNioserver(register);

        if(serverResponse == null){
            System.out.println("server response is coming null");
            ServerResponse error = new ServerResponse();
            error.setStatus("FAILURE");
            error.setMessage("No response from NIO Server");

            return error;
        }
        Long requestid = serverResponse.getRequestId();
        System.out.println("request id"+requestid);


        ServerResponse response = new ServerResponse();

        response.setRequestId(serverResponse.getRequestId());
        response.setUserName(serverResponse.getUserName());
        response.setMessage(serverResponse.getMessage());
        response.setStatus(serverResponse.getStatus());
       return response;
    }

    @Override
    public ServerResponse loginUser(RequestLogin loginuser) {
        ServerResponse serverResponse = _nioclient.messageForwardtoNioserver(loginuser);

        // convert ServerResponse object to ResponseLogin dto
       ServerResponse responseLogin = new ServerResponse();
       responseLogin.setStatus(Constant.success);
        responseLogin.setMessage(serverResponse.getMessage());
        responseLogin.setUserName(serverResponse.getUserName());
        responseLogin.setJwtToken(serverResponse.getJwtToken());

        return  responseLogin;
    }



    @Override
    public RequestGetToken fetchToken(RequestGetToken username) {
        ServerResponse serverResponse = _nioclient.messageForwardtoNioserver(username);
        // convert serverResponse into RequestGetToken DTO
        RequestGetToken tokenValue = new RequestGetToken();
        tokenValue.setUserName(serverResponse.getUserName());
        tokenValue.setJwtToken(serverResponse.getJwtToken());

        return tokenValue;
    }

    @Override
    public ServerResponse sendMessage(RequestMessage requestmessage) {
        ServerResponse serverResponse = _nioclient.messageForwardtoNioserver(requestmessage);

        // convert ServerResponse object to ResponseLogin dto
        ServerResponse responsemessage = new ServerResponse();
        responsemessage.setUserFrom(serverResponse.getUserFrom());
        responsemessage.setUserTo(serverResponse.getUserTo());
        responsemessage.setMessage(serverResponse.getMessage());


        return responsemessage;



    }

    @Override
    public ServerResponse fetchAlluser() {
        Request baseRequest = new Request();
        baseRequest.setRequestType("GetUser");
        ServerResponse serverResponse = _nioclient.messageForwardtoNioserver(baseRequest);
        return serverResponse;

    }

    @Override
    public ServerResponse fetchAllmessages(RequestGetMessage requestgetmessage) {
        ServerResponse serverResponsemessage = _nioclient.messageForwardtoNioserver(requestgetmessage);

        return serverResponsemessage;
    }
}
