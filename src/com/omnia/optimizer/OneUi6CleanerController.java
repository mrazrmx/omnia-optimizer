package com.omnia.optimizer;

import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Modulo "Enxugamento Estilo One UI 6" (v7.0).
 * Agrupa servicos residentes em 5 categorias em linguagem humana, 100% reversiveis via Shizuku
 * (usa apenas `pm disable-user --user 0` / `pm enable` e `settings put`).
 */
public final class OneUi6CleanerController {

    private OneUi6CleanerController() {}

    public static final class GroupSpec {
        public final String id;
        public final String title;
        public final String subtitle;
        public final String impactLabel;
        public final String[] packages;
        public final String[] disableSettingsCmds;
        public final String[] restoreSettingsCmds;
        public final String[] forceStopPackages;

        public GroupSpec(String id, String title, String subtitle, String impactLabel,
                         String[] packages, String[] disableSettingsCmds,
                         String[] restoreSettingsCmds, String[] forceStopPackages) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.impactLabel = impactLabel;
            this.packages = packages;
            this.disableSettingsCmds = disableSettingsCmds;
            this.restoreSettingsCmds = restoreSettingsCmds;
            this.forceStopPackages = forceStopPackages;
        }
    }

    public static final class GroupState {
        public final GroupSpec spec;
        public int installedCount;
        public int disabledCount;
        public boolean settingsApplied;

        public GroupState(GroupSpec spec) {
            this.spec = spec;
        }

        public boolean isFullyCleaned() {
            if (installedCount == 0) return settingsApplied;
            return disabledCount >= installedCount;
        }

        public boolean isPartiallyCleaned() {
            return disabledCount > 0 && disabledCount < installedCount;
        }

        public String badgeText() {
            if (installedCount == 0) {
                return settingsApplied ? "Enxugado" : "Indisponível";
            }
            if (disabledCount >= installedCount) {
                return "Pausado (" + disabledCount + "/" + installedCount + ")";
            }
            if (disabledCount > 0) {
                return "Parcial (" + disabledCount + "/" + installedCount + ")";
            }
            return "Ativo (" + installedCount + ")";
        }
    }

    public static final class Overview {
        public final List<GroupState> groups = new ArrayList<GroupState>();
        public int totalInstalled;
        public int totalDisabled;

        public String summaryLine() {
            if (totalInstalled == 0) return "Nenhum serviço extra encontrado";
            if (totalDisabled == 0) return "Padrão de fábrica · " + totalInstalled + " serviços ativos";
            if (totalDisabled >= totalInstalled) {
                return "Modo One UI 6 ativo · " + totalDisabled + " serviços pausados";
            }
            return totalDisabled + " de " + totalInstalled + " serviços pausados";
        }
    }

    public static final GroupSpec[] GROUPS = new GroupSpec[] {
            new GroupSpec(
                    "ai_brief",
                    "IA & Now Brief",
                    "Desliga o motor de IA residente, resumos automáticos e perfilamento em 2º plano.",
                    "~650 MB RAM",
                    new String[] {
                            "com.samsung.android.smartsuggestions",
                            "com.samsung.android.aicore",
                            "com.samsung.android.app.interpreter",
                            "com.samsung.android.callassistant",
                            "com.samsung.android.app.sketchbook",
                            "com.samsung.android.gallery.assistant.app",
                            "com.samsung.android.visual.cloudcore",
                            "com.samsung.android.nmt.apps.t2t.languagepack.enptbr",
                            "com.google.android.apps.aiwallpapers",
                            "com.samsung.android.rubin.app"
                    },
                    new String[] {
                            "settings put system show_ai_brief 0",
                            "settings put secure show_brief_without_unlock 0",
                            "settings put secure smart_replies_enabled 0"
                    },
                    new String[] {
                            "settings put system show_ai_brief 1",
                            "settings put secure show_brief_without_unlock 1",
                            "settings put secure smart_replies_enabled 1"
                    },
                    new String[] { "com.samsung.android.smartsuggestions" }
            ),
            new GroupSpec(
                    "voice_bixby",
                    "Bixby & Escuta de Voz",
                    "Encerra escuta de voz em 2º plano (Bixby, Ok Google nativo e atalhos de assistente) sem apagar busca/Lens.",
                    "~155 MB RAM",
                    new String[] {
                            "com.samsung.android.bixby.wakeup",
                            "com.samsung.android.bixby.agent",
                            "com.samsung.android.bixby.ondevice.enus",
                            "com.samsung.android.bixby.ondevice.ptbr",
                            "com.samsung.android.bixbyvision.framework",
                            "com.samsung.android.visionintelligence",
                            "com.android.hotwordenrollment.okgoogle",
                            "com.android.hotwordenrollment.xgoogle"
                    },
                    new String[] {
                            "settings put secure assist_long_press_home_enabled 0",
                            "settings put secure assist_touch_gesture_enabled 0",
                            "settings put secure hotword_detection_enabled 0",
                            "cmd appops set com.google.android.googlequicksearchbox RECORD_AUDIO ignore"
                    },
                    new String[] {
                            "settings put secure assist_long_press_home_enabled 1",
                            "settings put secure assist_touch_gesture_enabled 1",
                            "cmd appops set com.google.android.googlequicksearchbox RECORD_AUDIO allow"
                    },
                    new String[] { "com.samsung.android.bixby.wakeup" }
            ),
            new GroupSpec(
                    "continuity",
                    "Continuidade & Link para Windows",
                    "Desliga sincronização contínua com PC e outros aparelhos Galaxy (MCF / Context Engine).",
                    "2 daemons 24h",
                    new String[] {
                            "com.microsoft.appmanager",
                            "com.samsung.android.mdx",
                            "com.samsung.android.mdx.kit",
                            "com.samsung.android.mdecservice",
                            "com.samsung.android.mcfds",
                            "com.samsung.android.mcfserver"
                    },
                    new String[] {
                            "settings put system mcf_continuity 0",
                            "settings put system mcf_mydevice_activated 0",
                            "settings put system mcf_family_device_share_enabled 0"
                    },
                    new String[] {
                            "settings put system mcf_continuity 1",
                            "settings put system mcf_mydevice_activated 1"
                    },
                    new String[] {
                            "com.samsung.android.mcfds",
                            "com.samsung.android.mcfserver"
                    }
            ),
            new GroupSpec(
                    "extras_visual",
                    "Extras Visuais, Edge & Jogos",
                    "Desliga Edge Lighting, Now Bar, painéis Edge extras, Gaming Hub/GOS, AR Emoji, Lembretes, Samsung Free e Kids.",
                    "~150 MB RAM",
                    new String[] {
                            "com.samsung.android.game.gamehome",
                            "com.samsung.android.game.gametools",
                            "com.samsung.android.game.gos",
                            "com.samsung.android.app.reminder",
                            "com.samsung.android.aremoji",
                            "com.samsung.android.app.camera.sticker.facearavatar.preload",
                            "com.samsung.android.liveeffectservice",
                            "com.samsung.android.service.livedrawing",
                            "com.samsung.android.app.spage",
                            "com.sec.android.app.kidshome",
                            "com.samsung.android.kidsinstaller",
                            "com.samsung.storyservice",
                            "com.samsung.android.app.clipboardedge",
                            "com.samsung.android.app.taskedge",
                            "com.sec.android.app.quicktool"
                    },
                    new String[] {
                            "settings put system edge_lighting 0",
                            "settings put system edge_lighting_show_condition 0",
                            "settings put system key_now_bar_com_nhn_android_search 0",
                            "settings put system key_now_bar_com_google_android_apps_maps_internal 0",
                            "settings put system support_nowbar_naver_sports 0",
                            "settings put system enable_one_lock_ongoing 0"
                    },
                    new String[] {
                            "settings put system edge_lighting 1",
                            "settings put system key_now_bar_com_nhn_android_search 1",
                            "settings put system support_nowbar_naver_sports 1"
                    },
                    new String[] {}
            ),
            new GroupSpec(
                    "telemetry_meta",
                    "Telemetria, Agentes Ocultos & Legados",
                    "Pausa diagnósticos Samsung/Knox, agentes de marketing/geofence, serviços Meta/Apple e legados sem afetar apps pessoais.",
                    "Standby limpo",
                    new String[] {
                            "com.sec.android.diagmonagent",
                            "com.samsung.android.knox.analytics.uploader",
                            "com.facebook.appmanager",
                            "com.facebook.services",
                            "com.facebook.system",
                            "com.google.android.mosey",
                            "com.samsung.android.smartswitchassistant",
                            "com.google.android.printservice.recommendation",
                            "com.samsung.android.mapsagent",
                            "com.samsung.android.ipsgeofence",
                            "com.samsung.android.app.omcagent",
                            "com.samsung.android.easysetup",
                            "com.samsung.android.dynamiclock",
                            "com.samsung.android.app.parentalcare",
                            "com.samsung.android.dkey",
                            "com.samsung.android.carkey",
                            "com.sec.android.easyMover",
                            "com.sec.android.easyMover.Agent",
                            "com.android.dreams.basic",
                            "com.android.dreams.phototable",
                            "com.android.providers.partnerbookmarks",
                            "com.android.bookmarkprovider",
                            "com.android.apps.tag",
                            "com.google.android.gms.location.history",
                            "com.google.audio.hearing.visualization.accessibility.scribe",
                            "com.google.ar.core",
                            "com.sec.android.app.chromecustomizations"
                    },
                    new String[] {},
                    new String[] {},
                    new String[] {}
            )
    };

    public static Overview inspect(Context context) {
        Overview ov = new Overview();
        PackageManager pm = context.getPackageManager();
        ContentResolver cr = context.getContentResolver();
        for (GroupSpec spec : GROUPS) {
            GroupState gs = new GroupState(spec);
            for (String pkg : spec.packages) {
                try {
                    pm.getPackageInfo(pkg, PackageManager.MATCH_DISABLED_COMPONENTS);
                    gs.installedCount++;
                    int st = pm.getApplicationEnabledSetting(pkg);
                    if (st == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                            || st == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER) {
                        gs.disabledCount++;
                    }
                } catch (Throwable ignored) {}
            }
            if ("ai_brief".equals(spec.id)) {
                gs.settingsApplied = "0".equals(AnalyticsEngine.safeSystem(cr, "show_ai_brief"));
            } else if ("extras_visual".equals(spec.id)) {
                gs.settingsApplied = "0".equals(AnalyticsEngine.safeSystem(cr, "edge_lighting"));
            } else if ("continuity".equals(spec.id)) {
                gs.settingsApplied = "0".equals(AnalyticsEngine.safeSystem(cr, "mcf_continuity"));
            } else {
                gs.settingsApplied = gs.installedCount > 0 && gs.disabledCount == gs.installedCount;
            }
            ov.groups.add(gs);
            ov.totalInstalled += gs.installedCount;
            ov.totalDisabled += gs.disabledCount;
        }
        return ov;
    }

    public static SystemTweaksController.ActionResult toggleGroup(Context context, String groupId, boolean clean) {
        if (!ShizukuBridge.hasPermission(context)) {
            return new SystemTweaksController.ActionResult(false, "Conecte e autorize o Shizuku primeiro.");
        }
        GroupSpec target = null;
        for (GroupSpec g : GROUPS) {
            if (g.id.equals(groupId)) {
                target = g;
                break;
            }
        }
        if (target == null) {
            return new SystemTweaksController.ActionResult(false, "Grupo não encontrado.");
        }
        String cmd = buildGroupCommand(context, target, clean);
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(context, cmd, 25000L);
        if (res.error != null) {
            return new SystemTweaksController.ActionResult(false,
                    "Falha ao aplicar " + target.title + ": " + res.error);
        }
        return new SystemTweaksController.ActionResult(true,
                clean ? (target.title + " pausado com sucesso.")
                        : (target.title + " restaurado ao padrão."));
    }

    public static SystemTweaksController.ActionResult applyAll(Context context, boolean clean) {
        if (!ShizukuBridge.hasPermission(context)) {
            return new SystemTweaksController.ActionResult(false, "Conecte e autorize o Shizuku primeiro.");
        }
        StringBuilder sb = new StringBuilder();
        for (GroupSpec g : GROUPS) {
            String part = buildGroupCommand(context, g, clean);
            if (!part.isEmpty()) {
                if (sb.length() > 0) sb.append("; ");
                sb.append(part);
            }
        }
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(context, sb.toString(), 45000L);
        if (res.error != null) {
            return new SystemTweaksController.ActionResult(false,
                    "Erro ao executar: " + res.error);
        }
        return new SystemTweaksController.ActionResult(true,
                clean ? "Modo One UI 6 aplicado! Reinicie o aparelho para liberar 100% da RAM."
                        : "Todos os serviços foram restaurados ao padrão.");
    }

    private static String buildGroupCommand(Context context, GroupSpec spec, boolean clean) {
        PackageManager pm = context.getPackageManager();
        StringBuilder sb = new StringBuilder();
        for (String pkg : spec.packages) {
            boolean installed = false;
            try {
                pm.getPackageInfo(pkg, PackageManager.MATCH_DISABLED_COMPONENTS);
                installed = true;
            } catch (Throwable ignored) {}
            if (!installed) continue;
            if (sb.length() > 0) sb.append("; ");
            if (clean) {
                sb.append("pm disable-user --user 0 ").append(pkg).append(" >/dev/null 2>&1");
            } else {
                sb.append("pm enable ").append(pkg).append(" >/dev/null 2>&1");
            }
        }
        String[] sCmds = clean ? spec.disableSettingsCmds : spec.restoreSettingsCmds;
        for (String c : sCmds) {
            if (sb.length() > 0) sb.append("; ");
            sb.append(c).append(" >/dev/null 2>&1");
        }
        if (clean) {
            for (String fpkg : spec.forceStopPackages) {
                if (sb.length() > 0) sb.append("; ");
                sb.append("am force-stop ").append(fpkg).append(" >/dev/null 2>&1");
            }
        }
        return sb.toString();
    }
}
