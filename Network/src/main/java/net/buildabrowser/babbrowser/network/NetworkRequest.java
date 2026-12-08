package net.buildabrowser.babbrowser.network;

import java.net.URI;

public record NetworkRequest(
  String method,
  URI url,
  HeaderList headerList
) {

}
