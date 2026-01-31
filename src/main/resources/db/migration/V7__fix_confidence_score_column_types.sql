-- Fix confidence_score columns to use DOUBLE PRECISION instead of DECIMAL
-- This aligns with Java Double type mapping

-- Fix chat_messages.confidence_score
ALTER TABLE advisor_schema.chat_messages 
ALTER COLUMN confidence_score TYPE DOUBLE PRECISION;

-- Fix insights.confidence_score  
ALTER TABLE advisor_schema.insights 
ALTER COLUMN confidence_score TYPE DOUBLE PRECISION;