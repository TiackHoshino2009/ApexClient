package dev.ApexClient;

public class KryptonException extends RuntimeException {
   public final long retryAfterNanos;

   public KryptonException(long retryAfterNanos) {
      this.retryAfterNanos = retryAfterNanos;
   }
}
