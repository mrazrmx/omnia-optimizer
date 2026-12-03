package com.omnia.optimizer;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Modulo "Analisar com IA" (Item 2 - v7.0).
 * Gera resumo forense compacto, copia o Prompt Mestre para a area de transferencia
 * e abre Gemini, ChatGPT ou Claude com o arquivo anexado (ou fallback web).
 */
public final class AiDiagnosisController {

    public static final String TARGET_GEMINI = "gemini";
    public static final String TARGET_CHATGPT = "chatgpt";
    public static final String TARGET_CLAUDE = "claude";

    private AiDiagnosisController() {}

    public static String buildMasterPrompt(Context ctx) {
        if (OmniaPrefs.isEnglish(ctx)) {
            return "You are an Android/One UI battery & performance forensic specialist. "
                    + "Analyze the attached Omnia Optimizer diagnostic report and tell me clearly:\n"
                    + "1) What is GOOD in my current setup/battery cycle\n"
                    + "2) What is BAD or draining battery abnormally (screen-on vs screen-off)\n"
                    + "3) Top culprits (apps, wakelocks, radio, background services)\n"
                    + "4) Exact step-by-step recommendations I should apply in Omnia Optimizer.\n"
                    + "Be concise, objective and avoid generic tips.";
        }
        return "Você é um especialista forense em bateria e desempenho Android/One UI. "
                + "Analise o relatório diagnóstico do Omnia Optimizer em anexo e me responda de forma direta:\n"
                + "1) O que está BOM no meu aparelho/ciclo atual\n"
                + "2) O que está RUIM ou drenando bateria fora do normal (tela ligada vs tela apagada)\n"
                + "3) Principais vilões (apps, wakelocks, sinal/Wi-Fi, serviços em 2º plano)\n"
                + "4) Recomendações práticas e exatas do que ajustar no Omnia Optimizer.\n"
                + "Seja objetivo, sem dicas genéricas.";
    }

    public static File generateDiagnosticFile(Context ctx) throws Exception {
        File dir = new File(ctx.getCacheDir(), "ai_diag");
        if (!dir.exists()) dir.mkdirs();
        String ts = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
        File out = new File(dir, "omnia-diagnostico-" + ts + ".txt");

        SystemTweaksController.SystemState st = SystemTweaksController.readLocalState(ctx);
        OneUi6CleanerController.Overview ov = OneUi6CleanerController.inspect(ctx);
        TweakBridgeController.TweakStatus tw = TweakBridgeController.inspect(ctx);
        List<CycleData> cycles = CycleData.loadAllCycles();

        StringBuilder sb = new StringBuilder();
        sb.append("=== OMNIA OPTIMIZER v7.0 — DIAGNOSTICO FORENSE ===\n");
        sb.append("Data: ").append(ts).append("\n");
        sb.append("Aparelho: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
                .append(" (").append(Build.DEVICE).append(")\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Build: ").append(Build.DISPLAY).append("\n");
        sb.append("Ecossistema Port Tweak: ").append(tw.installed ? ("ATIVO " + tw.version) : "Nao instalado").append("\n\n");

        sb.append("=== AJUSTES ATUAIS ===\n");
        sb.append("Perfil Leve: ").append(st.lowHeatActive ? "ON" : "OFF").append("\n");
        sb.append("Carga Max 80%: ").append(st.protectBatteryMode > 0 ? "ON" : "OFF").append("\n");
        sb.append("Wi-Fi Economico: ").append(st.wifiEcoActive ? "ON" : "OFF").append("\n");
        sb.append("Rede: ").append(st.networkHas5gNr ? "5G" : "4G/LTE").append("\n");
        sb.append("Taxa de Tela: ").append(String.format(Locale.US, "%.0f -> %.0f Hz", st.minRefreshHz, st.peakRefreshHz)).append("\n");
        sb.append("AOD: ").append(!st.aodEnabled ? "OFF" : (st.aodTapToShow ? "Toque" : "Sempre")).append("\n");
        sb.append("Congelar 2o plano (Freezer): ").append(st.cachedAppsFreezer).append("\n");
        sb.append("Enxugamento One UI 6: ").append(ov.summaryLine()).append("\n");
        for (OneUi6CleanerController.GroupState gs : ov.groups) {
            sb.append("  - ").append(gs.spec.title).append(": ").append(gs.badgeText()).append("\n");
        }
        sb.append("\n");

        sb.append("=== CICLOS DE BATERIA RECENTES (").append(cycles.size()).append(" salvos) ===\n");
        int start = Math.max(0, cycles.size() - 5);
        for (int i = cycles.size() - 1; i >= start; i--) {
            CycleData c = cycles.get(i);
            sb.append(String.format(Locale.US,
                    "- [%s] SOT: %.2fh | Off: %.2fh | On: %.1f mAh/h | Off: %.1f mAh/h | DeepSleep: %.0f%% | Temp: %.1fC | TopApp: %s (%.0f mAh) | Wakelocks: %.0fs | Nota: %s\n",
                    c.id != null ? c.id : String.valueOf(c.timestamp),
                    c.screenOnSeconds / 3600.0, c.screenOffSeconds / 3600.0, c.rateOnMahH, c.rateOffMahH,
                    c.deepSleepPercent, c.batteryTempC,
                    c.topApp != null ? c.topApp : "-", c.topAppMah, c.wakelockSeconds,
                    c.userContext != null ? c.userContext : ""));
        }

        FileWriter fw = new FileWriter(out, false);
        fw.write(sb.toString());
        fw.close();
        return out;
    }

    public static void launchAiAnalysis(Context ctx, String target) {
        try {
            File diagFile = generateDiagnosticFile(ctx);
            String prompt = buildMasterPrompt(ctx);

            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Omnia AI Prompt", prompt));
            }

            String pkg = null;
            String webUrl = "https://gemini.google.com/";
            String label = "Gemini";
            if (TARGET_GEMINI.equals(target)) {
                pkg = "com.google.android.apps.bard";
                webUrl = "https://gemini.google.com/";
                label = "Gemini";
            } else if (TARGET_CHATGPT.equals(target)) {
                pkg = "com.openai.chatgpt";
                webUrl = "https://chatgpt.com/";
                label = "ChatGPT";
            } else if (TARGET_CLAUDE.equals(target)) {
                pkg = "com.anthropic.claude";
                webUrl = "https://claude.ai/";
                label = "Claude";
            }

            Uri uri = BackupFileProvider.getUriForFile(diagFile);
            if (pkg != null && isPackageInstalled(ctx, pkg)) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.setPackage(pkg);
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.putExtra(Intent.EXTRA_TEXT, prompt);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                Toast.makeText(ctx, "Prompt copiado! Abrindo " + label + " com o diagnóstico...", Toast.LENGTH_LONG).show();
                ctx.startActivity(share);
            } else {
                // Fallback: abre o seletor de compartilhamento ou a versao web com o prompt ja copiado
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.putExtra(Intent.EXTRA_TEXT, prompt);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                Toast.makeText(ctx, "Prompt copiado! Selecione " + label + " ou cole em " + webUrl, Toast.LENGTH_LONG).show();
                ctx.startActivity(Intent.createChooser(share, "Enviar diagnóstico para " + label));
            }
            OmniaLogger.logEvent(ctx, "AI", "Diagnóstico gerado e enviado para " + label);
        } catch (Throwable e) {
            OmniaLogger.recordCrash(ctx, "AiDiagnosis", e);
            Toast.makeText(ctx, "Erro ao gerar diagnóstico: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static boolean isPackageInstalled(Context ctx, String pkg) {
        try {
            ctx.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }
}
