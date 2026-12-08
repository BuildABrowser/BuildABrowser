package net.buildabrowser.babbrowser.multiprocess.core;

import java.io.Closeable;

public interface IPCService extends Closeable {
  
  void setup(IPCChannel channel);

  void onMessage(IPCMessage message);

}
