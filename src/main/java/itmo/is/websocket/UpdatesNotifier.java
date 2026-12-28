package itmo.is.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class UpdatesNotifier {

    private final UpdatesWebSocketHandler updatesWebSocketHandler;
    private final JsonMapper jsonMapper;

    public void refreshAll() {
        updatesWebSocketHandler.broadcast("{}");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEntityChanged(EntityChangedEvent event) {
        updatesWebSocketHandler.broadcast(jsonMapper.writeValueAsString(event));
    }
}
