package freehold.order.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.client.RestClient

@Configuration
class GoodsClientConfig {

    @Bean
    fun goodsRestClient(@Value("\${goods.service.url}") baseUrl: String):
    RestClient = RestClient.builder()
            .baseUrl(baseUrl)
            .build()
}
