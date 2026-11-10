package freehold.marketplace.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import freehold.marketplace.audit.AuditService;
import freehold.marketplace.messaging.event.GoodsListedEvent;
import freehold.marketplace.trading.service.MarketGoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class GoodsListingListener {
    private static final long DELAY_VALUE = 5000;
    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    private final MarketGoodsService marketGoodsService;
    private final AuditService auditService;

    @Value("${sqs.queue.goods-listings}")
    private String queueName;

    @Scheduled(fixedDelay = DELAY_VALUE)
    public void pollListings() throws JsonProcessingException {
        String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();

        ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(10)
                .waitTimeSeconds(5)
                .build();

        List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();
        for (Message message : messages) {
            processMessage(message, queueUrl);
        }
    }

    private void processMessage(Message message, String queueUrl) throws JsonProcessingException {
        GoodsListedEvent event = objectMapper.readValue(message.body(), GoodsListedEvent.class);

        marketGoodsService.stock(event.getGoodsId(), event.getSellerId(), event.getName(),
                event.getGoodsType(), event.getQuantity(), event.getPrice());

        auditService.log("GOODS_STOCKED", event.getGoodsId().toString(),
                event.getGoodsType() + " x" + event.getQuantity() + " @ " + event.getPrice()
                        + " by seller " + event.getSellerId());

        log.info("Stocked {} ({}) x{} at {} for seller {}", event.getName(), event.getGoodsType(),
                event.getQuantity(), event.getPrice(), event.getSellerId());

        sqsClient.deleteMessage(DeleteMessageRequest.builder()
                .queueUrl(queueUrl)
                .receiptHandle(message.receiptHandle())
                .build());
    }
}
