package com.britneylave.jooq.tables.records;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.britneylave.jooq.tables.Slots;
import org.jooq.impl.TableRecordImpl;

public class SlotsRecord extends TableRecordImpl<SlotsRecord> {
    private UUID slotId;
    private String postcode;
    private String warehouseCode;
    private OffsetDateTime startAt;
    private OffsetDateTime endAt;
    private Integer totalCapacity;
    private Integer remainingCapacity;

    public SlotsRecord() {
        super(Slots.SLOTS);
    }

    public UUID getSlotId() { return slotId; }
    public void setSlotId(UUID slotId) { this.slotId = slotId; }

    public String getPostcode() { return postcode; }
    public void setPostcode(String postcode) { this.postcode = postcode; }

    public String getWarehouseCode() { return warehouseCode; }
    public void setWarehouseCode(String warehouseCode) { this.warehouseCode = warehouseCode; }

    public OffsetDateTime getStartAt() { return startAt; }
    public void setStartAt(OffsetDateTime startAt) { this.startAt = startAt; }

    public OffsetDateTime getEndAt() { return endAt; }
    public void setEndAt(OffsetDateTime endAt) { this.endAt = endAt; }

    public Integer getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(Integer totalCapacity) { this.totalCapacity = totalCapacity; }

    public Integer getRemainingCapacity() { return remainingCapacity; }
    public void setRemainingCapacity(Integer remainingCapacity) { this.remainingCapacity = remainingCapacity; }
}

