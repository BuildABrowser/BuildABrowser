package net.buildabrowser.babbrowser.cssbase.property.text;

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.buildabrowser.babbrowser.cssbase.parser.CSSTokenStream;
import net.buildabrowser.babbrowser.cssbase.property.CSSValue;
import net.buildabrowser.babbrowser.cssbase.property.PropertyValueParserUtil.ManyResult;
import net.buildabrowser.babbrowser.cssbase.tokens.IdentToken;

public class TextDecorationLineParserTest {
  
  private static final TextDecorationLineParser textDecorationLineParser = new TextDecorationLineParser();

  @Test
  @DisplayName("Can parse none text-decoration-line value")
  public void canParseNoneTextDecorationLineValue() throws IOException {
    CSSValue value = textDecorationLineParser.parse(
      CSSTokenStream.createForTesting(IdentToken.create("none")));
    Assertions.assertEquals(CSSValue.NONE, value);
  }

  @Test
  @DisplayName("Can parse multiple multi values")
  public void canParseMultipleSingleValues() throws IOException {
    CSSValue value = textDecorationLineParser.parse(
      CSSTokenStream.createForTesting(
        IdentToken.create("underline"),
        IdentToken.create("overline")));
    Assertions.assertEquals(
      ManyResult.createSpaces(
        TextDecorationLineValue.UNDERLINE,
        TextDecorationLineValue.OVERLINE),
      value);
  }

  @Test
  @DisplayName("Can not parse multiple single values")
  public void canNotParseMultipleSingleValues() throws IOException {
    CSSValue value = textDecorationLineParser.parse(
      CSSTokenStream.createForTesting(
        IdentToken.create("spelling-error"),
        IdentToken.create("grammar-error")));
    // The first valid result is consumed from the stream
    // An incompletely parsed stream is not handled until later,
    // so this technically completes successfully
    Assertions.assertEquals(
      ManyResult.createSpaces(
        TextDecorationLineValue.SPELLING_ERROR),
      value);
  }

}
