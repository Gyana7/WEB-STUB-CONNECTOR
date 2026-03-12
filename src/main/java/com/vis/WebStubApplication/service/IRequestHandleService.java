package com.vis.WebStubApplication.service;

import com.vis.WebStubApplication.dto.*;

import java.security.Provider;

public interface IRequestHandleService {
    public ServerResponse register(RequestRegister register);
    public ServerResponse loginUser(RequestLogin loginuser);

    public RequestGetToken fetchToken(RequestGetToken username);
    public ServerResponse sendMessage(RequestMessage requestmessage);
    public ServerResponse fetchAlluser();
    public ServerResponse fetchAllmessages(RequestGetMessage requestgetmessage);

}
