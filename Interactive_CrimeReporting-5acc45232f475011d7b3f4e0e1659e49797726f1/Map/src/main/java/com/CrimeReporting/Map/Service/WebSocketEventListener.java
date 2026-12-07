package com.CrimeReporting.Map.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.UUID;

@Component
public class WebSocketEventListener {
    @Autowired
    private GeoService geoService;

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(event.getMessage());

        String userId = accessor.getSessionAttributes() != null
                ? (String) accessor.getSessionAttributes().get("userId")
                : null;

        if (userId != null) {
            geoService.removeUser(UUID.fromString(userId));
        }
    }
}
