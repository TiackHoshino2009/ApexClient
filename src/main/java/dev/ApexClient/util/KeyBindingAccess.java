package dev.ApexClient.util;

public interface KeyBindingAccess {
   boolean isPhysicallyPressed();

   void syncPressedState();
}
