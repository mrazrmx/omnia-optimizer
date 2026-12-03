package com.omnia.optimizer;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings Tile: Alterna Taxa de Tela entre 60 Hz e 120 Hz adaptativo. */
public class QuickTileRefreshHzService extends TileService {
    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        new Thread(new Runnable() {
            @Override public void run() {
                SystemTweaksController.SystemState st = SystemTweaksController.readLocalState(QuickTileRefreshHzService.this);
                boolean to60 = st.peakRefreshHz > 90f;
                String cmd = to60
                        ? "settings put system refresh_rate_mode 0; settings put system peak_refresh_rate 60.0"
                        : "settings put system refresh_rate_mode 1; settings put system peak_refresh_rate 120.0";
                ShizukuBridge.exec(QuickTileRefreshHzService.this, cmd, 8000L);
                updateTile();
            }
        }).start();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        SystemTweaksController.SystemState st = SystemTweaksController.readLocalState(this);
        boolean is120 = st.peakRefreshHz > 90f;
        tile.setLabel(is120 ? "Tela 120 Hz" : "Tela 60 Hz");
        tile.setState(is120 ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
