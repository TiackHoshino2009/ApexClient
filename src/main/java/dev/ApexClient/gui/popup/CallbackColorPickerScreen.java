package dev.ApexClient.gui.popup;

import dev.ApexClient.KryptonClient;
import dev.ApexClient.render.color.Color;
import java.util.function.Consumer;
import net.minecraft.client.gui.screen.Screen;

public class CallbackColorPickerScreen extends ColorPickerScreen {
   private final Consumer<Color> consumer;
   private final Screen screen;

   public CallbackColorPickerScreen(String title, Color color, Consumer<Color> consumer, Screen screen) {
      super(title, color, 0.0, null);
      this.consumer = consumer;
      this.screen = screen;
   }

   @Override
   public void onColorChanged(Color color, double value) {
   }

   @Override
   public void onDone(Color color, double value) {
      this.consumer.accept(color);
      KryptonClient.minecraftClient.setScreen(this.screen);
   }

   @Override
   public void onCancel() {
      KryptonClient.minecraftClient.setScreen(this.screen);
   }
}
