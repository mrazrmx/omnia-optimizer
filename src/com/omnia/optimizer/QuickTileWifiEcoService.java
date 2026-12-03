package com.omnia.optimizer;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings Tile: Wi-Fi Economico (corta scans Wi-Fi/BLE e watchdog em 2o plano). */
public class QuickTileWifiEcoService extends TileService {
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
                SystemTweaksController.toggleWifiEco(QuickTileWifiEcoService.this);
                updateTile();
            }
        }).start();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        SystemTweaksController.SystemState st = SystemTweaksController.readLocalState(this);
        tile.setLabel("Wi-Fi Eco");
        tile.setState(st.wifiEcoActive ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
