package net.buildabrowser.babbrowser.fetch;

import net.buildabrowser.babbrowser.cookies.CookieStore;
import net.buildabrowser.babbrowser.network.NetworkClient;
import net.buildabrowser.babbrowser.network.UAChooser;

public record FetchConfig(
  NetworkClient networkClient,
  FetchPolicy policy,
  CookieStore cookieStore,
  UAChooser uaChooser
) {
  
}
