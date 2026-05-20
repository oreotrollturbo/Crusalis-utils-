package io.github.oreotrollturbo.crusalisutils.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.oreotrollturbo.crusalisutils.PlayerGlow;
import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.DynmapFetcher;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.NavigationLogic;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.PortData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TerritoryData;
import io.github.oreotrollturbo.crusalisutils.crusalismaps.data.dynmap.TownData;
import io.github.oreotrollturbo.crusalisutils.funnies.OreoAnnounce;
import io.github.oreotrollturbo.crusalisutils.hitbox.enums.ToggleFriendEnum;
import io.github.oreotrollturbo.crusalisutils.initialisation.binds.Binds;
import io.github.oreotrollturbo.crusalisutils.waypoints.waypointutils.WaypointUtils;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import xaero.common.minimap.waypoints.Waypoint;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;


public class ClientCommands {
    public static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("The_answer_to_life_the_universe_and_everything")
                    .executes(context -> {
                        context.getSource().sendFeedback(Text.literal("42"));
                        return 1;
                    })
            );

            dispatcher.register(literal("fetchDynmap")
                    .executes(context -> {
                        context.getSource().sendFeedback(Text.literal("Data fetched"));
                        DynmapFetcher.initialize();
                        return 1;
                    })
            );

            if (MinecraftClient.getInstance().getSession().getUsername().equals("oreotrollturbo")) {
                dispatcher.register(literal("CuAnnounce")
                        .then(argument("message", StringArgumentType.greedyString())
                                .executes(context -> {
                                    String message = StringArgumentType.getString(context, "message");
                                    MinecraftClient.getInstance().getNetworkHandler()
                                            .sendChatMessage(OreoAnnounce.ANNOUNCE_PREFIX + message);
                                    return 1;
                                })
                        )
                );

                dispatcher.register(literal("CuDm")
                        .then(argument("player", StringArgumentType.string())
                                .then(argument("message", StringArgumentType.greedyString())
                                        .executes(context -> {
                                            String player = StringArgumentType.getString(context, "player");
                                            String message = StringArgumentType.getString(context, "message");
                                            MinecraftClient.getInstance().getNetworkHandler()
                                                    .sendChatMessage("Dm " + player + ": " + message);
                                            return 1;
                                        })
                                )
                        )
                );
            }

            dispatcher.register(literal("ores")
                    .executes(context -> {
                        calculateOres();
                        return 1;
                    })
            );

            dispatcher.register(literal("pinLocationPing")
                    .then(argument("sender", StringArgumentType.string())
                            .suggests((context, builder) -> {
                                Binds.positionWaypoints.keySet().forEach(builder::suggest);
                                return builder.buildFuture();
                            })
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "sender");
                                Waypoint waypoint = Binds.positionWaypoints.get(input);
                                if (waypoint != null) {
                                    WaypointUtils.toBeRemoved.remove(waypoint);
                                    MinecraftClient.getInstance().player.sendMessage(Text.of("§b" + input + "'s waypoint successfully removed"), false);
                                } else {
                                    MinecraftClient.getInstance().player.sendMessage(Text.of("§cWaypoint not found for: " + input), false);
                                }
                                return 1;
                            })
                    )
            );

            dispatcher.register(literal("findPort")
                    .then(argument("port", StringArgumentType.string())
                            .suggests((context, builder) -> {
                                for (PortData port : DynmapFetcher.getPortData()) {
                                    builder.suggest(port.getName());
                                }
                                return builder.buildFuture();
                            })
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "port");
                                int[] portCoords = NavigationLogic.findPort(input);

                                if (portCoords == null) {
                                    MinecraftClient.getInstance().execute(() ->
                                            MinecraftClient.getInstance().player.sendMessage(Text.of("§cInvalid port"), false)
                                    );
                                    return 1;
                                }

                                MinecraftClient.getInstance().player.sendMessage(Text.of("§bWaypoint to: " + input + " created successfully"), false);
                                MinecraftClient.getInstance().execute(() ->
                                        WaypointUtils.createWaypoint(portCoords[0], 74, portCoords[1], input, "[P]", 0)
                                );
                                return 1;
                            })
                    )
            );

            dispatcher.register(literal("findTown")
                    .then(argument("town", StringArgumentType.string())
                            .suggests((context, builder) -> {
                                for (TownData town : DynmapFetcher.getTownData()) {
                                    builder.suggest(town.getName());
                                }
                                return builder.buildFuture();
                            })
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "town");
                                int[] townCoords = NavigationLogic.findTown(input);

                                if (townCoords == null) {
                                    MinecraftClient.getInstance().execute(() ->
                                            MinecraftClient.getInstance().player.sendMessage(Text.of("§cInvalid town"), false)
                                    );
                                    return 0;
                                }

                                MinecraftClient.getInstance().player.sendMessage(Text.of("§bWaypoint to: " + input + " created successfully"), false);
                                MinecraftClient.getInstance().execute(() ->
                                        WaypointUtils.createWaypoint(townCoords[0], 74, townCoords[1], input, "[T]", 0)
                                );
                                return 1;
                            })
                    )
            );

            dispatcher.register(literal("findNode")
                    .then(argument("id", StringArgumentType.string())
                            .suggests((context, builder) -> {
                                for (TerritoryData territories : DynmapFetcher.getTerritoryData().values()) {
                                    builder.suggest(territories.id);
                                }
                                return builder.buildFuture();
                            })
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "id");
                                int[] nodeCoords = NavigationLogic.findNode(input);

                                if (nodeCoords == null) {
                                    MinecraftClient.getInstance().execute(() ->
                                            MinecraftClient.getInstance().player.sendMessage(Text.of("§cInvalid node id"), false)
                                    );
                                    return 0;
                                }

                                MinecraftClient.getInstance().player.sendMessage(Text.of("§bWaypoint to node: " + input + " created successfully"), false);
                                MinecraftClient.getInstance().execute(() ->
                                        WaypointUtils.createWaypoint(nodeCoords[0], 74, nodeCoords[1], "Node " + input, "[N]", 0)
                                );
                                return 1;
                            })
                    )
            );

            dispatcher.register(literal("navigateTo")
                    .then(argument("place", StringArgumentType.string())
                            .executes(context -> 1)
                            .suggests((context, builder) -> {
                                for (TownData town : DynmapFetcher.getTownData()) {
                                    builder.suggest(town.getName());
                                }
                                for (PortData port : DynmapFetcher.getPortData()) {
                                    builder.suggest(port.getName());
                                }
                                for (TerritoryData territory : DynmapFetcher.getTerritoryData().values()) {
                                    builder.suggest(territory.id);
                                }
                                return builder.buildFuture();
                            })
                            .executes(context -> {
                                String input = StringArgumentType.getString(context, "place");

                                if (!NavigationLogic.beginNavigation(input)) {
                                    assert MinecraftClient.getInstance().player != null;
                                    MinecraftClient.getInstance().player.sendMessage(Text.of("§cPlace does not exist"), false);
                                }

                                return 1;
                            })

                    )
            );

            dispatcher.register(literal("setPlayerRelation")
                    .then(argument("action", StringArgumentType.string())
                            .suggests((context, builder) -> CommandSource.suggestMatching(Arrays.stream(ToggleFriendEnum.values()).map(ToggleFriendEnum::getStringName).toList(), builder))
                            .then(argument("player", StringArgumentType.string())
                                    .suggests((context, builder) -> CommandSource.suggestMatching(context.getSource().getPlayerNames(), builder))
                                    .executes(context -> {
                                                toggleFriend(ToggleFriendEnum.fromString(getString(context, "action"), true), getString(context, "player"));
                                                return 0;
                                            }
                                    )
                            )
                    )
            );

            dispatcher.register(literal("highlightMe")
                    .then(argument("time", StringArgumentType.string())
                            .executes(context -> {

                                String input = StringArgumentType.getString(context, "time");
                                int time = Integer.parseInt(input);

                                PlayerGlow.sendGlowMessage(time);

                                return 1;
                            })

                    )
            );
        });

        // Register external commands
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> SetLocationCommand.register(dispatcher));
    }

    private static void calculateOres() {
        int totalDiamondAmount = 0;
        int totalGoldAmount = 0;
        int totalIronAmount = 0;
        int totalCoalAmount = 0;
        int totalStoneAmount = 0;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        PlayerInventory inventory = client.player.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isOf(Items.DIAMOND_ORE)) {
                totalDiamondAmount += stack.getCount();
            } else if (stack.isOf(Items.GOLD_ORE)) {
                totalGoldAmount += stack.getCount();
            } else if (stack.isOf(Items.IRON_ORE)) {
                totalIronAmount += stack.getCount();
            } else if (stack.isOf(Items.COAL)) {
                totalCoalAmount += stack.getCount();
            } else if (stack.isOf(Items.STONE) || stack.isOf(Items.COBBLESTONE) ||
                    stack.isOf(Items.DEEPSLATE) || stack.isOf(Items.COBBLED_DEEPSLATE)) {
                totalStoneAmount += stack.getCount();
            }
        }

        // Initialize rate strings
        String diamondRate = "N/A";
        String goldRate = "N/A";
        String ironRate = "N/A";
        String coalRate = "N/A";

        // Calculate rates if possible
        if (totalStoneAmount > 0) {
            diamondRate = String.format("%.2f", (double) totalDiamondAmount / totalStoneAmount);
            goldRate = String.format("%.2f", (double) totalGoldAmount / totalStoneAmount);
            ironRate = String.format("%.2f", (double) totalIronAmount / totalStoneAmount);
            coalRate = String.format("%.2f", (double) totalCoalAmount / totalStoneAmount);
        }

        // Hotbar message with colored rates
        Text diamondText = Text.literal("§l" + "D: " + diamondRate + " ").formatted(Formatting.AQUA);
        Text goldText = Text.literal("§l" + "G: " + goldRate + " ").formatted(Formatting.YELLOW);
        Text ironText = Text.literal("§l" + "I: " + ironRate + " ").formatted(Formatting.GRAY);
        Text coalText = Text.literal("§l" + "C: " + coalRate).formatted(Formatting.DARK_GRAY);

        // Send hotbar summary
        client.player.sendMessage(diamondText.copy().append(goldText).copy().append(ironText).copy().append(coalText), true);

        // Detailed chat message
        Text chatMessage = Text.literal("\n=== Mining Statistics ===\n")
                .formatted(Formatting.GOLD)
                .append(Text.literal("Total Stone Mined: ").formatted(Formatting.WHITE))
                .append(Text.literal(String.valueOf(totalStoneAmount)).formatted(Formatting.GRAY))
                .append(Text.literal("\n\nOre Counts:\n").formatted(Formatting.WHITE))
                .append(Text.literal("Diamonds: ").formatted(Formatting.AQUA))
                .append(Text.literal(String.valueOf(totalDiamondAmount)).formatted(Formatting.WHITE))
                .append(Text.literal("\nGold: ").formatted(Formatting.YELLOW))
                .append(Text.literal(String.valueOf(totalGoldAmount)).formatted(Formatting.WHITE))
                .append(Text.literal("\nIron: ").formatted(Formatting.GRAY))
                .append(Text.literal(String.valueOf(totalIronAmount)).formatted(Formatting.WHITE))
                .append(Text.literal("\nCoal: ").formatted(Formatting.DARK_GRAY))
                .append(Text.literal(String.valueOf(totalCoalAmount)).formatted(Formatting.WHITE))
                .append(Text.literal("\n\nRates per Stone:\n").formatted(Formatting.WHITE))
                .append(Text.literal("Diamond Rate: ").formatted(Formatting.AQUA))
                .append(Text.literal(diamondRate).formatted(Formatting.WHITE))
                .append(Text.literal("\nGold Rate: ").formatted(Formatting.YELLOW))
                .append(Text.literal(goldRate).formatted(Formatting.WHITE))
                .append(Text.literal("\nIron Rate: ").formatted(Formatting.GRAY))
                .append(Text.literal(ironRate).formatted(Formatting.WHITE))
                .append(Text.literal("\nCoal Rate: ").formatted(Formatting.DARK_GRAY))
                .append(Text.literal(coalRate).formatted(Formatting.WHITE))
                .append(Text.literal("\n===================").formatted(Formatting.GOLD));

        // Send detailed chat message
        client.player.sendMessage(chatMessage, false);
    }

    private static void toggleFriend(ToggleFriendEnum action, String player) {
        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
        List<String> friendList = config.friend.list;
        List<String> enemyList = config.enemy.list;
        switch (action) {
            case FRIEND -> {
                enemyList.remove(player);
                if (friendList.contains(player)) {
                    break;
                }
                friendList.add(player);
            }
            case NEUTRAL -> {
                enemyList.remove(player);
                friendList.remove(player);
            }
            case ENEMY -> {
                friendList.remove(player);
                if (enemyList.contains(player)) {
                    break;
                }
                enemyList.add(player);
            }
        }
        AutoConfig.getConfigHolder(ModConfig.class).setConfig(config);
        AutoConfig.getConfigHolder(ModConfig.class).save();
    }
}