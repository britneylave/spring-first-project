    package com.britneylave.jooq.tables;

    import org.jooq.Record;
    import org.jooq.TableField;
    import org.jooq.impl.DSL;
    import org.jooq.impl.SQLDataType;
    import org.jooq.impl.TableImpl;

    import java.time.OffsetDateTime;
    import java.util.UUID;

    public class Bookings extends TableImpl<Record> {

        public static final Bookings BOOKINGS = new Bookings();

        public final TableField<Record, UUID> BOOKING_ID = createField(DSL.name("booking_id"), SQLDataType.UUID, this);
        public final TableField<Record, String> CUSTOMER_ID = createField(DSL.name("customer_id"), SQLDataType.VARCHAR(20), this);
        public final TableField<Record, UUID> ORDER_ID = createField(DSL.name("order_id"), SQLDataType.UUID, this);
        public final TableField<Record, UUID> SLOT_ID = createField(DSL.name("slot_id"), SQLDataType.UUID, this);
        public final TableField<Record, String> STATE = createField(DSL.name("state"), SQLDataType.VARCHAR(20), this);
        public final TableField<Record, OffsetDateTime> START_AT = createField(DSL.name("start_at"), SQLDataType.TIMESTAMPWITHTIMEZONE, this);
        public final TableField<Record, OffsetDateTime> END_AT = createField(DSL.name("end_at"), SQLDataType.TIMESTAMPWITHTIMEZONE, this);

        public Bookings() {
            super(DSL.name("bookings"));
        }
    }

