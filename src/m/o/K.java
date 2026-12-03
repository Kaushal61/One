package m.o;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

public class K extends InputMethodService {
    static final String[] R0 = {"qwertyuiop", "1234567890", "~`|•√π÷×§Δ"};
    static final String[] R1 = {"asdfghjkl", "@#₹_&-+()/", "£¢€¥^°={}\\"};
    static final String[] R2 = {"zxcvbnm", "*\"':;!?", "%©®™✓[]"};

    V v;
    int p, sh;
    long st;

    @Override
    public View onCreateInputView() {
        return v = new V(this);
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        p = 0;
        sh = 0;
        if (v != null) v.invalidate();
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    class V extends View {
        final float d = getResources().getDisplayMetrics().density;
        final int rh = Math.round(47 * d), pad = Math.round(2 * d);
        final float ts1 = 22 * d, ts2 = 15 * d;
        final Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean bd;
        final Runnable dr = new Runnable() {
            public void run() {
                if (bd) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                    postDelayed(this, 55);
                }
            }
        };

        V(Context c) {
            super(c);
            pt.setTextAlign(Paint.Align.CENTER);
            pt.setColor(0xFF000000);
            pt.setStrokeWidth(2 * d);
        }

        @Override
        protected void onMeasure(int ws, int hs) {
            setMeasuredDimension(MeasureSpec.getSize(ws), rh * 4 + pad * 2);
        }

        @Override
        protected void onDetachedFromWindow() {
            bd = false;
            removeCallbacks(dr);
            super.onDetachedFromWindow();
        }

        void dk(Canvas cv, float x, float y, float w, String s) {
            if (" ".equals(s)) {
                float cy = y + rh / 2f;
                cv.drawLine(x + w * 0.2f, cy, x + w * 0.8f, cy, pt);
                return;
            }
            pt.setTextSize(s.length() > 1 ? ts2 : ts1);
            Paint.FontMetrics fm = pt.getFontMetrics();
            cv.drawText(s, x + w / 2f, y + (rh - fm.ascent - fm.descent) / 2f, pt);
        }

        String ch(String s, int i) {
            char c = s.charAt(i);
            return String.valueOf(p == 0 && sh > 0 ? Character.toUpperCase(c) : c);
        }

        @Override
        protected void onDraw(Canvas cv) {
            cv.drawColor(0xFFFFFFFF);
            float u = getWidth() / 10f;
            for (int i = 0; i < 10; i++) dk(cv, i * u, pad, u, ch(R0[p], i));
            float o1 = p == 0 ? 0.5f * u : 0;
            for (int i = 0; i < R1[p].length(); i++) dk(cv, o1 + i * u, pad + rh, u, ch(R1[p], i));
            String ls = p == 0 ? (sh == 0 ? "↑" : (sh == 1 ? "▲" : "⇪")) : (p == 1 ? "=\\<" : "?123");
            dk(cv, 0, pad + rh * 2, 1.5f * u, ls);
            for (int i = 0; i < 7; i++) dk(cv, (1.5f + i) * u, pad + rh * 2, u, ch(R2[p], i));
            dk(cv, 8.5f * u, pad + rh * 2, 1.5f * u, "⌫");
            float y3 = pad + rh * 3;
            dk(cv, 0, y3, 1.5f * u, p == 0 ? "?123" : "ABC");
            dk(cv, 1.5f * u, y3, u, ",");
            dk(cv, 2.5f * u, y3, 5f * u, " ");
            dk(cv, 7.5f * u, y3, u, ".");
            dk(cv, 8.5f * u, y3, 1.5f * u, "↵");
        }

        void tap(float x, float y) {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null) return;
            int r = (int) ((y - pad) / rh);
            if (r < 0) r = 0;
            if (r > 3) r = 3;
            float u = getWidth() / 10f;
            if (r == 0) {
                put(ic, ch(R0[p], clamp((int) (x / u), 9)));
            } else if (r == 1) {
                int m = R1[p].length() - 1;
                put(ic, ch(R1[p], clamp((int) ((x - (p == 0 ? 0.5f * u : 0)) / u), m)));
            } else if (r == 2) {
                if (x < 1.5f * u) {
                    if (p == 0) {
                        long now = System.currentTimeMillis();
                        if (sh == 0) { sh = 1; st = now; }
                        else if (sh == 1 && now - st < 400) sh = 2;
                        else sh = 0;
                    } else {
                        p = p == 1 ? 2 : 1;
                    }
                    invalidate();
                } else if (x >= 8.5f * u) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                    bd = true;
                    removeCallbacks(dr);
                    postDelayed(dr, 400);
                } else {
                    put(ic, ch(R2[p], clamp((int) ((x - 1.5f * u) / u), 6)));
                }
            } else {
                if (x < 1.5f * u) {
                    p = p == 0 ? 1 : 0;
                    invalidate();
                } else if (x < 2.5f * u) {
                    ic.commitText(",", 1);
                } else if (x < 7.5f * u) {
                    CharSequence b = ic.getTextBeforeCursor(1, 0);
                    ic.commitText(" ", 1);
                    if (b != null && b.length() == 1 && b.charAt(0) == '.' && sh == 0) sh = 1;
                    if (p != 0 || sh == 1) { p = 0; invalidate(); }
                } else if (x < 8.5f * u) {
                    ic.commitText(".", 1);
                } else {
                    EditorInfo ei = getCurrentInputEditorInfo();
                    int act = ei != null ? (ei.imeOptions & EditorInfo.IME_MASK_ACTION) : EditorInfo.IME_ACTION_NONE;
                    boolean multi = ei != null && (ei.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
                    boolean noAct = ei != null && (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
                    if (!multi && !noAct && act != EditorInfo.IME_ACTION_NONE && act != EditorInfo.IME_ACTION_UNSPECIFIED) {
                        if (!ic.performEditorAction(act)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
                    } else {
                        ic.commitText("\n", 1);
                        if (sh == 0) {
                            sh = 1;
                            invalidate();
                        }
                    }
                }
            }
        }

        void put(InputConnection ic, String s) {
            ic.commitText(s, 1);
            if (p == 0 && sh == 1) {
                sh = 0;
                invalidate();
            }
        }

        int clamp(int i, int m) {
            return i < 0 ? 0 : (i > m ? m : i);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
                int idx = e.getActionIndex();
                tap(e.getX(idx), e.getY(idx));
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_POINTER_UP || a == MotionEvent.ACTION_CANCEL) {
                if (bd) {
                    bd = false;
                    removeCallbacks(dr);
                }
            }
            return true;
        }
    }
}
