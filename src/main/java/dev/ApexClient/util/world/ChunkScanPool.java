package dev.ApexClient.util.world;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ChunkScanPool {
   private static final ExecutorService POOL = Executors.newFixedThreadPool(2, r -> {
      Thread t = new Thread(r, "ApexClient-ChunkScanner");
      t.setDaemon(true);
      t.setPriority(2);
      return t;
   });

   private ChunkScanPool() {
   }

   public static void submit(Runnable task) {
      POOL.execute(task);
   }
}
