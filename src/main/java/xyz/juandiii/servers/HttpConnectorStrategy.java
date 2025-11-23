package xyz.juandiii.servers;

import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;

import java.util.Properties;

public final class HttpConnectorStrategy implements ConnectorStrategy {

    @Override
    public String name() {
        return "http";
    }

    @Override
    public boolean isEnabled(Properties p) {
        return Boolean.parseBoolean(p.getProperty("server.http.enabled", "true"));
    }

    @Override
    public Connector build(Tomcat tomcat, Properties p) {
        int port = Integer.parseInt(p.getProperty("server.http.port", "8080"));
        Connector c = new Connector(); // usa Http11NioProtocol por defecto
        c.setPort(port);
        c.setScheme("http");
        c.setSecure(false);

        if (p.containsKey("server.http.address")) {
            c.setProperty("address", p.getProperty("server.http.address"));
        }
        c.setProperty("compression", p.getProperty("server.compression.enabled", "on"));
        c.setProperty("compressionMinSize", p.getProperty("server.compression.minSize", "1024"));
        c.setProperty("compressableMimeType",
                p.getProperty("server.compression.mimeTypes",
                        "text/html,text/xml,text/plain,text/css,application/json,application/javascript"));

        // si hay HTTPS, fija redirectPort para auth/form constraints
        String httpsPort = p.getProperty("server.ssl.port");
        if (httpsPort != null) c.setRedirectPort(Integer.parseInt(httpsPort));

        return c;
    }
}
