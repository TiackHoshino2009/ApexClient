package dev.ApexClient.music.radio;

import dev.ApexClient.module.impl.Radio;
import dev.ApexClient.music.mp3.PlaybackEvent;
import dev.ApexClient.music.mp3.PlaybackListener;

public class RadioPlaybackListener extends PlaybackListener {
   public final Radio radio;

   public RadioPlaybackListener(Radio radio) {
      this.radio = radio;
   }

   @Override
   public void playbackFinished(PlaybackEvent event) {
      if (!this.radio.stopped) {
         if (this.radio.isEnabled() && event.getFrame() == Integer.MAX_VALUE) {
            this.radio.start();
         }
      }
   }
}
