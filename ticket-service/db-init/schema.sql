CREATE TABLE tickets (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         description VARCHAR(600),
                         notes VARCHAR(1000),
                         assignee VARCHAR(50),
                         ticket_date TIMESTAMPTZ,
                         priority_type VARCHAR(20),
                         ticket_status VARCHAR(20),
                         created_at TIMESTAMPTZ,
                         updated_at TIMESTAMPTZ
);

CREATE TABLE outbox_events (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               aggregate_type VARCHAR(255) NOT NULL,
                               aggregate_id VARCHAR(255) NOT NULL,
                               event_type VARCHAR(255) NOT NULL,
                               payload JSONB NOT NULL,

    -- B3 Trace
                               trace_id VARCHAR(32) NOT NULL,
                               span_id VARCHAR(16) NOT NULL,
                               sampled BOOLEAN NOT NULL DEFAULT TRUE,

                               db_committed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE outbox_events REPLICA IDENTITY FULL;

