CREATE SCHEMA IF NOT EXISTS advisor_schema;

-- Advisor sessions for chat and insight generation tracking
CREATE TABLE advisor_schema.advisor_sessions (
    session_id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    session_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    started_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ended_at TIMESTAMP,
    context_data TEXT, -- JSON string with user risk profile, preferences
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_advisor_session_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id),
    CONSTRAINT chk_session_type CHECK (session_type IN ('CHAT', 'MARKET_ANALYSIS', 'PORTFOLIO_REVIEW', 'TRADE_IDEA')),
    CONSTRAINT chk_session_status CHECK (status IN ('ACTIVE', 'COMPLETED', 'EXPIRED'))
);

CREATE INDEX idx_advisor_session_user ON advisor_schema.advisor_sessions(user_id);
CREATE INDEX idx_advisor_session_status ON advisor_schema.advisor_sessions(status);
CREATE INDEX idx_advisor_session_type ON advisor_schema.advisor_sessions(session_type);
CREATE INDEX idx_advisor_session_started ON advisor_schema.advisor_sessions(started_at);

-- Chat messages within advisor sessions
CREATE TABLE advisor_schema.chat_messages (
    message_id UUID PRIMARY KEY,
    session_id UUID NOT NULL,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    tokens_used INTEGER,
    model_used VARCHAR(50),
    confidence_score DECIMAL(3,2),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_chat_message_session FOREIGN KEY (session_id) REFERENCES advisor_schema.advisor_sessions(session_id) ON DELETE CASCADE,
    CONSTRAINT chk_message_role CHECK (role IN ('USER', 'ASSISTANT', 'SYSTEM')),
    CONSTRAINT chk_confidence_score CHECK (confidence_score BETWEEN 0.0 AND 1.0)
);

CREATE INDEX idx_chat_message_session ON advisor_schema.chat_messages(session_id);
CREATE INDEX idx_chat_message_role ON advisor_schema.chat_messages(role);

-- AI-generated insights
CREATE TABLE advisor_schema.insights (
    insight_id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    session_id UUID,
    symbol VARCHAR(10),
    insight_type VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    summary TEXT NOT NULL,
    detailed_analysis TEXT,
    scenarios TEXT, -- JSON array of scenarios
    indicators_data TEXT, -- JSON object with technical indicators
    risk_level VARCHAR(10),
    risk_reasons TEXT, -- JSON array of risk factors
    confidence_score DECIMAL(3,2),
    generated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    disclaimer TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_insight_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id),
    CONSTRAINT fk_insight_session FOREIGN KEY (session_id) REFERENCES advisor_schema.advisor_sessions(session_id),
    CONSTRAINT chk_insight_type CHECK (insight_type IN ('MARKET_SNAPSHOT', 'PORTFOLIO_ANALYSIS', 'TRADE_IDEA', 'RISK_ASSESSMENT', 'DIVERSIFICATION_SUGGESTION', 'REBALANCE_RECOMMENDATION', 'EDUCATIONAL_CONTENT')),
    CONSTRAINT chk_risk_level CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH')),
    CONSTRAINT chk_insight_confidence CHECK (confidence_score BETWEEN 0.0 AND 1.0)
);

CREATE INDEX idx_insight_user ON advisor_schema.insights(user_id);
CREATE INDEX idx_insight_symbol ON advisor_schema.insights(symbol);
CREATE INDEX idx_insight_type ON advisor_schema.insights(insight_type);
CREATE INDEX idx_insight_generated ON advisor_schema.insights(generated_at);
CREATE INDEX idx_insight_expires ON advisor_schema.insights(expires_at);
CREATE INDEX idx_insight_archived ON advisor_schema.insights(is_archived);

-- Alert rules for intelligent notifications
CREATE TABLE advisor_schema.alert_rules (
    rule_id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    rule_name VARCHAR(200) NOT NULL,
    rule_type VARCHAR(30) NOT NULL,
    threshold_value DECIMAL(10,4),
    timeframe VARCHAR(10),
    condition VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_triggered_at TIMESTAMP,
    trigger_count INTEGER NOT NULL DEFAULT 0,
    cooldown_minutes INTEGER NOT NULL DEFAULT 60,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    CONSTRAINT fk_alert_rule_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id),
    CONSTRAINT chk_rule_type CHECK (rule_type IN ('RSI_BELOW', 'RSI_ABOVE', 'PRICE_BELOW', 'PRICE_ABOVE', 'SMA_CROSS_UP', 'SMA_CROSS_DOWN', 'VOLUME_SPIKE', 'MACD_BULLISH', 'MACD_BEARISH', 'SUPPORT_BREAK', 'RESISTANCE_BREAK', 'VOLATILITY_SPIKE')),
    CONSTRAINT chk_condition_type CHECK (condition IN ('ABOVE', 'BELOW', 'EQUALS', 'CROSSES_UP', 'CROSSES_DOWN'))
);

CREATE INDEX idx_alert_rule_user ON advisor_schema.alert_rules(user_id);
CREATE INDEX idx_alert_rule_symbol ON advisor_schema.alert_rules(symbol);
CREATE INDEX idx_alert_rule_type ON advisor_schema.alert_rules(rule_type);
CREATE INDEX idx_alert_rule_active ON advisor_schema.alert_rules(is_active);
CREATE INDEX idx_alert_rule_triggered ON advisor_schema.alert_rules(last_triggered_at);

-- Alert delivery methods (many-to-many relationship)
CREATE TABLE advisor_schema.alert_delivery_methods (
    rule_id UUID NOT NULL,
    delivery_method VARCHAR(20) NOT NULL,
    CONSTRAINT fk_delivery_rule FOREIGN KEY (rule_id) REFERENCES advisor_schema.alert_rules(rule_id) ON DELETE CASCADE,
    CONSTRAINT chk_delivery_method CHECK (delivery_method IN ('PUSH', 'EMAIL', 'SMS', 'IN_APP')),
    PRIMARY KEY (rule_id, delivery_method)
);

-- Audit log specifically for AI advisor operations
CREATE TABLE advisor_schema.advisor_audit_log (
    id UUID PRIMARY KEY,
    user_id UUID,
    operation VARCHAR(50) NOT NULL,
    entity_type VARCHAR(30) NOT NULL,
    entity_id UUID,
    old_values TEXT, -- JSON
    new_values TEXT, -- JSON
    ip_address INET,
    user_agent TEXT,
    correlation_id VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    CONSTRAINT fk_advisor_audit_user FOREIGN KEY (user_id) REFERENCES user_schema.users(id)
);

CREATE INDEX idx_advisor_audit_user ON advisor_schema.advisor_audit_log(user_id);
CREATE INDEX idx_advisor_audit_operation ON advisor_schema.advisor_audit_log(operation);
CREATE INDEX idx_advisor_audit_entity ON advisor_schema.advisor_audit_log(entity_type, entity_id);
CREATE INDEX idx_advisor_audit_correlation ON advisor_schema.advisor_audit_log(correlation_id);
CREATE INDEX idx_advisor_audit_created ON advisor_schema.advisor_audit_log(created_at);