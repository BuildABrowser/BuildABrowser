package net.buildabrowser.babbrowser.network;

import java.util.UUID;

import net.buildabrowser.babbrowser.network.imp.BasicNetworkClientImp;

public interface NetworkClient {
  
  void prepareRequest(
    UUID requestId,
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  );

  void submitNetworkRequest(UUID requestId);

  void submitFetchRequest(UUID requestId);

  void abortRequest(UUID requestId);

  static NetworkClient createBasic(NetworkBackend networkBackend) {
    return new BasicNetworkClientImp(networkBackend);
  }
  
}
