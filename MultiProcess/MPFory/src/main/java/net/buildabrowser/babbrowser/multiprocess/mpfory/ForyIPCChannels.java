package net.buildabrowser.babbrowser.multiprocess.mpfory;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

public final class ForyIPCChannels {

  private ForyIPCChannels() {}

  public static ForyIPCChannelPair createPair() {
    AtomicReference<Consumer<byte[]>> aMessageConsumer = new AtomicReference<>();
    AtomicReference<Consumer<byte[]>> bMessageConsumer = new AtomicReference<>();
    ForyIPCChannel channelA = new ForyIPCChannel(
      b -> {
        Consumer<byte[]> messageConsumer = bMessageConsumer.get();
        if (messageConsumer != null) {
          messageConsumer.accept(b);
        }
      },
      mc -> aMessageConsumer.set(mc));
    ForyIPCChannel channelB = new ForyIPCChannel(
      b -> {
        Consumer<byte[]> messageConsumer = aMessageConsumer.get();
        if (messageConsumer != null) {
          messageConsumer.accept(b);
        }
      },
      mc -> bMessageConsumer.set(mc));

    return new ForyIPCChannelPair(channelA, channelB);
  }
  
  public static record ForyIPCChannelPair(
    ForyIPCChannel channelA,
    ForyIPCChannel channelB
  ) {

  }

}
