package net.buildabrowser.babbrowser.textshaping.core;

import java.io.IOException;

public interface FallbackFontLookup {
  
  OneLoadedFont lookupFallback(int codepoint) throws IOException;

}
