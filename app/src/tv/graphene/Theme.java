package tv.graphene;

/**
 * The design system's colours, twice: Day and Night. Copied from the design chat's
 * token table of 3 Dec 2026. The launcher picks Day while the sun is up, Night once it is down.
 * S5 (13 Dec): tileWarm / tileWarmFocus are the kids' tile backgrounds — warmer than the
 * grown-ups' cool tiles, same lightness, so the two sides tell apart at a glance.
 */
final class Theme {
    final int field, tile, tileFocus, tileWarm, tileWarmFocus, ink, inkMuted, line, focus, accent;

    private Theme(int field, int tile, int tileFocus, int tileWarm, int tileWarmFocus,
                  int ink, int inkMuted, int line, int focus, int accent) {
        this.field = field; this.tile = tile; this.tileFocus = tileFocus;
        this.tileWarm = tileWarm; this.tileWarmFocus = tileWarmFocus;
        this.ink = ink; this.inkMuted = inkMuted; this.line = line; this.focus = focus; this.accent = accent;
    }

    static final Theme DAY = new Theme(0xFFE6EDF3, 0xFFF8FAFC, 0xFFFFFFFF, 0xFFFCF8F4, 0xFFFFFBF5,
            0xFF0F1722, 0xFF44536A, 0xFF6B7A90, 0xFF1E1E4E, 0xFFE6580F);
    static final Theme NIGHT = new Theme(0xFF0A0D12, 0xFF121722, 0xFF1C2433, 0xFF171412, 0xFF221D18,
            0xFFEEF1F6, 0xFFAEB8C9, 0xFF5D6B85, 0xFFFFD166, 0xFFF27332);
}
