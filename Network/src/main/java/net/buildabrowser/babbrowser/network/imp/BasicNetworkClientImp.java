package net.buildabrowser.babbrowser.network.imp;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.buildabrowser.babbrowser.network.NetworkBackend;
import net.buildabrowser.babbrowser.network.NetworkCallbacks;
import net.buildabrowser.babbrowser.network.NetworkClient;
import net.buildabrowser.babbrowser.network.NetworkRequest;
import net.buildabrowser.babbrowser.network.NetworkResponse;

public class BasicNetworkClientImp implements NetworkClient {

  private final NetworkBackend networkBackend;

  private final Map<UUID, RequestEntry> activeRequests = new HashMap<>();

  public BasicNetworkClientImp(NetworkBackend networkBackend) {
    this.networkBackend = networkBackend;
  }

  @Override
  public void prepareRequest(
    UUID uuid,
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  ) {
    activeRequests.put(uuid, new RequestEntry(request, networkCallbacks));
  }

  @Override
  public void submitNetworkRequest(UUID requestId) {
    RequestEntry requestEntry = activeRequests.get(requestId);
    if (requestEntry == null) {
      throw new IllegalStateException("Attempt to submit network request that is not active!");
    }

    networkBackend.makeRequest(
      requestEntry.request(),
      wrapNetworkCallbacks(requestId, requestEntry.networkCallbacks()));
  }

  @Override
  public void submitFetchRequest(UUID requestId) {
    RequestEntry requestEntry = activeRequests.get(requestId);
    if (requestEntry == null) {
      throw new IllegalStateException("Attempt to submit network request that is not active!");
    }

    networkBackend.fetchFile(
      requestEntry.request(),
      wrapNetworkCallbacks(requestId, requestEntry.networkCallbacks()));
  }

  @Override
  public void abortRequest(UUID requestId) {
    // TODO: Implement
  }

  private NetworkCallbacks wrapNetworkCallbacks(
    UUID requestId, NetworkCallbacks networkCallbacks
  ) {
    return new NetworkCallbacks() {

      @Override
      public void onInitialResponse(NetworkResponse response) {
        networkCallbacks.onInitialResponse(response);
      }

      @Override
      public void onResponseBodyBytesReceived(ByteBuffer bytes) {
        networkCallbacks.onResponseBodyBytesReceived(bytes);
      }

      @Override
      public void onRequestBodyBytesRequested() {
        networkCallbacks.onRequestBodyBytesRequested();
      }

      @Override
      public void onRequestFinished() {
        activeRequests.remove(requestId);
        networkCallbacks.onRequestFinished();
      }
      
    };
  }

  private static record RequestEntry(
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  ) {

  }
  
}
