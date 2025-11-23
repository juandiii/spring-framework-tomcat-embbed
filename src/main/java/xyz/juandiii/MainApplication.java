package xyz.juandiii;

import org.slf4j.bridge.SLF4JBridgeHandler;
import xyz.juandiii.boot.AppRun;

public class MainApplication {

    static {
        SLF4JBridgeHandler.removeHandlersForRootLogger();
        SLF4JBridgeHandler.install();
        System.setProperty("PID", String.valueOf(ProcessHandle.current().pid()));
    }

    public static void main(String[] args) throws Exception {
        AppRun.run(args);
    }
}
