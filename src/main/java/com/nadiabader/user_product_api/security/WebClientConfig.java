package com.nadiabader.user_product_api.security;

import com.nadiabader.user_product_api.client.NotificationClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient(){
        return WebClient.builder()
                .baseUrl("https://webhook.site/0895c061-d4ee-4be6-a06a-e3220437c6fb")
                .build();
    }
    @Bean
    public HttpServiceProxyFactory httpServiceProxyFactory(WebClient webClient) {
        WebClientAdapter adapter = WebClientAdapter.create(webClient);
        return HttpServiceProxyFactory.builderFor(adapter).build();
    }

    @Bean
    public NotificationClient notificationClient(HttpServiceProxyFactory factory){
        return factory.createClient(NotificationClient.class);
    }


}
