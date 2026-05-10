package eu.velo.create_train_additions.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.net.URL;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

@EventBusSubscriber
public class TTSCommand {

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {

        event.getDispatcher().register(
                literal("trainadditions")
                        .then(
                                literal("tts")
                                        .then(
                                                argument("text", StringArgumentType.greedyString())
                                                        .executes(ctx -> {

                                                            String full = StringArgumentType.getString(ctx, "text");

                                                            // Format:
                                                            // "Hello world" "en"

                                                            String[] split = full.split("\" \"");

                                                            if (split.length < 2) {
                                                                Minecraft.getInstance().player.sendSystemMessage(
                                                                        Component.literal("Usage: /trainadditions tts \"TEXT\" \"LANG\"")
                                                                );
                                                                return 0;
                                                            }

                                                            String text = split[0].replace("\"", "");
                                                            String lang = split[1].replace("\"", "");

                                                            playTTS(text, lang);

                                                            return 1;
                                                        })
                                        )
                        )
        );
    }

    private static void playTTS(String text, String lang) {

        new Thread(() -> {

            try {

                String url =
                        "https://backend.notjulian.me/tts?text="
                                + text.replace(" ", "%20")
                                + "&lang="
                                + lang;

                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(
                        new BufferedInputStream(
                                new URL(url).openStream()
                        )
                );

                Clip clip = AudioSystem.getClip();

                clip.open(audioInputStream);

                clip.start();

            } catch (Exception e) {

                Minecraft mc = Minecraft.getInstance();

                if (mc.player != null) {
                    mc.player.sendSystemMessage(
                            Component.literal("Failed to play TTS: " + e.getMessage())
                    );
                }

                e.printStackTrace();
            }

        }).start();
    }
}