import java.io.IOException;
import java.io.PrintWriter;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

/**
 * Builds the site. Run it from this folder with: java Build.java
 * This file keeps to Java 11, so that an older Java can still start it and say what is wrong.
 */
public final class Build {
    private static final String USAGE = String.join(System.lineSeparator(),
            "java Build.java         builds the site, serves it on this computer and opens the browser",
            "java Build.java site    runs the tests and builds the site into target/site",
            "java Build.java test    runs the tests",
            "java Build.java print   writes the design of the ID card to target/card-print.html");

    private static final Path LIB = Path.of("lib");
    private static final Path STATIC = Path.of("static");
    private static final Path TARGET = Path.of("target");
    private static final Path SITE = TARGET.resolve("site");
    private static final Path CLASSES = TARGET.resolve("classes");
    private static final Path TEST_CLASSES = TARGET.resolve("test-classes");

    /** Maven Central, then Google's copy of it, for when Central is busy. */
    private static final List<String> SERVERS = new ArrayList<>(List.of(
            "https://repo1.maven.org/maven2/",
            "https://maven-central.storage-download.googleapis.com/maven2/"));

    /** TeaVM compiles Java for the browser and gives Java access to the page. The rest is what TeaVM itself needs. */
    private static final List<Jar> TEAVM = List.of(
            new Jar("org.teavm", "teavm-tooling", "0.17.1",
                    "472a4d5be5b373f22c0a7ba1f3c84115572a58a6fb72dcbe324ab70ba4d252ed"),
            new Jar("org.teavm", "teavm-core", "0.17.1",
                    "c04937724134f108cd4e36f8f258c975840b6c0105756f6d174faeb55edc0338"),
            new Jar("org.teavm", "teavm-classlib", "0.17.1",
                    "5fb970c71f9badedfbc6e48e605e9d0ea0a921c8659bb520ae8d95e815141d7d"),
            new Jar("org.teavm", "teavm-jso", "0.17.1",
                    "58b337b93924106bf819c45890c7c231a0c740145afe77795f1e0f099f621d71"),
            new Jar("org.teavm", "teavm-jso-apis", "0.17.1",
                    "32d28e39957a41404f53a14c2447d980c7b5074a92414d0972014f448a46fcb2"),
            new Jar("org.teavm", "teavm-jso-impl", "0.17.1",
                    "ac27263840abed0828a6de4849f30e5a878231b9ab4e956ee621b56133e41f77"),
            new Jar("org.teavm", "teavm-platform", "0.17.1",
                    "8a4cf8f10b9bbdb0874d80a7144e43913a299388472c2ff9a411602acc9b5d1f"),
            new Jar("org.teavm", "teavm-interop", "0.17.1",
                    "5c8511d71ae6f6d2ca913130393b64a959303e521727b2d9c1a9b1e14519216f"),
            new Jar("org.teavm", "teavm-metaprogramming-api", "0.17.1",
                    "00f053ad35ff78312e48eebbf4e1c6cf5f7a1e759b2432ba0b60d6f111bb3bdd"),
            new Jar("org.teavm", "teavm-metaprogramming-impl", "0.17.1",
                    "6d2467f92848fb77891a4990e90bdab3e821a08cb5384065eb4a72f9cad22ec9"),
            new Jar("org.teavm", "teavm-extension-apis", "0.17.1",
                    "9e867f3760b1c8d86cdb18ec70e429c23fd933021c8c3bb0cc0b727eac3202c0"),
            new Jar("org.teavm", "teavm-extension-spi", "0.17.1",
                    "257c8fd341f9eb93052b9eec17c0bb9136bb3d2b1a70f3c4f60061bb203e5260"),
            new Jar("org.teavm", "teavm-extension-spi-util", "0.17.1",
                    "d94e8d4478c4186d18b657cb67654851d38b9f51d372dc7e7e54e0f3a24347c9"),
            new Jar("org.teavm", "teavm-relocated-libs-asm", "0.17.1",
                    "59deba713805038fb9ceb76f002e3ae0e9660ec9815875917f08e0a235b7b1a2"),
            new Jar("org.teavm", "teavm-relocated-libs-asm-analysis", "0.17.1",
                    "8ce092f26dc44cffbfd6a23067b0ae43e32f9ddb29efd6e4eed93095a454b04a"),
            new Jar("org.teavm", "teavm-relocated-libs-asm-commons", "0.17.1",
                    "b877abd3af4f9ae2650aa0cb3577fcbdd66a9a1a1181d545d5f1f20070ea5924"),
            new Jar("org.teavm", "teavm-relocated-libs-asm-tree", "0.17.1",
                    "e0bd21e6734b1f060c0553c66fe20292f49d146858aec1f1ecfe21f6417885f6"),
            new Jar("org.teavm", "teavm-relocated-libs-asm-util", "0.17.1",
                    "c69ce1813eaa66643361b70b3f07c13ca924185280c237c832774a2f85eaf431"),
            new Jar("org.teavm", "teavm-relocated-libs-hppc", "0.17.1",
                    "7b82fedf747e0bf5d7a50acece86a8a684901e469165a3c5621c653128df4cd6"),
            new Jar("org.teavm", "teavm-relocated-libs-rhino", "0.17.1",
                    "ea776a11f0233ba9e3fd12faf81cca2101b42443d0d22084e2627898fd7ee76e"),
            new Jar("com.jcraft", "jzlib", "1.1.3",
                    "89b1360f407381bf61fde411019d8cbd009ebb10cff715f3669017a031027560"),
            new Jar("joda-time", "joda-time", "2.12.2",
                    "8d4d807adc8e92a83913d9ccd61e634b4907c78d88f3016d06b3b3d2b4795a02"));

