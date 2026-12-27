package portfolio.build;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.IOException;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.Executors;

/** Shows the finished site on this computer only, and opens it in the browser. */
public final class Serve {
    private static final int FIRST_PORT = 8080;
    private static final int LAST_PORT = 8099;
    private static final Map<String, String> TYPES = Map.ofEntries(
            Map.entry("html", "text/html; charset=utf-8"),
            Map.entry("js", "text/javascript; charset=utf-8"),
            Map.entry("css", "text/css; charset=utf-8"),
            Map.entry("txt", "text/plain; charset=utf-8"),
            Map.entry("webp", "image/webp"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("svg", "image/svg+xml"),
            Map.entry("mp4", "video/mp4"),
            Map.entry("webm", "video/webm"),
            Map.entry("woff", "font/woff"),
            Map.entry("woff2", "font/woff2"));

    private Serve() {
    }

    public static void main(String[] args) throws IOException {
        Path site = Path.of(args[0]).toRealPath();
        HttpServer server = listen();
        server.createContext("/", exchange -> answer(site, exchange));
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        URI address = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/");
        System.out.println("Your site is at " + address);
        System.out.println("Press Ctrl+C or close this window to stop it.");
        openBrowser(address);
    }

    private static HttpServer listen() throws IOException {
        for (int port = FIRST_PORT; port <= LAST_PORT; port++) {
            try {
                return HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 0);
            } catch (BindException e) {
                // Another program has this port; try the next one.
            }
        }
        throw new IOException("Ports " + FIRST_PORT + " to " + LAST_PORT + " are all in use.");
    }

    private static void answer(Path site, HttpExchange exchange) throws IOException {
        try (exchange) {
            String method = exchange.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            Path file = find(site, exchange.getRequestURI().getPath());
            if (file == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String name = file.getFileName().toString();
            String type = TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "application/octet-stream");
            exchange.getResponseHeaders().set("Content-Type", type);
            // A rebuilt site shows up on the next reload.
            exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            long size = Files.size(file);
            if (method.equals("HEAD") || size == 0) {
                exchange.getResponseHeaders().set("Content-Length", String.valueOf(size));
                exchange.sendResponseHeaders(200, -1);
                return;
            }
            exchange.sendResponseHeaders(200, size);
            Files.copy(file, exchange.getResponseBody());
        }
    }

    /** Finds the file for an address, or null. Nothing outside the site can be reached. */
    private static Path find(Path site, String address) {
        try {
            Path file = site.resolve(address.replaceFirst("^/+", "")).normalize();
            if (Files.isDirectory(file)) {
                file = file.resolve("index.html");
            }
            return Files.isRegularFile(file) && file.toRealPath().startsWith(site) ? file : null;
        } catch (InvalidPathException | IOException e) {
            return null;
        }
    }

    private static void openBrowser(URI address) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(address);
            }
        } catch (IOException | UnsupportedOperationException e) {
            System.out.println("Open that address in your browser.");
        }
    }
}
