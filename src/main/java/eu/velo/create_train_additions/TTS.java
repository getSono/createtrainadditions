package eu.velo.create_train_additions;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
@EventBusSubscriber
public class TTS {

        private static final String BACKEND_URL = "https://backend.notjulian.me/";

        private static boolean lastStatus = true;
        private static boolean firstCheck = true;

        private static long lastCheck = 0;
        private static final long CHECK_INTERVAL = 10000; // 10 Sekunden

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {

            Minecraft mc = Minecraft.getInstance();

            // Nur wenn in Welt
            if (mc.player == null || mc.level == null)
                return;

            long now = System.currentTimeMillis();

            if (now - lastCheck < CHECK_INTERVAL)
                return;

            lastCheck = now;

            boolean online = isBackendOnline();

            // Erste Prüfung nach Join
            if (firstCheck) {

                if (!online) {
                    sendWarning("⚠ Der TTS-Server ist aktuell offline!");
                }

                firstCheck = false;
                lastStatus = online;
                return;
            }

            // Statusänderung erkennen
            if (online != lastStatus) {

                if (online) {
                    sendInfo("✔ Der TTS-Server ist wieder online.");
                } else {
                    sendWarning("⚠ Der TTS-Server ist offline!");
                }

                lastStatus = online;
            }
        }

        private static void sendWarning(String text) {
            Minecraft mc = Minecraft.getInstance();

            if (mc.player != null) {
                mc.player.sendSystemMessage(
                        Component.literal(text)
                                .withStyle(ChatFormatting.RED)
                );
            }
        }

        private static void sendInfo(String text) {
            Minecraft mc = Minecraft.getInstance();

            if (mc.player != null) {
                mc.player.sendSystemMessage(
                        Component.literal(text)
                                .withStyle(ChatFormatting.GREEN)
                );
            }
        }

        private static boolean isBackendOnline() {

            try {

                URL url = new URL(BACKEND_URL);

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");

                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                if (connection.getResponseCode() != 200) {
                    return false;
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream())
                );

                StringBuilder response = new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                return response.toString()
                        .trim()
                        .equals("{\"status\":\"ok\"}");

            } catch (Exception e) {
                return false;
            }
        }

        // Beim Weltbeitritt zurücksetzen
        @SubscribeEvent
        public static void onReload(RegisterClientReloadListenersEvent event) {
            firstCheck = true;
        }
    }