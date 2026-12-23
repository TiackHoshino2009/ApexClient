package dev.ApexClient.event;

public interface Event {
   default boolean isCancelled() {
      return false;
   }
}
