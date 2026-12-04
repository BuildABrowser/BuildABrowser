package net.buildabrowser.babbrowser.multiprocess.core;

import java.util.function.Consumer;

public interface IPCChannel {

  void registerMessage(Class<? extends IPCMessage> messageClass);
  
  void sendMessage(IPCMessage message);

  void addMessageListener(Consumer<IPCMessage> ipcMessage);

  void removeMessageListener(Consumer<IPCMessage> ipcMessage);

}
