-- Hari Har Mahadev Temple Trust, Nadesar, Varanasi
-- Complete Supabase PostgreSQL Schema with Row Level Security (RLS)

-- 1. Devotees Table
CREATE TABLE IF NOT EXISTS devotees (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    mobile TEXT NOT NULL,
    email TEXT,
    gotra TEXT,
    city TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. WhatsApp Enquiries Table
CREATE TABLE IF NOT EXISTS whatsapp_enquiries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    devotee_name TEXT NOT NULL,
    mobile TEXT,
    enquiry_type TEXT DEFAULT 'General Seva',
    message TEXT NOT NULL,
    status TEXT DEFAULT 'Pending WhatsApp',
    whatsapp_clicked BOOLEAN DEFAULT TRUE,
    internal_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 3. Rudrabhishek Enquiries Table
CREATE TABLE IF NOT EXISTS rudrabhishek_enquiries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    devotee_name TEXT NOT NULL,
    mobile TEXT NOT NULL,
    gotra TEXT,
    preferred_date TEXT NOT NULL,
    number_of_devotees INT DEFAULT 1,
    seva_type TEXT NOT NULL,
    special_request TEXT,
    status TEXT DEFAULT 'Pending',
    internal_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Seva Enquiries Table
CREATE TABLE IF NOT EXISTS seva_enquiries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    devotee_name TEXT NOT NULL,
    mobile TEXT NOT NULL,
    seva_name TEXT NOT NULL,
    preferred_date TEXT,
    status TEXT DEFAULT 'Pending',
    internal_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Donation Enquiries Table
CREATE TABLE IF NOT EXISTS donation_enquiries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    devotee_name TEXT,
    mobile TEXT,
    cause_name TEXT NOT NULL,
    suggested_amount NUMERIC,
    status TEXT DEFAULT 'Pending',
    internal_notes TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Nandi AI Conversations
CREATE TABLE IF NOT EXISTS nandi_ai_conversations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id TEXT NOT NULL,
    user_identifier TEXT,
    consent_given BOOLEAN DEFAULT TRUE,
    started_at TIMESTAMPTZ DEFAULT NOW(),
    last_activity TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Nandi AI Messages
CREATE TABLE IF NOT EXISTS nandi_ai_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID REFERENCES nandi_ai_conversations(id) ON DELETE CASCADE,
    sender TEXT NOT NULL, -- 'user' or 'nandi'
    message_text TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 8. Temple Services
CREATE TABLE IF NOT EXISTS temple_services (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name_en TEXT NOT NULL,
    name_hi TEXT NOT NULL,
    category TEXT NOT NULL,
    description_en TEXT,
    description_hi TEXT,
    duration TEXT,
    suggested_daan NUMERIC,
    is_active BOOLEAN DEFAULT TRUE
);

-- 9. Temple Events & Announcements
CREATE TABLE IF NOT EXISTS temple_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title_en TEXT NOT NULL,
    title_hi TEXT NOT NULL,
    description_en TEXT,
    description_hi TEXT,
    event_date TEXT,
    is_important BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE
);

-- 10. Temple Gallery
CREATE TABLE IF NOT EXISTS temple_gallery (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title_en TEXT NOT NULL,
    title_hi TEXT NOT NULL,
    category TEXT NOT NULL,
    image_url TEXT NOT NULL,
    description TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 11. FAQs
CREATE TABLE IF NOT EXISTS faqs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    question_hi TEXT NOT NULL,
    question_en TEXT NOT NULL,
    answer_hi TEXT NOT NULL,
    answer_en TEXT NOT NULL,
    order_index INT DEFAULT 0
);

-- 12. Temple Settings
CREATE TABLE IF NOT EXISTS temple_settings (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL,
    description TEXT,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 13. Admin Users
CREATE TABLE IF NOT EXISTS admin_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username TEXT UNIQUE NOT NULL,
    role TEXT DEFAULT 'trust_staff',
    last_login TIMESTAMPTZ
);

-- Enable Row Level Security (RLS) on all tables
ALTER TABLE devotees ENABLE ROW LEVEL SECURITY;
ALTER TABLE whatsapp_enquiries ENABLE ROW LEVEL SECURITY;
ALTER TABLE rudrabhishek_enquiries ENABLE ROW LEVEL SECURITY;
ALTER TABLE seva_enquiries ENABLE ROW LEVEL SECURITY;
ALTER TABLE donation_enquiries ENABLE ROW LEVEL SECURITY;
ALTER TABLE nandi_ai_conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE nandi_ai_messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE temple_services ENABLE ROW LEVEL SECURITY;
ALTER TABLE temple_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE temple_gallery ENABLE ROW LEVEL SECURITY;
ALTER TABLE faqs ENABLE ROW LEVEL SECURITY;
ALTER TABLE temple_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE admin_users ENABLE ROW LEVEL SECURITY;

-- Public Client Policies (using sb_publishable_* key)
CREATE POLICY "Allow devotee signup and profile lookup" ON devotees FOR INSERT TO anon, authenticated WITH CHECK (true);
CREATE POLICY "Allow devotee lookup by mobile or email" ON devotees FOR SELECT TO anon, authenticated USING (true);

CREATE POLICY "Allow public whatsapp enquiries insert" ON whatsapp_enquiries FOR INSERT TO anon, authenticated WITH CHECK (true);
CREATE POLICY "Allow public rudrabhishek enquiries insert" ON rudrabhishek_enquiries FOR INSERT TO anon, authenticated WITH CHECK (true);
CREATE POLICY "Allow public seva enquiries insert" ON seva_enquiries FOR INSERT TO anon, authenticated WITH CHECK (true);
CREATE POLICY "Allow public donation enquiries insert" ON donation_enquiries FOR INSERT TO anon, authenticated WITH CHECK (true);

CREATE POLICY "Allow nandi ai conversations insert" ON nandi_ai_conversations FOR INSERT TO anon, authenticated WITH CHECK (true);
CREATE POLICY "Allow nandi ai messages insert" ON nandi_ai_messages FOR INSERT TO anon, authenticated WITH CHECK (true);

CREATE POLICY "Allow public read temple_services" ON temple_services FOR SELECT TO anon, authenticated USING (true);
CREATE POLICY "Allow public read temple_events" ON temple_events FOR SELECT TO anon, authenticated USING (true);
CREATE POLICY "Allow public read temple_gallery" ON temple_gallery FOR SELECT TO anon, authenticated USING (true);
CREATE POLICY "Allow public read faqs" ON faqs FOR SELECT TO anon, authenticated USING (true);
CREATE POLICY "Allow public read temple_settings" ON temple_settings FOR SELECT TO anon, authenticated USING (true);

