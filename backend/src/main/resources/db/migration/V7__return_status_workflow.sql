-- Widen return_refunds.status for full return/refund lifecycle stages and normalize legacy REQUESTED to PENDING
ALTER TABLE return_refunds MODIFY COLUMN status VARCHAR(50) NOT NULL DEFAULT 'PENDING';
UPDATE return_refunds SET status = 'PENDING' WHERE status = 'REQUESTED';
