package net.buildabrowser.babbrowser.multiprocess.mpfory;

import net.buildabrowser.babbrowser.multiprocess.core.IPCMessage;

public record TestIPCMessage(
  String contents
) implements IPCMessage {
  
}
