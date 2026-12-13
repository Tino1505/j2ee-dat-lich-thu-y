ALTER TABLE dbo.appointments ADD version BIGINT NOT NULL CONSTRAINT DF_appointments_version DEFAULT 0;
GO
ALTER TABLE dbo.orders ADD version BIGINT NOT NULL CONSTRAINT DF_orders_version DEFAULT 0;
GO
ALTER TABLE dbo.medical_records ADD version BIGINT NOT NULL CONSTRAINT DF_medical_records_version DEFAULT 0;
GO
ALTER TABLE dbo.products ADD version BIGINT NOT NULL CONSTRAINT DF_products_version DEFAULT 0;
GO
ALTER TABLE dbo.doctor_schedules ADD version BIGINT NOT NULL CONSTRAINT DF_doctor_schedules_version DEFAULT 0;
GO
ALTER TABLE dbo.users ADD version BIGINT NOT NULL CONSTRAINT DF_users_version DEFAULT 0;
GO
ALTER TABLE dbo.appointments ADD checked_in_at DATETIME2(0) NULL, paid_at DATETIME2(0) NULL;
GO
ALTER TABLE dbo.appointments DROP CONSTRAINT CK_appointments_status;
GO
ALTER TABLE dbo.appointments ADD CONSTRAINT CK_appointments_status CHECK (status IN ('PENDING','CONFIRMED','CHECKED_IN','IN_PROGRESS','COMPLETED','CANCELLED','NO_SHOW'));
GO
ALTER TABLE dbo.medical_records ADD finalized BIT NOT NULL CONSTRAINT DF_medical_finalized DEFAULT 0, finalized_at DATETIME2(0) NULL;
GO
UPDATE dbo.medical_records SET finalized=1, finalized_at=updated_at;
GO
CREATE TABLE dbo.audit_events (id BIGINT IDENTITY PRIMARY KEY, action VARCHAR(80) NOT NULL, target_type VARCHAR(80) NOT NULL, target_id BIGINT NULL, actor_id BIGINT NULL, detail NVARCHAR(500) NULL, created_at DATETIME2(0) NOT NULL, updated_at DATETIME2(0) NOT NULL);
GO
CREATE TABLE dbo.medical_record_revisions (id BIGINT IDENTITY PRIMARY KEY, record_id BIGINT NOT NULL, author_id BIGINT NOT NULL, reason NVARCHAR(255) NOT NULL, snapshot NVARCHAR(6000) NOT NULL, created_at DATETIME2(0) NOT NULL, updated_at DATETIME2(0) NOT NULL, CONSTRAINT FK_revision_record FOREIGN KEY(record_id) REFERENCES dbo.medical_records(id));
GO
CREATE TABLE dbo.clinic_receipts (id BIGINT IDENTITY PRIMARY KEY, appointment_id BIGINT NOT NULL UNIQUE, received_by BIGINT NOT NULL, amount DECIMAL(18,2) NOT NULL, refunded_at DATETIME2(0) NULL, refund_reason NVARCHAR(255) NULL, created_at DATETIME2(0) NOT NULL, updated_at DATETIME2(0) NOT NULL, CONSTRAINT FK_receipt_appointment FOREIGN KEY(appointment_id) REFERENCES dbo.appointments(id), CONSTRAINT CK_receipt_amount CHECK(amount>=0));
GO
CREATE INDEX IX_audit_target ON dbo.audit_events(target_type,target_id);
GO
CREATE INDEX IX_appointment_paid_at ON dbo.appointments(paid_at);
GO
