package pollub.labs.ourstuff.ui.components;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import com.vaadin.flow.component.notification.Notification;
import pollub.labs.ourstuff.config.UiConfiguration;

@Component
@RequiredArgsConstructor
public class NotificationFactory {

    private final UiConfiguration uiConfiguration;

    public Notification create(String message){
        return new Notification(
                    message,
                    uiConfiguration.notificationDuration(),
                    Notification.Position.MIDDLE
        );
    }
}
