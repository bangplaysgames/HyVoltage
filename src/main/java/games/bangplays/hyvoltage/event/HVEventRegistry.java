package games.bangplays.hyvoltage.event;

import games.bangplays.hyvoltage.util.HVLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central event dispatcher for HyVoltage events.
 *
 * <p>This registry manages event subscriptions and dispatches events to interested listeners.
 * Mods can subscribe to specific event types to be notified when power-related events occur.</p>
 *
 * <p>Events provide a way for mods to react to:</p>
 * <ul>
 *   <li>Network topology changes (formation, merging, splitting)</li>
 *   <li>Failure conditions (overvoltage, overcurrent, brownout)</li>
 *   <li>Component state changes</li>
 * </ul>
 */
public class HVEventRegistry {

    private final Map<Class<?>, List<EventListener<?>>> listeners;
    private boolean shutdown;

    /**
     * Create a new event registry.
     */
    public HVEventRegistry() {
        this.listeners = new ConcurrentHashMap<>();
        this.shutdown = false;
    }

    /**
     * Subscribe to events of a specific type.
     *
     * <p>When an event of this type is emitted, all subscribers will be notified.</p>
     *
     * <p>Usage example:</p>
     * <pre>{@code
     * HyVoltage.getEventRegistry().subscribe(NetworkFormedEvent.class, event -> {
     *     HVLogger.info("New network formed: " + event.getNetworkId());
     * });
     * }</pre>
     *
     * @param eventClass the class of events to subscribe to
     * @param listener the listener to notify when events occur
     * @param <T> the event type
     */
    public <T> void subscribe(Class<T> eventClass, EventListener<T> listener) {
        if (shutdown) {
            throw new IllegalStateException("EventRegistry is shutdown");
        }

        listeners.computeIfAbsent(eventClass, k -> new ArrayList<>()).add(listener);

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("New subscriber for " + eventClass.getSimpleName() + ": " + listener);
        }
    }

    /**
     * Subscribe to events using a raw consumer (for Java 8 compatibility).
     *
     * @param eventClass the class of events to subscribe to
     * @param consumer the consumer to notify when events occur
     * @param <T> the event type
     */
    public <T> void subscribe(Class<T> eventClass, java.util.function.Consumer<T> consumer) {
        subscribe(eventClass, (EventListener<T>) consumer::accept);
    }

    /**
     * Unsubscribe a specific listener from an event type.
     *
     * @param eventClass the event class
     * @param listener the listener to remove
     * @param <T> the event type
     * @return true if the listener was removed
     */
    public <T> boolean unsubscribe(Class<T> eventClass, EventListener<T> listener) {
        List<EventListener<?>> eventListeners = listeners.get(eventClass);
        if (eventListeners != null) {
            boolean removed = eventListeners.remove(listener);
            if (removed && HVLogger.isDebugMode()) {
                HVLogger.debug("Unsubscribed listener from " + eventClass.getSimpleName());
            }
            return removed;
        }
        return false;
    }

    /**
     * Emit an event to all subscribers.
     *
     * <p>All listeners subscribed to this event type will be notified.</p>
     *
     * @param event the event to emit
     */
    @SuppressWarnings("unchecked")
    public void emit(Object event) {
        if (shutdown) {
            HVLogger.warn("Attempted to emit event after shutdown: " + event.getClass().getSimpleName());
            return;
        }

        List<EventListener<?>> eventListeners = listeners.get(event.getClass());
        if (eventListeners == null || eventListeners.isEmpty()) {
            if (HVLogger.isDebugMode()) {
                HVLogger.debug("No listeners for event: " + event.getClass().getSimpleName());
            }
            return;
        }

        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Emitting " + event.getClass().getSimpleName() + " to " + eventListeners.size() + " listeners");
        }

        // Notify all listeners
        for (EventListener<?> listener : eventListeners) {
            try {
                ((EventListener<Object>) listener).onEvent(event);
            } catch (Exception e) {
                HVLogger.error("Error handling event: " + event.getClass().getSimpleName(), e);
            }
        }
    }

    /**
     * Get the number of subscribers for an event type.
     *
     * @param eventClass the event class
     * @return number of subscribers
     */
    public int getSubscriberCount(Class<?> eventClass) {
        List<EventListener<?>> eventListeners = listeners.get(eventClass);
        return eventListeners != null ? eventListeners.size() : 0;
    }

    /**
     * Get all event types that have subscribers.
     *
     * @return set of event types with subscribers
     */
    public Set<Class<?>> getSubscribedEventTypes() {
        return new HashSet<>(listeners.keySet());
    }

    /**
     * Clear all subscribers.
     *
     * <p>This is useful for testing or resetting state.</p>
     */
    public void clear() {
        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Clearing all event subscribers");
        }
        listeners.clear();
    }

    /**
     * Shutdown the event registry.
     *
     * <p>After shutdown, no new subscriptions can be added and events cannot be emitted.</p>
     */
    public void shutdown() {
        if (HVLogger.isDebugMode()) {
            HVLogger.debug("Shutting down event registry");
        }
        shutdown = true;
        listeners.clear();
    }

    /**
     * Check if the registry is shutdown.
     *
     * @return true if shutdown
     */
    public boolean isShutdown() {
        return shutdown;
    }

    /**
     * Interface for event listeners.
     *
     * @param <T> the event type
     */
    @FunctionalInterface
    public interface EventListener<T> {
        /**
         * Called when an event is emitted.
         *
         * @param event the event
         */
        void onEvent(T event);
    }
}
