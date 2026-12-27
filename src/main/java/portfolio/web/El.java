package portfolio.web;

import org.teavm.jso.JSMethod;
import org.teavm.jso.JSObject;
import org.teavm.jso.JSProperty;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.css.CSSStyleDeclaration;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.types.DOMTokenList;
import portfolio.css.Selector;
import portfolio.html.Node;

/** An element of the page. Covers what TeaVM's own HTMLElement leaves out. */
public interface El extends EventTarget {
    @JSProperty("style")
    CSSStyleDeclaration style();

    @JSProperty("classList")
    DOMTokenList classes();

    @JSMethod("getBoundingClientRect")
    Rect rect();

    default El find(Selector selector) {
        return querySelector(selector.toString());
    }

    default JSArrayReader<El> findAll(Selector selector) {
        return querySelectorAll(selector.toString());
    }

    El querySelector(String selector);

    JSArrayReader<El> querySelectorAll(String selector);

    void setAttribute(String name, String value);

    void removeAttribute(String name);

    String getAttribute(String name);

    @JSMethod("insertAdjacentHTML")
    void insertHtml(String place, String html);

    default void addInside(Node node) {
        insertHtml("beforeend", node.toString());
    }

    default void addAfter(Node node) {
        insertHtml("afterend", node.toString());
    }

    void remove();

    @JSProperty("offsetWidth")
    int offsetWidth();

    @JSProperty("offsetHeight")
    int offsetHeight();

    @JSProperty("offsetLeft")
    int offsetLeft();

    @JSProperty("offsetTop")
    int offsetTop();

    @JSProperty("scrollLeft")
    double scrollLeft();

    void setPointerCapture(int pointer);

    void releasePointerCapture(int pointer);

    boolean hasPointerCapture(int pointer);

    Motion animate(JSObject frames, JSObject options);

    JSArrayReader<Motion> getAnimations();

    /** Only for dialogs. */
    void showModal();

    void close();

    @JSProperty("open")
    boolean isOpen();
}
