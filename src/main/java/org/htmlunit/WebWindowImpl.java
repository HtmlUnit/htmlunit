/*
 * Copyright (c) 2002-2026 Gargoyle Software Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit;

import static org.htmlunit.BrowserVersionFeatures.JS_WINDOW_COMPUTED_STYLE_PSEUDO_ACCEPT_WITHOUT_COLON;
import static org.htmlunit.BrowserVersionFeatures.JS_WINDOW_OUTER_INNER_HEIGHT_DIFF_138;
import static org.htmlunit.BrowserVersionFeatures.JS_WINDOW_OUTER_INNER_HEIGHT_DIFF_147;
import static org.htmlunit.BrowserVersionFeatures.JS_WINDOW_OUTER_INNER_HEIGHT_DIFF_94;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.htmlunit.css.ComputedCssStyleDeclaration;
import org.htmlunit.css.CssStyleSheet;
import org.htmlunit.css.ElementCssStyleDeclaration;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.DomNode;
import org.htmlunit.html.DomShadowRoot;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlStyle;
import org.htmlunit.javascript.AbstractJavaScriptEngine;
import org.htmlunit.javascript.HtmlUnitScriptable;
import org.htmlunit.javascript.background.BackgroundJavaScriptFactory;
import org.htmlunit.javascript.background.JavaScriptJobManager;
import org.htmlunit.javascript.host.Window;
import org.w3c.dom.Document;

/**
 * <span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span><br>
 *
 * Base class for common WebWindow functionality. While public, this class is not
 * exposed in any other places of the API. Internally we can cast to this class
 * when we need access to functionality that is not present in {@link WebWindow}
 *
 * @author Brad Clarke
 * @author David K. Taylor
 * @author Ahmed Ashour
 * @author Ronald Brill
 * @author Sven Strickroth
 */
public abstract class WebWindowImpl implements WebWindow {

    private static final Log LOG = LogFactory.getLog(WebWindowImpl.class);

    /**
     * The maximum time to wait for a running job of the current page
     * before the page gets replaced.
     */
    private static final long MAX_WAIT_FOR_RUNNING_JOB_MILLIS = 10_000;

    private final WebClient webClient_;
    private final Screen screen_;
    private Page enclosedPage_;
    private transient HtmlUnitScriptable scriptObject_;
    private JavaScriptJobManager jobManager_;
    private final List<WebWindowImpl> childWindows_ = new ArrayList<>();
    private String name_ = "";
    private final History history_ = new History(this);
    // volatile: e.g. the window is closed by the main thread while the JavaScript thread checks this
    private volatile boolean closed_;

    private volatile int innerHeight_;
    private volatile int outerHeight_;
    private volatile int innerWidth_;
    private volatile int outerWidth_;

    /**
     * Creates a window and associates it with the client.
     *
     * @param webClient the web client that "owns" this window
     */
    public WebWindowImpl(final WebClient webClient) {
        WebAssert.notNull("webClient", webClient);
        webClient_ = webClient;
        jobManager_ = BackgroundJavaScriptFactory.theFactory().createJavaScriptJobManager(this);

        screen_ = new Screen(webClient);

        innerHeight_ = 605;
        innerWidth_ = 1256;
        if (webClient.getBrowserVersion().hasFeature(JS_WINDOW_OUTER_INNER_HEIGHT_DIFF_94)) {
            outerHeight_ = innerHeight_ + 94;
            outerWidth_ = innerWidth_ + 16;
        }
        else if (webClient.getBrowserVersion().hasFeature(JS_WINDOW_OUTER_INNER_HEIGHT_DIFF_138)) {
            outerHeight_ = innerHeight_ + 138;
            outerWidth_ = innerWidth_ + 24;
        }
        else if (webClient.getBrowserVersion().hasFeature(JS_WINDOW_OUTER_INNER_HEIGHT_DIFF_147)) {
            outerHeight_ = innerHeight_ + 147;
            outerWidth_ = innerWidth_ + 16;
        }
        else {
            outerHeight_ = innerHeight_ + 115;
            outerWidth_ = innerWidth_ + 14;
        }
    }

