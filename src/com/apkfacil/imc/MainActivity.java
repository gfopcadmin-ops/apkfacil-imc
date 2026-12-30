package com.apkfacil.imc;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apkfacil.uikit.Ui;

/**
 * IMC e Peso Ideal — calculadora de IMC (adulto, OMS), faixa de peso saudável,
 * calorias de manutenção (Mifflin-St Jeor) e metas diárias. APK Fácil, com.apkfacil.imc.
 */
public class MainActivity extends Activity {
    private static final int C1 = 0xFF1D4ED8, C2 = 0xFF38BDF8;
    private static final int DARK = 0xFF0E2450, AMBER = 0xFFFDE68A;

    private Ui ui;
    private EditText peso, altura, idade;
    private TextView[] sexoChips = new TextView[2], ativChips = new TextView[4];
    private int sexo = 0; // 0 masculino, 1 feminino
    private int nivel = 1; // sedentario, leve, moderado, intenso
    private LinearLayout out;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        ui.statusBar(C1);
        LinearLayout root = ui.col();
        root.addView(ui.hero("APK Fácil · Saúde em números", "IMC e Peso Ideal",
                "Calculadora de IMC, peso saudável e calorias diárias para homens e mulheres adultos.", C1, C2));
        LinearLayout body = ui.body();
        root.addView(body);

        LinearLayout form = ui.card();
        form.addView(ui.tv("Seus dados", 17, ui.ink, true));

