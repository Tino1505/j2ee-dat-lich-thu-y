ALTER TABLE dbo.appointments ADD payment_status VARCHAR(20) NOT NULL CONSTRAINT DF_appointment_payment DEFAULT 'UNPAID';
GO
ALTER TABLE dbo.orders ADD paid_at DATETIME2(0) NULL, refunded_at DATETIME2(0) NULL, refund_reason NVARCHAR(255) NULL;
GO
UPDATE dbo.orders SET paid_at=COALESCE(delivered_at,completed_at,updated_at) WHERE payment_status IN ('PAID','REFUNDED');
GO
UPDATE dbo.orders SET refunded_at=updated_at WHERE payment_status='REFUNDED';
GO
CREATE INDEX IX_order_paid_at ON dbo.orders(paid_at);
GO
ALTER TABLE dbo.appointments ADD CONSTRAINT CK_appointment_payment_status CHECK(payment_status IN ('UNPAID','PAID','REFUNDED'));
GO
ALTER TABLE dbo.clinic_receipts ADD CONSTRAINT FK_receipt_received_by FOREIGN KEY(received_by) REFERENCES dbo.users(id);
GO
ALTER TABLE dbo.medical_record_revisions ADD CONSTRAINT FK_revision_author FOREIGN KEY(author_id) REFERENCES dbo.doctor_profiles(id);
GO