    /** Runs the tests. */
    private static final Jar JUNIT = new Jar("org.junit.platform", "junit-platform-console-standalone", "1.11.4",
            "b016ef6b1c3454d6d7c2c88ce081dabf289699686af6622d6e4e2e1b54b4a2fc");

    private Build() {
    }

    public static void main(String[] args) throws Exception {
        if (Runtime.version().feature() < 17) {
            fail("This is Java " + Runtime.version().feature() + ", but the site needs a JDK, version 17 or newer: https://adoptium.net");
        }
        if (ToolProvider.getSystemJavaCompiler() == null) {
            fail("This Java can only run programs. Building the site needs a JDK, version 17 or newer: https://adoptium.net");
        }
        if (!Files.isDirectory(Path.of("src", "main", "java")) || !Files.isDirectory(STATIC)) {
            fail("Open a terminal in the folder that holds Build.java, then run: java Build.java");
        }
        String command = args.length == 0 ? "" : String.join(" ", args);
        switch (command) {
            case "":
                compile();
                writeSite();
                run("portfolio.build.Serve", SITE);
                break;
            case "site":
                // So that a build that fails doesn't leave an older site behind.
                delete(SITE);
                compile();
                test();
                writeSite();
                break;
            case "test":
                compile();
                test();
                break;
            case "print":
                compile();
                run("portfolio.build.CardPrint", STATIC, TARGET);
                break;
            case "help":
                System.out.println(USAGE);
                break;
            default:
                fail("There is no command \"" + command + "\". You can use:" + System.lineSeparator() + USAGE);
        }
    }

    private static void compile() throws Exception {
        List<Jar> jars = new ArrayList<>(TEAVM);
        jars.add(JUNIT);
        download(jars);
        System.out.println("Compiling");
        javac(Path.of("src", "main", "java"), CLASSES, files(TEAVM));
    }

    private static void writeSite() throws Exception {
        delete(SITE);
        run("portfolio.build.BuildSite", STATIC, SITE);
        run("portfolio.build.Compile", SITE);
    }

    /** Runs one of the site's own programs. It stays in this process, so Ctrl+C stops everything. */
    private static void run(String mainClass, Path... arguments) throws Exception {
        List<Path> classPath = files(TEAVM);
        classPath.add(CLASSES);
        ClassLoader loader = loader(classPath);
        String[] args = Stream.of(arguments).map(Path::toString).toArray(String[]::new);
        loader.loadClass(mainClass).getMethod("main", String[].class).invoke(null, (Object) args);
    }

    private static void test() throws Exception {
        List<Path> classPath = files(TEAVM);
        classPath.add(CLASSES);
        classPath.add(LIB.resolve(JUNIT.file));
        javac(Path.of("src", "test", "java"), TEST_CLASSES, classPath);
        classPath.add(TEST_CLASSES);
        String[] args = {"execute", "--scan-class-path=" + TEST_CLASSES, "--fail-if-no-tests",
            "--disable-banner", "--disable-ansi-colors", "--details=summary"};
        PrintWriter out = new PrintWriter(System.out, true);
        Object result = loader(classPath).loadClass("org.junit.platform.console.ConsoleLauncher")
                .getMethod("run", PrintWriter.class, PrintWriter.class, String[].class)
                .invoke(null, out, out, args);
        if ((int) result.getClass().getMethod("getExitCode").invoke(result) != 0) {
            fail("The tests failed.");
        }
    }