    /**
     * Registers the window with the client.
     */
    protected void performRegistration() {
        webClient_.registerWebWindow(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public WebClient getWebClient() {
        return webClient_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Screen getScreen() {
        return screen_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page getEnclosedPage() {
        return enclosedPage_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEnclosedPage(final Page page) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("setEnclosedPage: " + page);
        }
        if (page == enclosedPage_) {
            return;
        }
        waitForRunningJob();
        destroyChildren();

        if (isJavaScriptInitializationNeeded(page)) {
            webClient_.initialize(this, page);
        }
        if (webClient_.isJavaScriptEngineEnabled()) {
            final Window window = getScriptableObject();
            window.initialize(page);
        }

        // has to be done after page initialization to make sure
        // the enclosedPage has a scriptable object
        enclosedPage_ = page;
        history_.addPage(page);
    }

    /**
     * Browsers do not interrupt a running script when navigating to a new page;
     * the new page replaces the current one after the script has finished.
     * Therefore we wait (with a limit) for the job currently running for this window.
     * If the job is still running afterwards, it will be stopped
     * by the JavaScript engine as soon as the page is replaced.
     * There is no wait if this is called from a JavaScript thread, because the running
     * job might be the caller itself.
     * There is also no wait if the current thread holds the script lock of the page
     * (e.g. the navigation is done by {@link DomElement#click()}); the running job might wait
     * for this lock and therefore cannot finish.
     */
    private void waitForRunningJob() {
        final JavaScriptJobManager jobManager = getJobManager();
        if (enclosedPage_ == null || jobManager == null) {
            return;
        }

        final AbstractJavaScriptEngine<?> engine = webClient_.getJavaScriptEngine();
        if (engine == null || engine.isScriptRunning()) {
            return;
        }

        if (enclosedPage_ instanceof SgmlPage page && Thread.holdsLock(page.getScriptLock())) {
            return;
        }

        // no new jobs from the queue, only the running one;
        // jobs scheduled by the running job are removed by destroyChildren()
        jobManager.removeAllJobs();
        jobManager.waitForJobsStartingBefore(0, MAX_WAIT_FOR_RUNNING_JOB_MILLIS);
    }

    /**
     * Returns {@code true} if this window needs JavaScript initialization to occur when the enclosed page is set.
     * @param page the page that will become the enclosing page
     * @return {@code true} if this window needs JavaScript initialization to occur when the enclosed page is set
     */
    protected abstract boolean isJavaScriptInitializationNeeded(Page page);

    /**
     * {@inheritDoc}
     */
    @Override
    public <T extends HtmlUnitScriptable> void setScriptableObject(final T scriptObject) {
        scriptObject_ = scriptObject;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getScriptableObject() {
        return (T) scriptObject_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public JavaScriptJobManager getJobManager() {
        return jobManager_;
    }

    /**
     * <p><span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span></p>
     *
     * <p>Sets the JavaScript job manager for this window.</p>
     *
     * @param jobManager the JavaScript job manager to use
     */
    public void setJobManager(final JavaScriptJobManager jobManager) {
        jobManager_ = jobManager;
    }

    /**
     * <p><span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span></p>
     *
     * <p>Adds a child to this window, for shutdown purposes.</p>
     *
     * @param child the child window to associate with this window
     */
    public void addChildWindow(final WebWindowImpl child) {
        synchronized (childWindows_) {
            childWindows_.add(child);
        }
    }

    /**
     * Destroy our children.
     */
    protected void destroyChildren() {
        LOG.debug("destroyChildren");
        getJobManager().removeAllJobs();

        // try to deal with js thread adding a new window in between
        while (!childWindows_.isEmpty()) {
            final WebWindowImpl window = childWindows_.get(0);
            removeChildWindow(window);
        }
    }

    /**
     * <p><span style="color:red">INTERNAL API - SUBJECT TO CHANGE AT ANY TIME - USE AT YOUR OWN RISK.</span></p>
     *
     * Destroy the child window.
     * @param window the child to destroy
     */
    public void removeChildWindow(final WebWindowImpl window) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("closing child window: " + window);
        }
        window.setClosed();
        window.getJobManager().shutdown();
        final Page page = window.getEnclosedPage();
        if (page != null) {
            page.cleanUp();
        }
        window.destroyChildren();

        synchronized (childWindows_) {
            childWindows_.remove(window);
        }
        webClient_.deregisterWebWindow(window);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setName(final String name) {
        name_ = name;
    }

    /**
     * Returns this window's navigation history.
     * @return this window's navigation history
     */
    @Override
    public History getHistory() {
        return history_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isClosed() {
        return closed_;
    }

    /**
     * Sets this window as closed.
     */
    protected void setClosed() {
        closed_ = true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getInnerWidth() {
        return innerWidth_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setInnerWidth(final int innerWidth) {
        innerWidth_ = innerWidth;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getOuterWidth() {
        return outerWidth_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setOuterWidth(final int outerWidth) {
        outerWidth_ = outerWidth;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getInnerHeight() {
        return innerHeight_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setInnerHeight(final int innerHeight) {
        innerHeight_ = innerHeight;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getOuterHeight() {
        return outerHeight_;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setOuterHeight(final int outerHeight) {
        outerHeight_ = outerHeight;
    }

    private void writeObject(final ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();
        oos.writeObject(scriptObject_);
    }

    private void readObject(final ObjectInputStream ois) throws ClassNotFoundException, IOException {
        ois.defaultReadObject();
        scriptObject_ = (HtmlUnitScriptable) ois.readObject();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("PMD.GuardLogStatement") // guarded by the local variable trace
    public ComputedCssStyleDeclaration getComputedStyle(final DomElement element, final String pseudoElement) {
        String normalizedPseudo = pseudoElement;
        if (normalizedPseudo != null) {
            if (normalizedPseudo.startsWith("::")) {
                normalizedPseudo = normalizedPseudo.substring(1);
            }
            else if (getWebClient().getBrowserVersion().hasFeature(JS_WINDOW_COMPUTED_STYLE_PSEUDO_ACCEPT_WITHOUT_COLON)
                    && normalizedPseudo.length() > 0 && normalizedPseudo.charAt(0) != ':') {
                normalizedPseudo = ":" + normalizedPseudo;
            }
        }

        final SgmlPage sgmlPage = element.getPage();
        if (sgmlPage instanceof HtmlPage page) {
            final ComputedCssStyleDeclaration styleFromCache =
                    page.getStyleFromCache(element, normalizedPseudo);
            if (styleFromCache != null) {
                return styleFromCache;
            }
        }

        final ComputedCssStyleDeclaration computedsStyleDeclaration =
                new ComputedCssStyleDeclaration(new ElementCssStyleDeclaration(element));

        final Document ownerDocument = element.getOwnerDocument();
        if (ownerDocument instanceof HtmlPage htmlPage) {

            final WebClient webClient = getWebClient();

            if (webClient.getOptions().isCssEnabled()) {
                final boolean trace = LOG.isTraceEnabled();

                // the styles of the document do not apply to the elements of a shadow tree,
                // only the style elements of the shadow tree itself
                final List<CssStyleSheet> styleSheets;
                if (element.getRootNode(false) instanceof DomShadowRoot shadowRoot) {
                    styleSheets = new ArrayList<>();
                    for (final DomNode node : shadowRoot.getDescendants()) {
                        if (node instanceof HtmlStyle style) {
                            styleSheets.add(style.getSheet());
                        }
                    }
                }
                else {
                    styleSheets = htmlPage.getStyleSheets();
                }

                for (final CssStyleSheet cssStyleSheet : styleSheets) {
                    if (cssStyleSheet != null
                            && cssStyleSheet.isEnabled()
                            && cssStyleSheet.isActive()) {
                        if (trace) {
                            LOG.trace("modifyIfNecessary: " + cssStyleSheet
                                        + ", " + computedsStyleDeclaration + ", " + element);
                        }
                        cssStyleSheet.modifyIfNecessary(computedsStyleDeclaration,
                                        element, normalizedPseudo, htmlPage.getDocumentElement());
                    }
                }
            }

            ((HtmlPage) element.getPage()).putStyleIntoCache(element, normalizedPseudo, computedsStyleDeclaration);
        }

        return computedsStyleDeclaration;
    }
}
