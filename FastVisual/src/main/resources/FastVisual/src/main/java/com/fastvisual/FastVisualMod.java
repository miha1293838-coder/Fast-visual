package com.fastvisual;

import com.fastvisual.hub.HubScreen;
import com.fastvisual.hub.ModuleHub;
import com.fastvisual.modules.impl.hud.TargetHUD;
import com.fastvisual.modules.impl.combat.HitParticles;
import com.fastvisual.modules.impl.combat.TargetESP;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class FastVisualMod implements ClientModInitializer {
    private static KeyBinding hubKey;

    @Override
    public void onInitializeClient() {
        ModuleHub.init();

        hubKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fastvisual.hub",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "FastVisual"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (hubKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(new HubScreen());
            }
            ModuleHub.onTick();
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity target) {
                TargetHUD.currentTarget = target;
                TargetHUD.lastHitTime = System.currentTimeMillis();
                TargetESP.currentTarget = target;
                TargetESP.lastHitTime = System.currentTimeMillis();
                HitParticles.spawn(target.getPos().add(0, target.getHeight() / 2.0, 0));
            }
            return ActionResult.PASS;
        });
    }
}
