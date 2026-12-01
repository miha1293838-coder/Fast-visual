package com.fastvisual.hub;

import com.fastvisual.modules.Category;
import com.fastvisual.modules.VisualModule;
import com.fastvisual.modules.impl.combat.*;
import com.fastvisual.modules.impl.hud.*;
import com.fastvisual.modules.impl.world.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleHub {
    private static final List<VisualModule> modules = new ArrayList<>();

    public static void init() {
        // 1-4: Combat Visuals
        modules.add(new TargetESP());
        modules.add(new HitParticles());
        modules.add(new SwingAnimation());
        modules.add(new ViewModel());

        // 5-8: World & Sky
        modules.add(new JumpCircles());
        modules.add(new Trails());
        modules.add(new FullBright());
        modules.add(new CustomFog());

        // 9-12: HUD
        modules.add(new TargetHUD());
        modules.add(new ArmorHUD());
        modules.add(new KeystrokesHUD());
        modules.add(new NoRender());
    }

    public static List<VisualModule> getModules() { return modules; }

    public static List<VisualModule> getByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }

    public static <T extends VisualModule> T getModule(Class<T> clazz) {
        for (VisualModule m : modules) {
            if (clazz.isInstance(m)) return clazz.cast(m);
        }
        return null;
    }

    public static void onTick() {
        for (VisualModule m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }
}
