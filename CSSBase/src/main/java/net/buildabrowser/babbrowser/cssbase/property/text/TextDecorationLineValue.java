package net.buildabrowser.babbrowser.cssbase.property.text;

import net.buildabrowser.babbrowser.cssbase.property.CSSSerializerUtil;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;

public enum TextDecorationLineValue implements CSSValue {
  
  UNDERLINE, OVERLINE, LINE_THROUGH, BLINK, SPELLING_ERROR, GRAMMAR_ERROR;

  @Override
  public String serialize() {
    return CSSSerializerUtil.serializeEnum(this);
  }
  
}
