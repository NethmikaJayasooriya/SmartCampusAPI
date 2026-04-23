import java.net.URL;
import java.net.URLClassLoader;
import java.io.File;

public class TestClassLoad {
    public static void main(String[] args) throws Exception {
        File dir = new File("d:/IIT SECOND YEAR/Client-Server Architectures/SmartCampusAPI/target/SmartCampusAPI-1.0-SNAPSHOT/WEB-INF/lib");
        File[] files = dir.listFiles((d, name) -> name.endsWith(".jar"));
        URL[] urls = new URL[files.length];
        for (int i = 0; i < files.length; i++) {
            urls[i] = files[i].toURI().toURL();
        }
        URLClassLoader cl = new URLClassLoader(urls);
        try {
            Class<?> c = cl.loadClass("jakarta.activation.DataSource");
            System.out.println("Loaded: " + c.getName() + " from " + c.getProtectionDomain().getCodeSource().getLocation());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
