
package com.example;

import lombok.extern.slf4j.Slf4j;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.util.function.Consumer;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import java.net.URI;

@Slf4j
public class DropRelayClient extends WebSocketClient
{
    private final Gson gson = new Gson();
    private final Consumer<DropMessage> onDropReceived;
    private final ScheduledExecutorService reconnectScheduler =
            Executors.newSingleThreadScheduledExecutor();

    private volatile boolean shuttingDown = false;

    public DropRelayClient(Consumer<DropMessage> onDropReceived) throws Exception
    {
        super(new URI("ws://127.0.0.1:8080"));
        this.onDropReceived = onDropReceived;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        log.info("Connected to the drop relay.");
    }
    @Override
    public void onMessage(String message)
    {
        //log.info("Raw relay message: {}", message);
        try
        {
            DropMessage drop = gson.fromJson(message, DropMessage.class);

            if (drop == null || !"valuable_drop".equals(drop.type))
            {
                return;
            }

            if (drop.sender == null || drop.source == null || drop.item == null)
            {
                log.warn("Ignoring incomplete drop message.");
                return;
            }

            log.info("Received drop: {} from {}", drop.item, drop.sender);
            onDropReceived.accept(drop);
        }
        catch (JsonSyntaxException e)
        {
            log.warn("Ignoring invalid drop JSON.", e);
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote)
    {
        log.info("Disconnected from the drop relay: {}", reason);
        scheduleReconnect();
    }

    @Override
    public void onError(Exception error)
    {
        log.error("Drop relay error", error);

        if (!shuttingDown && !isOpen())
        {
            scheduleReconnect();
        }
    }

    private void scheduleReconnect()
    {
        if (shuttingDown)
        {
            return;
        }

        reconnectScheduler.schedule(() ->
        {
            if (shuttingDown)
            {
                return;
            }

            try
            {
                log.info("Attempting to reconnect to the drop relay...");
                reconnect();
            }
            catch (Exception e)
            {
                log.error("Unable to reconnect to the drop relay.", e);
            }
        }, 5, TimeUnit.SECONDS);
    }

    public void shutdown()
    {
        shuttingDown = true;
        reconnectScheduler.shutdownNow();
        close();
    }

    public void sendDrop(String sender, String source, String item,
                         int quantity, int value)
    {
        String message = String.format(
                "{\"type\":\"valuable_drop\",\"sender\":\"%s\",\"source\":\"%s\",\"item\":\"%s\",\"quantity\":%d,\"value\":%d}",
                sender, source, item, quantity, value
        );

        if (isOpen())
        {
            send(message);
        }
        else
        {
            log.warn("Cannot send drop: relay is not connected.");
        }
    }
}
