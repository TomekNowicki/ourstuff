package pollub.labs.ourstuff.service;

import com.vaadin.flow.shared.Registration;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BroadcastService {

    public class UserPulpitUpdateEvent {}

    public UserPulpitUpdateEvent createEvent() {
        return new UserPulpitUpdateEvent();
    }

    private final Executor executor = Executors.newSingleThreadExecutor();

    private final List<Consumer<UserPulpitUpdateEvent>> listeners
                                            = new CopyOnWriteArrayList<>();

    public Registration register(Consumer<UserPulpitUpdateEvent> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    public void broadcast(UserPulpitUpdateEvent event) {
        for (Consumer<UserPulpitUpdateEvent> listener : listeners) {
            executor.execute(() -> listener.accept(event));
        }
    }
}