package xyz.juandiii.servers;

import org.apache.catalina.Service;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;

import java.util.List;
import java.util.Properties;

public final class ConnectorRegistrar {

    public static void register(Tomcat tomcat, Properties p, List<ConnectorStrategy> strategies, boolean dual) {
        Service service = tomcat.getService();

        // 1) Elimina conectores existentes (incluye el de getConnector() si ya lo llamaron)
        for (Connector existing : service.findConnectors()) {
            service.removeConnector(existing);
        }

        // 2) Agrega los conectores según estrategias
        Connector primary = null;
        for (ConnectorStrategy s : strategies) {
            if (!s.isEnabled(p)) continue;

            try {
                Connector c = s.build(tomcat, p);
                if (!dual) {
                    service.addConnector(c);
                    primary = c;           // solo este
                    break;                 // no agregues más
                } else {
                    service.addConnector(c);
                    if (primary == null) primary = c; // el primero es el "principal"
                }
            } catch (Exception e) {
                throw new IllegalStateException("Error creando conector " + s.name(), e);
            }

        }

        if (primary == null) {
            throw new IllegalStateException("No hay conectores habilitados (revisa propiedades).");
        }

        // 3) Define el conector principal (equivalente a Boot)
        tomcat.setConnector(primary);
    }
}