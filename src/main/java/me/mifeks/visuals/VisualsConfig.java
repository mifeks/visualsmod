package me.mifeks.visuals;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Настройки мода «MifeksPRO Visuals»: хранятся в config/mifeksvisuals.properties. */
public class VisualsConfig {
    public boolean fullbright = false;
    public boolean zoom = false;
    public boolean hideHud = false;
    public boolean autoSprint = false;
    public int zoomFov = 30;

    private boolean gammaBoosted = false;
    private boolean fovChanged = false;
    private double originalGamma = 0.5D;
    private int originalFov = 70;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mifeksvisuals.properties");
    }

    public void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "false"));
        zoom = Boolean.parseBoolean(p.getProperty("zoom", "false"));
        hideHud = Boolean.parseBoolean(p.getProperty("hideHud", "false"));
        autoSprint = Boolean.parseBoolean(p.getProperty("autoSprint", "false"));
        try {
            zoomFov = Math.max(15, Math.min(70, Integer.parseInt(p.getProperty("zoomFov", "30"))));
        } catch (NumberFormatException ignored) {
            zoomFov = 30;
        }
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("fullbright", Boolean.toString(fullbright));
        p.setProperty("zoom", Boolean.toString(zoom));
        p.setProperty("hideHud", Boolean.toString(hideHud));
        p.setProperty("autoSprint", Boolean.toString(autoSprint));
        p.setProperty("zoomFov", Integer.toString(zoomFov));
        Path f = file();
        try {
            Files.createDirectories(f.getParent());
            try (OutputStream out = Files.newOutputStream(f)) {
                p.store(out, "MifeksPRO Visuals");
            }
        } catch (IOException ignored) {
        }
    }

    /** Применяет настройки к игре каждый тик; запоминает исходные значения и возвращает их при выключении. */
    @SuppressWarnings("unchecked")
    public void apply(MinecraftClient client) {
        GameOptions o = client.options;

        SimpleOption<Double> gamma = (SimpleOption<Double>) (Object) o.getGamma();
        if (fullbright) {
            if (!gammaBoosted) {
                originalGamma = gamma.getValue();
                gammaBoosted = true;
            }
            if (gamma.getValue() < 1.0D) {
                gamma.setValue(1.0D);
            }
        } else if (gammaBoosted) {
            if (gamma.getValue() > originalGamma) {
                gamma.setValue(originalGamma);
            }
            gammaBoosted = false;
        }

        SimpleOption<Integer> fov = (SimpleOption<Integer>) (Object) o.getFov();
        if (zoom) {
            if (!fovChanged) {
                originalFov = fov.getValue();
                fovChanged = true;
            }
            if (fov.getValue() != zoomFov) {
                fov.setValue(zoomFov);
            }
        } else if (fovChanged) {
            if (fov.getValue() != originalFov) {
                fov.setValue(originalFov);
            }
            fovChanged = false;
        }

        if (o.hudHidden != hideHud) {
            o.hudHidden = hideHud;
        }
    }
}
