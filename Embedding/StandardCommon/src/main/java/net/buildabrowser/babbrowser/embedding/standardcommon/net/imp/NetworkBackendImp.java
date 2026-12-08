package net.buildabrowser.babbrowser.embedding.standardcommon.net.imp;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.HttpResponse.ResponseInfo;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.buildabrowser.babbrowser.common.util.CommonUtil;
import net.buildabrowser.babbrowser.embedding.standardcommon.net.imp.NetworkHostPool.QueuedRequest;
import net.buildabrowser.babbrowser.network.ExtensionUtil;
import net.buildabrowser.babbrowser.network.HeaderList;
import net.buildabrowser.babbrowser.network.NetworkBackend;
import net.buildabrowser.babbrowser.network.NetworkCallbacks;
import net.buildabrowser.babbrowser.network.NetworkRequest;
import net.buildabrowser.babbrowser.network.NetworkResponse;
import net.buildabrowser.babbrowser.network.URLUtil;
import net.buildabrowser.babbrowser.network.encoding.ContentDecoder;
import net.buildabrowser.babbrowser.network.encoding.ContentEncodingRegistry;

public class NetworkBackendImp implements NetworkBackend {

  // TODO: Need to determine 
  private static final int MAX_CONNECTIONS = 10;

  private static final Logger LOGGER = LoggerFactory.getLogger(NetworkBackendImp.class);

  private final HttpClient httpClient;
  private final ContentEncodingRegistry encodingRegistry;
  private final Map<String, NetworkHostPool> requestQueue = new HashMap<>();

  public NetworkBackendImp(
    ContentEncodingRegistry encodingRegistry,
    ExecutorService executorService
  ) {
    this.encodingRegistry = encodingRegistry;
    this.httpClient = HttpClient.newBuilder()
      .executor(executorService)
      .build();
  }

  public void makeRequest(
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  ) {
    String host = request.url().getHost();
    boolean hasStream = false;
    synchronized (requestQueue) {
      NetworkHostPool pool = requestQueue
        .computeIfAbsent(host, _1 -> new NetworkHostPool(MAX_CONNECTIONS));
      hasStream = pool.acquireStream();
      if (!hasStream) {
        pool.queueRequest(new QueuedRequest(request, networkCallbacks));
      }
    }

    if (hasStream) {
      makeRequestNow(request, networkCallbacks);
    }
  }

  private void makeRequestNow(
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  ) {
    // TODO: Correct way to set origin
    URI url = request.url();
    String origin = url.getScheme() + "://" + url.getHost();
    if (!(
      (url.getScheme().equals("https") && url.getPort() == 443)
      || (url.getScheme().equals("http") && url.getPort() == 80)
      || url.getPort() == -1
    )) {
      origin = origin + ":" + url.getPort();
    }
    
    BodyPublisher bodyPublisher = createBodyPublisher(request);
    HttpRequest.Builder httpRequestBuilder = HttpRequest.newBuilder(url)
      .method(request.method(), bodyPublisher)
      .setHeader("Accept", "text/html, text/css, image/png, image/jpeg, */*")
      .setHeader("Accept-Encoding", String.join(", ", encodingRegistry.acceptedEncodings()))
      .setHeader("Sec-CH-UA", "\"BuildABrowser Test Program\";v=\"0\"")
      .setHeader("Origin", origin)
      // HTTP 2 seems broken on http
      .version(
        url.getScheme().equals("https") ?
          HttpClient.Version.HTTP_2 :
          HttpClient.Version.HTTP_1_1)
      .timeout(Duration.ofSeconds(5));

    request.headerList().forEach(httpRequestBuilder::setHeader);

    HttpRequest httpRequest = httpRequestBuilder.build();
    httpClient.sendAsync(httpRequest, responseInfo -> {
      // Wrapper allows for receiving responseInfo before the BodyHandler is done
      NetworkResponse response = NetworkResponse.create(
        request.url(),
        responseInfo.statusCode(),
        HeaderList.create());
      appendResponseHeaders(response, responseInfo);
      networkCallbacks.onInitialResponse(response);

      List<String> codings = response.headerList().extractHeaderListValues("Content-Encoding");
      ContentDecoder decoder = CommonUtil.rethrow(() -> encodingRegistry.createChainDecoder(codings,
        buffer -> networkCallbacks.onResponseBodyBytesReceived(buffer)));
      // TODO: Other parts of Fetch, maybe move this to the Fetch module
      
      return BodyHandlers.ofByteArrayConsumer(bytesOpt -> CommonUtil.rethrowV(() -> {
        if (bytesOpt.isPresent()) {
          decoder.push(ByteBuffer.wrap(bytesOpt.get()));
        } else {
          decoder.done();
          decoder.close();
          finishRequest(request);
          networkCallbacks.onRequestFinished();
        }
      })).apply(responseInfo);
    }).exceptionally(e -> {
      LOGGER.error("An issue occured while handling a network packet!", e);
      finishRequest(request);
      return null;
    });
    // TODO: Proper exception handling
  }

  @Override
  public void fetchFile(
    NetworkRequest request,
    NetworkCallbacks networkCallbacks
  ) {
    // TODO: Improve security
    
    File file = CommonUtil.tryOrNull(() -> new File(URLUtil.stripFragment(request.url())));
    if (file == null || !file.exists() || file.isDirectory()) {
      networkCallbacks.onInitialResponse(NetworkResponse.createNetworkError());
      networkCallbacks.onRequestFinished();
      return;
    }
    
    try {
      byte[] bytes = Files.readAllBytes(file.toPath());
      String mimeType = ExtensionUtil.guessMimeTypeFromFileName(file.getPath());
      if (mimeType == null) {
        mimeType = "application/octet-stream";
      }
      
      NetworkResponse networkResponse = NetworkResponse.create(
        request.url(), 200, HeaderList.create("Content-Type", mimeType));
      networkCallbacks.onInitialResponse(networkResponse);
      networkCallbacks.onResponseBodyBytesReceived(ByteBuffer.wrap(bytes));
      networkCallbacks.onRequestFinished();
    } catch (IOException e) {
      networkCallbacks.onInitialResponse(NetworkResponse.createNetworkError());
      networkCallbacks.onRequestFinished();
      return;
    }
  }

  private void appendResponseHeaders(NetworkResponse response, ResponseInfo responseInfo) {
    HeaderList headerList = response.headerList();
    for (Map.Entry<String, List<String>> headerEntry: responseInfo.headers().map().entrySet()) {
      for (String value: headerEntry.getValue()) {
        headerList.append(headerEntry.getKey(), value);
      }
    }
  }

  private BodyPublisher createBodyPublisher(NetworkRequest request) {
    return BodyPublishers.noBody();
    // TODO: Fix sending request body
    /*if (request.body() == null) {
      return BodyPublishers.noBody();
    }

    FetchBody body = (FetchBody) request.body();
    ReadableStreamDefaultReader reader = (ReadableStreamDefaultReader)
      body.stream().getReader(null);
    return new StreamReaderBodyPublisher(body, reader);*/
  }

  private void finishRequest(NetworkRequest request) {
    String host = request.url().getHost();
    synchronized (requestQueue) {
      NetworkHostPool pool = requestQueue.get(host);
      QueuedRequest queued = pool.unqueueRequest();
      if (queued == null) {
        pool.releaseStream();
        if (pool.hasNoData()) {
          requestQueue.remove(host);
        }
      }
      if (queued != null) {
        makeRequestNow(
          queued.request(),
          queued.callbacks());
      }
    }
  }
  
}
