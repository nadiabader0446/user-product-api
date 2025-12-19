package com.nadiabader.user_product_api.client;

import com.nadiabader.user_product_api.dto.UserRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange(url = "/notifications")
public interface NotificationClient {
//    @PostExchange
//    public ResponseEntity<?> createUser(@RequestBody UserRequestDTO userRequestDTO);

    @PostExchange
    void sendEmail(@RequestBody Object notificationDate);


}
