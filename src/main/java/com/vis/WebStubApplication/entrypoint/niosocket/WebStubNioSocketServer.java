package com.vis.WebStubApplication.entrypoint.niosocket;

import com.vis.WebStubApplication.connection.JavaClientConnectionManager;
import com.vis.WebStubApplication.entrypoint.NioSocketRequestHandler;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

@Component

public class WebStubNioSocketServer {

    @Autowired
    private JavaClientConnectionManager _javaClientMnager;

    @Autowired
    private NioSocketRequestHandler _nioSocketRequestHandler;

    private ObjectMapper _objectMapper=new ObjectMapper();

    private static final int _port =6060;

    public static ServerSocketChannel  createNioSocketServer()throws IOException {
        ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.bind(new InetSocketAddress(_port));
        serverSocketChannel.configureBlocking(false);
        return serverSocketChannel;

    }

    @PostConstruct
    public void  start(){
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    startServer();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
        thread.start();
    }



    public  void startServer()throws IOException{
        ServerSocketChannel nioSocketServer = WebStubNioSocketServer.createNioSocketServer();
        // create Selector
        Selector selector = Selector.open();
        nioSocketServer.configureBlocking(false);
        // register server channel into selector for new Coonection event
        nioSocketServer.register(selector, SelectionKey.OP_ACCEPT);
try {
    while (true) {
        selector.select();
        Set<SelectionKey> keys = selector.selectedKeys();
        Iterator<SelectionKey> iterator = keys.iterator();

        while (iterator.hasNext()) {
            SelectionKey nextKey = iterator.next();
            iterator.remove();

            if (nextKey.isAcceptable()) {
                acceptClient(nextKey, selector);
            }
            if (nextKey.isReadable()) {
                readMessage(nextKey);
            }

        }
    }

} catch (IOException e) {
    e.printStackTrace();
}
    }


    public void acceptClient(SelectionKey key , Selector selector)throws IOException{
        SelectableChannel selectableChannel = key.channel();

        ServerSocketChannel serverChannel = (ServerSocketChannel) selectableChannel;
        SocketChannel acceptClientchannel = serverChannel.accept();
        acceptClientchannel.configureBlocking(false);
        acceptClientchannel.register(selector,SelectionKey.OP_READ);
        System.out.println("Java client connected: " + acceptClientchannel.getRemoteAddress());


    }

    public void readMessage(SelectionKey key) throws  IOException{
        SelectableChannel selectableChannel = key.channel();
        SocketChannel clientChaneel = (SocketChannel) selectableChannel;

        ByteBuffer buffer = ByteBuffer.allocate(1024);
        try{
            int bytesRead = clientChaneel.read(buffer);

            if(bytesRead==-1){
                // get username form onlineUsermap list
                String userName = _javaClientMnager.getUserNameByChannel(clientChaneel);
                        if(userName != null){
                    // remove That user from Onlineusermap
                         _javaClientMnager.Removeuser(userName);
                         System.out.println(userName + "disconnected");
                         }
                key.cancel();
                clientChaneel.close();
                 return;
            }

            if(bytesRead > 0){
                  buffer.flip();
            }

            int remaining = buffer.remaining();
            byte []data = new byte[remaining];
            buffer.get(data);

            // convert to String
            String message = new String(data).trim();

            System.out.println("recived TCP request from javaclient"+ message);

            //  Requst send to the NioSocketRequestHandler class handleRequest() for Processing
            // request

            _nioSocketRequestHandler.handleRequest(message,clientChaneel);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }


}
