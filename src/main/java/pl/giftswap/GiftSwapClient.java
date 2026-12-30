
package pl.giftswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GiftSwapClient implements ClientModInitializer {

    private static KeyBinding swapKey;
    private static int savedInventoryIndex = -1;

    @Override
    public void onInitializeClient() {

        swapKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.giftswap.swap",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.giftswap"
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (swapKey.wasPressed()) {
                swapItem(client);
            }
        });
    }

    public static void rememberSlot(Slot slot) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || slot == null) return;

        if (slot.inventory == client.player.getInventory()) {
            savedInventoryIndex = slot.getIndex();

            client.player.sendMessage(
                Text.literal("[GiftSwap] Zapamiętano przedmiot!"),
                true
            );
        }
    }

    private static void swapItem(MinecraftClient client) {

        if (client.player == null ||
            client.interactionManager == null) return;

        if (savedInventoryIndex < 0) {
            client.player.sendMessage(
                Text.literal("[GiftSwap] Najpierw wybierz przedmiot!"),
                true
            );
            return;
        }

        int selectedHotbar =
            client.player.getInventory().getSelectedSlot();

        for (Slot slot : client.player.currentScreenHandler.slots) {

            if (slot.inventory == client.player.getInventory()
                && slot.getIndex() == savedInventoryIndex) {

                client.interactionManager.clickSlot(
                    client.player.currentScreenHandler.syncId,
                    slot.id,
                    selectedHotbar,
                    SlotActionType.SWAP,
                    client.player
                );

                client.player.sendMessage(
                    Text.literal("[GiftSwap] Zamieniono przedmiot!"),
                    true
                );

                return;
            }
        }
    }
}
