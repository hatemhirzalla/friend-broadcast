
package com.example;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("valuableDropBroadcast")
public interface ExampleConfig extends Config
{
    @ConfigItem(
            keyName = "greeting",
            name = "Welcome Greeting",
            description = "The message to show to the user when they login"
    )
    default String greeting()
    {
        return "Hello";
    }

    @ConfigItem(
            keyName = "minimumDropValue",
            name = "Minimum Drop Value",
            description = "The minimum total value in GP required to announce a drop"
    )
    default int minimumDropValue()
    {
        return 1_000_000;
    }
    @ConfigItem(
            keyName = "enableFriendNotifications",
            name = "Enable friend notifications",
            description = "Receive valuable drop notifications from friends"
    )
    default boolean enableFriendNotifications()
    {
        return true;
    }
}