        LinearLayout row = ui.row();
        LinearLayout c1 = ui.col(), c2 = ui.col();
        c1.addView(ui.tv("Peso (kg)", 13, ui.muted, false));
        peso = (EditText) ui.input("Ex.: 72,5", false);
        c1.addView(peso, ui.match(6));
        c2.addView(ui.tv("Altura (m)", 13, ui.muted, false));
        altura = (EditText) ui.input("Ex.: 1,75", false);
        c2.addView(altura, ui.match(6));
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = ui.dp(10);
        row.addView(c1, l1);
        row.addView(c2, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        form.addView(row, ui.match(6));

        form.addView(ui.tv("Idade (anos)", 13, ui.muted, false), ui.match(12));
        idade = (EditText) ui.input("Ex.: 30", true);
        idade.setText("30");
        form.addView(idade, ui.match(6));

        form.addView(ui.tv("Sexo (usado para calorias)", 13, ui.muted, false), ui.match(12));
        LinearLayout sr = ui.row();
        String[] so = {"Masculino", "Feminino"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            TextView c = ui.chip(so[i], i == 0, C1);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { sexo = idx; paint(); } });
            sexoChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            sr.addView(c, lp);
        }
        form.addView(sr);

        form.addView(ui.tv("Nível de atividade", 13, ui.muted, false), ui.match(12));
        String[] at = {"Sedentário", "Leve", "Moderado", "Intenso"};
        LinearLayout ar1 = ui.row(), ar2 = ui.row();
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            TextView c = ui.chip(at[i], i == 1, C2);
            c.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { nivel = idx; paint(); } });
            ativChips[i] = c;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = ui.dp(8); lp.topMargin = ui.dp(8);
            if (i < 2) ar1.addView(c, lp); else ar2.addView(c, lp);
        }
        form.addView(ar1); form.addView(ar2);
        body.addView(form);

        TextView calc = ui.button("Calcular meu IMC", C1, C2);
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        body.addView(calc);

        out = ui.col();
        body.addView(out);

        LinearLayout rules = ui.card();
        rules.addView(ui.tv("Tabela de IMC (adultos)", 16, ui.ink, true));
        rules.addView(rule("< 18,5", "Baixo peso"));
        rules.addView(rule("18,5 a 24,9", "Peso adequado (eutrofia)"));
        rules.addView(rule("25,0 a 29,9", "Sobrepeso / pré-obesidade"));
        rules.addView(rule("30,0 a 34,9", "Obesidade grau I"));
        rules.addView(rule("35,0 a 39,9", "Obesidade grau II"));
        rules.addView(rule("≥ 40,0", "Obesidade grau III"));
        rules.addView(ui.tv("O IMC não diferencia músculo de gordura e não serve para crianças, gestantes ou atletas. Para avaliação individual, procure nutricionista ou médico.", 12.5f, ui.muted, false), ui.match(10));
        body.addView(rules);

        TextView foot = ui.tv("Feito pela APK Fácil · estimativa educativa, não é diagnóstico médico.", 12, ui.muted, false);
        foot.setPadding(0, ui.dp(14), 0, 0);
        body.addView(foot);

        setContentView(ui.scroll(root));
        paint();
    }

    private LinearLayout rule(String r, String d) {
        LinearLayout l = ui.row();
        l.setPadding(0, ui.dp(5), 0, ui.dp(5));
        TextView a = ui.tv(r, 13.5f, C1, true);
        a.setWidth(ui.dp(110));
        l.addView(a);
        l.addView(ui.tv(d, 13.5f, ui.ink, false), ui.weight(1f));
        return l;
    }

    private void paint() {
        for (int i = 0; i < 2; i++) {
            boolean on = i == sexo;
            sexoChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            sexoChips[i].setBackground(on ? ui.rd(C1, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            sexoChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
        for (int i = 0; i < 4; i++) {
            boolean on = i == nivel;
            ativChips[i].setTextColor(on ? 0xFFFFFFFF : ui.ink);
            ativChips[i].setBackground(on ? ui.rd(C2, 20) : ui.rdStroke(ui.card, 20, ui.line, 1.2f));
            ativChips[i].setTypeface(on ? Ui.heavy() : Typeface.DEFAULT);
        }
    }

    private void kv(LinearLayout box, String k, String v, int col, boolean bold) {
        LinearLayout r = ui.row();
        r.setPadding(0, ui.dp(6), 0, ui.dp(6));
        r.addView(ui.tv(k, 13.5f, 0xFFB7CBEF, false), ui.weight(1f));
        TextView c = ui.tv(v, 14.5f, col, bold);
        c.setGravity(Gravity.END);
        r.addView(c);
        box.addView(r);
    }

    private void calc() {
        out.removeAllViews();
        double p = Ui.parse(peso.getText().toString());
        double h = Ui.parse(altura.getText().toString());
        double id = Ui.parse(idade.getText().toString());
        if (!(p > 0) || p > 400) { ui.toast("Informe o peso em kg (ex.: 72,5)"); return; }
        if (!(h > 0)) { ui.toast("Informe a altura em metros (ex.: 1,75)"); return; }
        if (h > 3) h = h / 100.0; // aceitou cm
        if (h < 0.8 || h > 2.5) { ui.toast("Altura fora do intervalo (0,8 a 2,5 m)"); return; }
        if (!(id >= 14) || id > 110) id = 30;
        double imc = p / (h * h);

        String cls, tip;
        int col;
        if (imc < 18.5) { cls = "Baixo peso"; col = 0xFFF59E0B; tip = "Procure um nutricionista para avaliar ganho de peso saudável."; }
        else if (imc < 25) { cls = "Peso adequado"; col = 0xFF22C55E; tip = "Parabéns! Mantenha alimentação equilibrada e atividade física regular."; }
        else if (imc < 30) { cls = "Sobrepeso"; col = 0xFFF97316; tip = "Pequenos ajustes (porções, caminhadas) já reduzem o risco."; }
        else if (imc < 35) { cls = "Obesidade grau I"; col = 0xFFEF4444; tip = "Procure acompanhamento médico ou nutricional."; }
        else if (imc < 40) { cls = "Obesidade grau II"; col = 0xFFDC2626; tip = "O acompanhamento profissional é importante para sua saúde."; }
        else { cls = "Obesidade grau III"; col = 0xFFB91C1C; tip = "Procure orientação médica especializada."; }

        double idealMin = 18.5 * h * h, idealMax = 24.9 * h * h;

        double tmb = 10 * p + 6.25 * (h * 100) - 5 * id + (sexo == 0 ? 5 : -161);
        double[] fatores = {1.2, 1.375, 1.55, 1.725};
        double gasto = tmb * fatores[nivel];

        LinearLayout panel = ui.panel(DARK, 26, 18);
        panel.setLayoutParams(ui.match(16));
        panel.addView(ui.tv("SEU IMC", 11.5f, 0xFFB7CBEF, true));
        LinearLayout bigRow = ui.row();
        bigRow.setGravity(Gravity.BOTTOM);
        bigRow.addView(ui.tv(Ui.num(imc, 1), 40, AMBER, true));
        TextView clsV = ui.tv(cls, 15, col, true);
        clsV.setPadding(ui.dp(12), 0, 0, ui.dp(6));
        bigRow.addView(clsV);
        panel.addView(bigRow, ui.match(2));
        panel.addView(ui.tv(tip, 12.5f, 0xFFB7CBEF, false));
        panel.addView(ui.divider());
        kv(panel, "Peso saudável (IMC 18,5–24,9)", Ui.num(idealMin, 1) + " a " + Ui.num(idealMax, 1) + " kg", 0xFFFFFFFF, true);
        double dif = 0;
        if (p < idealMin) dif = idealMin - p; else if (p > idealMax) dif = p - idealMax;
        if (dif > 0) kv(panel, p < idealMin ? "Faltam para a faixa" : "Acima da faixa", Ui.num(dif, 1) + " kg", 0xFFFDE68A, true);
        else kv(panel, "Você está dentro da faixa", "✓", 0xFF22C55E, true);
        kv(panel, "TMB (metabolismo basal)", Ui.num(tmb, 0) + " kcal/dia", 0xFFFFFFFF, false);
        kv(panel, "Gasto diário estimado", Ui.num(gasto, 0) + " kcal/dia", 0xFFFFFFFF, true);
        out.addView(panel);

        // gauge card
        LinearLayout gc = ui.card();
        gc.addView(ui.tv("Onde você está na escala", 15.5f, ui.ink, true));
        GaugeView gv = new GaugeView(this, (float) imc);
        gc.addView(gv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(86)) {{ topMargin = ui.dp(8); }});
        out.addView(gc);

        LinearLayout tc = ui.card();
        tc.addView(ui.tv("Metas de calorias", 15.5f, ui.ink, true));
        tc.addView(ui.kv("Emagrecer (~0,5 kg/semana) −500 kcal", Ui.num(gasto - 500, 0) + " kcal", ui.ink, true));
        tc.addView(ui.kv("Manter peso", Ui.num(gasto, 0) + " kcal", ui.ink, true));
        tc.addView(ui.kv("Ganhar massa (+300 kcal)", Ui.num(gasto + 300, 0) + " kcal", ui.ink, true));
        tc.addView(ui.tv("Fórmula de Mifflin-St Jeor para adultos. Nunca coma menos de 1.200 kcal/dia (mulheres) ou 1.500 kcal/dia (homens) sem orientação médica.", 12, ui.muted, false), ui.match(8));
        out.addView(tc);
        out.requestFocus();
    }

    /** Horizontal IMC gauge bar with a marker. */
    static class GaugeView extends View {
        private final float imc;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint m = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);

        GaugeView(Activity a, float imc) {
            super(a);
            this.imc = imc;
            m.setColor(0xFF211A2E);
            t.setColor(0xFF7C7287);
            t.setTextSize(10.5f * a.getResources().getDisplayMetrics().scaledDensity);
            t.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), pad = 8;
            float top = 14, barH = 18;
            float x0 = pad, x1 = w - pad;
            // segments mapped 15..40 kg/m2
            float lo = 15, hi = 40;
            float[][] seg = {{15, 18.5f, 0xFF60A5FA}, {18.5f, 25, 0xFF22C55E}, {25, 30, 0xFFF97316}, {30, 35, 0xFFEF4444}, {35, 40, 0xFF991B1B}};
            for (float[] s : seg) {
                float a = x0 + (s[0] - lo) / (hi - lo) * (x1 - x0);
                float b = x0 + (s[1] - lo) / (hi - lo) * (x1 - x0);
                p.setColor((int) s[2]);
                c.drawRoundRect(new RectF(a + 1, top, b - 1, top + barH), 8, 8, p);
            }
            float v = Math.max(lo, Math.min(hi, imc));
            float x = x0 + (v - lo) / (hi - lo) * (x1 - x0);
            // marker
            m.setColor(0xFF211A2E);
            c.drawCircle(x, top + barH / 2f, 9, m);
            p.setColor(Color.WHITE);
            c.drawCircle(x, top + barH / 2f, 4, p);
            // labels
            c.drawText("15", x0 + 6, top + barH + 16, t);
            c.drawText("18,5", x0 + (18.5f - lo) / (hi - lo) * (x1 - x0), top + barH + 16, t);
            c.drawText("25", x0 + (25 - lo) / (hi - lo) * (x1 - x0), top + barH + 16, t);
            c.drawText("30", x0 + (30 - lo) / (hi - lo) * (x1 - x0), top + barH + 16, t);
            c.drawText("40+", x1 - 10, top + barH + 16, t);
        }
    }
}
