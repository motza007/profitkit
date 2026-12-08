package com.pmdeveloper.profitkit;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public final class ProfitViews {
    private ProfitViews() {}

    public static final class AuroraView extends View {
        private final Paint p1 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint p2 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint p3 = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int cBg, c1, c2, c3;
        public AuroraView(Context ctx, SatinTheme th) { super(ctx); applyTheme(th); }
        public void applyTheme(SatinTheme th) { cBg = th.surfaceBg; c1 = th.orb1; c2 = th.orb2; c3 = th.orb3; invalidate(); }
        @Override protected void onDraw(Canvas c) {
            c.drawColor(cBg);
            float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            p1.setShader(new RadialGradient(w * 0.14f, h * 0.10f, w * 0.65f, c1, 0, Shader.TileMode.CLAMP));
            p2.setShader(new RadialGradient(w * 0.88f, h * 0.34f, w * 0.62f, c2, 0, Shader.TileMode.CLAMP));
            p3.setShader(new RadialGradient(w * 0.45f, h * 0.88f, w * 0.56f, c3, 0, Shader.TileMode.CLAMP));
            c.drawRect(0, 0, w, h, p1); c.drawRect(0, 0, w, h, p2); c.drawRect(0, 0, w, h, p3);
        }
    }

    public static final class SplitBarView extends View {
        private float cogsFrac = 0.45f, feeFrac = 0.15f, adFrac = 0.12f, profitFrac = 0.28f;
        private int accent = 0xFF059669;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        public SplitBarView(Context ctx, SatinTheme th) { super(ctx); this.accent = th.accentStart; }
        public void setShares(double rev, double cogs, double fees, double ads, double profit) {
            double r = Math.max(1.0, rev);
            cogsFrac = (float) Math.max(0.0, cogs / r);
            feeFrac = (float) Math.max(0.0, fees / r);
            adFrac = (float) Math.max(0.0, ads / r);
            profitFrac = (float) Math.max(0.0, profit / r);
            float sum = cogsFrac + feeFrac + adFrac + profitFrac;
            if (sum > 0.001f) { cogsFrac /= sum; feeFrac /= sum; adFrac /= sum; profitFrac /= sum; }
            invalidate();
        }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            float r = h * 0.5f;
            float x0 = 0, x1 = w * cogsFrac, x2 = x1 + w * feeFrac, x3 = x2 + w * adFrac;
            p.setColor(0xFF64748B); c.drawRoundRect(x0, 0, Math.max(x1, 4), h, r, r, p);
            p.setColor(0xFFF59E0B); c.drawRect(x1, 0, x2, h, p);
            p.setColor(0xFF3B82F6); c.drawRect(x2, 0, x3, h, p);
            p.setColor(profitFrac > 0.02f ? accent : 0xFFEF4444);
            c.drawRoundRect(Math.max(x3 - r, 0), 0, w, h, r, r, p);
        }
    }
}
