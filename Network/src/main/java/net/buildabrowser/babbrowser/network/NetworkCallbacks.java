package net.buildabrowser.babbrowser.network;

import java.nio.ByteBuffer;

public interface NetworkCallbacks {
  
    void onInitialResponse(NetworkResponse response);

    void onResponseBodyBytesReceived(ByteBuffer bytes);

    void onRequestBodyBytesRequested();

    void onRequestFinished();
  
}
