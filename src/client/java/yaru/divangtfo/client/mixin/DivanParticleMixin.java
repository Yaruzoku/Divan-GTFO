
package yaru.divangtfo.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPacketListener.class)
public class DivanParticleMixin {

    private static final String[] DIVAN_ARMOR_IDS = {
            "DIVAN_BOOTS",
            "DIVAN_LEGGINGS",
            "DIVAN_CHESTPLATE",
            "DIVAN_HELMET"
    };

    private static final float PARTICLE_SCALE = 1.0f;
    private static final float EPSILON = 0.001f;

    @Inject(
            method = "tryAddParticle",
            at = @At("HEAD"),
            cancellable = true
    )
    private void divangtfo$filterParticles(
            ClientboundLevelParticlesPacket packet,
            double x, double y, double z,
            double xa, double ya, double za,
            CallbackInfoReturnable<Boolean> cir
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null || !isWearingFullDivan(minecraft)) {
            return;
        }

        if (!(packet.particle() instanceof DustParticleOptions dust)) {
            return;
        }

        if (!isClose(dust.getScale(), PARTICLE_SCALE)) {
            return;
        }

        Vector3f color = dust.getColor();

        boolean isWhite =
                isClose(color.x, 1.0f) &&
                        isClose(color.y, 1.0f) &&
                        isClose(color.z, 1.0f);

        boolean isOrange =
                isClose(color.x, 1.0f) &&
                        isClose(color.y, 0.6f) &&
                        isClose(color.z, 0.0f);

        if (isWhite || isOrange) {
            cir.setReturnValue(false);
        }
    }

    private static boolean isWearingFullDivan(Minecraft minecraft) {
        for (int i = 0; i < DIVAN_ARMOR_IDS.length; i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(36 + i);

            CustomData customData = stack.get(DataComponents.CUSTOM_DATA);

            String itemId = customData == null
                    ? ""
                    : customData.copyTag().getString("id").orElse("");

            if (!DIVAN_ARMOR_IDS[i].equals(itemId)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isClose(float actual, float expected) {
        return Math.abs(actual - expected) < EPSILON;
    }
}
