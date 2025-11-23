package xyz.juandiii.servers;

import org.apache.catalina.*;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.Valve;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

public class TomcatWebServer implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(TomcatWebServer.class);
    private static final AtomicInteger CONTAINER_COUNTER = new AtomicInteger(-1);

    private final Object monitor = new Object();
    private final Map<Service, Connector[]> serviceConnectors = new HashMap<>();

    private final Tomcat tomcat;
    private final boolean autoStart;
    private final ShutdownMode shutdownMode;

    private volatile boolean started;

    public enum ShutdownMode { IMMEDIATE, GRACEFUL }

    public TomcatWebServer(Tomcat tomcat) {
        this(tomcat, true, ShutdownMode.IMMEDIATE);
    }
    public TomcatWebServer(Tomcat tomcat, boolean autoStart) {
        this(tomcat, autoStart, ShutdownMode.IMMEDIATE);
    }
    public TomcatWebServer(Tomcat tomcat, boolean autoStart, ShutdownMode shutdownMode) {
        Objects.requireNonNull(tomcat, "'tomcat' must not be null");
        this.tomcat = tomcat;
        this.autoStart = autoStart;
        this.shutdownMode = shutdownMode;
        initialize();
    }

    private void initialize() {
        log.info("Tomcat initialized with {}", getPortsDescription(false));
        synchronized (this.monitor) {
            try {
                addInstanceIdToEngineName();
                Context context = findContext();
                // Igual que Boot: al iniciar el Context, removemos conectores
                context.addLifecycleListener(event -> {
                    if (context.equals(event.getSource()) && "start".equals(event.getType())) {
                        removeServiceConnectors();
                    }
                });
                disableBindOnInit();
                this.tomcat.start();
                rethrowDeferredStartupExceptions();
                startNonDaemonAwaitThread();
            } catch (Exception ex) {
                stopSilently();
                destroySilently();
                throw new WebServerException("Unable to start embedded Tomcat", ex);
            }
        }
    }

    private Context findContext() {
        for (Container child : this.tomcat.getHost().findChildren()) {
            if (child instanceof Context c) return c;
        }
        throw new IllegalStateException("The host does not contain a Context");
    }

    private void addInstanceIdToEngineName() {
        int instanceId = CONTAINER_COUNTER.incrementAndGet();
        if (instanceId > 0) {
            Engine engine = this.tomcat.getEngine();
            engine.setName(engine.getName() + "-" + instanceId);
        }
    }

    private void removeServiceConnectors() {
        doWithConnectors((service, connectors) -> {
            this.serviceConnectors.put(service, connectors);
            for (Connector c : connectors) service.removeConnector(c);
        });
    }

    private void disableBindOnInit() {
        doWithConnectors((service, connectors) -> {
            for (Connector c : connectors) {
                Object bindOnInit = c.getProperty("bindOnInit");
                if (bindOnInit == null) c.setProperty("bindOnInit", "false");
            }
        });
    }

    private void doWithConnectors(BiConsumer<Service, Connector[]> consumer) {
        for (Service service : this.tomcat.getServer().findServices()) {
            Connector[] connectors = service.findConnectors().clone();
            consumer.accept(service, connectors);
        }
    }

    private void rethrowDeferredStartupExceptions() throws Exception {
        Container[] children = this.tomcat.getHost().findChildren();
        for (Container container : children) {
            if (!LifecycleState.STARTED.equals(container.getState())) {
                throw new IllegalStateException(container + " failed to start");
            }
        }
    }

    private void startNonDaemonAwaitThread() {
        Thread awaitThread = new Thread(() -> tomcat.getServer().await(), "container-" + CONTAINER_COUNTER.get());
        awaitThread.setContextClassLoader(getClass().getClassLoader());
        awaitThread.setDaemon(false);
        awaitThread.start();
    }

    /** Fase 2 (como Boot): reconectar conectores, deferred load, verificación. */
    public void start() {
        synchronized (this.monitor) {
            if (!this.started) {
                try {
                    addPreviouslyRemovedConnectors();
                    Connector connector = this.tomcat.getConnector();
                    if (connector != null && this.autoStart) {
                        performDeferredLoadOnStartup();
                    }
                    checkThatConnectorsHaveStarted();
                    this.started = true;
                    log.info(getStartedLogMessage());
                } catch (ConnectorStartFailedException ex) {
                    stopSilently();
                    throw ex;
                } catch (Exception ex) {
                    throw PortInUseException.wrapIfPortBinding(ex, () -> this.tomcat.getConnector() != null ? this.tomcat.getConnector().getPort() : -1);
                } finally {
                    // En Boot unen/desunen classloader en Naming; aquí omitimos JNDI por simplicidad.
                }
            }
        }
    }

    private String getStartedLogMessage() {
        String contextPath = getContextPath();
        return "Tomcat started on " + getPortsDescription(true) + (contextPath != null ? " with context path '" + contextPath + "'" : "");
    }

    private void checkThatConnectorsHaveStarted() {
        checkConnectorHasStarted(this.tomcat.getConnector());
        for (Connector c : this.tomcat.getService().findConnectors()) checkConnectorHasStarted(c);
    }

    private void checkConnectorHasStarted(Connector connector) {
        if (connector != null && LifecycleState.FAILED.equals(connector.getState())) {
            throw new ConnectorStartFailedException(connector.getPort());
        }
    }

    private void addPreviouslyRemovedConnectors() {
        for (Service service : this.tomcat.getServer().findServices()) {
            Connector[] connectors = this.serviceConnectors.get(service);
            if (connectors != null) {
                for (Connector c : connectors) {
                    service.addConnector(c);
                    if (!this.autoStart) stopProtocolHandler(c);
                }
                this.serviceConnectors.remove(service);
            }
        }
    }

    private void stopProtocolHandler(Connector connector) {
        try { connector.getProtocolHandler().stop(); }
        catch (Exception ex) { log.error("Cannot pause connector: ", ex); }
    }

    private void performDeferredLoadOnStartup() {
        // En Boot llaman a deferredLoadOnStartup() del contexto embebido.
        // Aquí no hace falta si ya tienes tu DispatcherServlet con loadOnStartup=1.
        // Mantener método para semántica compatible.
    }

    Map<Service, Connector[]> getServiceConnectors() { return this.serviceConnectors; }

    public void stop() {
        synchronized (this.monitor) {
            boolean wasStarted = this.started;
            try {
                this.started = false;
                removeServiceConnectors();
            } catch (Exception ex) {
                throw new WebServerException("Unable to stop embedded Tomcat", ex);
            } finally {
                if (wasStarted) CONTAINER_COUNTER.decrementAndGet();
            }
        }
    }

    public void destroy() {
        try {
            stopTomcat();
            this.tomcat.destroy();
        } catch (LifecycleException ignore) {
        } catch (Exception ex) {
            throw new WebServerException("Unable to destroy embedded Tomcat", ex);
        }
    }

    private void stopSilently() {
        try { stopTomcat(); } catch (LifecycleException ignore) {}
    }

    private void destroySilently() {
        try { this.tomcat.destroy(); } catch (LifecycleException ignore) {}
    }

    private void stopTomcat() throws LifecycleException {
        if (Thread.currentThread().getContextClassLoader().getClass().getName().contains("TomcatEmbeddedWebappClassLoader")) {
            Thread.currentThread().setContextClassLoader(getClass().getClassLoader());
        }
        this.tomcat.stop();
    }

    private String getPortsDescription(boolean localPort) {
        StringBuilder description = new StringBuilder();
        Connector[] connectors = this.tomcat.getService().findConnectors();
        description.append("port").append(connectors.length != 1 ? "s " : " ");
        for (int i = 0; i < connectors.length; ++i) {
            if (i != 0) description.append(", ");
            Connector connector = connectors[i];
            int port = localPort ? connector.getLocalPort() : connector.getPort();
            description.append(port).append(" (").append(connector.getScheme()).append(')');
        }
        return description.toString();
    }

    public int getPort() {
        Connector connector = this.tomcat.getConnector();
        return connector != null ? connector.getLocalPort() : -1;
    }

    private String getContextPath() {
        for (Container c : this.tomcat.getHost().findChildren()) {
            if (c instanceof StandardContext sc) {
                String p = sc.getPath();
                return (p == null || p.isEmpty()) ? "/" : p;
            }
        }
        return null;
    }

    public Tomcat getTomcat() { return this.tomcat; }

    /** Apagado inmediato o gracioso (si hay un Valve que contabilice requests). */
    public void shutDownGracefully(GracefulShutdownCallback callback) {
        if (this.shutdownMode == ShutdownMode.IMMEDIATE) {
            callback.shutdownComplete(GracefulShutdownResult.IMMEDIATE);
            return;
        }
        try {
            // Pausar conectores (no entran nuevas conexiones)
            for (Connector c : tomcat.getService().findConnectors()) {
                try { c.pause(); } catch (Exception ignore) {}
            }

            // Esperar a que no queden requests activas si hay un Valve con contador
            waitUntilNoActiveRequests(10_000L); // 10s por defecto; ajusta a gusto
            callback.shutdownComplete(GracefulShutdownResult.IDLE);
        } catch (Exception ex) {
            callback.shutdownComplete(GracefulShutdownResult.REQUESTS_ONGOING);
        } finally {
            stopSilently();
            destroySilently();
        }
    }

    private void waitUntilNoActiveRequests(long maxMillis) throws InterruptedException {
        long end = System.currentTimeMillis() + maxMillis;
        while (System.currentTimeMillis() < end) {
            Integer active = findActiveRequests();
            if (active == null || active == 0) return;
            Thread.sleep(150);
        }
    }

    private Integer findActiveRequests() {
        for (Container c : tomcat.getHost().findChildren()) {
            if (c instanceof StandardContext sc) {
                Pipeline p = sc.getPipeline();
                for (Valve v : p.getValves()) {
                    // Busca un Valve que exponga "int active()" (tu ActiveRequestsValve)
                    try {
                        if (v.getClass().getName().endsWith("ActiveRequestsValve")) {
                            return (Integer) v.getClass().getMethod("active").invoke(v);
                        }
                    } catch (Exception ignore) {}
                }
            }
        }
        return null;
    }

    // --------- Tipos mínimos para no depender de Spring Boot ---------

    public interface GracefulShutdownCallback {
        void shutdownComplete(GracefulShutdownResult result);
    }
    public enum GracefulShutdownResult { IMMEDIATE, IDLE, REQUESTS_ONGOING }

    public static class WebServerException extends RuntimeException {
        public WebServerException(String msg, Throwable cause) { super(msg, cause); }
        public WebServerException(String msg) { super(msg); }
    }
    public static class ConnectorStartFailedException extends WebServerException {
        public ConnectorStartFailedException(int port) { super("Connector failed to start on port " + port); }
    }
    public static class PortInUseException extends WebServerException {
        public PortInUseException(String msg, Throwable cause) { super(msg, cause); }
        static WebServerException wrapIfPortBinding(Exception ex, java.util.function.IntSupplier portSupplier) {
            return new WebServerException("Unable to start embedded Tomcat server on port " + portSupplier.getAsInt(), ex);
        }
    }

    @Override public void close() { shutDownGracefully(r -> {}); }
}
