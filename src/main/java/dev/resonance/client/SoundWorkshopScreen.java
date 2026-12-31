package dev.resonance.client;

import dev.resonance.audio.SoundCatalog;
import dev.resonance.audio.SoundCategory;
import dev.resonance.client.audio.SoundPackManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.ForgeRegistries;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Sound Workshop browser with original preview and local OGG overrides. */
public final class SoundWorkshopScreen extends Screen {
    private static final int ROWS_PER_PAGE = 9;
    private static final int PANEL_WIDTH = 720;
    private static final int PANEL_HEIGHT = 390;

    private final List<SoundCatalog.Entry> catalog = SoundCatalog.scan();
    private final List<Button> rowButtons = new ArrayList<>();
    private SoundCategory category = SoundCategory.ALL;
    private EditBox searchBox;
    private SoundCatalog.Entry selected;
    private int page;
    private int pageCount = 1;
    private Button previousButton;
    private Button nextButton;
    private Button playButton;
    private Button importButton;
    private Button resetButton;
    private String statusMessage = "";

    public SoundWorkshopScreen() {
        super(Component.translatable("screen.resonance.sound_workshop"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        this.searchBox = new EditBox(this.font, left + 20, top + 48, 310, 22,
                Component.translatable("screen.resonance.search"));
        this.searchBox.setHint(Component.translatable("screen.resonance.search_hint"));
        this.searchBox.setResponder(value -> {
            this.page = 0;
            rebuildRows();
        });
        this.addRenderableWidget(this.searchBox);

        this.addRenderableWidget(Button.builder(categoryLabel(), button -> {
            SoundCategory[] categories = SoundCategory.values();
            this.category = categories[(this.category.ordinal() + 1) % categories.length];
            this.page = 0;
            button.setMessage(categoryLabel());
            rebuildRows();
        }).bounds(left + 342, top + 48, 180, 22).build());

        this.playButton = this.addRenderableWidget(Button.builder(
                Component.translatable("screen.resonance.play_original"), button -> playSelected())
                .bounds(left + 535, top + 48, 165, 22).build());
        this.playButton.active = false;

        this.importButton = this.addRenderableWidget(Button.builder(
                Component.translatable("screen.resonance.choose_ogg"), button -> chooseCustomSound())
                .bounds(left + 210, top + PANEL_HEIGHT - 44, 150, 22).build());
        this.importButton.active = false;

        this.resetButton = this.addRenderableWidget(Button.builder(
                Component.translatable("screen.resonance.reset_override"), button -> resetCustomSound())
                .bounds(left + 370, top + PANEL_HEIGHT - 44, 150, 22).build());
        this.resetButton.active = false;

        this.previousButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.previous"), button -> {
                    if (this.page > 0) {
                        this.page--;
                        rebuildRows();
                    }
                }).bounds(left + 20, top + PANEL_HEIGHT - 44, 90, 22).build());

