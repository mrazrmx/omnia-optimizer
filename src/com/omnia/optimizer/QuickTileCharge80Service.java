package com.omnia.optimizer;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings Tile: Protecao de Carga 80% (protect_battery). */
public class QuickTileCharge80Service extends TileService {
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
                SystemTweaksController.toggleProtectBattery(QuickTileCharge80Service.this);
                updateTile();
            }
        }).start();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        SystemTweaksController.SystemState st = SystemTweaksController.readLocalState(this);
        tile.setLabel("Carga 80%");
        tile.setState(st.protectBatteryMode > 0 ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
