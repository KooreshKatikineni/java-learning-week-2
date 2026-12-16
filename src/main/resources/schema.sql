
-- =========================================
-- TASKDESK DATABASE SCHEMA
-- =========================================

-- 1. AGENTS TABLE
CREATE TABLE IF NOT EXISTS agents (
                                      id INTEGER PRIMARY KEY,
                                      name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
    );

-- 2. TICKETS TABLE
CREATE TABLE IF NOT EXISTS tickets (
                                       id INTEGER PRIMARY KEY,
                                       title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    priority VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_agent_id INTEGER,
    CONSTRAINT fk_tickets_agents
    FOREIGN KEY (assigned_agent_id)
    REFERENCES agents(id)
    );

-- 3. COMMENTS TABLE
CREATE TABLE IF NOT EXISTS comments (
                                        id SERIAL PRIMARY KEY,
                                        ticket_id INTEGER NOT NULL,
                                        comment_text TEXT NOT NULL,
                                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                        CONSTRAINT fk_comments_tickets
                                        FOREIGN KEY (ticket_id)
    REFERENCES tickets(id)
    ON DELETE CASCADE
    );
