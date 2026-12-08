package net.buildabrowser.babbrowser.cssbase.property.font;

import net.buildabrowser.babbrowser.cssbase.property.CSSSerializerUtil;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;

public enum FontStyleValue implements CSSValue {

  // TODO: Also include angles  
  NORMAL, ITALIC, LEFT, RIGHT, OBLIQUE;

  @Override
  public String serialize() {
    return CSSSerializerUtil.serializeEnum(this);
  }

}
