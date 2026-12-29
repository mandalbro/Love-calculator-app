package com.karan.lovecalculator;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    private EditText name1, name2;
    private TextView resultPercent, resultMsg, resultNames;
    private ProgressBar heartBar;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#FFF0F5"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(32));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("\u2764\uFE0F Love Calculator \u2764\uFE0F");
        title.setTextSize(32);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor("#D81B60"));
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap(0, 8));

        TextView sub = new TextView(this);
        sub.setText("Apna aur partner ka naam likho,\nlove percentage jaano!");
        sub.setTextSize(16);
        sub.setTextColor(Color.parseColor("#880E4F"));
        sub.setGravity(Gravity.CENTER);
        root.addView(sub, matchWrap(0, 24));

        name1 = makeInput("Your Name");
        root.addView(name1, matchWrap(0, 16));

        TextView heart = new TextView(this);
        heart.setText("\u2764\uFE0F");
        heart.setTextSize(28);
        heart.setGravity(Gravity.CENTER);
        root.addView(heart, matchWrap(0, 16));

        name2 = makeInput("Partner Name");
        root.addView(name2, matchWrap(0, 24));

        Button calc = new Button(this);
        calc.setText("Calculate Love \u2764\uFE0F");
        calc.setTextSize(20);
        calc.setTypeface(Typeface.DEFAULT_BOLD);
        calc.setTextColor(Color.WHITE);
        calc.setBackgroundColor(Color.parseColor("#E91E63"));
        calc.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.addView(calc, matchWrap(0, 28));

        resultNames = new TextView(this);
        resultNames.setTextSize(18);
        resultNames.setTypeface(Typeface.DEFAULT_BOLD);
        resultNames.setTextColor(Color.parseColor("#880E4F"));
        resultNames.setGravity(Gravity.CENTER);
        root.addView(resultNames, matchWrap(0, 8));

        resultPercent = new TextView(this);
        resultPercent.setText("");
        resultPercent.setTextSize(64);
        resultPercent.setTypeface(Typeface.DEFAULT_BOLD);
        resultPercent.setTextColor(Color.parseColor("#D81B60"));
        resultPercent.setGravity(Gravity.CENTER);
        root.addView(resultPercent, matchWrap(0, 12));

        heartBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        heartBar.setMax(100);
        heartBar.setProgress(0);
        root.addView(heartBar, matchWrap(0, 16));

        resultMsg = new TextView(this);
        resultMsg.setTextSize(18);
        resultMsg.setTextColor(Color.parseColor("#4A148C"));
        resultMsg.setGravity(Gravity.CENTER);
        root.addView(resultMsg, matchWrap(0, 8));

        calc.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { calculate(); }
        });

        setContentView(scroll);
    }

    private void calculate() {
        String a = name1.getText().toString().trim();
        String b = name2.getText().toString().trim();
        if (a.isEmpty() || b.isEmpty()) {
            Toast.makeText(this, "Pehle dono naam likho \u2764\uFE0F", Toast.LENGTH_SHORT).show();
            resultMsg.setText("Dono naam likhna zaruri hai!");
            return;
        }
        final int percent = lovePercent(a, b);
        resultNames.setText(a + " \u2764\uFE0F " + b);
        resultMsg.setText("Calculating...");
        heartBar.setProgress(0);

        handler.removeCallbacksAndMessages(null);
        final int steps = 40;
        for (int i = 1; i <= steps; i++) {
            final int step = i;
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    int cur = percent * step / steps;
                    resultPercent.setText(cur + "%");
                    heartBar.setProgress(cur);
                    if (step == steps) {
                        resultPercent.setText(percent + "%");
                        heartBar.setProgress(percent);
                        resultMsg.setText(messageFor(percent));
                    }
                }
            }, i * 30L);
        }
    }

    static int lovePercent(String a, String b) {
        String x = a.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
        String y = b.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
        // Order-independent: sort the two names
        String combined = x.compareTo(y) <= 0 ? x + "+" + y : y + "+" + x;
        long hash = 5381;
        for (int i = 0; i < combined.length(); i++) {
            hash = ((hash << 5) + hash) + combined.charAt(i);
            hash ^= (hash >>> 13);
        }
        int pct = (int) (Math.abs(hash) % 101);
        return pct;
    }

    static String messageFor(int p) {
        if (p <= 30) return "Thoda kam hai \uD83D\uDE14 Dosti se shuruaat karo, pyaar badhega!";
        if (p <= 50) return "Average match \uD83D\uDE0A Thodi mehnat karo, baat ban sakti hai!";
        if (p <= 70) return "Achha match hai! \uD83D\uDC95 Dil mil rahe hain, aage badho!";
        if (p <= 90) return "Bahut pyaar hai! \uD83D\uDE0D Tum dono ek dusre ke liye bane ho!";
        return "Perfect Jodi! \uD83D\uDC96\u2728 Rab ne bana di jodi, shaadi pakki!";
    }

    private EditText makeInput(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setTextSize(20);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        et.setPadding(dp(16), dp(16), dp(16), dp(16));
        et.setBackgroundColor(Color.WHITE);
        et.setTextColor(Color.parseColor("#4A148C"));
        et.setHintTextColor(Color.parseColor("#F48FB1"));
        return et;
    }

    private LinearLayout.LayoutParams matchWrap(int top, int bottom) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(top);
        lp.bottomMargin = dp(bottom);
        return lp;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
