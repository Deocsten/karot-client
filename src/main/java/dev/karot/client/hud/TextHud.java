package dev.karot.client.hud;

/** A HUD element that is just one line of text. */
public abstract class TextHud extends HudModule {
    protected TextHud(String id, String name, String description, boolean enabled, int x, int y) {
        super(id, name, description, enabled, x, y, true);
    }

    protected abstract String label();

    @Override
    public int width() { return mc.fontRendererObj.getStringWidth(label()) + 8; }

    @Override
    public int height() { return 14; }

    @Override
    protected void draw() { drawText(label(), 4, 3); }
}
