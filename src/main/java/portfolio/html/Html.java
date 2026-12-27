package portfolio.html;

import java.util.stream.Collectors;
import java.util.stream.Stream;
import portfolio.css.Rule;

/** The elements of a page. Each takes its attributes and what goes inside it, in any order. */
public final class Html {
    private Html() {
    }

    /** The finished page, ready to be written to a file. */
    public static String document(Node html) {
        return "<!doctype html>\n" + html + "\n";
    }

    /** Plain words. Characters that mean something in HTML are taken care of. */
    public static Node text(String words) {
        return new Node(Node.escape(words));
    }

    /** Nodes in a row, without an element around them. */
    public static Node group(Node... nodes) {
        StringBuilder html = new StringBuilder();
        for (Node node : nodes) {
            html.append(node);
        }
        return new Node(html.toString());
    }

    public static Node group(Stream<Node> nodes) {
        return group(nodes.toArray(Node[]::new));
    }

    /** Stands in for an optional part that is left out. */
    public static Node none() {
        return new Node("");
    }

    public static Node charset(String charset) {
        return Node.emptyElement("meta", new Attribute("charset", charset));
    }

    public static Node meta(String name, String content) {
        return Node.emptyElement("meta", new Attribute("name", name), new Attribute("content", content));
    }

    /** What other sites show when they link to the page. */
    public static Node openGraph(String property, String content) {
        return Node.emptyElement("meta", new Attribute("property", "og:" + property),
                new Attribute("content", content));
    }

    /** Fits the page to the width of the screen. */
    public static Node viewport() {
        return meta("viewport", "width=device-width, initial-scale=1");
    }

    /** Browsers read styles as they are, so these are not escaped. */
    public static Node styleSheet(Stream<Rule> rules) {
        return new Node(rules.map(Rule::toString).collect(Collectors.joining("\n", "<style>\n", "\n</style>")));
    }

    public static Node a(Part... parts) {
        return Node.element("a", parts);
    }

    public static Node article(Part... parts) {
        return Node.element("article", parts);
    }

    public static Node b(Part... parts) {
        return Node.element("b", parts);
    }

    public static Node body(Part... parts) {
        return Node.element("body", parts);
    }

    public static Node br(Attribute... attributes) {
        return Node.emptyElement("br", attributes);
    }

    public static Node button(Part... parts) {
        return Node.element("button", parts);
    }

    public static Node canvas(Part... parts) {
        return Node.element("canvas", parts);
    }

    public static Node dialog(Part... parts) {
        return Node.element("dialog", parts);
    }

    public static Node div(Part... parts) {
        return Node.element("div", parts);
    }

    public static Node footer(Part... parts) {
        return Node.element("footer", parts);
    }

    public static Node h1(Part... parts) {
        return Node.element("h1", parts);
    }

    public static Node h2(Part... parts) {
        return Node.element("h2", parts);
    }

    public static Node h3(Part... parts) {
        return Node.element("h3", parts);
    }

    public static Node head(Part... parts) {
        return Node.element("head", parts);
    }

    public static Node header(Part... parts) {
        return Node.element("header", parts);
    }

    public static Node html(Part... parts) {
        return Node.element("html", parts);
    }

    public static Node img(Part... attributes) {
        return Node.emptyElement("img", attributes);
    }

    public static Node li(Part... parts) {
        return Node.element("li", parts);
    }

    public static Node link(Attribute... attributes) {
        return Node.emptyElement("link", attributes);
    }

    public static Node main(Part... parts) {
        return Node.element("main", parts);
    }

    public static Node ol(Part... parts) {
        return Node.element("ol", parts);
    }

    public static Node p(Part... parts) {
        return Node.element("p", parts);
    }

    public static Node picture(Part... parts) {
        return Node.element("picture", parts);
    }

    public static Node script(Part... parts) {
        return Node.element("script", parts);
    }

    public static Node section(Part... parts) {
        return Node.element("section", parts);
    }

    public static Node source(Attribute... attributes) {
        return Node.emptyElement("source", attributes);
    }

    public static Node span(Part... parts) {
        return Node.element("span", parts);
    }

    public static Node title(Part... parts) {
        return Node.element("title", parts);
    }

    public static Node ul(Part... parts) {
        return Node.element("ul", parts);
    }

    public static Node video(Part... parts) {
        return Node.element("video", parts);
    }
}
