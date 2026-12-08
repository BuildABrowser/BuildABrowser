package net.buildabrowser.babbrowser.network;

public interface NetworkBackend {
  
  // TODO: Also require a connection
  void makeRequest(
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  );

  // TODO: Better abstraction for this
  void fetchFile(
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  );

}
