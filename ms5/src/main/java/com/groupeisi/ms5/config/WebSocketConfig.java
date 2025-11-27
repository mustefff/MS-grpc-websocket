package com.groupeisi.ms5.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import com.groupeisi.ms5.handler.BanqueWebSocketHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final BanqueWebSocketHandler banqueWebSocketHandler;

    public WebSocketConfig(BanqueWebSocketHandler banqueWebSocketHandler) {
        this.banqueWebSocketHandler = banqueWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(banqueWebSocketHandler, "/ws/banque")
                .setAllowedOrigins("*");
    }
}
