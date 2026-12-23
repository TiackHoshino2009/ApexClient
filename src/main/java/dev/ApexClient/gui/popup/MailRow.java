package dev.ApexClient.gui.popup;

import dev.ApexClient.mail.MailMessage;

public record MailRow(MailMessage mailMessage, String time, String preview) {
   public MailMessage getMailMessage() {
      return this.mailMessage;
   }
}
