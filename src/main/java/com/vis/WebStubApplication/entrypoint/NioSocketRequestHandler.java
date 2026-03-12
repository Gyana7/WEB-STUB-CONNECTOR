package com.vis.WebStubApplication.entrypoint;

import com.vis.WebStubApplication.connection.JavaClientConnectionManager;
import com.vis.WebStubApplication.dto.*;
import com.vis.WebStubApplication.service.IRequestHandleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

@Component
public class NioSocketRequestHandler {

    @Autowired
    private IRequestHandleService _requestHandlerService;

    @Autowired
    private JavaClientConnectionManager _javaClientManager;

    private ObjectMapper _mapper = new ObjectMapper();

    public void handleRequest(String message, SocketChannel socketchannel){
        Request baseRequest = _mapper.readValue(message, Request.class);
        Object response = null;
        String requestType = baseRequest.getRequestType();

        try {
            if ("Register".equalsIgnoreCase(requestType)) {
                RequestRegister requestRegister = _mapper.readValue(message, RequestRegister.class);
                response = _requestHandlerService.register(requestRegister);
            } else if ("LOGIN".equalsIgnoreCase(requestType)) {
                RequestLogin requestLogin = _mapper.readValue(message, RequestLogin.class);
                response = _requestHandlerService.loginUser(requestLogin);

                ServerResponse serverResponse = (ServerResponse) response;

                // store user after login onlineuser map

                if (serverResponse.getUserName() != null && serverResponse.getStatus().equalsIgnoreCase("sucess")) {

                    _javaClientManager.addUser(serverResponse.getUserName(), socketchannel);
                }


            } else if ("MESSAGE".equalsIgnoreCase(requestType)) {
                RequestMessage requestMessage = _mapper.readValue(message, RequestMessage.class);
                response = _requestHandlerService.sendMessage(requestMessage);

                // send a confirm response to the sender socket for recived message
                sendResponse(socketchannel, response);

                // find the reciver socketchannel to send message

                SocketChannel reciversocketChannel = _javaClientManager.getSocketChannel(requestMessage.getUserTo());
                if(reciversocketChannel != null){
                    // convert Serverresponse Obj dto to JSON
                    String json = _mapper.writeValueAsString(response);
                    byte[] bytes = json.getBytes();
                    ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
                    // send message to the USERTO SocketChannel
                    while(byteBuffer.hasRemaining()){
                        reciversocketChannel.write(byteBuffer);
                    }
                }


            }

            sendResponse(socketchannel, response);
        }catch (Exception e){
            e.printStackTrace();
        }



    }

    public void sendResponse(SocketChannel clientchannel,Object response) throws IOException{

        // convert response object to json
        String jsonResponse = _mapper.writeValueAsString(response) + "\n";

        byte[] bytes = jsonResponse.getBytes();
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        while (byteBuffer.hasRemaining()){
            clientchannel.write(byteBuffer);
        }

    }
}
