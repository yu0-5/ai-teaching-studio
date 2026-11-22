CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(191) NOT NULL,
    name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS teacher_profiles (
    user_id BIGINT PRIMARY KEY,
    role VARCHAR(100) NULL,
    school VARCHAR(150) NULL,
    city VARCHAR(100) NULL,
    phone VARCHAR(50) NULL,
    bio TEXT NULL,
    subject VARCHAR(100) NULL,
    grade_band VARCHAR(100) NULL,
    template_preference VARCHAR(64) NULL,
    collaboration_style VARCHAR(100) NULL,
    weekly_goal TEXT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_teacher_profiles_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS template_catalog (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(255) NOT NULL,
    accent VARCHAR(20) NOT NULL,
    preview TEXT NOT NULL,
    tags_json TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS uploaded_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    mime_type VARCHAR(150) NOT NULL,
    size_bytes BIGINT NOT NULL,
    kind VARCHAR(20) NOT NULL,
    extracted_text LONGTEXT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_uploaded_files_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS decks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(100) NULL,
    status VARCHAR(100) NOT NULL,
    focus VARCHAR(255) NULL,
    template_id VARCHAR(64) NULL,
    last_revision_label VARCHAR(255) NULL,
    lesson_brief_json LONGTEXT NULL,
    outline_json LONGTEXT NULL,
    slide_drafts_json LONGTEXT NULL,
    metrics_json LONGTEXT NULL,
    export_count INT NOT NULL DEFAULT 0,
    last_exported_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_decks_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS deck_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    deck_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    text LONGTEXT NOT NULL,
    meta VARCHAR(255) NULL,
    attachments_json LONGTEXT NULL,
    artifacts_json LONGTEXT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_deck_messages_deck FOREIGN KEY (deck_id) REFERENCES decks (id),
    CONSTRAINT fk_deck_messages_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS deck_exports (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    deck_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    format VARCHAR(20) NOT NULL,
    source_label VARCHAR(255) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_deck_exports_deck FOREIGN KEY (deck_id) REFERENCES decks (id),
    CONSTRAINT fk_deck_exports_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_uploaded_files_user_id ON uploaded_files (user_id);
CREATE INDEX idx_decks_user_id ON decks (user_id);
CREATE INDEX idx_deck_messages_deck_id ON deck_messages (deck_id);
CREATE INDEX idx_deck_exports_deck_id ON deck_exports (deck_id);

INSERT INTO template_catalog (id, name, category, description, accent, preview, tags_json, sort_order, active, created_at, updated_at)
VALUES
    ('ink', '????', '???', '??????????????????', '#314F7A', 'linear-gradient(135deg, #f7f1e8 0%, #dfe7f2 100%)', '["???","????","???"]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('mist', '?????', '???', '?????????????????', '#406882', 'linear-gradient(135deg, #f4f7fb 0%, #e6f0ee 100%)', '["??","??","??"]', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('atlas', '????', '???', '??????????????????', '#705C53', 'linear-gradient(135deg, #f6ede1 0%, #e8dbc8 100%)', '["???","??","??"]', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('amber', '????', '???', '????????????????', '#B67352', 'linear-gradient(135deg, #fff4e8 0%, #f2d9c2 100%)', '["??","??","????"]', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    category = VALUES(category),
    description = VALUES(description),
    accent = VALUES(accent),
    preview = VALUES(preview),
    tags_json = VALUES(tags_json),
    sort_order = VALUES(sort_order),
    active = VALUES(active),
    updated_at = CURRENT_TIMESTAMP;
