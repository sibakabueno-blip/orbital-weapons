package com.example.orbital;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class OrbitalScreen extends Screen {
    private Weapon selectedWeapon = Weapon.NUCLEAR;

    public OrbitalScreen() {
        super(Component.translatable("gui.orbitalweapons.title"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.orbitalweapons.weapon", selectedWeapon.getDisplayName()), button -> {
            Weapon[] weapons = Weapon.values();
            selectedWeapon = weapons[(selectedWeapon.ordinal() + 1) % weapons.length];
            button.setMessage(Component.translatable("gui.orbitalweapons.weapon", selectedWeapon.getDisplayName()));
        }).bounds(centerX - 100, centerY - 20, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.orbitalweapons.fire"), button -> {
            if (this.minecraft != null && this.minecraft.player != null) {
                ClientPlayNetworking.send(new FirePacket(this.minecraft.player.blockPosition(), selectedWeapon.name()));
            }
            this.onClose();
        }).bounds(centerX - 100, centerY + 10, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 50, 0xFFFFFF);
    }
}
