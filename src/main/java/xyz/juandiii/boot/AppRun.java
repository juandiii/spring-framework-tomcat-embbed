package xyz.juandiii.boot;

import org.apache.catalina.startup.Tomcat;
import xyz.juandiii.RootConfig;
import xyz.juandiii.WebConfig;
import xyz.juandiii.config.CustomWebApplicationInitializer;
import xyz.juandiii.config.Props;
import xyz.juandiii.config.PropsLoader;
import xyz.juandiii.servers.ConnectorRegistrar;
import xyz.juandiii.servers.HttpConnectorStrategy;
import xyz.juandiii.servers.SpringTomcatRegistrator;
import xyz.juandiii.servers.TomcatWebServer;
import xyz.juandiii.utils.ansi.AnsiOutput;

import java.io.File;
import java.util.List;

public final class AppRun {

    private AppRun() {}

    private static TomcatWebServer init(Props props) throws Exception {
        // 1) Perfil y ANSI
        String profile = props.get("spring.profiles.active", "dev");
        System.setProperty("spring.profiles.active", profile);
        AnsiOutput.setEnabled("dev".equals(profile) ? AnsiOutput.Enabled.ALWAYS : AnsiOutput.Enabled.DETECT);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(createTempDir());

        ConnectorRegistrar.register(
                tomcat,
                props.asProperties(),
                List.of(new HttpConnectorStrategy()),
                false
        );

        String ctx = props.get("server.servlet.context-path", "/api");
        SpringTomcatRegistrator.wire(
                tomcat,
                ctx, new File("."),
                RootConfig.class,
                CustomWebApplicationInitializer.class,
                SpringTomcatRegistrator
                        .dispatcher("dispatcher", WebConfig.class, "/")
                        .loadOnStartup(1)
        );

        // 5) Server con graceful
        return new TomcatWebServer(tomcat, true, TomcatWebServer.ShutdownMode.GRACEFUL);
    }

    public static void run(String[] args) throws Exception {
        Props props = PropsLoader.load();
        TomcatWebServer server = init(props);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { server.shutDownGracefully(r -> {}); } catch (Exception ignored) {}
            try { server.destroy(); } catch (Exception ignored) {}
        }, "shutdownHook"));

        server.start();
    }

    private static String createTempDir() {
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "tomcat." + System.nanoTime());
        tempDir.mkdirs();
        tempDir.deleteOnExit();
        return tempDir.getAbsolutePath();
    }
}
