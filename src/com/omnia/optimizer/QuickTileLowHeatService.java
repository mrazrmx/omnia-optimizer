package com.omnia.optimizer;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** Quick Settings Tile: Perfil Leve (sem_low_heat_mode). */
public class QuickTileLowHeatService extends TileService {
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
                SystemTweaksController.toggleLowHeatMode(QuickTileLowHeatService.this);
                updateTile();
            }
        }).start();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        SystemTweaksController.SystemState st = SystemTweaksController.readLocalState(this);
        tile.setLabel("Perfil Leve");
        tile.setState(st.lowHeatActive ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
