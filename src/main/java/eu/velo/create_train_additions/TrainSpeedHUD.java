package eu.velo.create_train_additions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * Handles rendering the train speed HUD in km/h in the top left corner
 */
@EventBusSubscriber(modid = Main.MODID, value = Dist.CLIENT)
public class TrainSpeedHUD {

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        // Only render if there's a player
        if (minecraft.player == null) {
            return;
        }

        // Check if the player is riding an entity
        Entity ridingEntity = minecraft.player.getVehicle();
        if (ridingEntity == null) {
            return;
        }

        // Check if the entity is a CarriageContraptionEntity (Create Train)
        String entityClassName = ridingEntity.getClass().getSimpleName();
        if ("CarriageContraptionEntity".equals(entityClassName)) {
            // Get the speed from the tracker (in km/h)
            double speedKmh = TrainSpeedTracker.getTrainSpeed(ridingEntity);

            // Convert to the configured unit
// ...existing code...
// Convert to the configured unit
            SpeedUnit unit = Config.trainSpeedUnit;
            if (unit == null) {
                // Optional: Standardwert verwenden oder Anzeige überspringen
                return;
            }
            double convertedSpeed = unit.convertFromKmh(speedKmh);

// Format the speed text
            String speedText = String.format("Speed: %.1f %s", convertedSpeed, unit.getDisplayName());

// Render the text in the top left corner
            GuiGraphics guiGraphics = event.getGuiGraphics();
            guiGraphics.drawString(minecraft.font, speedText, 10, 10, 0xFFFFFF);
// ...existing code...

        }
    }
}

