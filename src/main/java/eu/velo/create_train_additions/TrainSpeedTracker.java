package eu.velo.create_train_additions;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component; // Import for chat messages
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks train speed by monitoring position changes and announces station departures.
 */
@EventBusSubscriber(modid = Main.MODID, value = Dist.CLIENT)
public class TrainSpeedTracker {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<Entity, Double> trainSpeeds = new HashMap<>();
    private static final Map<Entity, double[]> lastPositions = new HashMap<>();

    // State variables for station announcements
    private static String lastStationName = null;
    private static boolean isAtStation = false;
    private static boolean hasAnnouncedDepartureForCurrentLeg = false;

    /**
     * Get the last recorded speed for a train entity
     */
    public static double getTrainSpeed(Entity entity) {
        return trainSpeeds.getOrDefault(entity, 0.0);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) {
            return;
        }

        Entity ridingEntity = minecraft.player.getVehicle();
        if (ridingEntity == null) {
            // If not riding anything, reset station state
            lastStationName = null;
            isAtStation = false;
            hasAnnouncedDepartureForCurrentLeg = false;
            return;
        }

        String entityClassName = ridingEntity.getClass().getSimpleName();
        if ("CarriageContraptionEntity".equals(entityClassName)) {
            try {
                // Get current position
                double currentX = ridingEntity.getX();
                double currentY = ridingEntity.getY();
                double currentZ = ridingEntity.getZ();

                double[] lastPos = lastPositions.get(ridingEntity);

                double speedKmh = 0;

                if (lastPos != null) {
                    // Calculate position delta
                    double dx = currentX - lastPos[0];
                    double dy = currentY - lastPos[1];
                    double dz = currentZ - lastPos[2];

                    // Calculate distance moved in blocks
                    double positionDelta = Math.sqrt(dx * dx + dy * dy + dz * dz);

                    // Convert to km/h
                    // The position delta is in blocks per tick
                    // 20 ticks per second, 1 block = 1 meter, 3.6 to convert m/s to km/h
                    // = positionDelta * 20 * 3.6 = positionDelta * 72 km/h
                    speedKmh = positionDelta * 72;

                    LOGGER.debug("Train Speed: {} km/h (position delta: {} blocks, dx: {}, dy: {}, dz: {})",
                        speedKmh, positionDelta, dx, dy, dz);
                }

                trainSpeeds.put(ridingEntity, speedKmh);

                // Update last position
                lastPositions.put(ridingEntity, new double[]{currentX, currentY, currentZ});

            } catch (Exception e) {
                LOGGER.error("Error tracking train speed: {}", e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
