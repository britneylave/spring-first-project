package com.britneylave.repository;

import com.britneylave.jooq.tables.records.SlotsRecord;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.britneylave.jooq.tables.Slots.SLOTS;

@Repository
public class SlotRepository {

    private final DSLContext dsl;

    public SlotRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public List<SlotsRecord> findAvailable(
            String postcode, OffsetDateTime startTime, OffsetDateTime endTime, OffsetDateTime edgeCaseTime) {
        return dsl.selectFrom(SLOTS)
                .where(SLOTS.POSTCODE.eq(postcode))
                .and(SLOTS.START_AT.ge(startTime))
                .and(SLOTS.START_AT.lt(endTime))
                .and(SLOTS.START_AT.gt(edgeCaseTime))
                .and(SLOTS.REMAINING_CAPACITY.gt(0))
                .orderBy(SLOTS.START_AT.asc())
                .fetch();
    }

    public Optional<SlotsRecord> findById(UUID slotId) {
        return dsl.selectFrom(SLOTS)
                .where(SLOTS.SLOT_ID.eq(slotId))
                .fetchOptional();
    }

    public SlotsRecord updateCapacity(UUID slotId, boolean isIncrement) {
        var newCapacity = isIncrement ? SLOTS.REMAINING_CAPACITY.plus(1) :
                SLOTS.REMAINING_CAPACITY.minus(1);
        var slotGuard = isIncrement ? SLOTS.REMAINING_CAPACITY.lt(SLOTS.TOTAL_CAPACITY) :
                SLOTS.REMAINING_CAPACITY.gt(0);
        return dsl.update(SLOTS)
                .set(SLOTS.REMAINING_CAPACITY, newCapacity)
                .where(SLOTS.SLOT_ID.eq(slotId))
                .and(slotGuard)
                .returning()
                .fetchOptional()
                .orElseThrow(() -> new IllegalStateException(
                        isIncrement ? "Failed to release slot"
                        : "Slot is full"));
    }
}

