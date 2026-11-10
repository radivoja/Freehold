package freehold.production.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import freehold.production.audit.AuditService;
import freehold.production.messaging.event.GoodsListedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Slf4j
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

        // The message is already sent; an audit failure must not roll the sale back.
        try {
            auditService.log("GOODS_LISTED", event.getGoodsId().toString(),
                    event.getGoodsType() + " x" + event.getQuantity() + " by seller " + event.getSellerId());
        } catch (RuntimeException e) {
            log.warn("Audit log failed for listed goods {}", event.getGoodsType(), e);
        }
    }
}
