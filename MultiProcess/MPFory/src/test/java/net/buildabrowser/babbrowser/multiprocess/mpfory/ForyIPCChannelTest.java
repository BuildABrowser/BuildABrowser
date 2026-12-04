package net.buildabrowser.babbrowser.multiprocess.mpfory;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.buildabrowser.babbrowser.multiprocess.core.IPCChannel;
import net.buildabrowser.babbrowser.multiprocess.mpfory.ForyIPCChannels.ForyIPCChannelPair;

public class ForyIPCChannelTest {
  
  @Test
  @DisplayName("Can serialize and deserialize message")
  public void canSerializeAndDeserializeMessage() {
    ForyIPCChannelPair channelPair = ForyIPCChannels.createPair();
    AtomicReference<String> recMsg = new AtomicReference<>();
    IPCChannel channelA = channelPair.channelA();
    channelA.registerMessage(TestIPCMessage.class);
    IPCChannel channelB = channelPair.channelB();
    channelB.registerMessage(TestIPCMessage.class);
    channelB.addMessageListener(m -> {
      if (m instanceof TestIPCMessage testIPCMessage) {
        recMsg.set(testIPCMessage.contents());
      }
    });
    channelA.sendMessage(new TestIPCMessage("My Test Message!"));
    Assertions.assertEquals("My Test Message!", recMsg.get());
  }

}
