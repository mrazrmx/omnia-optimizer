package com.omnia.optimizer;

import android.content.Context;

import java.lang.reflect.Method;

/**
 * Ponte de integracao Omnia Optimizer <-> Port Tweak (Item 5 - "Cerebro + Motor").
 * Detecta automaticamente se o Port Tweak esta ativo no aparelho via props de assinatura
 * sem gerar conflito com os ajustes dinamicos do Omnia.
 */
public final class TweakBridgeController {

    private TweakBridgeController() {}

    public static final class TweakStatus {
        public boolean installed;
        public String version = "";
        public String profile = "";
        public String details = "";
    }

    public static TweakStatus inspect(Context context) {
        TweakStatus st = new TweakStatus();
        String ver = getSysProp("persist.omnia.tweak.version");
        if (ver.isEmpty()) ver = getSysProp("ro.omnia.tweak.version");
        if (ver.isEmpty()) ver = getSysProp("persist.port.tweak.version");
        String prof = getSysProp("persist.omnia.tweak.profile");
        if (prof.isEmpty()) prof = getSysProp("ro.omnia.tweak.profile");

        if (!ver.isEmpty()) {
            st.installed = true;
            st.version = ver;
            st.profile = prof.isEmpty() ? "Motor de baixo nível ativo" : prof;
            st.details = "Ecossistema completo ativo (Omnia + Port Tweak " + ver + "). "
                    + "Boot/kernel/overlays gerenciados pelo Tweak; controles dinâmicos pelo Omnia.";
        } else {
            st.installed = false;
            st.details = "Modo Standalone (somente Omnia). Instale o Port Tweak para adicionar otimizações persistentes de boot, kernel e overlays de sistema.";
        }
        return st;
    }

    private static String getSysProp(String key) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method get = sp.getMethod("get", String.class, String.class);
            Object val = get.invoke(null, key, "");
            return val != null ? val.toString().trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }
}
