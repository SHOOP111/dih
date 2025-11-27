package com.warlordreign;

import org.bukkit.scheduler.BukkitTask;
import java.util.UUID;

public class SlaveData {
    private final UUID slaveId;
    private UUID masterId;
    private boolean isDowned;
    private long downedTimestamp;
    private BukkitTask bleedOutTask;

    public SlaveData(UUID slaveId) {
        this.slaveId = slaveId;
        this.isDowned = false;
    }

    public UUID getSlaveId() {
        return slaveId;
    }

    public UUID getMasterId() {
        return masterId;
    }

    public void setMasterId(UUID masterId) {
        this.masterId = masterId;
    }

    public boolean isDowned() {
        return isDowned;
    }

    public void setDowned(boolean downed) {
        isDowned = downed;
        if (downed) {
            this.downedTimestamp = System.currentTimeMillis();
        } else {
            this.downedTimestamp = 0;
            if (bleedOutTask != null && !bleedOutTask.isCancelled()) {
                bleedOutTask.cancel();
                bleedOutTask = null;
            }
        }
    }

    public long getDownedTimestamp() {
        return downedTimestamp;
    }

    public boolean isEnslaved() {
        return masterId != null;
    }

    public BukkitTask getBleedOutTask() {
        return bleedOutTask;
    }

    public void setBleedOutTask(BukkitTask bleedOutTask) {
        if (this.bleedOutTask != null && !this.bleedOutTask.isCancelled()) {
            this.bleedOutTask.cancel();
        }
        this.bleedOutTask = bleedOutTask;
    }
}
