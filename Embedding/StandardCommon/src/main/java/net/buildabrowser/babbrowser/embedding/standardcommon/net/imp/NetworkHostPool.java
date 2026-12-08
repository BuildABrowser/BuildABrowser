package net.buildabrowser.babbrowser.embedding.standardcommon.net.imp;

import static net.buildabrowser.babbrowser.common.util.CompatUtil.removeLast;

import java.util.LinkedList;
import java.util.List;

import net.buildabrowser.babbrowser.network.NetworkCallbacks;
import net.buildabrowser.babbrowser.network.NetworkRequest;

public class NetworkHostPool {

  private final List<QueuedRequest> requests = new LinkedList<>();
  private final int maxRequests;

  private int currentRequests;

  public NetworkHostPool(int maxRequests) {
    this.maxRequests = maxRequests;
  }

  public static record QueuedRequest(
    NetworkRequest request,
    NetworkCallbacks callbacks
  ) {}

  public QueuedRequest unqueueRequest() {
    if (requests.isEmpty()) return null;
    return removeLast(requests);
  }

  public void queueRequest(QueuedRequest queuedRequest) {
    requests.add(queuedRequest);
  }

  public void releaseStream() {
    currentRequests--;
  }

  public boolean acquireStream() {
    if (currentRequests == maxRequests) {
      return false;
    }

    currentRequests++;
    return true;
  }

  public boolean hasNoData() {
    return
      currentRequests == maxRequests
      && requests.isEmpty();
  }

}
