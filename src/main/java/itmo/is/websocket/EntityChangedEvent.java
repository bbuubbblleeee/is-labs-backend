package itmo.is.websocket;

public record EntityChangedEvent(EntityType entity, ActionType action, long id) {}
