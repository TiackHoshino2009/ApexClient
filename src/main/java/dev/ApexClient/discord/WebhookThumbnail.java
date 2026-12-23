package dev.ApexClient.discord;

public class WebhookThumbnail {
   private final String url;

   public WebhookThumbnail(WebhookEmbed embed, String url) {
      this.url = url;
   }

   public String getUrl() {
      return this.url;
   }
}
