package com.groupeisi.ms5.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.groupeisi.ms5.model.Notification;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BanqueWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        String welcomeMessage = "Bienvenue! Il y a " + sessions.size() + " client(s) connecté(s)";
        session.sendMessage(new TextMessage(welcomeMessage));
        System.out.println("Nouvelle connexion: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        System.out.println("Message reçu: " + payload);
        
        String response = "Vous avez dit: " + payload;
        session.sendMessage(new TextMessage(response));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        System.out.println("Connexion fermée: " + session.getId());
    }

    public void broadcastNotification(Notification notification) {
        try {
            String message = objectMapper.writeValueAsString(notification);
            TextMessage textMessage = new TextMessage(message);
            
            for (WebSocketSession session : sessions.values()) {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendNotificationToClient(Long numeroTel, Notification notification) {
        try {
            String message = objectMapper.writeValueAsString(notification);
            TextMessage textMessage = new TextMessage(message);
            
            for (WebSocketSession session : sessions.values()) {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
