import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;

interface TestTools {

    /// Makes EchoCall and ExceptionalCall available to the ServiceLoader, as tool JARs on the classpath are.
    static void register() throws MalformedURLException {
        var services = new URL[] { Path.of("test/tools/").toUri().toURL() };
        var thread = Thread.currentThread();
        thread.setContextClassLoader(new URLClassLoader(services, thread.getContextClassLoader()));
    }
}
