package com.example.demo;

import com.example.demo.Message;
import com.example.demo.MessageDecoder;
import com.example.demo.MessageEncoder;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint(
        value = "/chat/{username}",
        encoders = {MessageEncoder.class},
        decoders = {MessageDecoder.class}
)
public class ChatEndpoint {
    private Session session;
    private static Set<ChatEndpoint> endpoints = new CopyOnWriteArraySet<>();
    private static Map<String, String> users = new HashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) {
        this.session = session;
        users.put(session.getId(), username);
        endpoints.add(this);
        Message message = new Message();
        message.setFrom(username);
        message.setContent("connected!");
        broadcast(message);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {}

    @OnClose
    public void onClose(Session session) {
        endpoints.remove(this);
        Message message = new Message();
        message.setFrom(users.get(session.getId()));
        message.setContent("disconnected!");
        users.remove(session.getId());
    }

    @OnMessage
    public void onMessage(Session session, Message message) {
        message.setFrom(users.get(session.getId()));
        broadcast(message);
    }

    private void broadcast(Message message) {
        endpoints.forEach(endpoint -> {
            synchronized (endpoint) {
                try {
                    endpoint.session.getBasicRemote().sendObject(message);
                } catch (IOException | EncodeException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
