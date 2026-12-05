package dev.plumajb.godeye;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public final class GodEyeClient implements ClientModInitializer {
    private boolean menuKeyWasDown;

    @Override
    public void onInitializeClient() {
        Config.load();
        System.out.println("[godeye] loaded, menu key: Right Shift");

        // Manual hits: switch to the mace before the attack packet; restored at the end of the same tick.
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (level.isClientSide() && player == mc.player && entity instanceof LivingEntity) {
                MaceSwitcher.Swap s = MaceSwitcher.begin(mc);
                if (s != null) MaceSwitcher.setPending(s);
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.START_CLIENT_TICK.register(SuperBow::tick);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            MaceSwitcher.flushPending();
            KillAura.tick(mc);
            Speed.tick(mc);
            Esp.tick(mc);
            pollMenuKey(mc);
        });
    }

    private void pollMenuKey(Minecraft mc) {
        long window = GLFW.glfwGetCurrentContext();
        boolean down = window != 0L && GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !menuKeyWasDown && mc.screen == null && mc.player != null) {
            mc.setScreen(new ConfigScreen(null));
        }
        menuKeyWasDown = down;
    }
}