    /** Compiles every Java file under a folder, from scratch. */
    private static void javac(Path sources, Path classes, List<Path> classPath) throws IOException {
        delete(classes);
        Files.createDirectories(classes);
        List<Path> files;
        try (Stream<Path> paths = Files.walk(sources)) {
            files = paths.filter(path -> path.toString().endsWith(".java")).sorted().collect(Collectors.toList());
        }
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        List<String> options = List.of("--release", "17", "-g", "-proc:none", "-Xlint:none");
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            manager.setLocationFromPaths(StandardLocation.CLASS_PATH, classPath);
            manager.setLocationFromPaths(StandardLocation.CLASS_OUTPUT, List.of(classes));
            if (!compiler.getTask(null, manager, Build::report, options, null, manager.getJavaFileObjectsFromPaths(files)).call()) {
                fail("The Java code has errors. They are listed above.");
            }
        }
    }

    /** Prints errors and warnings, but not javac's hints about its own options. */
    private static void report(Diagnostic<?> diagnostic) {
        if (diagnostic.getKind() != Diagnostic.Kind.NOTE) {
            System.err.println(diagnostic);
        }
    }

    private static ClassLoader loader(List<Path> classPath) throws IOException {
        URL[] urls = new URL[classPath.size()];
        for (int i = 0; i < urls.length; i++) {
            urls[i] = classPath.get(i).toUri().toURL();
        }
        ClassLoader loader = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader());
        Thread.currentThread().setContextClassLoader(loader);
        return loader;
    }

    private static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return;
        }
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(folder)) {
            paths = walk.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
        }
        for (Path path : paths) {
            Files.delete(path);
        }
    }

    /** Fetches the jars that are missing or damaged. */
    private static void download(List<Jar> jars) throws Exception {
        List<Jar> missing = new ArrayList<>();
        for (Jar jar : jars) {
            Path file = LIB.resolve(jar.file);
            if (!Files.exists(file)) {
                missing.add(jar);
            } else if (!sha256(Files.readAllBytes(file)).equals(jar.sha256)) {
                System.out.println(file + " is damaged and will be downloaded again");
                missing.add(jar);
            }
        }
        if (missing.isEmpty()) {
            return;
        }
        Files.createDirectories(LIB);
        // Java only looks at the proxy of the operating system when this is set.
        System.setProperty("java.net.useSystemProxies", "true");
        HttpClient client = HttpClient.newBuilder()
                .proxy(ProxySelector.getDefault())
                .connectTimeout(Duration.ofSeconds(20))
                .build();
        System.out.println("Downloading the tools that build the site (about 30 MB the first time)");
        for (int i = 0; i < missing.size(); i++) {
            System.out.println("  " + (i + 1) + "/" + missing.size() + " " + missing.get(i).file);
            download(client, missing.get(i));
        }
    }

    private static void download(HttpClient client, Jar jar) throws Exception {
        List<String> problems = new ArrayList<>();
        for (int attempt = 0; attempt < 2 * SERVERS.size(); attempt++) {
            String address = SERVERS.get(0) + jar.path;
            String problem;
            try {
                HttpResponse<byte[]> response = client
                        .sendAsync(HttpRequest.newBuilder(URI.create(address)).build(), HttpResponse.BodyHandlers.ofByteArray())
                        .get(10, TimeUnit.MINUTES);
                if (response.statusCode() != 200) {
                    problem = "answered " + response.statusCode();
                } else if (!sha256(response.body()).equals(jar.sha256)) {
                    problem = "sent a different file than expected";
                } else {
                    // Moved into place when complete, so a stopped download never leaves half a jar.
                    Path part = LIB.resolve(jar.file + ".part");
                    Files.write(part, response.body());
                    Files.move(part, LIB.resolve(jar.file), StandardCopyOption.ATOMIC_MOVE);
                    return;
                }
            } catch (ExecutionException e) {
                problem = e.getCause().toString();
            } catch (TimeoutException e) {
                problem = "took too long";
            }
            problems.add("  " + address + ": " + problem);
            // Try the other server, and keep to it for the next files.
            SERVERS.add(SERVERS.remove(0));
        }
        fail("Could not download " + jar.file + ". Check the internet connection and try again."
                + System.lineSeparator() + String.join(System.lineSeparator(), problems));
    }

    private static String sha256(byte[] bytes) throws GeneralSecurityException {
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    private static List<Path> files(List<Jar> jars) {
        return jars.stream().map(jar -> LIB.resolve(jar.file)).collect(Collectors.toCollection(ArrayList::new));
    }

    private static void fail(String message) {
        System.err.println(message);
        System.exit(1);
    }

    /** A library on Maven Central, and the SHA-256 its file must have. */
    private static final class Jar {
        final String path;
        final String file;
        final String sha256;

        Jar(String group, String name, String version, String sha256) {
            this.file = name + "-" + version + ".jar";
            this.path = group.replace('.', '/') + "/" + name + "/" + version + "/" + file;
            this.sha256 = sha256;
        }
    }
}
