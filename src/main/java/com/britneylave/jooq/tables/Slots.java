package com.britneylave.jooq.tables;

import com.britneylave.jooq.tables.records.SlotsRecord;
import org.jooq.TableField;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;
import org.jooq.impl.TableImpl;

import java.time.OffsetDateTime;
import java.util.UUID;

public class Slots extends TableImpl<SlotsRecord> {

    public static final Slots SLOTS = new Slots();

    public final TableField<SlotsRecord, UUID> SLOT_ID = createField(DSL.name("slot_id"), SQLDataType.UUID, this);
    public final TableField<SlotsRecord, OffsetDateTime> START_AT = createField(DSL.name("start_at"), SQLDataType.TIMESTAMPWITHTIMEZONE, this);
    public final TableField<SlotsRecord, String> POSTCODE = createField(DSL.name("postcode"), SQLDataType.VARCHAR(16), this);
    public final TableField<SlotsRecord, Integer> REMAINING_CAPACITY = createField(DSL.name("remaining_capacity"), SQLDataType.INTEGER, this);
    public final TableField<SlotsRecord, Integer> TOTAL_CAPACITY = createField(DSL.name("total_capacity"), SQLDataType.INTEGER.nullable(false), this);

    public Slots() {
        super(DSL.name("slots"));
    }

    @Override
    public Class<SlotsRecord> getRecordType() {
        return SlotsRecord.class;
    }
}
