CREATE TABLE IF NOT EXISTS test_results (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    run_id      TEXT        NOT NULL,
    test_name   TEXT        NOT NULL,
    status      TEXT        NOT NULL,
    duration_ms BIGINT      NOT NULL,
    finished_at TIMESTAMPTZ NOT NULL DEFAULT now()
);