package com.omnia.optimizer;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/**
 * Central de Configuracoes exclusiva do Omnia Optimizer (Item 3 - v7.0, estilo aShell You).
 * Reune: Look & Feel, Comportamento, Atualizacao Automatica, Logs & Falhas, Reportar Problema e Sobre/Pix.
 */
public class SettingsActivity extends Activity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(OmniaPrefs.wrapContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (16 * d);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(OmniaTheme.color(this, R.color.omnia_bg));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, (int) (20 * d), pad, (int) (28 * d));
        scroll.addView(root);

        // Barra superior simples
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(0, 0, 0, (int) (16 * d));

        TextView btnBack = new TextView(this);
        btnBack.setText("←");
        btnBack.setTextSize(22f);
        btnBack.setTextColor(OmniaTheme.color(this, R.color.omnia_text_primary));
        btnBack.setPadding(0, 0, (int) (16 * d), 0);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        topBar.addView(btnBack);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvTitle = new TextView(this);
        tvTitle.setText(OmniaPrefs.isEnglish(this) ? "Settings" : "Configurações");
        tvTitle.setTextSize(22f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvTitle.setTextColor(OmniaTheme.color(this, R.color.omnia_text_primary));
        titleCol.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(OmniaPrefs.isEnglish(this) ? "Customize Omnia Optimizer" : "Ajustar sua experiência no Omnia");
        tvSub.setTextSize(12.5f);
        tvSub.setTextColor(OmniaTheme.color(this, R.color.omnia_text_secondary));
        titleCol.addView(tvSub);
        topBar.addView(titleCol);
        root.addView(topBar);

        // 1. Look & Feel
        String themeLabel = OmniaPrefs.getThemeMode(this) == OmniaPrefs.THEME_LIGHT ? "Claro"
                : (OmniaPrefs.getThemeMode(this) == OmniaPrefs.THEME_DARK ? "Escuro" : "Sistema");
        String langLabel = OmniaPrefs.LANG_EN.equals(OmniaPrefs.getLanguage(this)) ? "English"
                : (OmniaPrefs.LANG_PT.equals(OmniaPrefs.getLanguage(this)) ? "Português (BR)" : "Sistema");
        addCardRow(root, "Look & Feel",
                "Tema: " + themeLabel + " · Idioma: " + langLabel + " · Háptico: " + (OmniaPrefs.isHapticsEnabled(this) ? "ON" : "OFF"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { showLookAndFeelDialog(); }
                });

        // 2. Comportamento & Start on Boot
        addCardRow(root, "Aplicar ao iniciar (Start on Boot)",
                (OmniaPrefs.isStartOnBootEnabled(this) ? "ATIVO" : "DESLIGADO")
                        + " · Reaplica Vulkan e presets automaticamente ao reiniciar o aparelho",
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        boolean next = !OmniaPrefs.isStartOnBootEnabled(SettingsActivity.this);
                        OmniaPrefs.setStartOnBootEnabled(SettingsActivity.this, next);
                        OmniaLogger.logEvent(SettingsActivity.this, "BOOT", "Start on Boot = " + next);
                        Toast.makeText(SettingsActivity.this,
                                next ? "Start on Boot ATIVADO (reaplica Vulkan e presets ao reiniciar)."
                                        : "Start on Boot desativado.",
                                Toast.LENGTH_LONG).show();
                        buildUi();
                    }
                });

        addCardRow(root, "Comportamento",
                "Coleta automática ao carregar: " + (OmniaPrefs.isAutoCollectOnCharge(this) ? "Ativa" : "Desligada"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        boolean next = !OmniaPrefs.isAutoCollectOnCharge(SettingsActivity.this);
                        OmniaPrefs.setAutoCollectOnCharge(SettingsActivity.this, next);
                        Toast.makeText(SettingsActivity.this,
                                next ? "Coleta ao carregar ativada." : "Coleta ao carregar desligada.",
                                Toast.LENGTH_SHORT).show();
                        buildUi();
                    }
                });

        // 3. Atualizacao automatica
        addCardRow(root, "Atualização automática",
                (OmniaPrefs.isAutoUpdateEnabled(this) ? "Verificação ativa (GitHub)" : "Verificação manual") + " · Toque para configurar",
                new View.OnClickListener() {
                    @Override public void onClick(View v) { showAutoUpdateDialog(); }
                });

        // 4. Logs & historico de falhas
        addCardRow(root, "Logs & histórico de falhas",
                "Ver crashes, ações Shizuku e exportar configuração de diagnóstico",
                new View.OnClickListener() {
                    @Override public void onClick(View v) { showLogsDialog(); }
                });

        // 5. Reportar problema
        addCardRow(root, "Reportar problema",
                "Envia sua descrição + pacote automático com logs e estado do aparelho",
                new View.OnClickListener() {
                    @Override public void onClick(View v) { showReportBugDialog(); }
                });

        // 6. Sobre & Apoio (Pix)
        TweakBridgeController.TweakStatus tw = TweakBridgeController.inspect(this);
        addCardRow(root, "Sobre & Apoiar (Pix)",
                "Omnia Optimizer v7.0 · " + (tw.installed ? ("Port Tweak " + tw.version) : "Standalone"),
                new View.OnClickListener() {
                    @Override public void onClick(View v) { showAboutDialog(); }
                });

        setContentView(scroll);
    }

    private void addCardRow(LinearLayout parent, String title, String subtitle, View.OnClickListener listener) {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_hud_card);
        card.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (14 * d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * d);
        card.setLayoutParams(lp);
        card.setClickable(true);
        card.setOnClickListener(listener);

        TextView tvT = new TextView(this);
        tvT.setText(title);
        tvT.setTextSize(15f);
        tvT.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tvT.setTextColor(OmniaTheme.color(this, R.color.omnia_text_primary));
        card.addView(tvT);

        TextView tvS = new TextView(this);
        tvS.setText(subtitle);
        tvS.setTextSize(12.5f);
        tvS.setTextColor(OmniaTheme.color(this, R.color.omnia_text_secondary));
        tvS.setPadding(0, (int) (3 * d), 0, 0);
        card.addView(tvS);

        parent.addView(card);
    }

    private void showLookAndFeelDialog() {
        String[] opts = new String[] {
                "Tema: Seguir sistema",
                "Tema: Claro",
                "Tema: Escuro",
                "Idioma: Português (BR)",
                "Idioma: English",
                "Idioma: Seguir sistema",
                "Alternar vibração háptica (" + (OmniaPrefs.isHapticsEnabled(this) ? "ON" : "OFF") + ")"
        };
        new AlertDialog.Builder(this)
                .setTitle("Look & Feel")
                .setItems(opts, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) OmniaPrefs.setThemeMode(SettingsActivity.this, OmniaPrefs.THEME_SYSTEM);
                        else if (which == 1) OmniaPrefs.setThemeMode(SettingsActivity.this, OmniaPrefs.THEME_LIGHT);
                        else if (which == 2) OmniaPrefs.setThemeMode(SettingsActivity.this, OmniaPrefs.THEME_DARK);
                        else if (which == 3) OmniaPrefs.setLanguage(SettingsActivity.this, OmniaPrefs.LANG_PT);
                        else if (which == 4) OmniaPrefs.setLanguage(SettingsActivity.this, OmniaPrefs.LANG_EN);
                        else if (which == 5) OmniaPrefs.setLanguage(SettingsActivity.this, OmniaPrefs.LANG_SYSTEM);
                        else if (which == 6) OmniaPrefs.setHapticsEnabled(SettingsActivity.this, !OmniaPrefs.isHapticsEnabled(SettingsActivity.this));
                        Toast.makeText(SettingsActivity.this, "Preferência salva! Reabra o app se mudar tema/idioma.", Toast.LENGTH_SHORT).show();
                        recreate();
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showAutoUpdateDialog() {
        final boolean current = OmniaPrefs.isAutoUpdateEnabled(this);
        new AlertDialog.Builder(this)
                .setTitle("Atualização automática")
                .setMessage("Estado atual: " + (current ? "Verificação automática ATIVA" : "Verificação manual") + "\nCanal: Estável (GitHub)")
                .setPositiveButton(current ? "Desativar" : "Ativar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        OmniaPrefs.setAutoUpdateEnabled(SettingsActivity.this, !current);
                        buildUi();
                    }
                })
                .setNeutralButton("Abrir GitHub", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(OmniaPrefs.GITHUB_RELEASES_URL)));
                        } catch (Throwable ignored) {}
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showLogsDialog() {
        String logs = OmniaLogger.readRecentLogs(this);
        new AlertDialog.Builder(this)
                .setTitle("Logs & Histórico de Falhas")
                .setMessage(logs)
                .setPositiveButton("Exportar .ZIP", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        shareBugReport("Exportação manual de logs e configuração");
                    }
                })
                .setNeutralButton("Limpar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        OmniaLogger.clearLogs(SettingsActivity.this);
                        Toast.makeText(SettingsActivity.this, "Logs limpos.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }

    private void showReportBugDialog() {
        final EditText et = new EditText(this);
        et.setHint("Descreva brevemente o que aconteceu...");
        et.setMinLines(3);
        new AlertDialog.Builder(this)
                .setTitle("Reportar problema")
                .setMessage("O app anexará automaticamente os logs internos, versão, modelo e estado das permissões (sem dados pessoais).")
                .setView(et)
                .setPositiveButton("Gerar & Enviar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        shareBugReport(et.getText().toString());
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void shareBugReport(String desc) {
        try {
            File zip = OmniaLogger.buildBugReportZip(this, desc);
            Uri uri = BackupFileProvider.getUriForFile(zip);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/zip");
            send.putExtra(Intent.EXTRA_EMAIL, new String[] { OmniaPrefs.SUPPORT_EMAIL });
            send.putExtra(Intent.EXTRA_SUBJECT, "Omnia Optimizer v7.0 - Bug Report");
            send.putExtra(Intent.EXTRA_TEXT, desc != null ? desc : "");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "Enviar relatório de problema"));
        } catch (Throwable e) {
            Toast.makeText(this, "Erro ao gerar pacote: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showAboutDialog() {
        final String pix = OmniaPrefs.getPixKey(this);
        TweakBridgeController.TweakStatus tw = TweakBridgeController.inspect(this);
        String msg = "Omnia Optimizer — Galaxy Universal Edition\n"
                + "Versão: 7.0 (code 13)\n"
                + "Ecossistema: " + (tw.installed ? ("Omnia + Port Tweak " + tw.version) : "Omnia Standalone") + "\n\n"
                + "Gostou do projeto? Você pode apoiar o desenvolvimento via Pix:\n"
                + "Chave Pix: " + pix;

        new AlertDialog.Builder(this)
                .setTitle("Sobre o Omnia Optimizer")
                .setMessage(msg)
                .setPositiveButton("Copiar chave Pix", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("Chave Pix Omnia", pix));
                            Toast.makeText(SettingsActivity.this, "Chave Pix copiada!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Fechar", null)
                .show();
    }
}
