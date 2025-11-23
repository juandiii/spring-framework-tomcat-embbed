package xyz.juandiii.servers;

import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;

import java.util.Properties;

public interface ConnectorStrategy {
    String name();
    boolean isEnabled(Properties p);
    Connector build(Tomcat tomcat, Properties p) throws Exception;
}
