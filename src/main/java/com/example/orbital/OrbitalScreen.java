package com.example.orbital;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class OrbitalScreen extends Screen {
    private Weapon selectedWeapon;
    private boolean cutscenesEnabled;
    private boolean showToAll;
    private CutsceneDuration duration;
    private CameraMode cameraMode;

    private final List<ButtonWidget> weaponButtons = new ArrayList<>();

    public OrbitalScreen() {
        super(Text.translatable("orbitalweapons.screen.title"));
        OrbitalConfig cfg = OrbitalConfig.get();
        this.selectedWeapon = cfg.getWeapon();
        this.cutscenesEnabled = cfg.cutscenesEnabled;
        this.showToAll = cfg.showToAll;
        this.duration = cfg.getDuration();
        this.cameraMode = cfg.getCameraMode();
    }

    private void persistSettings() {
        OrbitalConfig cfg = OrbitalConfig.get();
        cfg.selectedWeapon = this.selectedWeapon.name();
        cfg.cutscenesEnabled = this.cutscenesEnabled;
        cfg.showToAll = this.showToAll;
        cfg.duration = this.duration.name();
        cfg.cameraMode = this.cameraMode.name();
        OrbitalConfig.save();
    }

    @Override
    protected void init() {
        super.init();
        weaponButtons.clear();

        int centerX = this.width / 2;
        int panelTop = Math.max(24, (this.height - 230) / 2);

        // Left column: 6 Orbital Weapons
        int leftX = centerX - 185;
        Weapon[] weapons = Weapon.values();
        for (int i = 0; i < weapons.length; i++) {
            final Weapon w = weapons[i];
            ButtonWidget btn = ButtonWidget.builder(getWeaponButtonLabel(w), button -> {
                this.selectedWeapon = w;
                persistSettings();
                refreshWeaponLabels();
            }).dimensions(leftX, panelTop + 28 + (i * 25), 175, 21).build();
            weaponButtons.add(btn);
            this.addDrawableChild(btn);
        }

        // Right column: Cutscene & Camera Settings
        int rightX = centerX + 10;

        // 1. Cutscenes ON/OFF
        this.addDrawableChild(CyclingButtonWidget.onOffBuilder(
                Text.literal("ON").formatted(Formatting.GREEN),
                Text.literal("OFF").formatted(Formatting.RED)
            )
            .initially(this.cutscenesEnabled)
            .build(rightX, panelTop + 28, 175, 21, Text.translatable("orbitalweapons.screen.cutscenes"), (button, val) -> {
                this.cutscenesEnabled = val;
                persistSettings();
            }));

        // 2. Audience: Self vs All Players
        this.addDrawableChild(CyclingButtonWidget.<Boolean>builder(val ->
                Text.translatable(val ? "orbitalweapons.screen.target.all" : "orbitalweapons.screen.target.self")
                    .formatted(val ? Formatting.AQUA : Formatting.YELLOW)
            )
            .values(true, false)
            .initially(this.showToAll)
            .build(rightX, panelTop + 53, 175, 21, Text.translatable("orbitalweapons.screen.target"), (button, val) -> {
                this.showToAll = val;
                persistSettings();
            }));

        // 3. Duration: Short / Normal / Epic
        this.addDrawableChild(CyclingButtonWidget.<CutsceneDuration>builder(val ->
                val.getDisplayName().copy().formatted(Formatting.GOLD)
            )
            .values(CutsceneDuration.values())
            .initially(this.duration)
            .build(rightX, panelTop + 78, 175, 21, Text.translatable("orbitalweapons.screen.duration"), (button, val) -> {
                this.duration = val;
                persistSettings();
            }));

        // 4. Camera Mode: Normal / Cinematic
        this.addDrawableChild(CyclingButtonWidget.<CameraMode>builder(val ->
                val.getDisplayName().copy().formatted(Formatting.LIGHT_PURPLE)
            )
            .values(CameraMode.values())
            .initially(this.cameraMode)
            .build(rightX, panelTop + 103, 175, 21, Text.translatable("orbitalweapons.screen.camera"), (button, val) -> {
                this.cameraMode = val;
                persistSettings();
            }));

        // 5. Skip Active Cutscene Button (if a cutscene is running)
        ButtonWidget skipBtn = ButtonWidget.builder(Text.translatable("orbitalweapons.screen.skip"), button -> {
            ClientCutsceneManager.skip();
            this.close();
        }).dimensions(rightX, panelTop + 128, 175, 21).build();
        skipBtn.active = ClientCutsceneManager.isPlaying();
        this.addDrawableChild(skipBtn);

        // Bottom: Launch Orbital Strike Button
        this.addDrawableChild(ButtonWidget.builder(
            Text.translatable("orbitalweapons.screen.strike").formatted(Formatting.BOLD, Formatting.RED),
            button -> {
                persistSettings();
                if (this.client != null && this.client.player != null) {
                    var player = this.client.player;
                    ClientPlayNetworking.send(new FirePacket(
                        selectedWeapon.name(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        cutscenesEnabled,
                        showToAll,
                        duration.name(),
                        cameraMode.name()
                    ));
                }
                this.close();
            }
        ).dimensions(centerX - 185, panelTop + 186, 370, 24).build());
    }

    private Text getWeaponButtonLabel(Weapon w) {
        if (w == selectedWeapon) {
            return Text.literal("▶ ").append(w.getDisplayName()).formatted(Formatting.AQUA, Formatting.BOLD);
        }
        return w.getDisplayName();
    }

    private void refreshWeaponLabels() {
        Weapon[] weapons = Weapon.values();
        for (int i = 0; i < weaponButtons.size() && i < weapons.length; i++) {
            weaponButtons.get(i).setMessage(getWeaponButtonLabel(weapons[i]));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int panelTop = Math.max(24, (this.height - 230) / 2);

        // Sci-fi dark translucent panel frame
        context.fill(centerX - 196, panelTop - 6, centerX + 196, panelTop + 220, 0xCC0D131F);
        context.drawBorder(centerX - 196, panelTop - 6, 392, 226, selectedWeapon.getAccentColor());

        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, panelTop + 6, 0xFF00E5FF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