        this.nextButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.next"), button -> {
                    if (this.page + 1 < this.pageCount) {
                        this.page++;
                        rebuildRows();
                    }
                }).bounds(left + PANEL_WIDTH - 110, top + PANEL_HEIGHT - 44, 90, 22).build());

        rebuildRows();
    }

    private Component categoryLabel() {
        return Component.translatable("screen.resonance.category",
                Component.translatable("screen.resonance.category." + this.category.name().toLowerCase(Locale.ROOT)));
    }

    private List<SoundCatalog.Entry> filteredEntries() {
        String query = this.searchBox == null ? "" : this.searchBox.getValue();
        return this.catalog.stream()
                .filter(entry -> this.category.includes(entry.category()))
                .filter(entry -> entry.matches(query))
                .toList();
    }

    private void rebuildRows() {
        for (Button button : this.rowButtons) {
            this.removeWidget(button);
        }
        this.rowButtons.clear();

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        List<SoundCatalog.Entry> filtered = filteredEntries();
        this.pageCount = Math.max(1, (filtered.size() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
        this.page = Math.min(this.page, this.pageCount - 1);

        int start = this.page * ROWS_PER_PAGE;
        int end = Math.min(filtered.size(), start + ROWS_PER_PAGE);
        for (int i = start; i < end; i++) {
            SoundCatalog.Entry entry = filtered.get(i);
            int row = i - start;
            int y = top + 82 + row * 30;
            boolean modified = SoundPackManager.hasOverride(entry.id());
            Component rowLabel = Component.literal(entry.displayName()).withStyle(style ->
                    style.withColor(modified ? 0xFFFFD27A : 0xFFFFFFFF));
            Button button = Button.builder(rowLabel, pressed -> {
                this.selected = entry;
                this.statusMessage = "";
                updateSelectionActions();
            }).bounds(left + 20, y, 430, 24).build();
            this.rowButtons.add(this.addRenderableWidget(button));
        }

        this.previousButton.active = this.page > 0;
        this.nextButton.active = this.page + 1 < this.pageCount;
        updateSelectionActions();
    }

    private void updateSelectionActions() {
        boolean hasSelection = this.selected != null;
        this.playButton.active = hasSelection;
        this.importButton.active = hasSelection;
        this.resetButton.active = hasSelection && SoundPackManager.hasOverride(this.selected.id());
    }

    private void playSelected() {
        if (this.selected == null) {
            return;
        }
        SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(this.selected.id());
        if (event != null) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0F));
        }
    }

    private void chooseCustomSound() {
        if (this.selected == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose an OGG Vorbis sound");
        chooser.setFileFilter(new FileNameExtensionFilter("OGG Vorbis audio (*.ogg)", "ogg"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path source = chooser.getSelectedFile().toPath();
        try {
            String fileName = SoundPackManager.addOverride(this.selected.id(), source);
            this.statusMessage = "Custom sound saved: " + fileName;
            this.resetButton.active = true;
            SoundPackManager.reloadClientResources();
        } catch (IOException | IllegalStateException exception) {
            this.statusMessage = "Could not apply sound: " + exception.getMessage();
        }
    }

    private void resetCustomSound() {
        if (this.selected == null) {
            return;
        }
        try {
            SoundPackManager.removeOverride(this.selected.id());
            this.statusMessage = "Original sound restored. Reloading resources...";
            this.resetButton.active = false;
            SoundPackManager.reloadClientResources();
        } catch (IOException | IllegalStateException exception) {
            this.statusMessage = "Could not reset sound: " + exception.getMessage();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0181B22);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFFB78B45);
        graphics.drawString(this.font, this.title, left + 20, top + 18, 0xFFFFFFFF, false);
        graphics.drawString(this.font,
                Component.translatable("screen.resonance.catalog_count", filteredEntries().size()),
                left + 20, top + 76, 0xFFB8C0CC, false);

        List<SoundCatalog.Entry> filtered = filteredEntries();
        int start = this.page * ROWS_PER_PAGE;
        int end = Math.min(filtered.size(), start + ROWS_PER_PAGE);
        for (int i = start; i < end; i++) {
            SoundCatalog.Entry entry = filtered.get(i);
            int row = i - start;
            int y = top + 88 + row * 30;
            boolean active = this.selected == entry;
            boolean modified = SoundPackManager.hasOverride(entry.id());
            graphics.drawString(this.font, entry.technicalId(), left + 465, y + 7,
                    modified ? 0xFFFFD27A : 0xFFFFFFFF, false);
            if (active && modified) {
                graphics.fill(left + 18, y + 4, left + 20, y + 20, 0xFFFFD27A);
            }
        }

        graphics.drawString(this.font,
                Component.translatable("screen.resonance.page", this.page + 1, this.pageCount),
                left + PANEL_WIDTH / 2 - 24, top + PANEL_HEIGHT - 18, 0xFFB8C0CC, false);

        if (this.selected != null) {
            graphics.drawString(this.font,
                    Component.translatable("screen.resonance.selected", this.selected.technicalId()),
                    left + 20, top + PANEL_HEIGHT - 68, 0xFFFFD27A, false);
        } else {
            graphics.drawString(this.font,
                    Component.translatable("screen.resonance.preview_hint"),
                    left + 20, top + PANEL_HEIGHT - 68, 0xFF8D98A8, false);
        }

        if (!this.statusMessage.isBlank()) {
            graphics.drawString(this.font, this.font.plainSubstrByWidth(this.statusMessage, PANEL_WIDTH - 40),
                    left + 20, top + PANEL_HEIGHT - 56, 0xFFB8C0CC, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
