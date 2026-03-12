package com.vis.WebStubApplication.controller;

import com.vis.WebStubApplication.dto.RequestGetMessage;
import com.vis.WebStubApplication.dto.RequestMessage;
import com.vis.WebStubApplication.dto.ServerResponse;
import com.vis.WebStubApplication.entrypoint.websocket.ChatWebSocketHandler;
import com.vis.WebStubApplication.model.ResponseMessage;
import com.vis.WebStubApplication.service.IRequestHandleService;
import com.vis.WebStubApplication.utility.Constant;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.net.HttpURLConnection;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private IRequestHandleService _requestHandlerService;



    @Autowired
    private ChatWebSocketHandler _chatHandler;

    @PostMapping("/sendmessage")
    public ResponseEntity<ResponseMessage>sendMessage(@Valid @RequestBody RequestMessage message){
        ServerResponse serverMessageResponse = _requestHandlerService.sendMessage(message);
        try {
            // find reciver Websocketsession
            WebSocketSession reciverSocketSession = _chatHandler.userseesion.get(message.getUserTo());
            if (reciverSocketSession != null && reciverSocketSession.isOpen()) {
                ObjectMapper mapper = new ObjectMapper();
                String json = mapper.writeValueAsString(serverMessageResponse);

                reciverSocketSession.sendMessage(new TextMessage(json));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return  ResponseEntity.status(HttpStatus.OK)
                .body(ResponseMessage.builder()
                        .message("Message send to User Sucessfully"+serverMessageResponse.getUserTo())
                        .data(serverMessageResponse)
                        .statuscode(HttpURLConnection.HTTP_OK)
                        .status(Constant.success)
                        .build());


    }

    @GetMapping("/allmessage")
    public ResponseEntity<ResponseMessage>fetchallMessage(@Valid @RequestBody RequestGetMessage getmessage){
        ServerResponse serverResponse = _requestHandlerService.fetchAllmessages(getmessage);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseMessage.builder()
                        .message("all message from user")
                        .data(serverResponse.getData())
                        .build());
    }
}
