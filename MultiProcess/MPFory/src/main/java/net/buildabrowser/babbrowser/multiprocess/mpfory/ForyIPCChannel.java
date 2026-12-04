package net.buildabrowser.babbrowser.multiprocess.mpfory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.apache.fory.Fory;

import net.buildabrowser.babbrowser.multiprocess.core.IPCChannel;
import net.buildabrowser.babbrowser.multiprocess.core.IPCMessage;

public class ForyIPCChannel implements IPCChannel {

  private final Fory foryInstance;
  private final Consumer<byte[]> onBytesAvailable;
  private final List<Consumer<IPCMessage>> messageListeners = new ArrayList<>();

  public ForyIPCChannel(
    Consumer<byte[]> onBytesAvailable,
    Consumer<Consumer<byte[]>> onBytesReceived
  ) {
    this.foryInstance = Fory.builder()
      .requireClassRegistration(true)
      .build();
    this.onBytesAvailable = onBytesAvailable;
    onBytesReceived.accept(this::handleReceivedMessage);
  }

  @Override
  public void registerMessage(Class<? extends IPCMessage> messageClass) {
    foryInstance.register(messageClass);
  }

  @Override
  public void sendMessage(IPCMessage message) {
    byte[] messageBytes = foryInstance.serialize(message);
    onBytesAvailable.accept(messageBytes);
  }

  @Override
  public void addMessageListener(Consumer<IPCMessage> messageListener) {
    messageListeners.add(messageListener);
  }

  @Override
  public void removeMessageListener(Consumer<IPCMessage> messageListener) {
    messageListeners.remove(messageListener);
  }

  private void handleReceivedMessage(byte[] messageBytes) {
    IPCMessage message = (IPCMessage) foryInstance.deserialize(messageBytes);
    for (Consumer<IPCMessage> listener: messageListeners) {
      listener.accept(message);
    }
  }

}
