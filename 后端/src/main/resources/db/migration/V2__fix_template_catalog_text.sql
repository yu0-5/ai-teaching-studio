INSERT INTO template_catalog (id, name, category, description, accent, preview, tags_json, sort_order, active, created_at, updated_at)
VALUES
    ('ink', '雅墨课堂', '公开课', '低饱和米白底配深墨标题，适合正式授课与评审场景。', '#151515', 'linear-gradient(135deg, #f7f1e8 0%, #dfe7f2 100%)', '["克制","学术感","投屏友好"]', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('mist', '晨雾实验室', '探究课', '加入清透灰绿层次，适合科学、信息技术等探索型课程。', '#21453d', 'linear-gradient(135deg, #f4f7fb 0%, #e6f0ee 100%)', '["理性","轻科技","实验感"]', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('atlas', '星图启发', '培训课', '冷静蓝灰配信息面板，适合教师培训、校本研修与分享。', '#20364f', 'linear-gradient(135deg, #f6ede1 0%, #e8dbc8 100%)', '["结构化","专业","信息密度高"]', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('amber', '暖杏复盘', '复习课', '浅杏与奶油白构建温和节奏，适合复习梳理和答疑课。', '#6c4d2d', 'linear-gradient(135deg, #fff4e8 0%, #f2d9c2 100%)', '["亲和","复盘","低压力"]', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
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
