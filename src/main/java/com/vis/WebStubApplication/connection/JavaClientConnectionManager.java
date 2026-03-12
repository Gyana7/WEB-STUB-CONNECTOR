package com.vis.WebStubApplication.connection;

import org.springframework.stereotype.Component;

import java.nio.channels.SocketChannel;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JavaClientConnectionManager {

    private static final Map<String, SocketChannel> _onlineUsers = new ConcurrentHashMap<>();

    public void addUser(String username,SocketChannel channel){
        _onlineUsers.put(username,channel);
    }
    // get socket channel
    public static  SocketChannel getSocketChannel(String username){
        SocketChannel clientChannel = _onlineUsers.get(username);
        return clientChannel;
    }
    public static void Removeuser(String username){
        _onlineUsers.remove(username);
    }

    public static String getUserNameByChannel(SocketChannel channel){
        for(Map.Entry<String , SocketChannel> entry :_onlineUsers.entrySet()){
            if(entry.getValue().equals(channel)){
                String username = entry.getKey();
                return username;
            }
        }
        return null;

    }
}
