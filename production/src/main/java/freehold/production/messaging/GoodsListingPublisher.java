package freehold.production.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import freehold.production.audit.AuditService;
import freehold.production.messaging.event.GoodsListedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@RequiredArgsConstructor
@Component
public class GoodsListingPublisher {
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;

    @Value("${sqs.queue.goods-listings}")
    private String queueName;

    public void publish(GoodsListedEvent event) throws JsonProcessingException {
        String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();
        String messageBody = objectMapper.writeValueAsString(event);

        sqsClient.sendMessage(SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(messageBody)
                .build());

        auditService.log("GOODS_LISTED", event.getGoodsType(), event.getGoodsType() + " x" + event.getQuantity());
    }
}
