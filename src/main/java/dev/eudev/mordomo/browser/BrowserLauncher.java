package dev.eudev.mordomo.browser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.net.URI;

@Component
public class BrowserLauncher {

    private final Environment environment;
    private final boolean enabled;

    public BrowserLauncher(Environment environment,
                           @Value("${mordomo.open-browser:true}") boolean enabled) {
        this.environment = environment;
        this.enabled = enabled;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openHomePage() {
        if (!enabled) {
            return;
        }

        String port = environment.getProperty("local.server.port", "8080");
        URI home = URI.create("http://localhost:" + port + "/");

        Thread opener = new Thread(() -> open(home), "browser-launcher");
        opener.setDaemon(true);
        opener.start();
    }

    private void open(URI uri) {
        try {
            if (!GraphicsEnvironment.isHeadless() && Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri);
                return;
            }

            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", uri.toString()).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", uri.toString()).start();
            } else {
                new ProcessBuilder("xdg-open", uri.toString()).start();
            }
        } catch (IOException | RuntimeException ignored) {
            // The server must keep running even when the host cannot open a browser.
        }
    }
}
