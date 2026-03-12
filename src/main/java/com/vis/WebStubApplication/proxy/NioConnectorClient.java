package com.vis.WebStubApplication.proxy;

import com.vis.WebStubApplication.dto.Request;
import com.vis.WebStubApplication.dto.ServerResponse;
import com.vis.WebStubApplication.exception.NioServerUnavailableException;
import com.vis.WebStubApplication.exception.ServerCloseException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;


import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;


@Component
public class NioConnectorClient {

    private SocketChannel _socketChannel;
    private static final String _host="localhost";
    private static final Integer _port =7171;

    InetSocketAddress serverAdress = new InetSocketAddress(_host,_port);
    @PostConstruct
    public void checkConnection()throws IOException{
        try {
            _socketChannel = SocketChannel.open();
            _socketChannel.connect(serverAdress);
            System.out.println("webstub sucessfully connected to Nio server with adress:-"+" "+_socketChannel.getRemoteAddress());
        } catch (IOException e) {
            _socketChannel=null;
            System.out.println("Nio server is not available Webstub will start without connection ");;
        }
    }

    public  synchronized ServerResponse messageForwardtoNioserver(Request request){

        if(_socketChannel == null || !_socketChannel.isConnected()){
            throw new NioServerUnavailableException("chart server is currently unavaliable so plz try again Latter");
        }
        try{
             // convert Dto to Json
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(request)+ "\n";

            System.out.println("Sending Request to NIO SERVER"+json);

            // convert to bytes array
            byte[] jsonBytes = json.getBytes();
            ByteBuffer buffer = ByteBuffer.wrap(jsonBytes);


            while(buffer.hasRemaining()) {
                // send Message to Nio server
                _socketChannel.write(buffer);
            }

            // Read Response from Server
        ByteBuffer responseBuffer = ByteBuffer.allocate(1024);
        StringBuilder responseBuilder = new StringBuilder();

            while(true) {
            int responseRead = _socketChannel.read(responseBuffer);


                if (responseRead == -1) {

                    throw new ServerCloseException("sorry server Closed the Connection");
                }

                if (responseRead > 0) {
                    responseBuffer.flip();
                }
                int remaining = responseBuffer.remaining();
                byte data[] = new byte[remaining];
                responseBuffer.get(data);


                String chunkData = new String(data);
                responseBuilder.append(chunkData);


                responseBuffer.clear();
                // break when full message recive
                if(responseBuilder.toString().contains("\n")){
                    break;
                }

            }

            // bug detection
            System.out.println("RAW RESPONSE FROM NIO: " + responseBuilder);

            String responseJson = responseBuilder.toString();
            // split multiple responses
            int lastindex = responseJson.indexOf("\n");
           if(lastindex != -1){
               responseJson=   responseJson.substring(0, lastindex);
           }
           responseJson = responseJson.trim();


            ServerResponse serverResponse = mapper.readValue(responseJson , ServerResponse.class);
            return serverResponse;

        }catch(IOException e){
            throw new NioServerUnavailableException("chart server is currently unavaliable so plz try again Latter");
        }


    }


}
