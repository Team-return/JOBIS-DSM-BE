package team.retum.jobis.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import team.retum.jobis.domain.notification.model.Notification;
import team.retum.jobis.domain.notification.model.Topic;
import team.retum.jobis.thirdparty.fcm.FCMUtil;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class RabbitMqConsumer {

    private final FCMUtil fcmUtil;

    @RabbitListener(queues = "notification_queue")
    public void consumeNotification(NotificationMessage message) {
        try {
            Notification notification = Notification.builder()
                .title(message.title())
                .content(message.content())
                .deviceToken(message.deviceToken())
                .topic(message.topic())
                .detailId(message.detailId())
                .build();

            fcmUtil.sendMessages(notification, List.of(message.deviceToken()));
        } catch (Exception e) {
            log.error("Failed to send notification [topic={}, detailId={}]: {}",
                message.topic(), message.detailId(), e.getMessage(), e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record NotificationMessage(
        String title,
        String content,
        String deviceToken,
        Topic topic,
        Long detailId
    ) {
    }
}
