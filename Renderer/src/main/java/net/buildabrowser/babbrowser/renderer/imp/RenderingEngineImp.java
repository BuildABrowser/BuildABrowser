package net.buildabrowser.babbrowser.renderer.imp;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;
import java.util.function.Supplier;

import net.buildabrowser.babbrowser.a11y.core.A11YProvider;
import net.buildabrowser.babbrowser.common.datastruct.SlotFamilyFamily;
import net.buildabrowser.babbrowser.common.util.CommonUtil;
import net.buildabrowser.babbrowser.cssbase.cssom.StyleSheetList;
import net.buildabrowser.babbrowser.cssbase.parser.CSSTokenStreamSource;
import net.buildabrowser.babbrowser.fetch.FetchEngine;
import net.buildabrowser.babbrowser.html.events.WindowEventLoop;
import net.buildabrowser.babbrowser.html.navigation.DocumentRenderer.DocumentRendererEventListener;
import net.buildabrowser.babbrowser.html.navigation.Navigable;
import net.buildabrowser.babbrowser.html.navigation.util.TraversableUtil;
import net.buildabrowser.babbrowser.html.scripting.Window;
import net.buildabrowser.babbrowser.html.ua.UAUIFeatures;
import net.buildabrowser.babbrowser.painter.core.Painter;
import net.buildabrowser.babbrowser.renderer.RenderingEngine;
import net.buildabrowser.babbrowser.renderer.clipboard.ClipboardProvider;
import net.buildabrowser.babbrowser.renderer.content.input.VirtualKeyboard;
import net.buildabrowser.babbrowser.renderer.loader.DocumentLoaderRegistry;
import net.buildabrowser.babbrowser.renderer.uistate.Frame;
import net.buildabrowser.babbrowser.renderer.uistate.FrameAPIs;
import net.buildabrowser.babbrowser.textshaping.core.TextShaperLoader;

public class RenderingEngineImp implements RenderingEngine {

  private final SlotFamilyFamily slotFamilyFamily = SlotFamilyFamily.create();
  
  private final FetchEngine fetchEngine;
  private final Supplier<ExecutorService> threadGroupSupplier;
  private final Painter painter;
  private final TextShaperLoader textShaperLoader;
  private final A11YProvider a11yProvider;
  private final DocumentLoaderRegistry documentLoaderRegistry;
  private final ResourceResolver resourceResolver;
  private final ClipboardProvider<?> clipboardProvider;
  private final Function<Frame, VirtualKeyboard> virtualKeyboardFactory;
  private final UAUIFeatures uaUIFeatures;

  public RenderingEngineImp(
    FetchEngine fetchEngine,
    Supplier<ExecutorService> threadGroupSupplier,
    Painter painter,
    TextShaperLoader textShaperLoader,
    A11YProvider a11yProvider,
    DocumentLoaderRegistry documentLoaderRegistry,
    ResourceResolver resourceResolver,
    ClipboardProvider<?> clipboardProvider,
    Function<Frame, VirtualKeyboard> virtualKeyboardFactory,
    UAUIFeatures uaUIFeatures
  ) {
    this.fetchEngine = fetchEngine;
    this.threadGroupSupplier = threadGroupSupplier;
    this.painter = painter;
    this.textShaperLoader = textShaperLoader;
    this.a11yProvider = a11yProvider;
    this.documentLoaderRegistry = documentLoaderRegistry;
    this.resourceResolver = resourceResolver;
    this.clipboardProvider = clipboardProvider;
    this.virtualKeyboardFactory = virtualKeyboardFactory;
    this.uaUIFeatures = uaUIFeatures;
    RenderingEngineInit.init(resourceResolver);
  }

  @Override
  public Frame createFrame() throws IOException {
    return Frame.create(this);
  }

  @Override
  public NavigableRendererPair createNavigable(
    Frame frame,
    DocumentRendererEventListener eventListener
  ) throws IOException {
    Navigable navigable = TraversableUtil.createNewTopLevelTraversable(
      new UANavigableOptionsImp(
        fetchEngine, threadGroupSupplier, documentLoaderRegistry,
        this, frame, eventListener, uaUIFeatures, slotFamilyFamily));

    // TODO: Where does this code actually go?
    Window window = navigable.activeDocument().browsingContext().activeWindow();
    WindowEventLoop eventLoop = window.agent().eventLoop();
    eventLoop.runInParallel(() -> eventLoop.start());
    eventLoop.addNavigable(navigable);
    // TODO: Shutdown

    return new NavigableRendererPair(navigable, new DelegatingGraphicalDocumentRenderer(navigable));
  }

  @Override
  public Painter painter() {
    return this.painter;
  }

  @Override
  public TextShaperLoader textShaperLoader() {
    return this.textShaperLoader;
  }

  @Override
  public A11YProvider a11yProvider() {
    return this.a11yProvider;
  }
  
  @Override
  public ClipboardProvider<?> clipboardProvider() {
    return this.clipboardProvider;
  }

  @Override
  public FrameAPIs newFrameAPIs(Frame frame) {
    return new FrameAPIs(
      virtualKeyboardFactory.apply(frame));
  }

  @Override
  public StyleSheetList uaStyleSheets() {
    try (
      Reader reader = new InputStreamReader(
        resourceResolver.resolve("ua/ua.css"))
    ) {
      CSSTokenStreamSource source = new CSSTokenStreamSource(
        CommonUtil.rethrow(() -> new URI("about:blank")));
      return StyleSheetList.createFromReader(source, reader);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
  
}
