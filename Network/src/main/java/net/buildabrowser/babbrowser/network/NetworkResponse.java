package net.buildabrowser.babbrowser.network;

import java.net.URI;

import net.buildabrowser.babbrowser.common.util.CommonUtil;

public record NetworkResponse(
  URI url,
  int status,
  HeaderList headerList
) {
  
  public static NetworkResponse create(URI url, int status, HeaderList headerList) {
    // TODO
    return new NetworkResponse(url, status, headerList);
  }

  public static NetworkResponse createNetworkError() {
    // TODO
    return new NetworkResponse(
      CommonUtil.rethrow(() -> URLUtil.createURL("about:blank")),
      -1,
      HeaderList.create());
  }

}
