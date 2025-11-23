package xyz.juandiii.servers;

import org.apache.catalina.Context;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.context.ContextLoaderListener;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.File;
import java.util.*;

public final class SpringTomcatRegistrator {

    private SpringTomcatRegistrator() {}

    /** Registra root-context y uno o varios dispatchers en un Context de Tomcat. */
    public static Context wire(
            Tomcat tomcat,
            String contextPath,
            File docBase,
            Class<?> rootConfig,
            @Nullable Class<? extends ApplicationContextInitializer<? extends ConfigurableApplicationContext>> rootInitializer,
            Dispatcher... dispatchers
    ) {
        Objects.requireNonNull(tomcat, "tomcat");
        Objects.requireNonNull(contextPath, "contextPath");
        Objects.requireNonNull(docBase, "docBase");
        Objects.requireNonNull(rootConfig, "rootConfig");

        Context ctx = tomcat.addContext(contextPath, docBase.getAbsolutePath());

        // ---- Root context (Application root) ----
        ctx.addParameter("contextClass", AnnotationConfigWebApplicationContext.class.getName());
        ctx.addParameter("contextConfigLocation", rootConfig.getName());

        if (rootInitializer != null) {
            ctx.addParameter("contextInitializerClasses", rootInitializer.getName());
        }
        ctx.addApplicationListener(ContextLoaderListener.class.getName());

        // ---- DispatcherServlet(s) ----
        for (Dispatcher d : dispatchers) {
            registerDispatcher(ctx, d);
        }
        return ctx;
    }

    private static void registerDispatcher(Context ctx, Dispatcher d) {
        DispatcherServlet servlet = new DispatcherServlet();

        Wrapper w = Tomcat.addServlet(ctx, d.name, servlet);
        w.addInitParameter("contextClass", AnnotationConfigWebApplicationContext.class.getName());
        w.addInitParameter("contextConfigLocation", d.webConfig.getName());
        if (!d.dispatcherInitializers.isEmpty()) {
            w.addInitParameter("contextInitializerClasses", joinClassNames(d.dispatcherInitializers));
        }
        w.setLoadOnStartup(d.loadOnStartup);
        w.setAsyncSupported(d.asyncSupported);

        // Mapping (puedes añadir más de uno si quieres, iterando d.mappings)
        for (String mapping : d.mappings) {
            ctx.addServletMappingDecoded(mapping, d.name);
        }
    }

    private static String joinClassNames(List<Class<? extends ApplicationContextInitializer<? extends ConfigurableApplicationContext>>> classes) {
        StringJoiner sj = new StringJoiner(",");
        for (Class<?> c : classes) sj.add(c.getName());
        return sj.toString();
    }

    // ---------- Builder de Dispatcher ----------

    public static Dispatcher dispatcher(String name, Class<?> webConfig, String mapping) {
        return new Dispatcher(name, webConfig).addMapping(mapping);
    }

    public static final class Dispatcher {
        private final String name;
        private final Class<?> webConfig;
        private final List<String> mappings = new ArrayList<>();
        private final List<Class<? extends ApplicationContextInitializer<? extends ConfigurableApplicationContext>>> dispatcherInitializers = new ArrayList<>();
        private boolean asyncSupported = true;
        private int loadOnStartup = 1;

        private Dispatcher(String name, Class<?> webConfig) {
            this.name = Objects.requireNonNull(name);
            this.webConfig = Objects.requireNonNull(webConfig);
        }

        public Dispatcher addMapping(String mapping) {
            this.mappings.add(mapping);
            return this;
        }

        public Dispatcher async(boolean async) {
            this.asyncSupported = async;
            return this;
        }

        public Dispatcher loadOnStartup(int los) {
            this.loadOnStartup = los;
            return this;
        }

        @SafeVarargs
        public final Dispatcher initializers(Class<? extends ApplicationContextInitializer<? extends ConfigurableApplicationContext>>... inits) {
            Collections.addAll(this.dispatcherInitializers, inits);
            return this;
        }
    }
}
