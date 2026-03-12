package com.vis.WebStubApplication.entrypoint.websocket;


import com.vis.WebStubApplication.dto.*;
import com.vis.WebStubApplication.exception.NioServerUnavailableException;
import com.vis.WebStubApplication.model.ErrorResponse;
import com.vis.WebStubApplication.service.IRequestHandleService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {


    @Autowired
    private IRequestHandleService _requesthandle;

    private ObjectMapper _objectMapper = new ObjectMapper();

  public static final  Map<String,WebSocketSession> userseesion= new ConcurrentHashMap<>();
    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message)
            throws IOException{



        try {
            System.out.println("websocket message recived"+message.getPayload());
            // convert Json to BaseRequest object
            Request baseRequest = _objectMapper.readValue(message.getPayload(), Request.class);

            String requestType = baseRequest.getRequestType();
            System.out.println("Requesttype:"+ requestType);

            Object response =null;

            if("REGISTER".equalsIgnoreCase(requestType)){
                RequestRegister requestRegister = _objectMapper.readValue(message.getPayload(), RequestRegister.class);
                response  = _requesthandle.register(requestRegister);
            } else if ("LOGIN".equalsIgnoreCase(requestType)) {
                RequestLogin requestLogin = _objectMapper.readValue(message.getPayload(), RequestLogin.class);
                response=_requesthandle.loginUser(requestLogin);

                // store usersession map
                userseesion.put(requestLogin.getUserName(),session);
                System.out.println("user session store :"+requestLogin.getUserName());

            } else if ("MESSAGE".equalsIgnoreCase(requestType)) {
                RequestMessage requestMessage = _objectMapper.readValue(message.getPayload(), RequestMessage.class);
                response=_requesthandle.sendMessage(requestMessage);
                // find reciver session (channel)
                WebSocketSession reciverSession = userseesion.get(requestMessage.getUserTo());

                if(reciverSession != null){
                   String chatpayload= _objectMapper.writeValueAsString(requestMessage);
                    TextMessage jsonText = new TextMessage(chatpayload);
                    reciverSession.sendMessage(jsonText);
                    System.out.println("Forwarded message to " + requestMessage.getUserTo());
                    return;
                }

            } else if ("TOKEN".equalsIgnoreCase(requestType)) {
                RequestGetToken requestGetToken = _objectMapper.readValue(message.getPayload(), RequestGetToken.class);
                response=_requesthandle.fetchToken(requestGetToken);
            }

            // convert response object -> JSON
            String jsonResponse = _objectMapper.writeValueAsString(response);

            TextMessage jsonText = new TextMessage(jsonResponse);
            // send Back to Client
            session.sendMessage(jsonText);
        } catch (NioServerUnavailableException e) {
            ErrorResponse errorMessage = new ErrorResponse();
            errorMessage.setMessage(e.getMessage());
            errorMessage.setStatus(503);
            // convert dto to json
            String errorResponse = _objectMapper.writeValueAsString(errorMessage);
            // send back to client and exception message
            TextMessage errorText = new TextMessage(errorResponse);
            session.sendMessage(errorText);

        }

    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("WebSocket connection established. Session ID: " + session.getId());
    }


}
