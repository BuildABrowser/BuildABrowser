package net.buildabrowser.babbrowser.textshaping.core;

import java.io.IOException;

public interface TextShaperLoader {
  
  OneLoadedFont getOrLoad(
    FontResource resource,
    FontOptions fontOptions
  ) throws IOException;

}
