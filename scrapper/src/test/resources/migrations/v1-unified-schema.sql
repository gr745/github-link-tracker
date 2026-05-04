--liquibase formatted sql

-- changeset author:1
CREATE TABLE IF NOT EXISTS chats (
                                     id BIGSERIAL PRIMARY KEY,
                                     chat_id BIGINT NOT NULL UNIQUE
);

-- changeset author:2
CREATE TABLE IF NOT EXISTS links(
                                    id BIGSERIAL PRIMARY KEY,
                                    url TEXT NOT NULL UNIQUE,
                                    url_type VARCHAR(100) NOT NULL,
    last_scraped_at TIMESTAMPTZ NOT NULL,
    fail_attempts INT NOT NULL
    );

-- changeset author:3
CREATE TABLE IF NOT EXISTS subscriptions (
                                             id BIGSERIAL PRIMARY KEY,
                                             chat_id BIGINT NOT NULL,
                                             link_id BIGINT NOT NULL,
                                             last_check TIMESTAMPTZ NOT NULL,
                                             UNIQUE(chat_id, link_id),
    CONSTRAINT fk_subscription_chat FOREIGN KEY (chat_id) REFERENCES chats(chat_id) ON DELETE CASCADE,
    CONSTRAINT fk_subscription_link FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE
    );

-- changeset author:4
CREATE TABLE IF NOT EXISTS tags (
                                    id BIGSERIAL PRIMARY KEY,
                                    name VARCHAR(100) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS subscriptions_tags (
                                                  subscription_id BIGINT NOT NULL,
                                                  tag_id BIGINT NOT NULL,
                                                  PRIMARY KEY (subscription_id, tag_id),
    CONSTRAINT fk_sub_tags_subscription FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE,
    CONSTRAINT fk_sub_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
    );

--changeset author:5
CREATE INDEX IF NOT EXISTS idx_links_url_type ON links(url_type);
CREATE INDEX IF NOT EXISTS idx_subscriptions_chat_id ON subscriptions(chat_id);
CREATE INDEX IF NOT EXISTS idx_subscriptions_link_id ON subscriptions(link_id);
CREATE INDEX IF NOT EXISTS idx_sub_tags_subscription_id ON subscriptions_tags(subscription_id);
CREATE INDEX IF NOT EXISTS idx_sub_tags_tag_id ON subscriptions_tags(tag_id);

--changeset author:6
CREATE INDEX IF NOT EXISTS idx_subscriptions_last_check ON subscriptions(last_check);
CREATE INDEX IF NOT EXISTS idx_links_last_scraped_at ON links(last_scraped_at);
CREATE INDEX IF NOT EXISTS idx_subscriptions_link_id_chat_id ON subscriptions(link_id, chat_id);
