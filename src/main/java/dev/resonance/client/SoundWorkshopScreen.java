package dev.resonance.client;

import dev.resonance.audio.SoundCatalog;
import dev.resonance.audio.SoundCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** First usable Sound Workshop browser: search, category filter and original preview. */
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
    private Button categoryButton;
    private Button previousButton;
    private Button nextButton;
    private Button playButton;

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

        this.categoryButton = this.addRenderableWidget(Button.builder(categoryLabel(), button -> {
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

        this.previousButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.previous"), button -> {
                    if (this.page > 0) {
                        this.page--;
                        rebuildRows();
                    }
                }).bounds(left + 20, top + PANEL_HEIGHT - 42, 90, 20).build());

        this.nextButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.next"), button -> {
                    if (this.page + 1 < this.pageCount) {
                        this.page++;
                        rebuildRows();
                    }
                }).bounds(left + PANEL_WIDTH - 110, top + PANEL_HEIGHT - 42, 90, 20).build());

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
            Button button = Button.builder(Component.literal(entry.displayName()), pressed -> {
                this.selected = entry;
                this.playButton.active = true;
            }).bounds(left + 20, y, 430, 24).build();
            this.rowButtons.add(this.addRenderableWidget(button));
        }

        this.previousButton.active = this.page > 0;
        this.nextButton.active = this.page + 1 < this.pageCount;
    }

    private void playSelected() {
        if (this.selected == null || Minecraft.getInstance().getSoundManager() == null) {
            return;
        }
        SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(this.selected.id());
        if (event != null) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0F));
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
            int color = this.selected == entry ? 0xFFFFD27A : 0xFF9BA6B5;
            graphics.drawString(this.font, entry.technicalId(), left + 465, y + 7, color, false);
        }

        graphics.drawString(this.font,
                Component.translatable("screen.resonance.page", this.page + 1, this.pageCount),
                left + PANEL_WIDTH / 2 - 24, top + PANEL_HEIGHT - 35, 0xFFB8C0CC, false);

        if (this.selected != null) {
            graphics.drawString(this.font,
                    Component.translatable("screen.resonance.selected", this.selected.technicalId()),
                    left + 20, top + PANEL_HEIGHT - 68, 0xFFFFD27A, false);
        } else {
            graphics.drawString(this.font,
                    Component.translatable("screen.resonance.preview_hint"),
                    left + 20, top + PANEL_HEIGHT - 68, 0xFF8D98A8, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
