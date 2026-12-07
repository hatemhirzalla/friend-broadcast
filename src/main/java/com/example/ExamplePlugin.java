package com.example;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStack;
import net.runelite.client.plugins.loottracker.LootReceived;
import net.runelite.client.callback.ClientThread;

@Slf4j
@PluginDescriptor(
	name = "Valuable Drop Broadcast"
)
public class ExamplePlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ExampleConfig config;

    @Inject
    private ItemManager itemManager;

    @Inject
    private ClientThread clientThread;

    private DropRelayClient relayClient;

	@Override
	protected void startUp() throws Exception
    {
        try
        {
            relayClient = new DropRelayClient(
                    drop -> clientThread.invoke(() -> onDropReceived(drop))
            );
            relayClient.connect();

        }
        catch (Exception e)
        {
            log.error("Unable to initialize drop relay", e);
        }
    }

    @Override
    protected void shutDown()
    {
        if (relayClient != null)
        {
            relayClient.shutdown();
            relayClient = null;
        }
    }

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Example says " + config.greeting(), null);
		}
	}

    private String formatValue(long value)
    {
        if (value >= 1_000_000)
        {
            return String.format("%.1fM", value / 1_000_000.0)
                    .replaceAll("\\.0M$", "M");
        }

        if (value >= 1_000)
        {
            return String.format("%.1fK", value / 1_000.0)
                    .replaceAll("\\.0K$", "K");
        }

        return String.valueOf(value);
    }



    @Subscribe
    public void onLootReceived(LootReceived event)
    {
        for (ItemStack item : event.getItems())
        {
            long price = itemManager.getItemPrice(item.getId());
            long totalValue = price * item.getQuantity();

            if (totalValue < config.minimumDropValue())
            {
                continue;
            }

            String itemName = itemManager
                    .getItemComposition(item.getId())
                    .getName();

            String source = event.getName();

            String message = "Valuable drop from "
                    + source
                    + ": "
                    + itemName;

            if (item.getQuantity() > 1)
            {
                message += " x " + item.getQuantity();
            }

            message += " (" + formatValue(totalValue) + " GP)";

            // Keep the notification for your own client.
            client.addChatMessage(
                    ChatMessageType.GAMEMESSAGE,
                    "",
                    message,
                    null
            );

            // Broadcast the qualifying drop to connected plugin users.
            if (relayClient != null)
            {
                relayClient.sendDrop(
                        client.getLocalPlayer() != null
                                ? client.getLocalPlayer().getName()
                                : "",
                        source,
                        itemName,
                        item.getQuantity(),
                        (int) Math.min(totalValue, Integer.MAX_VALUE)
                );
            }
        }
    }


//    private void inspectFriends()
//    {
//        System.out.println(client.getFriendContainer().getCount());
//    }

    private boolean isFriend(String name)
    {
        return client.getFriendContainer().findByName(name) != null;
    }

    private void onDropReceived(DropMessage drop)
    {
        // Ignore our own broadcast; our local loot handler already displays it.
        if (client.getLocalPlayer() != null
                && drop.sender.equalsIgnoreCase(
                client.getLocalPlayer().getName()))
        {
            return;
        }
        if (!config.enableFriendNotifications())
        {
            return;
        }

        // Only show notifications from people on our RuneLite friend list.
        if (client.getFriendContainer().findByName(drop.sender) == null)
        {
            return;
        }

        String message = "[Friend Drop] "
                + drop.sender
                + " received "
                + drop.item;

        if (drop.quantity > 1)
        {
            message += " x " + drop.quantity;
        }

        message += " (" + formatValue(drop.value) + " GP)";

        client.addChatMessage(
                ChatMessageType.GAMEMESSAGE,
                "",
                message,
                null
        );
    }





    @Provides
	ExampleConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ExampleConfig.class);
	}
}
